package com.example.androidA

import com.google.gson.annotations.SerializedName

data class SignRequest(
    val name : String,
    val email : String,
    val password : String
)

data class AuthResponse<T>(
    val status : String,
    val code : String,
    val message : String,
    val data : T? = null
)

data class SignData(
    val memberId: Int
)

data class LoginRequest(
    val email : String,
    val password : String
)

data class LoginData(
    val name: String,
    val memberId: Int,
    var accessToken : String
)

//3. accessToken 테스트
data class TestData(
    val result: String
)

//4. 유저 정보 수정
data class ChangeRequest(
    val memberId: Int,
    val newName : String,
    val newPassword : String
)

data class ChangeData(
    val memberId: Int
)
