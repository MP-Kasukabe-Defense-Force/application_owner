package com.example.owner_prototype.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.MenuItem
import com.example.owner_prototype.data.OwnerDataStore
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class MenuItemDetailActivity : BaseActivity() {

    private val won = NumberFormat.getInstance(Locale.KOREA)
    private var storeId: Int = -1
    private var itemId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_item_detail)
        setupTopBar("메뉴 상세", showBack = true)

        storeId = intent.getIntExtra(Extras.STORE_ID, -1)
        itemId = intent.getIntExtra(Extras.MENU_ITEM_ID, -1)
        if (storeId < 0 || itemId < 0) {
            Toast.makeText(this, "메뉴 정보를 불러올 수 없습니다.", Toast.LENGTH_SHORT).show()
            finish(); return
        }

        findViewById<Button>(R.id.editButton).setOnClickListener {
            startActivity(Intent(this, MenuItemFormActivity::class.java).also {
                it.putExtra(Extras.STORE_ID, storeId)
                it.putExtra(Extras.MENU_ITEM_ID, itemId)
            })
        }
        findViewById<Button>(R.id.deleteButton).setOnClickListener {
            lifecycleScope.launch { confirmDelete() }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val item = findItem()
            if (item == null) { finish(); return@launch }
            bind(item)
        }
    }

    private suspend fun findItem(): MenuItem? =
        OwnerDataStore.getMenuItemsForStore(storeId).firstOrNull { it.item_id == itemId }

    private fun bind(item: MenuItem) {
        findViewById<TextView>(R.id.detailName).text = item.name
        findViewById<TextView>(R.id.detailPrice).text = "₩${won.format(item.price)}"
        findViewById<TextView>(R.id.detailDesc).text =
            item.description?.takeIf { it.isNotBlank() } ?: "—"
        findViewById<TextView>(R.id.detailAllergy).text =
            item.allergy_info?.takeIf { it.isNotBlank() } ?: "—"
    }

    private suspend fun confirmDelete() {
        val item = findItem() ?: return
        AlertDialog.Builder(this)
            .setTitle("메뉴 삭제")
            .setMessage("'${item.name}' 메뉴를 삭제하시겠습니까?")
            .setNegativeButton("취소", null)
            .setPositiveButton("삭제") { _, _ ->
                lifecycleScope.launch {
                    try {
                        OwnerDataStore.deleteMenuItem(itemId)
                        Toast.makeText(this@MenuItemDetailActivity, "삭제되었습니다.", Toast.LENGTH_SHORT).show()
                        finish()
                    } catch (e: Exception) {
                        Toast.makeText(this@MenuItemDetailActivity, "삭제 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }
}
