package com.example.owner_prototype.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import kotlinx.coroutines.launch

class LoginActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        setupTopBar("VisionMenu 사장님")

        val email = findViewById<EditText>(R.id.emailInput)
        val password = findViewById<EditText>(R.id.passwordInput)

        findViewById<Button>(R.id.loginButton).setOnClickListener {
            lifecycleScope.launch {
                try {
                    OwnerDataStore.signIn(email.text.toString().trim(), password.text.toString())
                    goHome()
                } catch (e: IllegalArgumentException) {
                    toast(e.message ?: "로그인 실패")
                }
            }
        }

        findViewById<Button>(R.id.signupButton).setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        // 앱 재시작 시 저장된 세션이 있으면 바로 홈으로 이동
        lifecycleScope.launch {
            if (OwnerDataStore.tryRestoreSession()) goHome()
        }
    }

    override fun onResume() {
        super.onResume()
        // 회원가입 직후 currentOwner가 세팅된 상태로 돌아오면 바로 홈으로
        if (OwnerDataStore.isLoggedIn()) goHome()
    }

    private fun goHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
