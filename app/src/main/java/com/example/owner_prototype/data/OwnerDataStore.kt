package com.example.owner_prototype.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object OwnerDataStore {

    private val db get() = SupabaseClientProvider.client

    var currentOwner: Owner? = null
        private set

    fun isLoggedIn() = currentOwner != null

    // ── Auth ────────────────────────────────────────────────

    suspend fun tryRestoreSession(): Boolean {
        if (currentOwner != null) return true
        return try {
            db.auth.awaitInitialization()
            val userId = db.auth.currentUserOrNull()?.id ?: return false
            currentOwner = db.from("owner").select {
                filter { eq("auth_id", userId) }
            }.decodeSingle<Owner>()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun signUp(email: String, password: String, name: String) {
        require(email.isNotBlank()) { "이메일을 입력하세요." }
        require(password.length >= 4) { "비밀번호는 4자 이상이어야 합니다." }
        require(name.isNotBlank()) { "이름을 입력하세요." }

        try {
            db.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
        } catch (e: Exception) {
            throw IllegalArgumentException("[signUp 오류] ${e::class.simpleName}: ${e.message}")
        }

        val authId = db.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("회원가입 후 사용자 정보를 가져올 수 없습니다.")

        currentOwner = db.from("owner").insert(buildJsonObject {
            put("auth_id", authId)
            put("name", name)
        }) {
            select()
        }.decodeSingle<Owner>()
    }

    suspend fun signIn(email: String, password: String) {
        try {
            db.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        } catch (e: Exception) {
            throw IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.")
        }

        val authId = db.auth.currentUserOrNull()?.id
            ?: throw IllegalArgumentException("로그인 처리 중 오류가 발생했습니다.")

        currentOwner = db.from("owner").select {
            filter { eq("auth_id", authId) }
        }.decodeList<Owner>().firstOrNull()
            ?: throw IllegalArgumentException("owner 테이블에 사용자 정보가 없습니다. RLS 정책 또는 회원가입 INSERT를 확인하세요.")
    }

    suspend fun signOut() {
        db.auth.signOut()
        currentOwner = null
    }

    // ── Store ───────────────────────────────────────────────

    suspend fun insertStore(store: Store): Store {
        return db.from("store").insert(store) {
            select()
        }.decodeSingle<StoreRow>().toStore()
    }

    suspend fun getMyStores(): List<Store> {
        val ownerId = currentOwner?.owner_id ?: return emptyList()
        return db.from("store").select {
            filter { eq("owner_id", ownerId) }
        }.decodeList<StoreRow>().map { it.toStore() }
    }

    suspend fun getStoreById(storeId: Int): Store? {
        return runCatching {
            db.from("store").select {
                filter { eq("store_id", storeId) }
            }.decodeSingle<StoreRow>().toStore()
        }.getOrNull()
    }

    suspend fun updateStore(store: Store) {
        val id = requireNotNull(store.store_id) { "store_id가 필요합니다." }
        db.from("store").update(store) {
            filter { eq("store_id", id) }
        }
    }

    // ── StoreInfo (store 테이블 접근성 컬럼 사용) ──────────────

    suspend fun getStoreInfo(storeId: Int): StoreInfo? {
        return runCatching {
            db.from("store").select {
                filter { eq("store_id", storeId) }
            }.decodeSingle<StoreRow>().toStoreInfo()
        }.getOrNull()
    }

    suspend fun upsertStoreInfo(info: StoreInfo) {
        db.from("store").update(
            StoreInfoPatch(
                entrance_desc = info.entrance_desc,
                restroom_desc = info.restroom_desc,
                kiosk_yesno = info.kiosk_yesno,
                kiosk_desc = info.kiosk_desc,
                counter_desc = info.counter_desc,
                table_desc = info.table_desc,
                landmark_desc = info.landmark_desc,
                extra_desc = info.extra_desc
            )
        ) {
            filter { eq("store_id", info.store_id) }
        }
    }

    // ── MenuCategory ────────────────────────────────────────

    suspend fun insertMenuCategory(category: MenuCategory): MenuCategory {
        return db.from("menucategory").insert(category) { select() }.decodeSingle()
    }

    suspend fun getMenuCategories(storeId: Int): List<MenuCategory> {
        return db.from("menucategory").select {
            filter { eq("store_id", storeId) }
        }.decodeList()
    }

    suspend fun ensureDefaultCategory(storeId: Int): MenuCategory {
        val existing = runCatching {
            db.from("menucategory").select {
                filter { eq("store_id", storeId) }
            }.decodeList<MenuCategory>().firstOrNull()
        }.getOrNull()
        if (existing != null) return existing
        return insertMenuCategory(MenuCategory(store_id = storeId, name = "기본", sort_order = 0))
    }

    // ── MenuItem ────────────────────────────────────────────

    suspend fun insertMenuItem(item: MenuItem): MenuItem {
        return db.from("menuitem").insert(item) { select() }.decodeSingle()
    }

    suspend fun getMenuItems(categoryId: Int): List<MenuItem> {
        return db.from("menuitem").select {
            filter { eq("category_id", categoryId) }
        }.decodeList<MenuItem>().sortedBy { it.sort_order }
    }

    suspend fun getMenuItemsForStore(storeId: Int): List<MenuItem> {
        val catIds = getMenuCategories(storeId).mapNotNull { it.category_id }.toSet()
        if (catIds.isEmpty()) return emptyList()
        return catIds.flatMap { getMenuItems(it) }
    }

    suspend fun updateMenuItem(item: MenuItem) {
        val id = requireNotNull(item.item_id) { "item_id가 필요합니다." }
        db.from("menuitem").update(item) {
            filter { eq("item_id", id) }
        }
    }

    suspend fun deleteMenuItem(itemId: Int) {
        db.from("menuitem").delete {
            filter { eq("item_id", itemId) }
        }
    }
}
