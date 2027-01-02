package com.digitalchopda.shared.presentation.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.SyncStatus
import com.digitalchopda.shared.generateUuid
import com.digitalchopda.shared.getDevicePlatformKey
import com.digitalchopda.shared.network.ApiAiCreditsDto
import com.digitalchopda.shared.network.ApiVoiceBillResponse
import com.digitalchopda.shared.network.ApiVoiceDraftItem
import com.digitalchopda.shared.network.ApiVoiceDraftState
import com.digitalchopda.shared.network.ApiVoiceFinancials
import com.digitalchopda.shared.network.ApiVoiceShortcutIntent
import com.digitalchopda.shared.network.ApiVoiceTextRequest
import com.digitalchopda.shared.network.ApiVoiceWarning
import com.digitalchopda.shared.network.ApiVoiceWarningCandidate
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import com.digitalchopda.shared.network.ChopdaHttpClient
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import com.digitalchopda.shared.network.extractApiError
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlin.math.floor
import kotlin.math.round

enum class VoiceRecordingPhase {
    IDLE,
    LISTENING,
    PROCESSING
}

data class VoiceLanguageOption(
    val code: String,
    val label: String,
    val hint: String
)

val VOICE_LANGUAGE_OPTIONS = listOf(
    VoiceLanguageOption("unknown", "Auto", "Detects Gujarati, Hindi, English"),
    VoiceLanguageOption("gu-IN", "ગુજ+Eng", "Gujarati + English mix"),
    VoiceLanguageOption("hi-IN", "हिं+Eng", "Hindi + English mix"),
    VoiceLanguageOption("en-IN", "Eng", "Indian English"),
    VoiceLanguageOption("mr-IN", "मराठी", "Marathi + English"),
    VoiceLanguageOption("ta-IN", "தமிழ்", "Tamil + English")
)

val VOICE_SAMPLE_PHRASES = listOf(
    "2 kg basmati rice 100 na bhav thi, 1 ltr oil 180, 2 soap 30",
    "Ramesh bhai ko 2 kg sugar, 1 box parle-g, udhaar likh do",
    "Oil par 18% GST lagao aur bill pe 50 rupaye off"
)

@Serializable
data class ParkedVoiceBill(
    val id: String,
    val savedAtMs: Long,
    val draft: ApiVoiceDraftState,
    val lastTranscript: String = ""
)

data class SavedVoiceInvoiceResult(
    val invoiceEntity: InvoiceEntity,
    val invoice: Invoice
)

@Serializable
data class OfflineVoiceQueueItem(
    val id: String,
    val createdAtMs: Long,
    val isAudio: Boolean,
    val textCommand: String? = null,
    val audioBase64: String? = null,
    val mimeType: String = "audio/mp4",
    val fileName: String = "offline_voice.m4a",
    val durationSec: Double = 0.0,
    val languageCode: String = "unknown",
    val sttMode: String = "translit"
)

data class VoiceBillingUiState(
    val phase: VoiceRecordingPhase = VoiceRecordingPhase.IDLE,
    val draft: ApiVoiceDraftState = ApiVoiceDraftState(),
    val undoStack: List<ApiVoiceDraftState> = emptyList(),
    val redoStack: List<ApiVoiceDraftState> = emptyList(),
    val langCode: String = "unknown",
    val sttMode: String = "translit", // "translit" (english) | "codemix" (native)
    val autoStopOnSilence: Boolean = true,
    val chimeEnabled: Boolean = true,
    val lastTranscript: String = "",
    val lastDetectedLanguage: String? = null,
    val lastLatencyMs: Long = 0L,
    val lastDiffSummary: List<String> = emptyList(),
    val warnings: List<ApiVoiceWarning> = emptyList(),
    val requiresConfirmClear: Boolean = false,
    val error: String? = null,
    val isOffline: Boolean = false,
    val isConfigured: Boolean = true,
    val usedThisMonth: Int = 0,
    val maxDurationSec: Int = 30,
    val aiCredits: ApiAiCreditsDto? = null,
    val lastCreditsUsed: Int? = null,
    val isOutOfCredits: Boolean = false,
    val isDailyAiLimitHit: Boolean = false,
    val parkedBills: List<ParkedVoiceBill> = emptyList(),
    val offlineQueue: List<OfflineVoiceQueueItem> = emptyList(),
    val shortcutIntent: ApiVoiceShortcutIntent? = null,
    val isAppendMode: Boolean = false,
    val isSaving: Boolean = false,
    val savedResult: SavedVoiceInvoiceResult? = null,
    val voiceSessionId: String = generateUuid(),
    val commandText: String = "",
    val showTotalsBreakdown: Boolean = false,
    val displayInvoiceNumber: String = "",
    val isManualInvoiceNumber: Boolean = false,
    val selectedGodownId: Long? = null,
    val lastAiMutatedLineIndices: Set<Int> = emptySet(),
    val lastAiMutationToken: Long = 0L,
    val lastAiMutationBadge: String? = null,
    val lastAiLineBadges: Map<Int, String> = emptyMap(),
    val aiStatusStep: String? = null,
    val voiceToastPill: String? = null,
    val hasMutatedInAppendMode: Boolean = false
)

/**
 * Lightweight single-shot handoff allowing Scan Slip (OCR) or CreateInvoiceScreen
 * (mid-invoice Voice Append) to inject a draft directly into Voice Billing.
 */
object VoiceDraftHandoff {
    private var pendingDraft: ApiVoiceDraftState? = null
    private var pendingNote: String? = null
    private var pendingAppendMode: Boolean = false
    private var pendingSessionId: String? = null

    fun put(
        draft: ApiVoiceDraftState,
        note: String = "Loaded from AI Bill Scan — speak any changes!",
        appendMode: Boolean = false,
        sessionId: String? = null
    ) {
        pendingDraft = draft
        pendingNote = note
        pendingAppendMode = appendMode
        pendingSessionId = sessionId
    }

    fun consumeSessionId(): String? {
        val sid = pendingSessionId
        pendingSessionId = null
        return sid
    }

    fun consume(): Triple<ApiVoiceDraftState, String?, Boolean>? {
        val d = pendingDraft ?: return null
        val n = pendingNote
        val a = pendingAppendMode
        pendingDraft = null
        pendingNote = null
        pendingAppendMode = false
        return Triple(d, n, a)
    }
}

/**
 * Single-shot return handoff so mid-invoice Voice Append merges spoken items back
 * into CreateInvoiceScreen without losing logistics, E-Way Bill, or notes.
 */
object VoiceAppendResultHandoff {
    private var pendingDraft: ApiVoiceDraftState? = null

    fun put(draft: ApiVoiceDraftState) {
        pendingDraft = draft
    }

    fun consume(): ApiVoiceDraftState? {
        val d = pendingDraft
        pendingDraft = null
        return d
    }
}

