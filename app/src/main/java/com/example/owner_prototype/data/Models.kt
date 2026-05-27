package com.example.owner_prototype.data

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Owner(
    @EncodeDefault(EncodeDefault.Mode.NEVER) val owner_id: Int? = null,
    val auth_id: String,
    val name: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val created_at: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Store(
    @EncodeDefault(EncodeDefault.Mode.NEVER) val store_id: Int? = null,
    val owner_id: Int,
    val store_name: String,
    val category: String,
    val address: String,
    val phone: String? = null,
    val business_hours: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val created_at: String? = null
)

// UI에서 그대로 사용하는 접근성 정보 클래스 (DB에선 store 테이블에 통합)
data class StoreInfo(
    val store_id: Int,
    val entrance_desc: String? = null,
    val restroom_desc: String? = null,
    val kiosk_yesno: Boolean = false,
    val kiosk_desc: String? = null,
    val counter_desc: String? = null,
    val table_desc: String? = null,
    val landmark_desc: String? = null,
    val extra_desc: String? = null
)

// store 테이블 전체 행 (접근성 컬럼 포함) — DB 읽기 전용
@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class StoreRow(
    @EncodeDefault(EncodeDefault.Mode.NEVER) val store_id: Int? = null,
    val owner_id: Int,
    val store_name: String,
    val category: String,
    val address: String,
    val phone: String? = null,
    val business_hours: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val created_at: String? = null,
    val entrance_desc: String? = null,
    val restroom_desc: String? = null,
    val kiosk_yesno: Boolean? = null,
    val kiosk_desc: String? = null,
    val counter_desc: String? = null,
    val table_desc: String? = null,
    val landmark_desc: String? = null,
    val extra_desc: String? = null
) {
    fun toStore() = Store(
        store_id, owner_id, store_name, category, address,
        phone, business_hours, latitude, longitude, created_at
    )

    // 접근성 정보가 한 번도 저장된 적 없으면 null 반환
    fun toStoreInfo(): StoreInfo? {
        val anyFilled = listOf(entrance_desc, restroom_desc, kiosk_desc, counter_desc, table_desc, landmark_desc, extra_desc)
            .any { !it.isNullOrBlank() } || kiosk_yesno != null
        if (!anyFilled) return null
        return StoreInfo(
            store_id = store_id ?: -1,
            entrance_desc = entrance_desc,
            restroom_desc = restroom_desc,
            kiosk_yesno = kiosk_yesno ?: false,
            kiosk_desc = kiosk_desc,
            counter_desc = counter_desc,
            table_desc = table_desc,
            landmark_desc = landmark_desc,
            extra_desc = extra_desc
        )
    }
}

// store 테이블의 접근성 컬럼만 UPDATE할 때 사용
@Serializable
internal data class StoreInfoPatch(
    val entrance_desc: String? = null,
    val restroom_desc: String? = null,
    val kiosk_yesno: Boolean = false,
    val kiosk_desc: String? = null,
    val counter_desc: String? = null,
    val table_desc: String? = null,
    val landmark_desc: String? = null,
    val extra_desc: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class MenuCategory(
    @EncodeDefault(EncodeDefault.Mode.NEVER) val category_id: Int? = null,
    val store_id: Int,
    val name: String,
    val sort_order: Int = 0
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class MenuItem(
    @EncodeDefault(EncodeDefault.Mode.NEVER) val item_id: Int? = null,
    val category_id: Int,
    val name: String,
    val price: Int,
    val description: String? = null,
    val allergy_info: String? = null,
    val sort_order: Int = 0
)
