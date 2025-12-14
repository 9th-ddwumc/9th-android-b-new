package dduw.com.mobile.week10_gini.api

import android.util.Log
import dduw.com.mobile.week10_gini.loginSignup.SignUpView
import dduw.com.mobile.week10_gini.loginSignup.LoginView
import dduw.com.mobile.week10_gini.roomDB.User
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AuthService {
    private lateinit var signUpView: SignUpView
    private lateinit var loginView: LoginView

    fun setSignUpView(signUpView: SignUpView) {
        this.signUpView = signUpView
    }

    fun setLoginView(loginView: LoginView) {
        this.loginView = loginView
    }
    fun signUp(user: User) {
        val signUpService = getRetrofit().create(AuthRetrofitInterface::class.java)

        val signUpRequest = SignUpRequest(
            email = user.email,
            password = user.password,
            name = user.nickname, // Using nickname as name for the API
        )

        Log.d("SIGNUP-REQUEST", "Sending: $signUpRequest")

        signUpService.signUp(signUpRequest).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                Log.d("SIGNUP-HTTP", "Response code: ${response.code()}, isSuccessful: ${response.isSuccessful}")

                if (response.isSuccessful && response.body() != null) {
                    val signUpResponse: AuthResponse = response.body()!!

                    Log.d("SIGNUP-RESPONSE", "Full response: $signUpResponse")
                    Log.d("SIGNUP-RESPONSE", "Status: ${signUpResponse.status}, Code: ${signUpResponse.code}, Message: ${signUpResponse.message}")

                    if (signUpResponse.status) {
                        signUpView.onSignUpSuccess()
                    } else {
                        signUpView.onSignUpFailure(signUpResponse.message)
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("SIGNUP-HTTP-ERROR", "HTTP Code: ${response.code()}. Error Body: $errorBody")

                    try {
                        val gson = com.google.gson.Gson()
                        val errorResponse = gson.fromJson(errorBody, AuthResponse::class.java)
                        if (errorResponse != null && errorResponse.message.isNotEmpty()) {
                            signUpView.onSignUpFailure(errorResponse.message)
                        } else {
                            signUpView.onSignUpFailure("서버 오류가 발생했습니다. (${response.code()})")
                        }
                    } catch (e: Exception) {
                        Log.e("SIGNUP-PARSE-ERROR", "Failed to parse error response: ${e.message}")
                        signUpView.onSignUpFailure("서버 오류가 발생했습니다. (${response.code()})")
                    }
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Log.e("SIGNUP-NETWORK-ERROR", "Network error: ${t.message}", t)
                t.printStackTrace()
                signUpView.onSignUpFailure()
            }
        })
    }
    fun login(email: String, password: String) {
        val loginService = getRetrofit().create(AuthRetrofitInterface::class.java)

        val loginRequest = LoginRequest(
            email = email,
            password = password
        )

        Log.d("LOGIN-REQUEST", "Sending: $loginRequest")

        loginService.login(loginRequest).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                Log.d("LOGIN-HTTP", "Response code: ${response.code()}, isSuccessful: ${response.isSuccessful}")

                if (response.isSuccessful && response.body() != null) {
                    val loginResponse: AuthResponse = response.body()!!

                    Log.d("LOGIN-RESPONSE", "Full response: $loginResponse")
                    Log.d("LOGIN-RESPONSE", "Status: ${loginResponse.status}, Code: ${loginResponse.code}, Message: ${loginResponse.message}")

                    if (loginResponse.status && loginResponse.data != null) {
                        loginView.onLoginSuccess(loginResponse)
                    } else {
                        loginView.onLoginFailure()
                    }
                } else {
                    // HTTP error response
                    val errorBody = response.errorBody()?.string()
                    Log.e("LOGIN-HTTP-ERROR", "HTTP Code: ${response.code()}. Error Body: $errorBody")
                    loginView.onLoginFailure()
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Log.e("LOGIN-NETWORK-ERROR", "Network error: ${t.message}", t)
                t.printStackTrace()
                loginView.onLoginFailure()
            }
        })
    }

    fun testApi(accessToken: String, callback: (Boolean, String) -> Unit) {
        val testService = getRetrofitWithToken(accessToken).create(AuthRetrofitInterface::class.java)

        Log.d("TEST-API", "Testing API with token: ${accessToken.take(20)}...")

        testService.test().enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                Log.d("TEST-HTTP", "Response code: ${response.code()}, isSuccessful: ${response.isSuccessful}")

                if (response.isSuccessful && response.body() != null) {
                    val testResponse: AuthResponse = response.body()!!
                    Log.d("TEST-RESPONSE", "Full response: $testResponse")
                    Log.d("TEST-RESPONSE", "Status: ${testResponse.status}, Code: ${testResponse.code}, Message: ${testResponse.message}")

                    if (testResponse.status) {
                        val resultMessage = testResponse.data?.result ?: testResponse.message
                        Log.d("TEST-RESPONSE", "Test result: $resultMessage")
                        callback(true, resultMessage)
                    } else {
                        callback(false, testResponse.message)
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("TEST-HTTP-ERROR", "HTTP Code: ${response.code()}. Error Body: $errorBody")
                    
                    try {
                        val gson = com.google.gson.Gson()
                        val errorResponse = gson.fromJson(errorBody, AuthResponse::class.java)
                        callback(false, errorResponse?.message ?: "서버 오류가 발생했습니다. (${response.code()})")
                    } catch (e: Exception) {
                        callback(false, "서버 오류가 발생했습니다. (${response.code()})")
                    }
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Log.e("TEST-NETWORK-ERROR", "Network error: ${t.message}", t)
                t.printStackTrace()
                callback(false, "네트워크 오류: ${t.message}")
            }
        })
    }
}