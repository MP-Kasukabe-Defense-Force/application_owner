package com.example.owner_prototype.data

import java.util.UUID

/**
 * 메모리 기반 데이터 저장소.
 * API_SPEC.md 의 시그니처를 본떠서 만들었기 때문에,
 * 나중에 Supabase Repository 호출로 본문만 교체하면 화면 코드를 그대로 쓸 수 있다.
 */
object OwnerDataStore {

    private data class Credential(val email: String, val password: String, val ownerId: Int)

    private val credentials = mutableListOf<Credential>()
    private val owners = mutableListOf<Owner>()
    private val stores = mutableListOf<Store>()
    private val storeInfos = mutableListOf<StoreInfo>()
    private val menuCategories = mutableListOf<MenuCategory>()
    private val menuItems = mutableListOf<MenuItem>()

    private var ownerSeq = 0
    private var storeSeq = 0
    private var infoSeq = 0
    private var categorySeq = 0
    private var itemSeq = 0

    var currentOwner: Owner? = null
        private set

    // ── Auth ────────────────────────────────────────────────

    fun signUp(email: String, password: String, name: String) {
        require(email.isNotBlank()) { "이메일을 입력하세요." }
        require(password.length >= 4) { "비밀번호는 4자 이상이어야 합니다." }
        require(name.isNotBlank()) { "이름을 입력하세요." }
        require(credentials.none { it.email.equals(email, ignoreCase = true) }) {
            "이미 가입된 이메일입니다."
        }

        val authId = UUID.randomUUID().toString()
        val owner = Owner(
            owner_id = ++ownerSeq,
            auth_id = authId,
            name = name,
            created_at = nowIso()
        )
        owners += owner
        credentials += Credential(email, password, owner.owner_id!!)
        currentOwner = owner
    }

    fun signIn(email: String, password: String) {
        val cred = credentials.firstOrNull {
            it.email.equals(email, ignoreCase = true) && it.password == password
        } ?: throw IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.")
        currentOwner = owners.first { it.owner_id == cred.ownerId }
    }

    fun signOut() {
        currentOwner = null
    }

    fun isLoggedIn(): Boolean = currentOwner != null

    // ── Store ───────────────────────────────────────────────

    fun insertStore(store: Store): Store {
        val saved = store.copy(store_id = ++storeSeq, created_at = nowIso())
        stores += saved
        return saved
    }

    fun getStoresByOwner(ownerId: Int): List<Store> =
        stores.filter { it.owner_id == ownerId }

    /** 현재 로그인한 사장님의 가게 목록. */
    fun getMyStores(): List<Store> {
        val ownerId = currentOwner?.owner_id ?: return emptyList()
        return getStoresByOwner(ownerId)
    }

    fun getStoreById(storeId: Int): Store? =
        stores.firstOrNull { it.store_id == storeId }

    fun updateStore(store: Store) {
        val id = requireNotNull(store.store_id) { "store_id가 필요합니다." }
        val idx = stores.indexOfFirst { it.store_id == id }
        if (idx >= 0) stores[idx] = store
    }

    // ── StoreInfo ───────────────────────────────────────────

    fun insertStoreInfo(info: StoreInfo): StoreInfo {
        val saved = info.copy(info_id = ++infoSeq)
        storeInfos += saved
        return saved
    }

    fun getStoreInfo(storeId: Int): StoreInfo? =
        storeInfos.firstOrNull { it.store_id == storeId }

    fun upsertStoreInfo(info: StoreInfo): StoreInfo {
        val existing = storeInfos.indexOfFirst { it.store_id == info.store_id }
        return if (existing >= 0) {
            val updated = info.copy(info_id = storeInfos[existing].info_id)
            storeInfos[existing] = updated
            updated
        } else {
            insertStoreInfo(info)
        }
    }

    // ── MenuCategory ────────────────────────────────────────

    fun insertMenuCategory(category: MenuCategory): MenuCategory {
        val saved = category.copy(category_id = ++categorySeq)
        menuCategories += saved
        return saved
    }

    fun getMenuCategories(storeId: Int): List<MenuCategory> =
        menuCategories.filter { it.store_id == storeId }.sortedBy { it.sort_order }

    /** 와이어프레임은 카테고리 개념이 없으므로 가게마다 기본 카테고리 1개를 자동 보장. */
    fun ensureDefaultCategory(storeId: Int): MenuCategory {
        val existing = menuCategories.firstOrNull { it.store_id == storeId }
        if (existing != null) return existing
        return insertMenuCategory(
            MenuCategory(store_id = storeId, name = "기본", sort_order = 0)
        )
    }

    // ── MenuItem ────────────────────────────────────────────

    fun insertMenuItem(item: MenuItem): MenuItem {
        val saved = item.copy(item_id = ++itemSeq)
        menuItems += saved
        return saved
    }

    fun getMenuItems(categoryId: Int): List<MenuItem> =
        menuItems.filter { it.category_id == categoryId }.sortedBy { it.sort_order }

    fun getMenuItemsForStore(storeId: Int): List<MenuItem> {
        val catIds = menuCategories.filter { it.store_id == storeId }.mapNotNull { it.category_id }.toSet()
        return menuItems.filter { it.category_id in catIds }
    }

    fun updateMenuItem(item: MenuItem) {
        val id = requireNotNull(item.item_id) { "item_id가 필요합니다." }
        val idx = menuItems.indexOfFirst { it.item_id == id }
        if (idx >= 0) menuItems[idx] = item
    }

    fun deleteMenuItem(itemId: Int) {
        menuItems.removeAll { it.item_id == itemId }
    }

    // ── 유틸 ────────────────────────────────────────────────

    private fun nowIso(): String = java.time.OffsetDateTime.now().toString()
}
