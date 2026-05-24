package com.example.owner_prototype.ui

import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.owner_prototype.R

/**
 * 상단바(include_topbar)를 갖는 화면용 공통 헬퍼.
 */
abstract class BaseActivity : AppCompatActivity() {

    protected fun setupTopBar(title: String, showBack: Boolean = false) {
        val topbar: View = findViewById(R.id.topbar)
        topbar.findViewById<TextView>(R.id.topbarTitle).text = title
        val backBtn = topbar.findViewById<View>(R.id.topbarBack)
        val backSpace = topbar.findViewById<View>(R.id.topbarBackSpace)
        if (showBack) {
            backBtn.visibility = View.VISIBLE
            backSpace.visibility = View.VISIBLE
            backBtn.setOnClickListener { finish() }
        } else {
            backBtn.visibility = View.GONE
            backSpace.visibility = View.GONE
        }
    }
}
