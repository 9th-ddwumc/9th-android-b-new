package com.example.androidA

import retrofit2.Response
import retrofit2.http.*

interface AuthService {
    //회원가입
    @POST("signup")
    suspend fun signUp(
        @Body req: SignRequest
    ) : Response<AuthResponse<SignData>>

    //로그인
    @POST("login")
    suspend fun login(
        @Body req: LoginRequest
    ) : Response<AuthResponse<LoginData>>

    //test
    @GET("test")
    suspend fun testJWT(
        @Header("Authorization") token: String,
    ) : Response<AuthResponse<TestData>>

    //유저 정보 수정
    @PATCH("users")
    suspend fun changeInfo(
        @Header("Authorization") token: String,
        @Body req: ChangeRequest
    ) : Response<AuthResponse<ChangeData>>

    //유저 정보 삭제
    @DELETE("users")
    suspend fun deleteUser(
        @Header("Authorization") token: String,
        @Query("memberId") memberId: Int,
        @Query("password") password: String
    ) : Response<AuthResponse<Unit>>
}