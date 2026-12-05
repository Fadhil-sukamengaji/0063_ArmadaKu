package com.example.armadaku.repository

import com.example.armadaku.model.*
import com.example.armadaku.network.ApiService
import com.example.armadaku.network.TokenManager
import org.json.JSONObject
import retrofit2.Response

class ArmadaRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    private fun <T> parseError(response: Response<T>): String {
        return try {
            val errBody = response.errorBody()?.string()
            if (!errBody.isNullOrBlank()) {
                JSONObject(errBody).optString("message", "Terjadi kesalahan (${response.code()})")
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            "Gagal memproses respons server (${response.code()})"
        }
    }

    // AUTH
    suspend fun login(email: String, password: String): Result<UserDto> {
        return try {
            val res = api.login(LoginRequest(email, password))
            val body = res.body()
            if (res.isSuccessful && body != null && body.success && body.data != null) {
                tokenManager.saveSession(body.data.accessToken, body.data.refreshToken, body.data.user)
                Result.success(body.data.user)
            } else {
                Result.failure(Exception(body?.message ?: parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(req: RegisterRequest): Result<String> {
        return try {
            val res = api.register(req)
            val body = res.body()
            if (res.isSuccessful && body != null && body.success) {
                Result.success(body.message)
            } else {
                Result.failure(Exception(body?.message ?: parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        try {
            api.logout()
        } catch (_: Exception) {
        } finally {
            tokenManager.clearSession()
        }
    }

    // BUSES
    suspend fun getBuses(query: String? = null): Result<List<BusDto>> = safeApiCall { api.getBuses(query) }
    suspend fun createBus(bus: BusDto): Result<BusDto> = safeApiCall { api.createBus(bus) }
    suspend fun updateBus(id: Int, bus: BusDto): Result<BusDto> = safeApiCall { api.updateBus(id, bus) }
    suspend fun deleteBus(id: Int): Result<Unit> = safeUnitCall { api.deleteBus(id) }

    // ASSIGNMENTS
    suspend fun getAssignments(query: String? = null): Result<List<AssignmentDto>> = safeApiCall { api.getAssignments(query) }
    suspend fun createAssignment(asg: AssignmentDto): Result<AssignmentDto> = safeApiCall { api.createAssignment(asg) }
    suspend fun updateAssignment(id: Int, asg: AssignmentDto): Result<AssignmentDto> = safeApiCall { api.updateAssignment(id, asg) }
    suspend fun updateAssignmentStatus(id: Int, status: String): Result<Unit> = safeUnitCall {
        api.updateAssignmentStatus(id, StatusUpdateRequest(status))
    }
    suspend fun deleteAssignment(id: Int): Result<Unit> = safeUnitCall { api.deleteAssignment(id) }

    // MAINTENANCES
    suspend fun getMaintenances(query: String? = null): Result<List<MaintenanceDto>> = safeApiCall { api.getMaintenances(query) }
    suspend fun createMaintenance(mnt: MaintenanceDto): Result<MaintenanceDto> = safeApiCall { api.createMaintenance(mnt) }
    suspend fun updateMaintenance(id: Int, mnt: MaintenanceDto): Result<MaintenanceDto> = safeApiCall { api.updateMaintenance(id, mnt) }
    suspend fun deleteMaintenance(id: Int): Result<Unit> = safeUnitCall { api.deleteMaintenance(id) }

    // USERS
    suspend fun getUsers(query: String? = null): Result<List<UserDto>> = safeApiCall { api.getUsers(query) }
    suspend fun createUser(req: RegisterRequest): Result<UserDto> = safeApiCall { api.createUser(req) }
    suspend fun updateUser(id: Int, user: UserDto): Result<UserDto> = safeApiCall { api.updateUser(id, user) }
    suspend fun deleteUser(id: Int): Result<Unit> = safeUnitCall { api.deleteUser(id) }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Result<T> {
        return try {
            val res = call()
            val body = res.body()
            if (res.isSuccessful && body != null && body.success && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(body?.message ?: parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data: ${e.localizedMessage}"))
        }
    }

    private suspend fun safeUnitCall(call: suspend () -> Response<ApiResponse<Unit>>): Result<Unit> {
        return try {
            val res = call()
            val body = res.body()
            if (res.isSuccessful && body != null && body.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(body?.message ?: parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memproses permintaan: ${e.localizedMessage}"))
        }
    }
}