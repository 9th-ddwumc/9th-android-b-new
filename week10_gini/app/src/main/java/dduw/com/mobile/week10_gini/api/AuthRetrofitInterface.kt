package dduw.com.mobile.week10_gini.api

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST


interface AuthRetrofitInterface {
    @POST("/signup")
    fun signUp(@Body user: SignUpRequest): Call<AuthResponse>

    @POST("/login")
    fun login(@Body loginRequest: LoginRequest): Call<AuthResponse>

    @GET("/test")
    fun test(): Call<AuthResponse>
}