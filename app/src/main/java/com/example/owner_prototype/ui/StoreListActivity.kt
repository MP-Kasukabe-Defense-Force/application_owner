package com.example.owner_prototype.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import com.example.owner_prototype.data.Store
import kotlinx.coroutines.launch

class StoreListActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_list)
        setupTopBar("가게 목록", showBack = true)
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { refreshList() }
    }

    private suspend fun refreshList() {
        val container = findViewById<LinearLayout>(R.id.storeListContainer)
        val empty = findViewById<TextView>(R.id.storeListEmpty)
        container.removeAllViews()

        val stores = OwnerDataStore.getMyStores()
        if (stores.isEmpty()) {
            empty.visibility = View.VISIBLE
            return
        }
        empty.visibility = View.GONE

        val inflater = LayoutInflater.from(this)
        for (store in stores) {
            val card = inflater.inflate(R.layout.item_store_card, container, false)
            bindStoreCard(card, store)
            card.setOnClickListener {
                val intent = Intent(this, StoreActionsActivity::class.java)
                intent.putExtra(Extras.STORE_ID, store.store_id)
                startActivity(intent)
            }
            container.addView(card)
        }
    }

    private suspend fun bindStoreCard(view: View, store: Store) {
        view.findViewById<TextView>(R.id.storeCardName).text = store.store_name
        view.findViewById<TextView>(R.id.storeCardSub).text =
            listOfNotNull(store.category, store.address).joinToString(" · ")
        val storeId = store.store_id ?: return
        val info = OwnerDataStore.getStoreInfo(storeId)
        val menuCount = OwnerDataStore.getMenuItemsForStore(storeId).size
        val parts = mutableListOf<String>()
        parts += if (info != null) "정보입력완료" else "정보 미입력"
        parts += "메뉴 ${menuCount}개"
        view.findViewById<TextView>(R.id.storeCardStatus).text = parts.joinToString(" · ")
    }
}
