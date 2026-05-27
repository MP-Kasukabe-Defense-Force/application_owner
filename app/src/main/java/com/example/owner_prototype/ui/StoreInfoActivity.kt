package com.example.owner_prototype.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.owner_prototype.R
import com.example.owner_prototype.data.OwnerDataStore
import com.example.owner_prototype.data.StoreInfo
import kotlinx.coroutines.launch

class StoreInfoActivity : BaseActivity() {

    private var storeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_info)

        storeId = intent.getIntExtra(Extras.STORE_ID, -1)

        lifecycleScope.launch {
            val store = OwnerDataStore.getStoreById(storeId) ?: run {
                Toast.makeText(this@StoreInfoActivity, "가게를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
                finish(); return@launch
            }
            setupTopBar("${store.store_name} · 가게 정보", showBack = true)

            val existing = OwnerDataStore.getStoreInfo(storeId)
            if (existing != null) {
                findViewById<EditText>(R.id.entranceInput).setText(existing.entrance_desc ?: "")
                findViewById<EditText>(R.id.restroomInput).setText(existing.restroom_desc ?: "")
                findViewById<Switch>(R.id.kioskSwitch).isChecked = existing.kiosk_yesno
                findViewById<EditText>(R.id.kioskInput).setText(existing.kiosk_desc ?: "")
                findViewById<EditText>(R.id.counterInput).setText(existing.counter_desc ?: "")
                findViewById<EditText>(R.id.tableInput).setText(existing.table_desc ?: "")
                findViewById<EditText>(R.id.landmarkInput).setText(existing.landmark_desc ?: "")
                findViewById<EditText>(R.id.extraInput).setText(existing.extra_desc ?: "")
            }

            findViewById<Button>(R.id.saveButton).setOnClickListener {
                lifecycleScope.launch {
                    try {
                        val info = StoreInfo(
                            store_id = storeId,
                            entrance_desc = textOrNull(R.id.entranceInput),
                            restroom_desc = textOrNull(R.id.restroomInput),
                            kiosk_yesno = findViewById<Switch>(R.id.kioskSwitch).isChecked,
                            kiosk_desc = textOrNull(R.id.kioskInput),
                            counter_desc = textOrNull(R.id.counterInput),
                            table_desc = textOrNull(R.id.tableInput),
                            landmark_desc = textOrNull(R.id.landmarkInput),
                            extra_desc = textOrNull(R.id.extraInput),
                        )
                        OwnerDataStore.upsertStoreInfo(info)
                        Toast.makeText(this@StoreInfoActivity, "가게 정보가 저장되었습니다.", Toast.LENGTH_SHORT).show()
                        finish()
                    } catch (e: Exception) {
                        Toast.makeText(this@StoreInfoActivity, "저장 실패: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun textOrNull(id: Int): String? =
        findViewById<EditText>(id).text.toString().trim().ifBlank { null }
}
