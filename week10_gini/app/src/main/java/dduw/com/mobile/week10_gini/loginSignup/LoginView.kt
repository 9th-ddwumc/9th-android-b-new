package dduw.com.mobile.week10_gini.loginSignup

import dduw.com.mobile.week10_gini.api.AuthResponse

interface LoginView {
    fun onLoginSuccess(authResponse: AuthResponse)
    fun onLoginFailure()
}