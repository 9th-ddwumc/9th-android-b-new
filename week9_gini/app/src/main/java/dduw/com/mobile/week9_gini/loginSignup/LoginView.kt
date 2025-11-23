package dduw.com.mobile.week9_gini.loginSignup

import dduw.com.mobile.week9_gini.api.AuthResponse

interface LoginView {
    fun onLoginSuccess(authResponse: AuthResponse)
    fun onLoginFailure()
}