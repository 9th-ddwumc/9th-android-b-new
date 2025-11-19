package dduw.com.mobile.week7_gini

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import dduw.com.mobile.week7_gini.databinding.ActivitySignUpBinding

class SignUpAcitvity : AppCompatActivity() {
    lateinit var binding: ActivitySignUpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignUpDone.setOnClickListener {
            val id = binding.txtuserid.text.toString()
            val email = binding.txEmailAddress.text.toString().trim()
            val password = binding.TextPassword.text.toString().trim()
            val password2 = binding.textPassword22.text.toString().trim()

            // 1. 입력 유효성 검사
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "이메일과 비밀번호를 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != password2) {
                Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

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
        }
    }
}
