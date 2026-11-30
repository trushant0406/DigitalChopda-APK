package com.digitalchopda.app.data.repository

import com.digitalchopda.app.core.network.ApiExpenseCategoryDto
import com.digitalchopda.app.core.network.ApiExpenseCategoryRequest
import com.digitalchopda.app.core.network.ApiExpenseDto
import com.digitalchopda.app.core.network.ApiExpenseRequest
import com.digitalchopda.app.core.network.ApiExpenseSummaryDto
import com.digitalchopda.app.core.network.ApiTreasuryAccountDto
import com.digitalchopda.app.core.network.ApiTreasuryAccountRequest
import com.digitalchopda.app.core.network.ApiTreasuryAdjustRequest
import com.digitalchopda.app.core.network.ApiTreasuryLiquidityDto
import com.digitalchopda.app.core.network.ApiTreasuryTransactionsResponse
import com.digitalchopda.app.core.network.ApiTreasuryTransferDto
import com.digitalchopda.app.core.network.ApiTreasuryTransferRequest
import com.digitalchopda.app.core.network.DigitalChopdaApiService
import org.json.JSONObject

class TreasuryRepository(
    private val apiService: DigitalChopdaApiService?
) {
    private fun extractError(raw: String?, fallback: String): String {
        return try {
            if (!raw.isNullOrBlank()) JSONObject(raw).optString("error", "") else ""
        } catch (_: Exception) {
            ""
        }.ifBlank { fallback }
    }

    suspend fun getLiquidity(): Result<ApiTreasuryLiquidityDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getTreasuryLiquidity()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to load liquidity")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getAccounts(): Result<List<ApiTreasuryAccountDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getTreasuryAccounts()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to load accounts")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createAccount(req: ApiTreasuryAccountRequest): Result<ApiTreasuryAccountDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to add account"))
        return try {
            val res = api.createTreasuryAccount(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to create account")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateAccount(id: Long, req: ApiTreasuryAccountRequest): Result<ApiTreasuryAccountDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update account"))
        return try {
            val res = api.updateTreasuryAccount(id, req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to update account")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteAccount(id: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete account"))
        return try {
            val res = api.deleteTreasuryAccount(id)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to delete account")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getAccountTransactions(id: Long): Result<ApiTreasuryTransactionsResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getTreasuryAccountTransactions(id)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to load passbook")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun adjustAccount(id: Long, req: ApiTreasuryAdjustRequest): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to adjust balance"))
        return try {
            val res = api.adjustTreasuryAccount(id, req)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to adjust balance")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getTransfers(): Result<List<ApiTreasuryTransferDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getTreasuryTransfers()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to load transfers")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createTransfer(req: ApiTreasuryTransferRequest): Result<ApiTreasuryTransferDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to record transfer"))
        return try {
            val res = api.createTreasuryTransfer(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Transfer failed")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteTransfer(id: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete transfer"))
        return try {
            val res = api.deleteTreasuryTransfer(id)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to delete transfer")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getExpenseCategories(): Result<List<ApiExpenseCategoryDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getExpenseCategories()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to load categories")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createExpenseCategory(req: ApiExpenseCategoryRequest): Result<ApiExpenseCategoryDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val res = api.createExpenseCategory(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to add category")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getExpenses(): Result<List<ApiExpenseDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getExpenses()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to load expenses")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getExpenseSummary(): Result<ApiExpenseSummaryDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getExpenseSummary()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to load expense summary")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createExpense(req: ApiExpenseRequest): Result<ApiExpenseDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to record expense"))
        return try {
            val res = api.createExpense(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to save expense")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateExpense(id: Long, req: ApiExpenseRequest): Result<ApiExpenseDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update expense"))
        return try {
            val res = api.updateExpense(id, req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to update expense")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteExpense(id: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete expense"))
        return try {
            val res = api.deleteExpense(id)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException(extractError(res.errorBody()?.string(), "Failed to delete expense")))
        } catch (e: Exception) { Result.failure(e) }
    }
}
