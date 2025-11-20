package dduw.com.mobile.week8_gini

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import dduw.com.mobile.week8_gini.databinding.ActivityLoginBinding
import dduw.com.mobile.week8_gini.roomDB.SongDatabase
import dduw.com.mobile.week8_gini.roomDB.User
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

        //회원가입 클릭시
        binding.loginSignUpTv.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        val db = SongDatabase.getInstance(applicationContext)
        val userDao = db.userDao()

        binding.loginSignInBtn.setOnClickListener {
            val nameText = binding.loginIdEt.text.toString().trim()
            val passwordText = binding.loginPasswordEt.text.toString().trim()
            val emailText = binding.loginDirectInputEt.text.toString().trim()

            if (passwordText.isEmpty() || nameText.isEmpty() || emailText.isEmpty()) {
                Toast.makeText(this, "모든 필드를 채워주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                val foundUser = userDao.getLoginUser(
                    userId = nameText,
                    password = passwordText
                )

                withContext(Dispatchers.Main) {
                    if (foundUser != null) {

                        val sharedPreferences = getSharedPreferences("user", MODE_PRIVATE)

                        with(sharedPreferences.edit()) {
                            putInt("USER_ID", foundUser.id?: 0)
                            putString("USER_NAME", foundUser.name)
                            apply()
                        }
                        Toast.makeText(
                            this@LoginActivity,
                            "${foundUser.name}님, 로그인 완료!",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "로그인 실패: ID 또는 비밀번호를 확인해주세요.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
}