/**
 * Single-shot handoff for zero-typing Voice shortcuts (Khata Payment-In, Expenses, Stock Adjust).
 */
object VoiceShortcutHandoff {
    private var pendingIntent: ApiVoiceShortcutIntent? = null

    fun put(intent: ApiVoiceShortcutIntent) {
        pendingIntent = intent
    }

    fun consume(expectedIntent: String? = null): ApiVoiceShortcutIntent? {
        val cur = pendingIntent ?: return null
        if (expectedIntent != null && cur.intent != expectedIntent) return null
        pendingIntent = null
        return cur
    }
}

class VoiceBillingViewModel(
    private val container: ChopdaAppContainer
) : ViewModel() {

    private companion object {
        const val KEY_LANG = "dc_voice_lang"
        const val KEY_STT_MODE = "dc_voice_stt_mode"
        const val KEY_AUTO_STOP = "dc_voice_auto_stop"
        const val KEY_CHIME = "dc_voice_chime"
        const val KEY_PARKED = "dc_voice_parked_bills_v1"
        const val KEY_OFFLINE_QUEUE = "dc_voice_offline_queue_v1"
        const val MAX_UNDO_DEPTH = 20
        const val MAX_PARKED_BILLS = 12
        const val MAX_OFFLINE_QUEUE = 8
    }

    private val json: Json = ChopdaHttpClient.jsonConfig
    private val _uiState = MutableStateFlow(VoiceBillingUiState())
    val uiState: StateFlow<VoiceBillingUiState> = _uiState.asStateFlow()
    private var aiHighlightClearJob: kotlinx.coroutines.Job? = null
    private var voiceToastClearJob: kotlinx.coroutines.Job? = null

    val amplitudeFlow: StateFlow<Float> = container.voiceRecorderDriver.amplitudeFlow
    val elapsedSecFlow: StateFlow<Int> = container.voiceRecorderDriver.elapsedSecFlow

    init {
        val savedLang = container.keyValueStore.getString(KEY_LANG)?.takeIf { it.isNotBlank() } ?: "unknown"
        val savedMode = container.keyValueStore.getString(KEY_STT_MODE)?.takeIf { it == "codemix" || it == "translit" } ?: "translit"
        val savedAutoStop = container.keyValueStore.getString(KEY_AUTO_STOP) != "false"
        val savedChime = container.keyValueStore.getString(KEY_CHIME) != "false"
        container.voiceRecorderDriver.setAutoStopOnSilence(savedAutoStop)

        _uiState.update {
            it.copy(
                langCode = savedLang,
                sttMode = savedMode,
                autoStopOnSilence = savedAutoStop,
                chimeEnabled = savedChime,
                isOffline = !InstantNetworkSyncMonitor.isOnline.value,
                parkedBills = loadParkedBills(),
                offlineQueue = loadOfflineQueue()
            )
        }

        // Observe connectivity live
        viewModelScope.launch {
            InstantNetworkSyncMonitor.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }

        // Auto-stop when silence detector or maxDuration triggers
        viewModelScope.launch {
            container.voiceRecorderDriver.autoStopEvents.collect {
                if (_uiState.value.phase == VoiceRecordingPhase.LISTENING) {
                    stopAndProcessRecording()
                }
            }
        }

        refreshVoiceStatus()
        refreshNextInvoiceNumber()

        VoiceDraftHandoff.consume()?.let { (handedDraft, note, appendMode) ->
            val handedSessionId = VoiceDraftHandoff.consumeSessionId()
            val recomputed = recomputeDraftFinancials(handedDraft)
            _uiState.update {
                it.copy(
                    draft = recomputed,
                    voiceSessionId = handedSessionId?.takeIf { sid -> sid.isNotBlank() } ?: it.voiceSessionId,
                    isAppendMode = appendMode,
                    displayInvoiceNumber = handedDraft.invoiceNumber.ifBlank { it.displayInvoiceNumber },
                    isManualInvoiceNumber = handedDraft.invoiceNumber.isNotBlank(),
                    lastDiffSummary = if (!note.isNullOrBlank()) listOf(note) else emptyList(),
                    error = null
                )
            }
        }
    }

    fun refreshNextInvoiceNumber(companyIdOverride: Long = 0L) {
        viewModelScope.launch {
            val compId = if (companyIdOverride > 0L) companyIdOverride
                else container.companyRepository.cachedActiveCompany?.id
                    ?: container.tokenStorage.getActiveCompanyId()
            if (compId <= 0L) return@launch
            val next = runCatching { container.billingRepository.getNextInvoiceNumber(compId) }.getOrNull().orEmpty()
            if (next.isNotBlank() && !_uiState.value.isManualInvoiceNumber) {
                _uiState.update { it.copy(displayInvoiceNumber = next) }
            }
        }
    }

    fun setCustomerSelection(
        contactId: Long?,
        name: String,
        phone: String,
        gstin: String = "",
        state: String = "",
        isWalkIn: Boolean = false
    ) {
        val cleanName = if (isWalkIn) "Walk-in Customer" else name.trim().ifBlank { "Walk-in Customer" }
        val cleanPhone = if (isWalkIn) "0000000000" else phone.trim()
        pushUndoAndApply(
            _uiState.value.draft.copy(
                contactId = if (isWalkIn) null else contactId,
                customerName = cleanName,
                phone = cleanPhone,
                gstin = if (isWalkIn) "" else gstin.trim().uppercase(),
                state = if (isWalkIn) "" else state.trim(),
                isWalkIn = isWalkIn
            ),
            diff = listOf(if (isWalkIn) "Walk-in Customer" else "Party: $cleanName")
        )
    }

    fun setManualInvoiceNumber(manualNumber: String) {
        val trimmed = manualNumber.trim()
        _uiState.update {
            it.copy(
                displayInvoiceNumber = trimmed,
                isManualInvoiceNumber = trimmed.isNotBlank(),
                draft = it.draft.copy(invoiceNumber = trimmed),
                lastDiffSummary = if (trimmed.isNotBlank()) listOf("Invoice No: $trimmed") else it.lastDiffSummary
            )
        }
    }

    fun saveInvoiceNumberingSeries(
        company: Company,
        prefix: String,
        nextNumber: Int,
        padding: Int,
        onComplete: (Result<Company>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val cleanPrefix = prefix.trim().ifEmpty { "INV-" }
            val safeNext = nextNumber.coerceAtLeast(1)
            val safePad = padding.coerceAtLeast(0)
            val updated = company.copy(
                invoicePrefix = cleanPrefix,
                invoiceNextNumber = safeNext.toLong(),
                invoicePadding = safePad
            )
            val res = container.companyRepository.saveInvoiceSettings(updated)
            res.onSuccess {
                val preview = if (safePad > 0) {
                    "$cleanPrefix${safeNext.toString().padStart(safePad.coerceIn(1, 8), '0')}"
                } else {
                    "$cleanPrefix$safeNext"
                }
                _uiState.update {
                    it.copy(
                        displayInvoiceNumber = preview,
                        isManualInvoiceNumber = false,
                        draft = it.draft.copy(invoiceNumber = ""),
                        lastDiffSummary = listOf("Series saved: $preview")
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(error = err.message ?: "Could not update invoice numbering.") }
            }
            onComplete(res)
        }
    }

    fun setSelectedGodown(godownId: Long?) {
        _uiState.update { it.copy(selectedGodownId = godownId) }
    }

    fun addCatalogProduct(product: com.digitalchopda.shared.domain.model.Product) {
        val items = _uiState.value.draft.items.toMutableList()
        val existingIdx = items.indexOfFirst {
            (product.serverProductId != null && it.productId == product.serverProductId) ||
                it.productName.equals(product.name, ignoreCase = true)
        }
        if (existingIdx >= 0) {
            val prev = items[existingIdx]
            val nextQty = (prev.quantity.toDoubleOrNull() ?: 1.0) + 1.0
            items[existingIdx] = prev.copy(quantity = formatCleanQty(nextQty))
            pushUndoAndApply(
                _uiState.value.draft.copy(items = items),
                diff = listOf("+1 ${product.name}")
            )
        } else {
            val rate = if (product.isTaxIncluded && product.gstRate > 0.0) {
                round((product.defaultPrice / (1.0 + product.gstRate / 100.0)) * 10000.0) / 10000.0
            } else {
                product.defaultPrice
            }
            items.add(
                ApiVoiceDraftItem(
                    productId = product.serverProductId,
                    productName = product.name,
                    quantity = "1",
                    unit = product.unit.ifBlank { "PCS" },
                    unitPrice = formatCleanQty(rate),
                    gstRate = product.gstRate,
                    hsnCode = product.hsnCode.orEmpty(),
                    priceSource = "catalog"
                )
            )
            pushUndoAndApply(
                _uiState.value.draft.copy(items = items),
                diff = listOf("Added ${product.name}")
            )
        }
    }

    fun refreshVoiceStatus() {
        viewModelScope.launch {
            val res = runCatching { container.apiService.getVoiceBillStatus() }.getOrNull()
            val body = res?.takeIf { it.isSuccessful }?.body()
            if (body != null) {
                _uiState.update {
                    it.copy(
                        isConfigured = body.configured && body.enabled,
                        usedThisMonth = body.usedThisMonth,
                        maxDurationSec = body.maxDurationSec.coerceIn(10, 30),
                        aiCredits = body.aiCredits ?: it.aiCredits,
                        isOutOfCredits = body.aiCredits?.isExhausted == true
                    )
                }
            }
        }
    }

    fun setLanguage(code: String) {
        container.keyValueStore.putString(KEY_LANG, code)
        _uiState.update { it.copy(langCode = code) }
    }

    fun setSttMode(mode: String) {
        val clean = if (mode == "codemix") "codemix" else "translit"
        container.keyValueStore.putString(KEY_STT_MODE, clean)
        _uiState.update { it.copy(sttMode = clean) }
    }

    fun setAutoStopOnSilence(enabled: Boolean) {
        container.keyValueStore.putString(KEY_AUTO_STOP, enabled.toString())
        container.voiceRecorderDriver.setAutoStopOnSilence(enabled)
        _uiState.update { it.copy(autoStopOnSilence = enabled) }
    }

    fun setChimeEnabled(enabled: Boolean) {
        container.keyValueStore.putString(KEY_CHIME, enabled.toString())
        _uiState.update { it.copy(chimeEnabled = enabled) }
    }

    fun updateCommandText(text: String) {
        _uiState.update { it.copy(commandText = text) }
    }

    fun toggleTotalsBreakdown() {
        _uiState.update { it.copy(showTotalsBreakdown = !it.showTotalsBreakdown) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun dismissConfirmClear() {
        _uiState.update {
            it.copy(
                requiresConfirmClear = false,
                warnings = it.warnings.filterNot { w -> w.code == "CONFIRM_CLEAR_ITEMS" }
            )
        }
    }

    fun confirmClearAllItems() {
        pushUndoAndApply(
            nextDraft = _uiState.value.draft.copy(
                items = emptyList(),
                lastEditedLineNo = null,
                discountType = "none",
                discountValue = 0.0,
                discountAmount = 0.0,
                paidAmount = if (_uiState.value.draft.paymentStatus == "paid") 0.0 else _uiState.value.draft.paidAmount
            ),
            diff = listOf("Cleared all items")
        )
        _uiState.update {
            it.copy(
                requiresConfirmClear = false,
                warnings = it.warnings.filterNot { w -> w.code == "CONFIRM_CLEAR_ITEMS" }
            )
        }
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun startRecording() {
        val state = _uiState.value
        if (state.phase != VoiceRecordingPhase.IDLE) return
        val res = container.voiceRecorderDriver.startRecording(state.maxDurationSec)
        if (res.isSuccess) {
            _uiState.update {
                it.copy(
                    phase = VoiceRecordingPhase.LISTENING,
                    error = null
                )
            }
        } else {
            _uiState.update {
                it.copy(error = res.exceptionOrNull()?.message ?: "Could not start microphone.")
            }
        }
    }

    fun cancelRecording() {
        container.voiceRecorderDriver.cancelRecording()
        _uiState.update { it.copy(phase = VoiceRecordingPhase.IDLE) }
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun stopAndProcessRecording() {
        val state = _uiState.value
        if (state.phase != VoiceRecordingPhase.LISTENING) return
        val result = container.voiceRecorderDriver.stopRecording()
        if (result == null || result.bytes.size < 1200) {
            _uiState.update {
                it.copy(
                    phase = VoiceRecordingPhase.IDLE,
                    error = "Recording too short. Speak clearly for at least 1 second."
                )
            }
            return
        }
        if (result.peakLevel in 0.0001f..0.06f) {
            _uiState.update {
                it.copy(
                    phase = VoiceRecordingPhase.IDLE,
                    error = "No speech detected. Speak closer to the mic and try again."
                )
            }
            return
        }

        // Offline-first voice queue: keep recording safely instead of losing it!
        if (!InstantNetworkSyncMonitor.isOnline.value) {
            val queued = OfflineVoiceQueueItem(
                id = generateUuid(),
                createdAtMs = currentEpochMillis(),
                isAudio = true,
                audioBase64 = Base64.encode(result.bytes),
                mimeType = result.mimeType,
                fileName = result.fileName,
                durationSec = result.durationSec,
                languageCode = state.langCode,
                sttMode = state.sttMode
            )
            enqueueOfflineItem(queued)
            _uiState.update {
                it.copy(
                    phase = VoiceRecordingPhase.IDLE,
                    lastDiffSummary = listOf("Saved offline — tap Parse when back online"),
                    error = null
                )
            }
            return
        }

        val isFollowUp = state.draft.items.isNotEmpty() || state.isAppendMode
        _uiState.update {
            it.copy(
                phase = VoiceRecordingPhase.PROCESSING,
                aiStatusStep = if (isFollowUp) "Updating your bill…" else "Reading your bill…",
                error = null
            )
        }
        val draftSnapshot = state.draft
        val draftJson = json.encodeToString(ApiVoiceDraftState.serializer(), draftSnapshot)
        val source = if (getDevicePlatformKey() == "ios") "ios_app" else "android_apk"

        viewModelScope.launch {
            val response = container.apiService.submitVoiceBillAudio(
                audioBytes = result.bytes,
                mimeType = result.mimeType,
                fileName = result.fileName,
                draftStateJson = draftJson,
                languageCode = state.langCode,
                outputScript = if (state.sttMode == "codemix") "native" else "english",
                sttMode = state.sttMode,
                durationSec = result.durationSec,
                voiceSessionId = state.voiceSessionId,
                source = source
            )
            handleVoiceApiResponse(response, draftSnapshot)
        }
    }

    fun submitTextCommand(explicitText: String? = null) {
        val state = _uiState.value
        if (state.phase == VoiceRecordingPhase.PROCESSING) return
        val text = (explicitText ?: state.commandText).trim()
        if (text.isEmpty()) {
            _uiState.update { it.copy(error = "Type a command like \"2 kg sugar 45\" or \"10% off\".") }
            return
        }
        if (!InstantNetworkSyncMonitor.isOnline.value) {
            val queued = OfflineVoiceQueueItem(
                id = generateUuid(),
                createdAtMs = currentEpochMillis(),
                isAudio = false,
                textCommand = text,
                languageCode = state.langCode,
                sttMode = state.sttMode
            )
            enqueueOfflineItem(queued)
            _uiState.update {
                it.copy(
                    commandText = if (explicitText == null) "" else it.commandText,
                    lastDiffSummary = listOf("Queued offline: \"$text\""),
                    error = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                phase = VoiceRecordingPhase.PROCESSING,
                aiStatusStep = "Updating invoice items…",
                error = null,
                commandText = if (explicitText == null) "" else it.commandText
            )
        }
        val draftSnapshot = state.draft
        val source = if (getDevicePlatformKey() == "ios") "ios_app" else "android_apk"

        viewModelScope.launch {
            val response = container.apiService.submitVoiceBillText(
                ApiVoiceTextRequest(
                    text = text,
                    languageCode = state.langCode,
                    outputScript = if (state.sttMode == "codemix") "native" else "english",
                    sttMode = state.sttMode,
                    voiceSessionId = state.voiceSessionId,
                    source = source,
                    draftState = draftSnapshot
                )
            )
            handleVoiceApiResponse(response, draftSnapshot)
        }
    }

    private fun handleVoiceApiResponse(
        response: com.digitalchopda.shared.network.ApiResultResponse<ApiVoiceBillResponse>,
        prevDraft: ApiVoiceDraftState
    ) {
        val body = response.body()
        if (response.isSuccessful && body != null && body.success && body.shortcutIntent != null) {
            _uiState.update { cur ->
                cur.copy(
                    phase = VoiceRecordingPhase.IDLE,
                    lastTranscript = body.transcript,
                    lastDetectedLanguage = body.detectedLanguage,
                    lastLatencyMs = body.latencyMs,
                    lastDiffSummary = body.diffSummary,
                    warnings = emptyList(),
                    shortcutIntent = body.shortcutIntent,
                    usedThisMonth = cur.usedThisMonth + 1,
                    aiStatusStep = null,
                    lastAiMutatedLineIndices = emptySet(),
                    lastAiMutationBadge = null,
                    lastAiLineBadges = emptyMap(),
                    error = null
                )
            }
            if (_uiState.value.chimeEnabled) {
                container.soundEffectsDriver.playSuccess()
            }
        } else if (response.isSuccessful && body != null && body.success && body.updatedDraft != null) {
            val normalizedDraft = recomputeDraftFinancials(body.updatedDraft)
            // Identity-aware line diffing so shifting indices on insert/delete don't falsely mark untouched cards
            val prevByKey = prevDraft.items.associateBy {
                it.productId?.takeIf { id -> id > 0L }?.let { id -> "id:$id" } ?: "nm:${it.productName.trim().lowercase()}"
            }
            val lineBadges = buildMap<Int, String> {
                normalizedDraft.items.forEachIndexed { idx, nextItem ->
                    val key = nextItem.productId?.takeIf { id -> id > 0L }?.let { id -> "id:$id" }
                        ?: "nm:${nextItem.productName.trim().lowercase()}"
                    val prevItem = prevByKey[key]
                    when {
                        prevItem == null -> put(idx, "AI Added")
                        prevItem != nextItem -> put(idx, "AI Updated")
                    }
                }
                val lastEdited = normalizedDraft.lastEditedLineNo?.minus(1)
                if (lastEdited != null && lastEdited in normalizedDraft.items.indices && lastEdited !in this) {
                    put(lastEdited, "AI Updated")
                }
            }
            val mutatedIndices = lineBadges.keys
            val addedCount = lineBadges.values.count { it == "AI Added" }
            val updatedCount = lineBadges.values.count { it == "AI Updated" }
            val mutationBadge = when {
                addedCount > 0 -> "AI Added"
                updatedCount > 0 -> "AI Updated"
                else -> null
            }
            val toastText = when {
                addedCount == 1 && updatedCount == 0 -> "1 item added by Voice"
                addedCount > 1 && updatedCount == 0 -> "$addedCount items added by Voice"
                addedCount > 0 && updatedCount > 0 -> "+$addedCount added · $updatedCount updated by AI"
                updatedCount == 1 -> "1 item updated by AI"
                updatedCount > 1 -> "$updatedCount items updated by AI"
                body.diffSummary.isNotEmpty() -> body.diffSummary.first().take(42)
                else -> null
            }
            val nextToken = if (mutatedIndices.isNotEmpty() || toastText != null) {
                _uiState.value.lastAiMutationToken + 1L
            } else {
                _uiState.value.lastAiMutationToken
            }
            _uiState.update { cur ->
                val newUndo = (cur.undoStack + prevDraft).takeLast(MAX_UNDO_DEPTH)
                cur.copy(
                    phase = VoiceRecordingPhase.IDLE,
                    draft = normalizedDraft,
                    undoStack = newUndo,
                    redoStack = emptyList(),
                    lastTranscript = body.transcript,
                    lastDetectedLanguage = body.detectedLanguage,
                    lastLatencyMs = body.latencyMs,
                    lastDiffSummary = body.diffSummary,
                    warnings = body.warnings,
                    shortcutIntent = null,
                    requiresConfirmClear = body.requiresConfirmClear,
                    usedThisMonth = cur.usedThisMonth + 1,
                    aiCredits = body.aiCredits ?: cur.aiCredits,
                    lastCreditsUsed = body.aiCredits?.used,
                    isOutOfCredits = body.aiCredits?.isExhausted == true,
                    error = null,
                    aiStatusStep = null,
                    lastAiMutatedLineIndices = mutatedIndices,
                    lastAiMutationToken = nextToken,
                    lastAiMutationBadge = mutationBadge,
                    lastAiLineBadges = lineBadges,
                    voiceToastPill = toastText,
                    hasMutatedInAppendMode = cur.hasMutatedInAppendMode || cur.isAppendMode
                )
            }
            if (mutatedIndices.isNotEmpty()) {
                aiHighlightClearJob?.cancel()
                aiHighlightClearJob = viewModelScope.launch {
                    delay(2200L)
                    _uiState.update {
                        if (it.lastAiMutationToken == nextToken) {
                            it.copy(
                                lastAiMutatedLineIndices = emptySet(),
                                lastAiMutationBadge = null,
                                lastAiLineBadges = emptyMap()
                            )
                        } else it
                    }
                }
            }
            if (!toastText.isNullOrBlank()) {
                voiceToastClearJob?.cancel()
                voiceToastClearJob = viewModelScope.launch {
                    delay(2400L)
                    _uiState.update {
                        if (it.voiceToastPill == toastText) it.copy(voiceToastPill = null) else it
                    }
                }
            }
            if (_uiState.value.chimeEnabled) {
                container.soundEffectsDriver.playSuccess()
            }
        } else {
            val isDailyLimit = response.statusCode == 429 &&
                (body?.code == "AI_DAILY_LIMIT_REACHED" || response.errorText?.contains("AI_DAILY_LIMIT_REACHED") == true)
            val isQuotaHit = (response.statusCode == 402 &&
                (body?.code == "AI_CREDITS_EXHAUSTED" || response.errorText?.contains("AI_CREDITS_EXHAUSTED") == true)) ||
                isDailyLimit
            val msg = if (isDailyLimit) {
                "Daily AI limit reached. Manual billing remains unlimited. Resets at midnight IST."
            } else if (isQuotaHit) {
                "AI usage limit reached. Manual billing remains unlimited."
            } else {
                body?.error
                    ?: extractApiError(
                        response.errorText,
                        when (response.statusCode) {
                            402 -> "AI usage limit reached. Manual billing remains unlimited."
                            429 -> "Daily AI limit reached. Manual billing remains unlimited. Resets at midnight IST."
                            422 -> "No billing command heard. Speak clearly closer to the mic."
                            503 -> "Voice AI is not configured on this server yet."
                            0 -> "Network error. Your existing items are kept safe."
                            else -> "Could not process voice note (${response.statusCode})."
                        }
                    )
            }
            _uiState.update { cur ->
                cur.copy(
                    phase = VoiceRecordingPhase.IDLE,
                    aiStatusStep = null,
                    error = msg,
                    aiCredits = body?.aiCredits ?: cur.aiCredits,
                    lastCreditsUsed = body?.aiCredits?.used ?: cur.lastCreditsUsed,
                    isOutOfCredits = isQuotaHit || body?.aiCredits?.isExhausted == true,
                    isDailyAiLimitHit = isDailyLimit || body?.aiCredits?.isDailyLimitReached == true,
                    lastTranscript = body?.transcript?.takeIf { it.isNotBlank() } ?: cur.lastTranscript
                )
            }
            if (isQuotaHit) refreshVoiceStatus()
        }
    }

    fun undo() {
        _uiState.update { cur ->
            val prev = cur.undoStack.lastOrNull() ?: return@update cur
            cur.copy(
                draft = prev,
                undoStack = cur.undoStack.dropLast(1),
                redoStack = (cur.redoStack + cur.draft).takeLast(MAX_UNDO_DEPTH),
                lastDiffSummary = listOf("↶ Undid last change"),
                warnings = emptyList(),
                requiresConfirmClear = false
            )
        }
    }

    fun redo() {
        _uiState.update { cur ->
            val next = cur.redoStack.lastOrNull() ?: return@update cur
            cur.copy(
                draft = next,
                redoStack = cur.redoStack.dropLast(1),
                undoStack = (cur.undoStack + cur.draft).takeLast(MAX_UNDO_DEPTH),
                lastDiffSummary = listOf("↷ Redid change"),
                warnings = emptyList(),
                requiresConfirmClear = false
            )
        }
    }

    // Direct local tweaks (zero AI tokens spent!)
    fun adjustItemQty(index: Int, delta: Double) {
        val items = _uiState.value.draft.items.toMutableList()
        val item = items.getOrNull(index) ?: return
        val currentQty = item.quantity.toDoubleOrNull() ?: 1.0
        val nextQty = (currentQty + delta).let { round(it * 1000.0) / 1000.0 }
        if (nextQty <= 0.0) {
            removeItem(index)
            return
        }
        items[index] = item.copy(quantity = formatCleanQty(nextQty))
        pushUndoAndApply(_uiState.value.draft.copy(items = items))
    }

    fun updateItem(index: Int, updated: ApiVoiceDraftItem) {
        val items = _uiState.value.draft.items.toMutableList()
        if (index !in items.indices) return
        items[index] = updated
        pushUndoAndApply(
            _uiState.value.draft.copy(items = items),
            diff = listOf("✎ Updated ${updated.productName}"),
            clearWarningForLineNo = index + 1
        )
    }

    fun removeItem(index: Int) {
        val items = _uiState.value.draft.items.toMutableList()
        if (index !in items.indices) return
        val removed = items.removeAt(index)
        pushUndoAndApply(
            _uiState.value.draft.copy(items = items),
            diff = listOf("✕ Removed ${removed.productName}")
        )
    }

    fun setPaymentChoice(status: String, method: String) {
        val cur = _uiState.value.draft
        val nextPaid = when (status) {
            "paid" -> cur.financials.grandTotal
            "pending" -> 0.0
            else -> cur.paidAmount
        }
        pushUndoAndApply(
            cur.copy(
                paymentStatus = status,
                paymentMethod = method,
                paidAmount = nextPaid
            )
        )
    }

    fun setTaxMode(mode: String) {
        val clean = if (mode.equals("igst", ignoreCase = true)) "igst" else "split"
        val cur = _uiState.value.draft
        if (cur.taxMode == clean) return
        pushUndoAndApply(
            cur.copy(taxMode = clean),
            diff = listOf("Tax mode → ${if (clean == "igst") "IGST" else "CGST+SGST"}")
        )
    }

    fun toggleTaxMode() {
        val cur = _uiState.value.draft
        setTaxMode(if (cur.taxMode == "igst") "split" else "igst")
    }

    fun dismissShortcutIntent() {
        _uiState.update { it.copy(shortcutIntent = null) }
    }

    fun applyPartyLastPrice(warning: ApiVoiceWarning) {
        val idx = (warning.lineNo ?: 0) - 1
        val lastPrice = warning.partyLastPrice ?: return
        val items = _uiState.value.draft.items.toMutableList()
        if (idx in items.indices) {
            val prev = items[idx]
            items[idx] = prev.copy(
                unitPrice = formatCleanQty(lastPrice),
                priceSource = "party_price"
            )
            pushUndoAndApply(
                _uiState.value.draft.copy(items = items),
                diff = listOf("Applied last party rate ₹${formatCleanQty(lastPrice)} on ${prev.productName}")
            )
        }
        _uiState.update { it.copy(warnings = it.warnings.filterNot { w -> w == warning }) }
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun processNextOfflineQueuedItem() {
        val state = _uiState.value
        val item = state.offlineQueue.firstOrNull() ?: return
        if (state.phase == VoiceRecordingPhase.PROCESSING) return
        if (!InstantNetworkSyncMonitor.isOnline.value) {
            _uiState.update { it.copy(error = "Still offline. Wait for internet to parse queued voice notes.") }
            return
        }
        val isFollowUp = state.draft.items.isNotEmpty() || state.isAppendMode
        _uiState.update {
            it.copy(
                phase = VoiceRecordingPhase.PROCESSING,
                aiStatusStep = if (isFollowUp) "Updating your bill…" else "Reading your bill…",
                error = null
            )
        }
        val draftSnapshot = state.draft
        val draftJson = json.encodeToString(ApiVoiceDraftState.serializer(), draftSnapshot)
        val source = if (getDevicePlatformKey() == "ios") "ios_app" else "android_apk"

        viewModelScope.launch {
            val response = if (item.isAudio && !item.audioBase64.isNullOrBlank()) {
                val bytes = runCatching { Base64.decode(item.audioBase64) }.getOrNull()
                if (bytes == null) {
                    removeOfflineQueueItem(item.id)
                    _uiState.update { it.copy(phase = VoiceRecordingPhase.IDLE, error = "Corrupted offline audio removed.") }
                    return@launch
                }
                container.apiService.submitVoiceBillAudio(
                    audioBytes = bytes,
                    mimeType = item.mimeType,
                    fileName = item.fileName,
                    draftStateJson = draftJson,
                    languageCode = item.languageCode,
                    outputScript = if (item.sttMode == "codemix") "native" else "english",
                    sttMode = item.sttMode,
                    durationSec = item.durationSec,
                    voiceSessionId = state.voiceSessionId,
                    source = source
                )
            } else {
                container.apiService.submitVoiceBillText(
                    ApiVoiceTextRequest(
                        text = item.textCommand.orEmpty(),
                        languageCode = item.languageCode,
                        outputScript = if (item.sttMode == "codemix") "native" else "english",
                        sttMode = item.sttMode,
                        voiceSessionId = state.voiceSessionId,
                        source = source,
                        draftState = draftSnapshot
                    )
                )
            }
            if (response.isSuccessful && response.body()?.success == true) {
                removeOfflineQueueItem(item.id)
            }
            handleVoiceApiResponse(response, draftSnapshot)
        }
    }

    fun removeOfflineQueueItem(id: String) {
        val next = _uiState.value.offlineQueue.filterNot { it.id == id }
        saveOfflineQueue(next)
        _uiState.update { it.copy(offlineQueue = next) }
    }

    private fun enqueueOfflineItem(item: OfflineVoiceQueueItem) {
        val next = (_uiState.value.offlineQueue + item).takeLast(MAX_OFFLINE_QUEUE)
        saveOfflineQueue(next)
        _uiState.update { it.copy(offlineQueue = next) }
    }

    private fun loadOfflineQueue(): List<OfflineVoiceQueueItem> {
        val raw = container.keyValueStore.getString(KEY_OFFLINE_QUEUE) ?: return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(OfflineVoiceQueueItem.serializer()), raw)
        }.getOrDefault(emptyList())
    }

    private fun saveOfflineQueue(list: List<OfflineVoiceQueueItem>) {
        runCatching {
            val encoded = json.encodeToString(ListSerializer(OfflineVoiceQueueItem.serializer()), list)
            container.keyValueStore.putString(KEY_OFFLINE_QUEUE, encoded)
        }
    }

    fun resolveAmbiguousParty(warning: ApiVoiceWarning, candidate: ApiVoiceWarningCandidate) {
        val cur = _uiState.value.draft
        pushUndoAndApply(
            cur.copy(
                contactId = candidate.id,
                customerName = candidate.name,
                phone = candidate.phone.orEmpty(),
                isWalkIn = false
            ),
            diff = listOf("Party: ${candidate.name}")
        )
        _uiState.update { it.copy(warnings = it.warnings.filterNot { w -> w == warning }) }
    }

    fun resolveAmbiguousProduct(warning: ApiVoiceWarning, candidate: ApiVoiceWarningCandidate) {
        val idx = (warning.lineNo ?: 0) - 1
        val items = _uiState.value.draft.items.toMutableList()
        if (idx in items.indices) {
            val prev = items[idx]
            items[idx] = prev.copy(
                productId = candidate.id,
                productName = candidate.name,
                unitPrice = candidate.defaultPrice?.let { formatCleanQty(it) } ?: prev.unitPrice,
                gstRate = candidate.gstRate ?: prev.gstRate,
                priceSource = "catalog"
            )
            pushUndoAndApply(
                _uiState.value.draft.copy(items = items),
                diff = listOf("Linked ${candidate.name}")
            )
        }
        _uiState.update { it.copy(warnings = it.warnings.filterNot { w -> w == warning }) }
    }

    fun resolvePriceBasis(warning: ApiVoiceWarning, treatAsLineTotal: Boolean) {
        val idx = (warning.lineNo ?: 0) - 1
        val items = _uiState.value.draft.items.toMutableList()
        val spokenPrice = warning.spokenPrice ?: return
        val qty = warning.qty ?: 1.0
        if (idx in items.indices && qty > 0.0) {
            val newRate = if (treatAsLineTotal) round((spokenPrice / qty) * 10000.0) / 10000.0 else spokenPrice
            items[idx] = items[idx].copy(
                unitPrice = formatCleanQty(newRate),
                priceBasis = if (treatAsLineTotal) "line_total" else "per_unit"
            )
            pushUndoAndApply(
                _uiState.value.draft.copy(items = items),
                diff = listOf("Rate set to ₹${formatCleanQty(newRate)}/${items[idx].unit}")
            )
        }
        _uiState.update { it.copy(warnings = it.warnings.filterNot { w -> w == warning }) }
    }

    // Parked voice bills (offline-safe local queue!)
    fun parkCurrentDraft() {
        val cur = _uiState.value
        if (cur.draft.items.isEmpty()) {
            _uiState.update { it.copy(error = "Add at least one item before parking this bill.") }
            return
        }
        val parked = ParkedVoiceBill(
            id = generateUuid(),
            savedAtMs = currentEpochMillis(),
            draft = cur.draft,
            lastTranscript = cur.lastTranscript
        )
        val nextList = (listOf(parked) + cur.parkedBills).take(MAX_PARKED_BILLS)
        saveParkedBills(nextList)
        _uiState.update {
            it.copy(
                parkedBills = nextList,
                draft = ApiVoiceDraftState(),
                undoStack = emptyList(),
                redoStack = emptyList(),
                lastTranscript = "",
                lastDiffSummary = listOf("Parked bill for ${cur.draft.customerName}"),
                warnings = emptyList(),
                requiresConfirmClear = false,
                voiceSessionId = generateUuid()
            )
        }
    }

    fun resumeParkedBill(id: String) {
        val cur = _uiState.value
        val target = cur.parkedBills.firstOrNull { it.id == id } ?: return
        val remaining = cur.parkedBills.filterNot { it.id == id }
        saveParkedBills(remaining)
        _uiState.update {
            it.copy(
                parkedBills = remaining,
                draft = recomputeDraftFinancials(target.draft),
                undoStack = emptyList(),
                redoStack = emptyList(),
                lastTranscript = target.lastTranscript,
                lastDiffSummary = listOf("Resumed ${target.draft.customerName}"),
                warnings = emptyList(),
                requiresConfirmClear = false,
                voiceSessionId = generateUuid()
            )
        }
    }

    fun deleteParkedBill(id: String) {
        val next = _uiState.value.parkedBills.filterNot { it.id == id }
        saveParkedBills(next)
        _uiState.update { it.copy(parkedBills = next) }
    }

    fun startFreshBill() {
        _uiState.update {
            it.copy(
                draft = ApiVoiceDraftState(),
                undoStack = emptyList(),
                redoStack = emptyList(),
                lastTranscript = "",
                lastDiffSummary = emptyList(),
                warnings = emptyList(),
                requiresConfirmClear = false,
                error = null,
                savedResult = null,
                isManualInvoiceNumber = false,
                voiceSessionId = generateUuid()
            )
        }
        refreshNextInvoiceNumber()
    }

    fun dismissSavedResult() {
        _uiState.update { it.copy(savedResult = null) }
    }

    fun saveInvoice(company: Company) {
        val state = _uiState.value
        if (state.isSaving) return
        val draft = recomputeDraftFinancials(state.draft)
        if (draft.items.isEmpty()) {
            _uiState.update { it.copy(error = "Add at least one item before saving the invoice.") }
            return
        }
        val missingRateItem = draft.items.firstOrNull {
            val rate = it.unitPrice.toDoubleOrNull()
            rate == null || rate < 0.0
        }
        if (missingRateItem != null) {
            _uiState.update {
                it.copy(error = "Enter rate for \"${missingRateItem.productName}\" before saving.")
            }
            return
        }

        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try {
                val manualNum = state.draft.invoiceNumber.trim().takeIf { state.isManualInvoiceNumber && it.isNotBlank() }
                val invoiceNumber = manualNum ?: container.billingRepository.getNextInvoiceNumber(company.id)
                val lineItems = draft.items.mapIndexed { idx, it ->
                    LineItem(
                        itemId = idx.toLong() + 1L,
                        sku = it.hsnCode,
                        title = it.productName,
                        unitPrice = it.unitPrice.toDoubleOrNull() ?: 0.0,
                        quantity = it.quantity.toDoubleOrNull() ?: 1.0,
                        gstRatePercent = it.gstRate,
                        isTaxIncluded = false,
                        discountPercent = if (it.discountMode == "amount") 0.0 else it.discountPercent,
                        discountAmount = if (it.discountMode == "amount") it.discountAmount else 0.0,
                        discountMode = it.discountMode,
                        unit = it.unit.ifBlank { "PCS" },
                        productId = it.productId
                    )
                }
                val fin = draft.financials
                val paymentMode = when (draft.paymentMethod.lowercase()) {
                    "upi", "gpay", "phonepe", "paytm" -> PaymentMode.UPI
                    "bank", "bank_transfer", "neft", "rtgs", "imps", "cheque", "card" -> PaymentMode.BANK
                    else -> PaymentMode.CASH
                }
                val status = when (draft.paymentStatus.lowercase()) {
                    "paid" -> InvoiceStatus.PAID
                    "partially_paid", "partial" -> InvoiceStatus.PARTIAL
                    else -> InvoiceStatus.UNPAID
                }
                val paidAmt = when (status) {
                    InvoiceStatus.PAID -> fin.grandTotal
                    InvoiceStatus.PARTIAL -> (draft.paidAmount ?: 0.0).coerceIn(0.0, fin.grandTotal)
                    else -> 0.0
                }
                val invoice = Invoice(
                    companyId = company.id,
                    invoiceNumber = invoiceNumber,
                    customerName = draft.customerName.ifBlank { "Walk-in Customer" },
                    customerPhone = if (draft.isWalkIn) "0000000000" else draft.phone.ifBlank { "0000000000" },
                    customerGstin = draft.gstin,
                    customerState = draft.state,
                    items = lineItems,
                    subtotal = fin.subtotal,
                    cgst = fin.cgstAmount,
                    sgst = fin.sgstAmount,
                    igst = fin.igstAmount,
                    roundOff = fin.roundOff,
                    grandTotal = fin.grandTotal,
                    paidAmount = paidAmt,
                    balanceDue = r2((fin.grandTotal - paidAmt).coerceAtLeast(0.0)),
                    status = status,
                    paymentMode = paymentMode,
                    syncStatus = SyncStatus.PENDING_SYNC,
                    invoiceDate = draft.invoiceDate.takeIf { it.isNotBlank() },
                    dueDate = draft.dueDate.takeIf { it.isNotBlank() },
                    orderRef = draft.orderRef.takeIf { it.isNotBlank() },
                    discountType = draft.discountType,
                    discountMode = draft.discountMode,
                    discountValue = draft.discountValue,
                    discountAmount = fin.discountAmount,
                    isDiscountBeforeTax = draft.isDiscountBeforeTax,
                    godownId = if (company.multiGodownEnabled) state.selectedGodownId else null,
                    voiceSessionId = state.voiceSessionId
                )

                val result = container.billingRepository.saveAndDispatchInvoice(company, invoice)
                result.onSuccess { entity ->
                    if (_uiState.value.chimeEnabled) {
                        container.soundEffectsDriver.playSuccess()
                    }
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            savedResult = SavedVoiceInvoiceResult(
                                invoiceEntity = entity,
                                invoice = invoice.copy(
                                    id = entity.id,
                                    invoiceNumber = entity.invoiceNumber,
                                    serverOrderId = entity.serverOrderId
                                )
                            )
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = err.message ?: "Failed to save invoice."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = e.message ?: "Failed to save invoice."
                    )
                }
            }
        }
    }

    override fun onCleared() {
        container.voiceRecorderDriver.cancelRecording()
        super.onCleared()
    }

    private fun pushUndoAndApply(
        nextDraft: ApiVoiceDraftState,
        diff: List<String>? = null,
        clearWarningForLineNo: Int? = null
    ) {
        val recomputed = recomputeDraftFinancials(nextDraft)
        _uiState.update { cur ->
            val updatedWarnings = if (clearWarningForLineNo != null) {
                cur.warnings.filterNot { it.lineNo == clearWarningForLineNo }
            } else cur.warnings
            cur.copy(
                draft = recomputed,
                undoStack = (cur.undoStack + cur.draft).takeLast(MAX_UNDO_DEPTH),
                redoStack = emptyList(),
                lastDiffSummary = diff ?: cur.lastDiffSummary,
                warnings = updatedWarnings
            )
        }
    }

    private fun loadParkedBills(): List<ParkedVoiceBill> {
        val raw = container.keyValueStore.getString(KEY_PARKED) ?: return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(ParkedVoiceBill.serializer()), raw)
        }.getOrDefault(emptyList())
    }

    private fun saveParkedBills(list: List<ParkedVoiceBill>) {
        runCatching {
            val encoded = json.encodeToString(ListSerializer(ParkedVoiceBill.serializer()), list)
            container.keyValueStore.putString(KEY_PARKED, encoded)
        }
    }

    private fun r2(v: Double): Double {
        val scaled = v * 100.0
        val rounded = if (scaled >= 0.0) floor(scaled + 0.5 + 1e-9) else kotlin.math.ceil(scaled - 0.5 - 1e-9)
        return rounded / 100.0
    }

    private fun formatCleanQty(v: Double): String {
        val rounded = round(v * 1000.0) / 1000.0
        return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
    }

    /**
     * Exact canonical GST & discount math matching backend `taxEngine.js` & `LineItem`.
     */
    fun recomputeDraftFinancials(draft: ApiVoiceDraftState): ApiVoiceDraftState {
        var itemsSubtotal = 0.0
        var itemDiscountsTotal = 0.0
        var lineNetTotal = 0.0
        var lineTaxTotal = 0.0
        var hasItemDisc = false

        val lineNets = mutableListOf<Double>()
        val lineRates = mutableListOf<Double>()

        for (it in draft.items) {
            val qty = (it.quantity.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
            val rate = (it.unitPrice.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
            val gross = r2(qty * rate)
            val discAmt = if (it.discountMode == "amount") {
                r2(it.discountAmount.coerceAtLeast(0.0)).coerceAtMost(gross)
            } else {
                r2(gross * (it.discountPercent.coerceIn(0.0, 100.0) / 100.0))
            }
            if (discAmt > 0.0) hasItemDisc = true
            val net = r2((gross - discAmt).coerceAtLeast(0.0))
            itemsSubtotal = r2(itemsSubtotal + gross)
            itemDiscountsTotal = r2(itemDiscountsTotal + discAmt)
            lineNetTotal = r2(lineNetTotal + net)
            lineNets.add(net)
            lineRates.add(it.gstRate.coerceIn(0.0, 100.0))
        }

        val hasEntityDisc = draft.discountValue > 0.0 && draft.discountType in setOf("entity_level", "both")
        val nextDiscType = when {
            hasItemDisc && hasEntityDisc -> "both"
            hasEntityDisc -> "entity_level"
            hasItemDisc -> "item_level"
            else -> "none"
        }

        val entityDisc = if (hasEntityDisc) {
            if (draft.discountMode == "amount") {
                r2(draft.discountValue.coerceAtLeast(0.0)).coerceAtMost(lineNetTotal)
            } else {
                r2(lineNetTotal * (draft.discountValue.coerceIn(0.0, 100.0) / 100.0))
            }
        } else 0.0

        val taxableSubtotal = if (draft.isDiscountBeforeTax && entityDisc > 0.0) {
            r2((lineNetTotal - entityDisc).coerceAtLeast(0.0))
        } else {
            lineNetTotal
        }

        if (draft.isDiscountBeforeTax && entityDisc > 0.0 && lineNetTotal > 0.0) {
            val scale = taxableSubtotal / lineNetTotal
            for (i in lineNets.indices) {
                lineTaxTotal = r2(lineTaxTotal + r2(r2(lineNets[i] * scale) * lineRates[i] / 100.0))
            }
        } else {
            for (i in lineNets.indices) {
                lineTaxTotal = r2(lineTaxTotal + r2(lineNets[i] * lineRates[i] / 100.0))
            }
        }

        val isIntra = draft.taxMode != "igst"
        val cgst = if (isIntra) r2(lineTaxTotal / 2.0) else 0.0
        val sgst = if (isIntra) r2(lineTaxTotal - cgst) else 0.0
        val igst = if (isIntra) 0.0 else lineTaxTotal

        val rawTotal = if (draft.isDiscountBeforeTax) {
            r2(taxableSubtotal + lineTaxTotal)
        } else {
            r2((lineNetTotal + lineTaxTotal - entityDisc).coerceAtLeast(0.0))
        }

        val roundOff = when {
            draft.customRoundOff != null -> r2(draft.customRoundOff)
            draft.autoRoundOff -> r2(round(rawTotal) - rawTotal)
            else -> 0.0
        }
        val grandTotal = r2((rawTotal + roundOff).coerceAtLeast(0.0))

        return draft.copy(
            discountType = nextDiscType,
            discountAmount = entityDisc,
            paidAmount = if (draft.paymentStatus == "paid") grandTotal else draft.paidAmount,
            financials = ApiVoiceFinancials(
                itemsSubtotal = itemsSubtotal,
                itemDiscountsTotal = itemDiscountsTotal,
                discountAmount = entityDisc,
                totalDiscount = r2(itemDiscountsTotal + entityDisc),
                subtotal = taxableSubtotal,
                taxAmount = lineTaxTotal,
                cgstAmount = cgst,
                sgstAmount = sgst,
                igstAmount = igst,
                roundOff = roundOff,
                grandTotal = grandTotal
            )
        )
    }
}
