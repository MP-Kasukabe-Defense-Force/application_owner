package com.example.owner_prototype.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore

class StoreActionsActivity : BaseActivity() {

    private var storeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_actions)

        storeId = intent.getIntExtra(Extras.STORE_ID, -1)
        val store = OwnerDataStore.getStoreById(storeId) ?: run {
            Toast.makeText(this, "가게를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        setupTopBar(store.store_name, showBack = true)

        findViewById<View>(R.id.actionsCardInfo).setOnClickListener {
            val intent = Intent(this, StoreInfoActivity::class.java)
            intent.putExtra(Extras.STORE_ID, storeId)
            startActivity(intent)
        }
        findViewById<View>(R.id.actionsCardMenu).setOnClickListener {
            val intent = Intent(this, MenuRegisterActivity::class.java)
            intent.putExtra(Extras.STORE_ID, storeId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val store = OwnerDataStore.getStoreById(storeId) ?: return
        findViewById<TextView>(R.id.actionsStoreName).text = store.store_name
        findViewById<TextView>(R.id.actionsStoreSub).text =
            listOfNotNull(store.category, store.address).joinToString(" · ")
        val info = OwnerDataStore.getStoreInfo(storeId)
        val menuCount = OwnerDataStore.getMenuItemsForStore(storeId).size
        val parts = mutableListOf<String>()
        parts += if (info != null) "정보입력완료" else "정보 미입력"
        parts += "메뉴 ${menuCount}개"
        findViewById<TextView>(R.id.actionsStoreStatus).text = parts.joinToString(" · ")
    }
}
