package com.example.owner_prototype.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class MenuRegisterActivity : BaseActivity() {

    private val won = NumberFormat.getInstance(Locale.KOREA)
    private var storeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_register)

        storeId = intent.getIntExtra(Extras.STORE_ID, -1)

        lifecycleScope.launch {
            val store = OwnerDataStore.getStoreById(storeId) ?: run {
                Toast.makeText(this@MenuRegisterActivity, "가게를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
                finish(); return@launch
            }
            setupTopBar("${store.store_name} · 메뉴판", showBack = true)
            OwnerDataStore.ensureDefaultCategory(storeId)
        }

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            Toast.makeText(this, "메뉴판이 저장되었습니다.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { refreshList() }
    }

    private suspend fun refreshList() {
        val container = findViewById<LinearLayout>(R.id.menuListContainer)
        container.removeAllViews()

        val items = OwnerDataStore.getMenuItemsForStore(storeId)
        val inflater = LayoutInflater.from(this)

        for ((idx, item) in items.withIndex()) {
            val card = inflater.inflate(R.layout.item_menu_card, container, false)
            card.findViewById<TextView>(R.id.menuItemTitle).text = "#${idx + 1} ${item.name}"
            card.findViewById<TextView>(R.id.menuItemPrice).text = "₩${won.format(item.price)}"
            val desc = item.description?.takeIf { it.isNotBlank() } ?: "설명: ____________________"
            card.findViewById<TextView>(R.id.menuItemDesc).text = desc
            card.isClickable = true
            card.isFocusable = true
            card.setOnClickListener {
                val intent = Intent(this, MenuItemDetailActivity::class.java)
                intent.putExtra(Extras.STORE_ID, storeId)
                intent.putExtra(Extras.MENU_ITEM_ID, item.item_id)
                startActivity(intent)
            }
            container.addView(card)
        }

        val addCard = inflater.inflate(R.layout.item_menu_add, container, false)
        addCard.setOnClickListener {
            val intent = Intent(this, MenuItemFormActivity::class.java)
            intent.putExtra(Extras.STORE_ID, storeId)
            startActivity(intent)
        }
        container.addView(addCard)
    }
}
