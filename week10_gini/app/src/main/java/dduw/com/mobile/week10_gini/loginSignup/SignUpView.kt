package dduw.com.mobile.week10_gini.loginSignup

interface SignUpView {
    fun onSignUpSuccess()
    fun onSignUpFailure(message: String = "회원가입 실패")
}