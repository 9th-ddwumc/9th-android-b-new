package com.example.androidA

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.androidA.databinding.ActivityLoginBinding
import com.kakao.sdk.user.UserApiClient
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.AuthErrorCause

class LoginActivity : AppCompatActivity() {
    lateinit var binding: ActivityLoginBinding

    private val authyRepository by lazy {
        AuthRepository(ApiClient.authService)
    }

    private val authViewModel: AuthViewModel by viewModels(
        factoryProducer = { AuthViewModelFactory(authyRepository) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        observeLogin()

        binding.loginSignUpTv.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        binding.loginSignInBtn.setOnClickListener {
            login()
        }

        binding.loginCloseIv.setOnClickListener {
            finish()
        }

        binding.loginKakakoLoginIv.setOnClickListener {
            kakaoLogin()
        }
    }

    private fun login() {
        if (binding.loginIdEt.text.toString().isEmpty() || binding.loginDirectInputEt.text.toString().isEmpty()) {
            Toast.makeText(this, "이메일을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (binding.loginPasswordEt.text.toString().isEmpty()) {
            Toast.makeText(this, "비밀번호를 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val email = binding.loginIdEt.text.toString() + "@" + binding.loginDirectInputEt.text.toString()
        val password = binding.loginPasswordEt.text.toString()

//        val songDB = SongDatabase.getInstance(this)!!
//
//        //잘못된 유저 먼저 보여줌
//        val user = songDB.userDao().getUser(email, password)
//
//
//        user?.let {
//            Log.d("LOGIN_ACT/GET_USER", "userId: ${user.id}, $user")
//            saveJwt(user.id)
//
//            startMainActivity()
//            return
//        }

        authViewModel.login(email, password)

        val spf = getSharedPreferences("auth2", MODE_PRIVATE)
        val jwtToken = spf.getString("jwt", "")

        if (jwtToken.isNullOrEmpty()) {
            return
        }

        authViewModel.testJWT(jwtToken)
    }

//    private fun login() {
//        if (binding.loginIdEt.text.toString().isEmpty() || binding.loginDirectInputEt.text.toString().isEmpty()) {
//            Toast.makeText(this, "이메일을 입력해주세요.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        if (binding.loginPasswordEt.text.toString().isEmpty()) {
//            Toast.makeText(this, "비밀번호를 입력해주세요.", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val authService = AuthService()
//        authService.setLoginView(this)
//
//        authService.login(getUser())
//    }

    private fun startMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }

//    private fun saveJwt(jwt: Int) {
//        val spf = getSharedPreferences("auth" , MODE_PRIVATE)
//        val editor = spf.edit()
//
//        editor.putInt("jwt", jwt)
//        editor.apply()
//    }

//    private fun saveJwt2(jwt: String) {
//        val spf = getSharedPreferences("auth2" , MODE_PRIVATE)
//        val editor = spf.edit()
//
//        editor.putString("jwt", jwt)
//        editor.apply()
//    }

    private fun observeLogin() {
        authViewModel.loginResult.observe(this) { result ->
            result.onSuccess { data ->
                Toast.makeText(this, "로그인 성공!", Toast.LENGTH_LONG).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
            result.onFailure { error ->
                Toast.makeText(this, "로그인 실패: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun kakaoLogin(){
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


                    startActivity(Intent(this, MainActivity::class.java))
                }
            }
        }

        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            if (error != null) {
                //에러가 발생한 경우
                when {
                    error.toString() == AuthErrorCause.AccessDenied.toString() -> {
                        Toast.makeText(this, "접근이 거부되었습니다 (동의 취소)", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        Toast.makeText(this, "기타 에러가 발생했습니다", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            else if (token != null) {
                //토큰이 발급된 경우 (로그인 성공)
                Log.d("KakaoLogin", "카카오 로그인 성공: ${token.accessToken}")
                // 예시: 사용자 정보를 가져오는 API 호출
                // getInfoWithAPI()
                getUserInfo()
            }
        }

        // 카카오톡이 설치되어 있으면 앱으로 로그인, 아니면 웹뷰로 로그인
        if (UserApiClient.instance.isKakaoTalkLoginAvailable(this)) {
            UserApiClient.instance.loginWithKakaoTalk(this) { token, error ->
                if (error != null) {
                    Log.d("kakao", "카카오톡으로 로그인 실패", error)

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
}