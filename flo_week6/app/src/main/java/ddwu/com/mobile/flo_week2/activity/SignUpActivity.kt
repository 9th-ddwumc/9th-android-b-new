package ddwu.com.mobile.flo_week2.activity

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.data.dto.SignupRequest
import ddwu.com.mobile.flo_week2.databinding.ActivitySignUpBinding
import ddwu.com.mobile.flo_week2.network.NetworkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity() {
    lateinit var binding: ActivitySignUpBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.signUpSignUpBtn.setOnClickListener {
            val email = (binding.signUpIdEt.text.toString() + "@" + binding.signUpDirectInputEt.text.toString()).trim()
            val password = binding.signUpPasswordEt.text.toString().trim()
            val passwordCheck = binding.signUpPasswordCheckEt.text.toString().trim()
            val name = binding.signUpNameEt.text.toString()

            if(!password.equals(passwordCheck)){
                Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
            }
            else{
                FirebaseAuth.getInstance()
                    .createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener { authResult ->
                        Log.d("Auth", "회원가입 성공: ${authResult.user?.email}")

                        CoroutineScope(Dispatchers.Main).launch {
                            try {
                                val response = NetworkManager.userService.createUser(SignupRequest(email, password, name))
                                runOnUiThread {
                                    if (response.status == "true" && response.data != null) {
                                        Toast.makeText(
                                            this@SignUpActivity,
                                            "회원가입에 성공했습니다. 로그인해주세요.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Log.e("Auth", "회원가입 실패: ${response.message}")
                                    }
                                }
                            } catch(e: Exception){
                                runOnUiThread {
                                    Log.e("Auth", "서버 요청 실패")
                                }
                            }
                        }

                        finish()
                    }
                    .addOnFailureListener { exception ->
                        Log.e("Auth", "회원가입 실패: ${exception.message}", exception)

                        val errorMessage = when (exception) {
                            is com.google.firebase.auth.FirebaseAuthWeakPasswordException -> "비밀번호는 6자 이상이어야 합니다."
                            is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> "이메일 형식이 올바르지 않습니다."
                            is com.google.firebase.auth.FirebaseAuthUserCollisionException -> "이미 가입된 이메일입니다."
                            else -> "회원가입에 실패했습니다. 다시 시도해주세요."
                        }
                        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    }
            }
        }
    }
}