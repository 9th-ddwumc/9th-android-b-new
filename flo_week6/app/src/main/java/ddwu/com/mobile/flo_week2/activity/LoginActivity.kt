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

        binding.loginSignUpTv.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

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
}