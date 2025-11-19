package dduw.com.mobile.week7_gini

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.FirebaseDatabase
import dduw.com.mobile.week7_gini.databinding.ActivityLoginBinding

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


        binding.textSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpAcitvity::class.java))
        }

        binding.btnSignUpDone.setOnClickListener {
            val id = binding.txtuserid.text.toString()
            val email = binding.txEmailAddress.text.toString()
            val password = binding.TextPassword.text.toString()

            if (id.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                val newUser = User(id, email, password)

                val db = FirebaseDatabase.getInstance()
                val usersRef = db.getReference("users")

                usersRef.child(id).setValue(newUser)
                    .addOnSuccessListener {
                        // 저장 성공 시
                        Toast.makeText(this, "사용자 정보가 저장되었습니다.", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        // 저장 실패 시
                        Toast.makeText(this, "저장에 실패했습니다.", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "모든 필드를 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}