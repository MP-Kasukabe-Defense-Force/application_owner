package com.example.owner_prototype.data

data class Owner(
    val owner_id: Int? = null,
    val auth_id: String,
    val name: String,
    val created_at: String? = null
)

data class Store(
    val store_id: Int? = null,
    val owner_id: Int,
    val store_name: String,
    val category: String,
    val address: String,
    val phone: String? = null,
    val business_hours: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val created_at: String? = null
)

data class StoreInfo(
    val info_id: Int? = null,
    val store_id: Int,
    val entrance_desc: String? = null,
    val restroom_desc: String? = null,
    val kiosk_yesno: Boolean = false,
    val kiosk_desc: String? = null,
    val counter_desc: String? = null,
    val table_desc: String? = null,
    val extra_desc: String? = null
)

data class MenuCategory(
    val category_id: Int? = null,
    val store_id: Int,
    val name: String,
    val sort_order: Int = 0
)

data class MenuItem(
    val item_id: Int? = null,
    val category_id: Int,
    val name: String,
    val price: Int,
    val description: String? = null,
    val allergy_info: String? = null,
    val sort_order: Int = 0
)
