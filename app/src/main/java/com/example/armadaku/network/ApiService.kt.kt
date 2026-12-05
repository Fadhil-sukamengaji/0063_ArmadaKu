package com.example.armadaku.network

import com.example.armadaku.model.*
import retrofit2.Response
import retrofit2.http.*

interface `ApiService.kt` {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<ApiResponse<TokenPair>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // Buses
    @GET("buses")
    suspend fun getBuses(@Query("q") query: String? = null): Response<ApiResponse<List<BusDto>>>

    @POST("buses")
    suspend fun createBus(@Body bus: BusDto): Response<ApiResponse<BusDto>>

    @PUT("buses/{id}")
    suspend fun updateBus(@Path("id") id: Int, @Body bus: BusDto): Response<ApiResponse<BusDto>>

    @DELETE("buses/{id}")
    suspend fun deleteBus(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Assignments
    @GET("assignments")
    suspend fun getAssignments(@Query("q") query: String? = null): Response<ApiResponse<List<AssignmentDto>>>

    @POST("assignments")
    suspend fun createAssignment(@Body assignment: AssignmentDto): Response<ApiResponse<AssignmentDto>>

    @PUT("assignments/{id}")
    suspend fun updateAssignment(@Path("id") id: Int, @Body assignment: AssignmentDto): Response<ApiResponse<AssignmentDto>>

    @PATCH("assignments/{id}/status")
    suspend fun updateAssignmentStatus(@Path("id") id: Int, @Body req: StatusUpdateRequest): Response<ApiResponse<Unit>>

    @DELETE("assignments/{id}")
    suspend fun deleteAssignment(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Maintenances
    @GET("maintenances")
    suspend fun getMaintenances(@Query("q") query: String? = null): Response<ApiResponse<List<MaintenanceDto>>>

    @POST("maintenances")
    suspend fun createMaintenance(@Body mnt: MaintenanceDto): Response<ApiResponse<MaintenanceDto>>

    @PUT("maintenances/{id}")
    suspend fun updateMaintenance(@Path("id") id: Int, @Body mnt: MaintenanceDto): Response<ApiResponse<MaintenanceDto>>

    @DELETE("maintenances/{id}")
    suspend fun deleteMaintenance(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Users
    @GET("users")
    suspend fun getUsers(@Query("q") query: String? = null): Response<ApiResponse<List<UserDto>>>

    @POST("users")
    suspend fun createUser(@Body user: RegisterRequest): Response<ApiResponse<UserDto>>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body user: UserDto): Response<ApiResponse<UserDto>>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<ApiResponse<Unit>>
}