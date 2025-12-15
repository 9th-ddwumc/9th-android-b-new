package dduw.com.mobile.week8_gini

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import dduw.com.mobile.week8_gini.databinding.ActivitySignUpBinding
import dduw.com.mobile.week8_gini.roomDB.SongDatabase
import dduw.com.mobile.week8_gini.roomDB.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignUpActivity : AppCompatActivity() {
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

        val db = SongDatabase.getInstance(applicationContext)
        val userDao = db.userDao()

        binding.signUpSignUpBtn.setOnClickListener {

            val nameText = binding.signUpIdEt.text.toString()
            val passwordText = binding.signUpPasswordEt.text.toString().trim()
            val passwordCheckText = binding.signUpPasswordCheckEt.text.toString().trim()
            val emailText = binding.signUpDirectInputEt.text.toString().trim()

            val combinedEmail = "${nameText}@${emailText}"

            if (passwordText.isEmpty() || passwordCheckText.isEmpty() || nameText.isEmpty() || emailText.isEmpty()) {
                Toast.makeText(this, "모든 필드를 채워주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (passwordText != passwordCheckText) {
                Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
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
        }
    }
}