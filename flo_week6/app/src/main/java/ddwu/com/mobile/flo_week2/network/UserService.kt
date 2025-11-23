package ddwu.com.mobile.flo_week2.network

import ddwu.com.mobile.flo_week2.data.dto.ApiResponse
import ddwu.com.mobile.flo_week2.data.dto.LoginRequest
import ddwu.com.mobile.flo_week2.data.dto.SignupRequest
import ddwu.com.mobile.flo_week2.data.dto.User
import retrofit2.http.Body
import retrofit2.http.POST

interface UserService {
    @POST("/signup")
    suspend fun createUser(@Body request: SignupRequest): ApiResponse<User>

    @POST("/login")
    suspend fun loginUser(@Body request: LoginRequest): ApiResponse<User>

}