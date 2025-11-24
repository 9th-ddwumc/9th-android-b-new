package com.example.androidA

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.androidA.databinding.ActivityLoginBinding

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
}