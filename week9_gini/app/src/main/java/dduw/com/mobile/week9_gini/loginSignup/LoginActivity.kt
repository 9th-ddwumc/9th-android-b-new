package dduw.com.mobile.week9_gini.loginSignup

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dduw.com.mobile.week9_gini.R
import dduw.com.mobile.week9_gini.api.AuthResponse
import dduw.com.mobile.week9_gini.api.AuthService
import dduw.com.mobile.week9_gini.databinding.ActivityLoginBinding
import android.util.Log

class LoginActivity : AppCompatActivity(), LoginView {
    lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //회원가입 클릭시
        binding.loginSignUpTv.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        // 로그인 버튼 클릭시
        binding.loginSignInBtn.setOnClickListener {
            login()
        }
    }

    private fun login() {
        val emailPrefix = binding.loginIdEt.text.toString().trim()
        val emailSuffix = binding.loginDirectInputEt.text.toString().trim()
        val password = binding.loginPasswordEt.text.toString().trim()

        if (emailPrefix.isEmpty() || emailSuffix.isEmpty()) {
            Toast.makeText(this, "이메일을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "비밀번호를 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val email = "$emailPrefix@$emailSuffix"

        val authService = AuthService()
        authService.setLoginView(this)
        authService.login(email, password)
    }

    override fun onLoginSuccess(authResponse: AuthResponse) {
        val data = authResponse.data
        if (data != null) {
            // Save user data and access token to SharedPreferences
            val sharedPreferences = getSharedPreferences("user", MODE_PRIVATE)
            val accessToken = data.accessToken ?: ""
            with(sharedPreferences.edit()) {
                putInt("USER_ID", data.memberId ?: 0)
                putString("USER_NAME", data.name ?: "")
                putString("ACCESS_TOKEN", accessToken)
                apply()
            }

            // Test API with access token
            if (accessToken.isNotEmpty()) {
                val authService = AuthService()
                authService.testApi(accessToken) { success, message ->
                    runOnUiThread {
                        if (success) {
                            Log.d("TEST-API", "Test API successful: $message")
                            Toast.makeText(
                                this,
                                "${data.name ?: "사용자"}님, 로그인 완료!\n✅ 테스트 API: $message",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Log.e("TEST-API", "Test API failed: $message")
                            Toast.makeText(
                                this,
                                "${data.name ?: "사용자"}님, 로그인 완료!\n❌ 테스트 API 실패: $message",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        finish()
                    }
                }
            } else {
                Toast.makeText(
                    this,
                    "${data.name ?: "사용자"}님, 로그인 완료!",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        } else {
            onLoginFailure()
        }
    }

    override fun onLoginFailure() {
        Toast.makeText(
            this,
            "로그인 실패: 아이디 혹은 비밀번호가 틀렸습니다.",
            Toast.LENGTH_SHORT
        ).show()
    }
}