package ddwu.com.mobile.flo_week2.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.database.FirebaseDatabase
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.AuthErrorCause
import com.kakao.sdk.user.UserApiClient
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.data.dto.ApiResponse
import ddwu.com.mobile.flo_week2.data.dto.LoginData
import ddwu.com.mobile.flo_week2.data.dto.LoginRequest
import ddwu.com.mobile.flo_week2.data.dto.User
import ddwu.com.mobile.flo_week2.databinding.ActivityLoginBinding
import ddwu.com.mobile.flo_week2.network.NetworkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class LoginActivity : AppCompatActivity() {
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

        // 카카오 로그인
        binding.loginKakakoLoginIv.setOnClickListener {
            kakaoLogin()
        }

        // 회원 가입
        binding.loginSignUpTv.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

        // 로그인 버튼 클릭
        binding.loginSignInBtn.setOnClickListener {
            val email = (binding.loginIdEt.text.toString() + "@" + binding.loginDirectInputEt.text.toString()).trim()
            val password = binding.loginPasswordEt.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "이메일과 비밀번호를 모두 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    val intent = Intent(this, MainActivity::class.java)

                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val response: ApiResponse<User> =
                                NetworkManager.userService.loginUser(LoginRequest(email, password))
                            withContext(Dispatchers.Main) {
                                if (response.status == "true" && response.data != null) {
                                    val user = response.data
                                    Toast.makeText(
                                        this@LoginActivity,
                                        "환영합니다 ${user.name}님!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    Log.d("Auth", "로그인 성공: ${user.email}, accessToken: ${user.accessToken}")
                                    testApiWithToken(user.accessToken)
                                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                    finish()
                                } else {
                                    withContext(Dispatchers.Main) {
                                        Toast.makeText(
                                            this@LoginActivity,
                                            "서버 요청 실패",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        Log.e("Auth", "서버 요청 실패")
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("Auth", "서버 요청 실패")
                        }

                    }
                }
                .addOnFailureListener { exception ->
                    Log.d("Auth", "로그인 실패: ${exception.message}")

                    val errorMessage = when (exception) {
                        is FirebaseAuthInvalidUserException -> "등록되지 않은 이메일입니다."
                        is FirebaseAuthInvalidCredentialsException -> "비밀번호가 틀렸습니다."
                        else -> "로그인에 실패했습니다. 다시 시도해주세요."
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun testApiWithToken(accessToken: String?) {
        if (accessToken.isNullOrEmpty()) {
            Toast.makeText(this, "Access Token이 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val client = OkHttpClient()
        val request = Request.Builder()
            .url("http://43.200.73.115:8080/test")
            .addHeader("Authorization", "Bearer $accessToken")
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback{
            override fun onFailure(call: Call, e: IOException) {
                Log.e("API-Test", "API 호출 실패", e)
                runOnUiThread {
                    Toast.makeText(this@LoginActivity, "API 호출 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                Log.d("API-Test", "API 응답: $body")

                body?.let {
                    try {
                        val json = JSONObject(it)
                        val result = json.getJSONObject("data").getString("result")
                        runOnUiThread {
                            Toast.makeText(this@LoginActivity, result, Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("API-Test", "JSON 파싱 오류", e)
                    }
                }
            }
        })
    }

    private fun kakaoLogin(){
        // 로그인 결과를 처리할 콜백 함수 정의
        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            if (error != null) {
                Log.e("KakaoLogin", "로그인 실패", error)
                Toast.makeText(
                    this,
                    error.message ?: "알 수 없는 에러",
                    Toast.LENGTH_LONG
                ).show()
            } else if (token != null) {
                Log.d("KakaoLogin", "로그인 성공: ${token.accessToken}")
                getInfoWithAPI { userId ->
                    val intent: Intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("USER_ID", userId)
                    startActivity(intent)
                    finish()
                }
            }
        }

        if(UserApiClient.instance.isKakaoTalkLoginAvailable(this)){
            // 카카오 앱이 설치되어 있으면 앱으로 로그인
            UserApiClient.instance.loginWithKakaoTalk(this, callback = callback)
        }
        else{
            // 앱이 설치되어 있지 않으면 웹뷰로 로그인
            UserApiClient.instance.loginWithKakaoAccount(this, callback = callback)
        }
    }

    private fun getInfoWithAPI(onSuccess: (String) -> Unit){
        UserApiClient.instance.me { user, error ->
            if(error != null){
                Log.e("KakaoUser", "사용자 정보 요청 실패", error)
            } else if(user != null){
                val nickname = user.kakaoAccount?.profile?.nickname
                val profileImageUrl = user.kakaoAccount?.profile?.profileImageUrl
                val email = user.kakaoAccount?.email

                Log.d("KakaoUser", "닉네임: $nickname")
                Log.d("KakaoUser", "이메일: $email")
                Log.d("KakaoUser", "프로필 이미지: $profileImageUrl")

                val userId = user.id.toString()
                onSuccess(userId)
            }
        }
    }
}