package com.example.owner_prototype.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import kotlinx.coroutines.launch

class SignupActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)
        setupTopBar("회원가입", showBack = true)

        val name = findViewById<EditText>(R.id.nameInput)
        val email = findViewById<EditText>(R.id.emailInput)
        val password = findViewById<EditText>(R.id.passwordInput)

        findViewById<Button>(R.id.signupSubmit).setOnClickListener {
            lifecycleScope.launch {
                try {
                    OwnerDataStore.signUp(
                        email = email.text.toString().trim(),
                        password = password.text.toString(),
                        name = name.text.toString().trim()
                    )
                    Toast.makeText(this@SignupActivity, "가입 완료! 환영합니다.", Toast.LENGTH_SHORT).show()
                    // LoginActivity의 onResume에서 자동으로 홈으로 이동
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@SignupActivity, e.message ?: "가입 실패", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
