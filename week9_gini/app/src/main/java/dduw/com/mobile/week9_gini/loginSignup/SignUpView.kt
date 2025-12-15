package dduw.com.mobile.week9_gini.loginSignup

interface SignUpView {
    fun onSignUpSuccess()
    fun onSignUpFailure(message: String = "회원가입 실패")
}