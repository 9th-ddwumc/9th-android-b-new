package dduw.com.mobile.week10_gini.loginSignup

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dduw.com.mobile.week10_gini.R
import dduw.com.mobile.week10_gini.api.AuthService
import dduw.com.mobile.week10_gini.databinding.ActivitySignUpBinding
import dduw.com.mobile.week10_gini.roomDB.User

class SignUpActivity : AppCompatActivity(), SignUpView  {
    // binding 변수 선언
    lateinit var binding: ActivitySignUpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // View Binding 초기화
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // 2. findViewById 대신 binding 사용
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.signUpSignUpBtn.setOnClickListener {
            signUp()
        }

    }

    /*private fun signUp(){
        val db = SongDatabase.Companion.getInstance(applicationContext)
        val userDao = db.userDao()

        val nameText = binding.signUpIdEt.text.toString()
        val passwordText = binding.signUpPasswordEt.text.toString().trim()
        val passwordCheckText = binding.signUpPasswordCheckEt.text.toString().trim()
        val emailText = binding.signUpDirectInputEt.text.toString().trim()

        val combinedEmail = "${nameText}@${emailText}"

        if (passwordText.isEmpty() || passwordCheckText.isEmpty() || nameText.isEmpty() || emailText.isEmpty()) {
            Toast.makeText(this, "모든 필드를 채워주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        if (passwordText != passwordCheckText) {
            Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val newUser = User(
            name = nameText,
            email = combinedEmail,
            password = passwordText
        )

        lifecycleScope.launch(Dispatchers.IO) {
            userDao.insertUser(newUser)

            withContext(Dispatchers.Main) {
                Toast.makeText(this@SignUpActivity, "회원가입 완료!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }*/

    //User 정보 반환
    private fun getUser(): User {
        val email: String =
            binding.signUpIdEt.text.toString() + "@" + binding.signUpDirectInputEt.text.toString()
        val name: String = binding.signUpIdEt.text.toString()
        val pwd: String = binding.signUpPasswordEt.text.toString()
        val nickname: String = binding.signUpNickNameEt.text.toString().trim()

        return User(name = name, email = email, password = pwd, nickname = nickname)
    }

    private fun signUp() {
        if (binding.signUpIdEt.text.toString().isEmpty() ||
            binding.signUpDirectInputEt.text.toString().isEmpty()) {
            Toast.makeText(this, "이메일 형식이 잘못되었습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        if (binding.signUpPasswordEt.text.toString() != binding.signUpPasswordCheckEt.text.toString()) {
            Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        if (binding.signUpNickNameEt.text.toString().trim().isEmpty()) {
            Toast.makeText(this, "닉네임을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val authService = AuthService()
        authService.setSignUpView(this)
        authService.signUp(getUser())
    }

    // Renamed the function to avoid conflict
    override fun onSignUpSuccess() {
        val nickname = binding.signUpNickNameEt.text.toString().trim()
        Toast.makeText(this, "${nickname}님 회원가입 성공", Toast.LENGTH_SHORT).show()
        finish()
    }

    // Renamed the function for consistency
    override fun onSignUpFailure(message: String){
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}