package com.example.owner_prototype.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import kotlinx.coroutines.launch

class StoreActionsActivity : BaseActivity() {

    private var storeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_actions)

        storeId = intent.getIntExtra(Extras.STORE_ID, -1)

        // 클릭 리스너는 storeId만 필요하므로 동기로 설정
        findViewById<View>(R.id.actionsStoreCard).setOnClickListener {
            startActivity(Intent(this, StoreEditActivity::class.java).also {
                it.putExtra(Extras.STORE_ID, storeId)
            })
        }
        findViewById<View>(R.id.actionsCardInfo).setOnClickListener {
            startActivity(Intent(this, StoreInfoActivity::class.java).also {
                it.putExtra(Extras.STORE_ID, storeId)
            })
        }
        findViewById<View>(R.id.actionsCardMenu).setOnClickListener {
            startActivity(Intent(this, MenuRegisterActivity::class.java).also {
                it.putExtra(Extras.STORE_ID, storeId)
            })
        }

        lifecycleScope.launch {
            val store = OwnerDataStore.getStoreById(storeId) ?: run {
                Toast.makeText(this@StoreActionsActivity, "가게를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
                finish(); return@launch
            }
            setupTopBar(store.store_name, showBack = true)
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { refresh() }
    }

    private suspend fun refresh() {
        val store = OwnerDataStore.getStoreById(storeId) ?: return
        findViewById<TextView>(R.id.actionsStoreName).text = store.store_name
        findViewById<TextView>(R.id.actionsStoreSub).text =
            listOfNotNull(store.category, store.address).joinToString(" · ")
        val info = OwnerDataStore.getStoreInfo(storeId)
        val menuCount = OwnerDataStore.getMenuItems(storeId).size
        val parts = mutableListOf<String>()
        parts += if (info != null) "정보입력완료" else "정보 미입력"
        parts += "메뉴 ${menuCount}개"
        findViewById<TextView>(R.id.actionsStoreStatus).text = parts.joinToString(" · ")
    }
}
