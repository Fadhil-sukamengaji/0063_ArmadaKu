package com.example.armadaku.model

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val nama_lengkap: String,
    val email: String,
    val password: String,
    val no_telepon: String,
    val role: String = "DRIVER"
)

data class RefreshRequest(val refreshToken: String)

data class AuthData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

data class TokenPair(
    val accessToken: String,
    val refreshToken: String
)

data class UserDto(
    val id: Int,
    val nama_lengkap: String,
    val email: String,
    val no_telepon: String,
    val role: String,
    val created_at: String? = null
)

data class BusDto(
    val id: Int = 0,
    val nomor_plat: String,
    val merk_karoseri: String,
    val kapasitas_kursi: Int,
    val status_bus: String,
    val created_at: String? = null
)

data class AssignmentDto(
    val id: Int = 0,
    val bus_id: Int,
    val driver_id: Int,
    val rute_asal: String,
    val rute_tujuan: String,
    val tanggal_berangkat: String,
    val catatan_tugas: String? = null,
    val status_tugas: String = "Terjadwal",
    val nomor_plat: String? = null,
    val merk_karoseri: String? = null,
    val nama_driver: String? = null
)

data class StatusUpdateRequest(val status_tugas: String)

data class MaintenanceDto(
    val id: Int = 0,
    val bus_id: Int,
    val tanggal_servis: String,
    val jenis_perawatan: String,
    val keterangan_teknis: String? = null,
    val odometer_km: Int,
    val status_servis: String = "Dijadwalkan",
    val nomor_plat: String? = null,
    val merk_karoseri: String? = null
)