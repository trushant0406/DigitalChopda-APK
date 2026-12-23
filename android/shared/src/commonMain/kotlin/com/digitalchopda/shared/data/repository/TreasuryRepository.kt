package com.digitalchopda.shared.data.repository

import com.digitalchopda.shared.network.ApiExpenseCategoryDto
import com.digitalchopda.shared.network.ApiExpenseCategoryRequest
import com.digitalchopda.shared.network.ApiExpenseDto
import com.digitalchopda.shared.network.ApiExpenseRequest
import com.digitalchopda.shared.network.ApiExpenseSummaryDto
import com.digitalchopda.shared.network.ApiTreasuryAccountDto
import com.digitalchopda.shared.network.ApiTreasuryAccountRequest
import com.digitalchopda.shared.network.ApiTreasuryAdjustRequest
import com.digitalchopda.shared.network.ApiTreasuryLiquidityDto
import com.digitalchopda.shared.network.ApiTreasuryTransactionsResponse
import com.digitalchopda.shared.network.ApiTreasuryTransferDto
import com.digitalchopda.shared.network.ApiTreasuryTransferRequest
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.data.local.entity.ExpenseEntity
import com.digitalchopda.shared.data.local.entity.TreasuryAccountEntity
import com.digitalchopda.shared.BackgroundSyncTrigger
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.generateUuid
import com.digitalchopda.shared.network.extractApiError
import com.digitalchopda.shared.network.toJsonElementMap
import com.digitalchopda.shared.platformLog
import com.digitalchopda.shared.util.DateTimeUtils
import com.digitalchopda.shared.util.PhoneSanitizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TreasuryRepository(
    private val db: ChopdaDatabase,
    private val apiService: ChopdaApiService?
) {
    fun observeCachedAccounts(companyId: Long): Flow<List<ApiTreasuryAccountDto>> =
        db.treasuryDao().getAccounts(companyId).map { list ->
            list.map { e ->
                ApiTreasuryAccountDto(
                    id = e.id,
                    accountName = e.accountName,
                    accountType = e.accountType,
                    accountNumber = e.accountNumber,
                    bankIfsc = e.bankIfsc,
                    bankName = e.bankName,
                    branchName = e.branchName,
                    upiId = e.upiId,
                    openingBalance = e.openingBalance,
                    currentBalance = e.currentBalance,
                    isDefault = e.isDefault
                )
            }
        }

    fun observeCachedExpenses(companyId: Long): Flow<List<ApiExpenseDto>> =
        db.treasuryDao().getExpenses(companyId).map { list ->
            list.map { e ->
                ApiExpenseDto(
                    id = e.id,
                    categoryId = e.categoryId,
                    categoryName = e.categoryName,
                    amount = e.amount,
                    paymentMode = e.paymentMode,
                    treasuryAccountId = e.treasuryAccountId,
                    vendorName = e.vendorName,
                    taxRate = e.taxRate,
                    gstAmount = e.gstAmount,
                    hsnCode = e.hsnCode,
                    notes = e.notes,
                    expenseDate = e.expenseDate
                )
            }
        }
    private fun extractError(raw: String?, fallback: String): String = extractApiError(raw, fallback)

    suspend fun getLiquidity(): Result<ApiTreasuryLiquidityDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getTreasuryLiquidity()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to load liquidity")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getAccounts(companyId: Long): Result<List<ApiTreasuryAccountDto>> {
        if (companyId <= 0L) return Result.failure(IllegalArgumentException("No active company selected"))
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getTreasuryAccounts()
            if (res.isSuccessful && res.body() != null) {
                val list = res.body()!!
                db.treasuryDao().clearAccountsForCompany(companyId)
                db.treasuryDao().upsertAccounts(
                    list.map { a ->
                        TreasuryAccountEntity(
                            id = a.id,
                            companyId = companyId,
                            accountName = a.accountName,
                            accountType = a.accountType,
                            accountNumber = a.accountNumber,
                            bankIfsc = a.bankIfsc,
                            bankName = a.bankName,
                            branchName = a.branchName,
                            upiId = a.upiId,
                            openingBalance = a.openingBalance,
                            currentBalance = a.currentBalance,
                            isDefault = a.isDefault
                        )
                    }
                )
                Result.success(list)
            } else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to load accounts")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createAccount(req: ApiTreasuryAccountRequest): Result<ApiTreasuryAccountDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to add account"))
        return try {
            val res = api.createTreasuryAccount(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to create account")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateAccount(id: Long, req: ApiTreasuryAccountRequest): Result<ApiTreasuryAccountDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update account"))
        return try {
            val res = api.updateTreasuryAccount(id, req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to update account")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteAccount(id: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete account"))
        return try {
            val res = api.deleteTreasuryAccount(id)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to delete account")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getAccountTransactions(id: Long): Result<ApiTreasuryTransactionsResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getTreasuryAccountTransactions(id)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to load passbook")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun adjustAccount(id: Long, req: ApiTreasuryAdjustRequest): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to adjust balance"))
        return try {
            val res = api.adjustTreasuryAccount(id, req)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to adjust balance")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getTransfers(): Result<List<ApiTreasuryTransferDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getTreasuryTransfers()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to load transfers")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createTransfer(req: ApiTreasuryTransferRequest): Result<ApiTreasuryTransferDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to record transfer"))
        return try {
            val res = api.createTreasuryTransfer(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Transfer failed")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteTransfer(id: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete transfer"))
        return try {
            val res = api.deleteTreasuryTransfer(id)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to delete transfer")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getExpenseCategories(): Result<List<ApiExpenseCategoryDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getExpenseCategories()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to load categories")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createExpenseCategory(req: ApiExpenseCategoryRequest): Result<ApiExpenseCategoryDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val res = api.createExpenseCategory(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to add category")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getExpenses(companyId: Long): Result<List<ApiExpenseDto>> {
        if (companyId <= 0L) return Result.failure(IllegalArgumentException("No active company selected"))
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getExpenses()
            if (res.isSuccessful && res.body() != null) {
                val list = res.body()!!
                db.treasuryDao().clearExpensesForCompany(companyId)
                db.treasuryDao().upsertExpenses(
                    list.map { ex ->
                        ExpenseEntity(
                            id = ex.id,
                            companyId = companyId,
                            categoryId = ex.categoryId,
                            categoryName = ex.categoryName,
                            amount = ex.amount,
                            paymentMode = ex.paymentMode,
                            treasuryAccountId = ex.treasuryAccountId,
                            vendorName = ex.vendorName,
                            taxRate = ex.taxRate,
                            gstAmount = ex.gstAmount,
                            hsnCode = ex.hsnCode,
                            notes = ex.notes,
                            expenseDate = ex.expenseDate
                        )
                    }
                )
                Result.success(list)
            } else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to load expenses")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getExpenseSummary(): Result<ApiExpenseSummaryDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getExpenseSummary()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to load expense summary")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createExpense(req: ApiExpenseRequest): Result<ApiExpenseDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to record expense"))
        return try {
            val res = api.createExpense(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to save expense")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateExpense(id: Long, req: ApiExpenseRequest): Result<ApiExpenseDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update expense"))
        return try {
            val res = api.updateExpense(id, req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to update expense")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteExpense(id: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete expense"))
        return try {
            val res = api.deleteExpense(id)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException(extractError(res.errorBodyText(), "Failed to delete expense")))
        } catch (e: Exception) { Result.failure(e) }
    }
}
