package com.example.owner_prototype.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.MenuCategory
import com.example.owner_prototype.data.MenuItem
import com.example.owner_prototype.data.OwnerDataStore
import kotlinx.coroutines.launch

class MenuItemFormActivity : BaseActivity() {

    private var storeId: Int = -1
    private var editingItemId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_item_form)

        storeId = intent.getIntExtra(Extras.STORE_ID, -1)
        editingItemId = intent.getIntExtra(Extras.MENU_ITEM_ID, -1)

        lifecycleScope.launch {
            val store = OwnerDataStore.getStoreById(storeId) ?: run {
                Toast.makeText(this@MenuItemFormActivity, "가게를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
                finish(); return@launch
            }
            val category = OwnerDataStore.ensureDefaultCategory(store.store_id!!)
            val isEdit = editingItemId > 0
            setupTopBar(if (isEdit) "메뉴 수정" else "메뉴 추가", showBack = true)

            val existing = if (isEdit) {
                OwnerDataStore.getMenuItems(category.category_id!!).firstOrNull { it.item_id == editingItemId }
            } else null

            if (existing != null) {
                findViewById<EditText>(R.id.menuNameInput).setText(existing.name)
                findViewById<EditText>(R.id.menuPriceInput).setText(existing.price.toString())
                findViewById<EditText>(R.id.menuDescInput).setText(existing.description ?: "")
                findViewById<EditText>(R.id.menuAllergyInput).setText(existing.allergy_info ?: "")
            }

            setupSaveButton(category, existing)
        }
    }

    private fun setupSaveButton(category: MenuCategory, existing: MenuItem?) {
        findViewById<Button>(R.id.saveButton).setOnClickListener {
            val name = findViewById<EditText>(R.id.menuNameInput).text.toString().trim()
            val priceText = findViewById<EditText>(R.id.menuPriceInput).text.toString().trim()
            val desc = findViewById<EditText>(R.id.menuDescInput).text.toString().trim().ifBlank { null }
            val allergy = findViewById<EditText>(R.id.menuAllergyInput).text.toString().trim().ifBlank { null }

            if (name.isBlank()) {
                Toast.makeText(this, "메뉴명을 입력하세요.", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            val price = priceText.toIntOrNull()
            if (price == null || price < 0) {
                Toast.makeText(this, "가격은 숫자(원)로 입력하세요.", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    if (existing != null) {
                        OwnerDataStore.updateMenuItem(
                            existing.copy(name = name, price = price, description = desc, allergy_info = allergy)
                        )
                        Toast.makeText(this@MenuItemFormActivity, "메뉴가 수정되었습니다.", Toast.LENGTH_SHORT).show()
                    } else {
                        val nextOrder = OwnerDataStore.getMenuItems(category.category_id!!).size
                        OwnerDataStore.insertMenuItem(
                            MenuItem(
                                category_id = category.category_id,
                                name = name,
                                price = price,
                                description = desc,
                                allergy_info = allergy,
                                sort_order = nextOrder
                            )
                        )
                        Toast.makeText(this@MenuItemFormActivity, "메뉴가 추가되었습니다.", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                } catch (e: Exception) {
                    Toast.makeText(this@MenuItemFormActivity, "저장 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
