package com.example.owner_prototype.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore

class LoginActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        setupTopBar("VisionMenu 사장님")

        val email = findViewById<EditText>(R.id.emailInput)
        val password = findViewById<EditText>(R.id.passwordInput)

        findViewById<Button>(R.id.loginButton).setOnClickListener {
            try {
                OwnerDataStore.signIn(email.text.toString().trim(), password.text.toString())
                goHome()
            } catch (e: IllegalArgumentException) {
                toast(e.message ?: "로그인 실패")
            }
        }

        findViewById<Button>(R.id.signupButton).setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // 회원가입 직후 currentOwner가 세팅된 상태로 돌아오면 바로 홈으로.
        if (OwnerDataStore.isLoggedIn()) goHome()
    }

    private fun goHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
