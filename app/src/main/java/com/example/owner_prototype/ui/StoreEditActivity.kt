package com.example.owner_prototype.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import com.example.owner_prototype.data.Store
import kotlinx.coroutines.launch

class StoreEditActivity : BaseActivity() {

    private val categories = listOf("한식", "분식", "중식", "일식", "카페", "기타")
    private var selectedCategory: String = categories.first()
    private val chips = mutableListOf<TextView>()

    private var storeId: Int = -1
    private var selectedAddress: String? = null
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    private val addressLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            selectedAddress = data.getStringExtra(KakaoAddressWebViewActivity.EXTRA_ADDRESS)
            selectedLatitude = data.getDoubleExtra(KakaoAddressWebViewActivity.EXTRA_LATITUDE, 0.0)
            selectedLongitude = data.getDoubleExtra(KakaoAddressWebViewActivity.EXTRA_LONGITUDE, 0.0)
            findViewById<TextView>(R.id.addressInput).text = selectedAddress
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_register)
        setupTopBar("가게 정보 수정", showBack = true)

        storeId = intent.getIntExtra(Extras.STORE_ID, -1)

        buildCategoryChips()

        findViewById<EditText>(R.id.phoneInput).addTextChangedListener(
            PhoneTextWatcher(findViewById(R.id.phoneInput))
        )
        findViewById<Button>(R.id.addressSearchButton).setOnClickListener {
            addressLauncher.launch(Intent(this, KakaoAddressWebViewActivity::class.java))
        }
        findViewById<Button>(R.id.saveButton).setOnClickListener { saveStore() }

        lifecycleScope.launch { loadStore() }
    }

    private suspend fun loadStore() {
        val store = OwnerDataStore.getStoreById(storeId) ?: run {
            Toast.makeText(this, "가게를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        findViewById<EditText>(R.id.storeNameInput).setText(store.store_name)
        findViewById<EditText>(R.id.phoneInput).setText(store.phone ?: "")
        findViewById<EditText>(R.id.hoursInput).setText(store.business_hours ?: "")

        selectedAddress = store.address
        selectedLatitude = store.latitude
        selectedLongitude = store.longitude
        findViewById<TextView>(R.id.addressInput).text = store.address

        selectedCategory = store.category
        refreshChips()
    }

    private fun saveStore() {
        val name = findViewById<EditText>(R.id.storeNameInput).text.toString().trim()
        val phone = findViewById<EditText>(R.id.phoneInput).text.toString().filter { it.isDigit() }.ifBlank { null }
        val hours = findViewById<EditText>(R.id.hoursInput).text.toString().trim().ifBlank { null }

        if (name.isBlank()) {
            Toast.makeText(this, "상호명을 입력하세요.", Toast.LENGTH_SHORT).show(); return
        }
        val address = selectedAddress ?: run {
            Toast.makeText(this, "주소를 검색해주세요.", Toast.LENGTH_SHORT).show(); return
        }

        lifecycleScope.launch {
            try {
                OwnerDataStore.updateStore(
                    Store(
                        store_id = storeId,
                        owner_id = OwnerDataStore.currentOwner!!.owner_id!!,
                        store_name = name,
                        category = selectedCategory,
                        address = address,
                        phone = phone,
                        business_hours = hours,
                        latitude = selectedLatitude,
                        longitude = selectedLongitude
                    )
                )
                Toast.makeText(this@StoreEditActivity, "수정되었습니다.", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@StoreEditActivity, "수정 실패: ${e.message}", Toast.LENGTH_SHORT).show()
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
