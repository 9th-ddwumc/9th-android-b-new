package dduw.com.mobile.week10_gini.loginSignup

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dduw.com.mobile.week10_gini.R
import dduw.com.mobile.week10_gini.api.AuthResponse
import dduw.com.mobile.week10_gini.api.AuthService
import dduw.com.mobile.week10_gini.databinding.ActivityLoginBinding
import android.util.Log
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.user.UserApiClient
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import dduw.com.mobile.week10_gini.MainActivity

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

        binding.loginKakakoLoginIv.setOnClickListener {
            kakaoLogin()
        }
    }

    private fun  kakaoLogin(){
        val getUserInfo: () -> Unit = {
            UserApiClient.instance.me { user, error ->
                if (error != null) {
                    // 사용자가 권한을 주지 않았거나(KOE3xx) 서버 오류(KOE5xx)일 수 있음
                    Log.e("kakao", "사용자 정보 요청 실패", error)
                } else if (user != null) {
                    Log.d("kakao", "사용자 정보 요청 성공" +
                            "\n이메일: ${user.kakaoAccount?.email}" +
                            "\n닉네임: ${user.kakaoAccount?.profile?.nickname}" +
                            "\n프로필사진: ${user.kakaoAccount?.profile?.thumbnailImageUrl}")
                    //토스트로도
                    Toast.makeText(
                        this,
                        "${user.kakaoAccount?.profile?.nickname}님, 로그인 완료!\n",
                        Toast.LENGTH_SHORT
                    ).show()
                    startActivity(Intent(this, MainActivity::class.java))
                }
            }
        }

        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            if (error != null) {
                Log.d("kakao", "카카오계정으로 로그인 실패")
            } else if (token != null) {
                Log.d("kakao", "카카오계정으로 로그인 성공 ${token.accessToken}")
                getUserInfo()
            }
        }

        // 카카오톡이 설치되어 있으면 카카오톡으로 로그인, 아니면 카카오계정으로 로그인
        if (UserApiClient.instance.isKakaoTalkLoginAvailable(this)) {
            UserApiClient.instance.loginWithKakaoTalk(this) { token, error ->
                if (error != null) {
                    Log.d("kakao", "카카오톡으로 로그인 실패", error)

                    // 사용자가 카카오톡 설치 후 디바이스 권한 요청 화면에서 로그인을 취소한 경우,
                    // 의도적인 로그인 취소로 보고 카카오계정으로 로그인 시도 없이 로그인 취소로 처리 (예: 뒤로 가기)
                    if (error is ClientError && error.reason == ClientErrorCause.Cancelled) {
                        return@loginWithKakaoTalk
                    }

                    // 카카오톡에 연결된 카카오계정이 없는 경우, 카카오계정으로 로그인 시도
                    UserApiClient.instance.loginWithKakaoAccount(this, callback = callback)
                } else if (token != null) {
                    Log.d("kakao", "카카오톡으로 로그인 성공 ${token.accessToken}")
                    getUserInfo()
                }
            }
        } else {
            UserApiClient.instance.loginWithKakaoAccount(this, callback = callback)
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