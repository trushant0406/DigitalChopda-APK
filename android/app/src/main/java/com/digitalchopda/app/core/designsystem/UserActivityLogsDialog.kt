package com.digitalchopda.app.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.core.network.ApiUserAuditLogDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Clean, non-technical User-Level Activity & Edit History Dialog for Android.
 * Displays either global Business Activity (`GET audit-logs`) or Party-specific Activity (`GET contacts/{id}/activities`).
 */
@Composable
fun UserActivityLogsDialog(
    isOpen: Boolean,
    title: String = "Business Activity Log",
    subtitle: String = "Track edits, bills, payments, and stock updates",
    contactServerId: Long? = null,
    onDismissRequest: () -> Unit
) {
    if (!isOpen) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var itemsList by remember { mutableStateOf<List<ApiUserAuditLogDto>>(emptyList()) }
    var expandedId by remember { mutableStateOf<Long?>(null) }

    fun loadLogs() {
        loading = true
        errorMsg = null
        scope.launch {
            try {
                val api = (context.applicationContext as? DigitalChopdaApplication)?.apiService
                if (api == null) {
                    errorMsg = "Connect to internet to view activity history"
                    loading = false
                    return@launch
                }
                val loaded = withContext(Dispatchers.IO) {
                    if (contactServerId != null && contactServerId > 0L) {
                        val res = api.getContactActivities(contactServerId)
                        if (res.isSuccessful) {
                            (res.body()?.activities ?: emptyList()).map { act ->
                                ApiUserAuditLogDto(
                                    id = act.id,
                                    timestamp = act.createdAt,
                                    relativeTime = act.createdAt?.take(16)?.replace("T", " ") ?: "",
                                    actorName = act.operatorName ?: act.userName ?: "Staff",
                                    module = act.entityType ?: "parties",
                                    moduleLabel = (act.entityType ?: "Party").replace("_", " ").replaceFirstChar { it.uppercase() },
                                    action = act.operationType ?: "UPDATE",
                                    actionLabel = (act.operationType ?: "Activity").replace("_", " ").replaceFirstChar { it.uppercase() },
                                    entityRef = act.entityIdentifier,
                                    summaryText = act.description,
                                    sourceLabel = "Activity"
                                )
                            }
                        } else {
                            throw IllegalStateException("Could not load party history (${res.code()})")
                        }
                    } else {
                        val isAdmin = (context.applicationContext as? DigitalChopdaApplication)?.tokenStorage?.isAdminUser() == true
                        if (!isAdmin) {
                            throw SecurityException("Business Activity Log is restricted to administrators")
                        }
                        val res = api.getBusinessAuditLogs(limit = 40)
                        if (res.isSuccessful) {
                            res.body()?.logs ?: emptyList()
                        } else if (res.code() == 403) {
                            throw SecurityException("Business Activity Log is restricted to administrators")
                        } else {
                            throw IllegalStateException("Could not load business activity (${res.code()})")
                        }
                    }
                }
                itemsList = loaded
            } catch (e: Exception) {
                errorMsg = e.localizedMessage ?: "Failed to load activity history"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(isOpen, contactServerId) {
        loadLogs()
    }

    ChopdaModalDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        subtitle = subtitle,
        icon = Icons.Default.History,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.95f,
        maxHeightFraction = 0.85f,
        scrollable = false,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { loadLogs() },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Refresh", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        when {
            loading -> {
                Box(modifier = Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimaryBlue)
                }
            }
            errorMsg != null -> {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(errorMsg ?: "", color = DangerRed, fontSize = 13.sp)
                }
            }
            itemsList.isEmpty() -> {
                Box(modifier = Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                    Text("No activity records yet.", color = TextSubtle, fontSize = 13.sp)
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(itemsList, key = { "${it.module}_${it.action}_${it.id}" }) { row ->
                        val isExpanded = expandedId == row.id
                        val canExpand = row.changes.isNotEmpty() || !row.ipAddress.isNullOrBlank()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isExpanded) BrandPrimaryBlue.copy(alpha = 0.08f) else DeepObsidianCanvas)
                                .border(
                                    width = if (isExpanded) 1.5.dp else 1.dp,
                                    color = if (isExpanded) BrandPrimaryBlue else BorderStrokeDark,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = canExpand) {
                                    expandedId = if (isExpanded) null else row.id
                                }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BrandPrimaryBlue.copy(alpha = 0.12f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = row.actionLabel,
                                            color = BrandPrimaryBlue,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (!row.entityRef.isNullOrBlank()) {
                                        Text(
                                            text = row.entityRef,
                                            color = DarkNavy,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = row.sourceLabel,
                                    color = TextSubtle,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = row.summaryText,
                                color = DarkNavy,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 18.sp
                            )

                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "By ${row.actorName}",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = row.relativeTime ?: "",
                                    color = TextSubtle,
                                    fontSize = 11.sp
                                )
                            }

                            if (isExpanded && canExpand) {
                                Spacer(Modifier.height(8.dp))
                                HorizontalDivider(color = BorderStrokeDark)
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = if (row.changes.isNotEmpty()) 6.dp else 0.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Origin: ${row.sourceLabel}", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    Text("IP: ${row.ipAddress ?: "Not recorded"}", color = DarkNavy, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                row.changes.forEach { ch ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(ch.label, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Text("${ch.before} → ${ch.after}", color = DarkNavy, fontSize = 11.sp, modifier = Modifier.weight(1.4f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
