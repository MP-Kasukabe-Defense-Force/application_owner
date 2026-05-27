package com.example.owner_prototype.ui

import android.content.Context
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import com.example.owner_prototype.data.Store
import kotlinx.coroutines.launch

class StoreRegisterActivity : BaseActivity() {

    private val categories = listOf("한식", "분식", "중식", "일식", "기타")
    private var selectedCategory: String = categories.first()
    private val chips = mutableListOf<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_register)
        setupTopBar("가게 등록", showBack = true)

        buildCategoryChips()

        findViewById<Button>(R.id.saveButton).setOnClickListener { saveStore() }
    }

    private fun saveStore() {
        val name = findViewById<EditText>(R.id.storeNameInput).text.toString().trim()
        val address = findViewById<EditText>(R.id.addressInput).text.toString().trim()
        val phone = findViewById<EditText>(R.id.phoneInput).text.toString().trim().ifBlank { null }
        val hours = findViewById<EditText>(R.id.hoursInput).text.toString().trim().ifBlank { null }

        if (name.isBlank()) {
            Toast.makeText(this, "상호명을 입력하세요.", Toast.LENGTH_SHORT).show(); return
        }
        if (address.isBlank()) {
            Toast.makeText(this, "주소를 입력하세요.", Toast.LENGTH_SHORT).show(); return
        }
        val ownerId = OwnerDataStore.currentOwner?.owner_id ?: run {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
            finish(); return
        }

        lifecycleScope.launch {
            try {
                OwnerDataStore.insertStore(
                    Store(
                        owner_id = ownerId,
                        store_name = name,
                        category = selectedCategory,
                        address = address,
                        phone = phone,
                        business_hours = hours
                    )
                )
                Toast.makeText(this@StoreRegisterActivity, "가게가 등록되었습니다.", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@StoreRegisterActivity, "가게 등록 실패: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun buildCategoryChips() {
        val row = findViewById<LinearLayout>(R.id.categoryRow)
        row.removeAllViews()
        chips.clear()
        for ((idx, cat) in categories.withIndex()) {
            val chip = TextView(this).apply {
                text = cat
                setTextColor(resources.getColor(R.color.ink, null))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(14), dp(8), dp(14), dp(8))
                setOnClickListener {
                    selectedCategory = cat
                    refreshChips()
                }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            if (idx > 0) lp.marginStart = dp(8)
            row.addView(chip, lp)
            chips += chip
        }
        refreshChips()
    }

    private fun refreshChips() {
        for ((i, chip) in chips.withIndex()) {
            val on = categories[i] == selectedCategory
            chip.setBackgroundResource(
                if (on) R.drawable.bg_category_chip_on else R.drawable.bg_category_chip_off
            )
        }
    }

    private fun Context.dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()
}
