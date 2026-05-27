package com.example.owner_prototype.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import kotlinx.coroutines.launch

class HomeActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        setupTopBar("사장님 홈")

        findViewById<View>(R.id.homeCardStoreRegister).setOnClickListener {
            startActivity(Intent(this, StoreRegisterActivity::class.java))
        }
        findViewById<View>(R.id.homeCardStoreInfo).setOnClickListener {
            startActivity(Intent(this, StoreListActivity::class.java))
        }
        findViewById<Button>(R.id.homeLogout).setOnClickListener {
            lifecycleScope.launch {
                OwnerDataStore.signOut()
                startActivity(Intent(this@HomeActivity, LoginActivity::class.java))
                finish()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { refreshSummary() }
    }

    private suspend fun refreshSummary() {
        val stores = OwnerDataStore.getMyStores()
        findViewById<TextView>(R.id.homeStoreCount).text = "등록된 가게 ${stores.size}개"

        val namesTv = findViewById<TextView>(R.id.homeStoreNames)
        if (stores.isEmpty()) {
            namesTv.text = "아직 등록된 가게가 없습니다"
            return
        }
        val shown = stores.take(2).joinToString(" · ") { it.store_name }
        namesTv.text = if (stores.size > 2) "$shown 등" else shown
    }
}
