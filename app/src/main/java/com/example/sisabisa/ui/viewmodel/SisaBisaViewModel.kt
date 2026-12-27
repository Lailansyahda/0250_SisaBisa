package com.example.sisabisa.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sisabisa.data.api.IngredientRequest
import com.example.sisabisa.data.api.ShoppingRequest
import com.example.sisabisa.data.model.Ingredient
import com.example.sisabisa.data.model.Recipe
import com.example.sisabisa.data.model.ShoppingItem
import com.example.sisabisa.data.model.UserResponse
import com.example.sisabisa.data.repository.AuthRepository
import com.example.sisabisa.data.repository.DummyRepository
import com.example.sisabisa.data.repository.IngredientRepository
import com.example.sisabisa.data.repository.ShoppingRepository
import kotlinx.coroutines.launch

class SisaBisaViewModel(
    private val repository: DummyRepository = DummyRepository()
) : ViewModel() {

    // Repository
    private val authRepository = AuthRepository()
    private val ingredientRepository = IngredientRepository()
    private val shoppingRepository = ShoppingRepository()

    // Status autentikasi
    var isLoggedIn by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var authMessage by mutableStateOf("")
        private set

    var currentUser by mutableStateOf<UserResponse?>(null)
        private set

    var accessToken by mutableStateOf<String?>(null)
        private set

    var refreshToken by mutableStateOf<String?>(null)
        private set

    // Status fitur bahan makanan
    var isIngredientLoading by mutableStateOf(false)
        private set

    var ingredientMessage by mutableStateOf("")
        private set

    fun clearIngredientMessage() {
        ingredientMessage = ""
    }

    // Data bahan makanan
    val ingredients = mutableStateListOf<Ingredient>().apply {
        addAll(repository.initialIngredients())
    }

    // Data resep
    val recipes = repository.initialRecipes()

    // Data daftar belanja dimuat dari backend setelah pengguna login.
    val shoppingItems = mutableStateListOf<ShoppingItem>()

    // Status daftar belanja
    var isShoppingLoading by mutableStateOf(false)
        private set

    var shoppingMessage by mutableStateOf("")
        private set

    fun clearShoppingMessage() {
        shoppingMessage = ""
    }

    // Data resep favorit
    val favoriteRecipeIds = mutableStateListOf<Int>()

    // Catatan pribadi berdasarkan ID resep
    val personalNotes = mutableStateMapOf<Int, String>()

    var selectedRecipeId by mutableStateOf<Int?>(null)
        private set

    // ==========================================
    // FITUR BAHAN MAKANAN - BACKEND API
    // ==========================================

    fun loadIngredients() {
        val token = accessToken ?: return

        viewModelScope.launch {
            isIngredientLoading = true
            ingredientMessage = ""

            try {
                val response = ingredientRepository.getIngredients(token)

                if (response.isSuccessful && response.body() != null) {
                    ingredients.clear()
                    ingredients.addAll(response.body()!!.data)
                    ingredientMessage = ""
                } else {
                    ingredientMessage = "Gagal mengambil data bahan."
                }
            } catch (e: Exception) {
                ingredientMessage =
                    "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                isIngredientLoading = false
            }
        }
    }

    fun addIngredient(
        name: String,
        quantity: Double,
        unit: String,
        expiryDate: String
    ) {
        val token = accessToken ?: run {
            ingredientMessage = "Silakan login terlebih dahulu."
            return
        }

        if (name.isBlank() || quantity < 0 || unit.isBlank()) {
            ingredientMessage = "Data bahan belum valid."
            return
        }

        val request = IngredientRequest(
            category = "Lainnya",
            name = name.trim(),
            defaultUnit = unit.trim(),
            photoPath = null,
            quantity = quantity,
            unit = unit.trim(),
            receivedDate = null,
            expiryDate = expiryDate.takeIf { it.isNotBlank() }
        )

        viewModelScope.launch {
            isIngredientLoading = true
            ingredientMessage = ""

            try {
                val response =
                    ingredientRepository.createIngredient(token, request)

                if (response.isSuccessful && response.body() != null) {
                    ingredients.add(response.body()!!.data)
                    ingredientMessage = "Bahan berhasil ditambahkan."
                } else {
                    ingredientMessage = "Gagal menambahkan bahan."
                }
            } catch (e: Exception) {
                ingredientMessage =
                    "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                isIngredientLoading = false
            }
        }
    }

    fun updateIngredient(
        item: Ingredient,
        name: String,
        quantity: Double,
        unit: String,
        expiryDate: String
    ) {
        val token = accessToken ?: run {
            ingredientMessage = "Silakan login terlebih dahulu."
            return
        }

        if (name.isBlank() || quantity < 0 || unit.isBlank()) {
            ingredientMessage = "Data bahan belum valid."
            return
        }

        val request = IngredientRequest(
            category = item.category,
            name = name.trim(),
            defaultUnit = item.defaultUnit ?: unit.trim(),
            photoPath = item.photoPath,
            quantity = quantity,
            unit = unit.trim(),
            receivedDate = item.receivedDate,
            expiryDate = expiryDate.takeIf { it.isNotBlank() }
        )

        viewModelScope.launch {
            isIngredientLoading = true
            ingredientMessage = ""

            try {
                val response = ingredientRepository.updateIngredient(
                    token,
                    item.id,
                    request
                )

                if (response.isSuccessful && response.body() != null) {
                    val updatedIngredient = response.body()!!.data

                    val index = ingredients.indexOfFirst {
                        it.id == item.id
                    }

                    if (index >= 0) {
                        ingredients[index] = updatedIngredient
                    }

                    ingredientMessage = "Bahan berhasil diperbarui."

                    // Memuat ulang daftar belanja karena backend
                    // dapat membuat item otomatis saat stok menjadi 0.
                    loadShoppingItems()
                } else {
                    ingredientMessage = "Gagal memperbarui bahan."
                }
            } catch (e: Exception) {
                ingredientMessage =
                    "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                isIngredientLoading = false
            }
        }
    }

    fun deleteIngredient(id: Int) {
        val token = accessToken ?: run {
            ingredientMessage = "Silakan login terlebih dahulu."
            return
        }

        viewModelScope.launch {
            isIngredientLoading = true
            ingredientMessage = ""

            try {
                val response =
                    ingredientRepository.deleteIngredient(token, id)

                if (response.isSuccessful) {
                    ingredients.removeAll { it.id == id }
                    ingredientMessage = "Bahan berhasil dihapus."
                } else {
                    ingredientMessage = "Gagal menghapus bahan."
                }
            } catch (e: Exception) {
                ingredientMessage =
                    "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                isIngredientLoading = false
            }
        }
    }

    // ==========================================
    // FITUR DAFTAR BELANJA - BACKEND API
    // ==========================================

    // Mengambil daftar belanja dari backend
    fun loadShoppingItems() {
        val token = accessToken ?: return

        viewModelScope.launch {
            isShoppingLoading = true
            shoppingMessage = ""

            try {
                val response =
                    shoppingRepository.getShoppingItems(token)

                if (response.isSuccessful && response.body() != null) {
                    shoppingItems.clear()
                    shoppingItems.addAll(response.body()!!.data)
                    shoppingMessage = ""
                } else {
                    shoppingMessage = "Gagal mengambil daftar belanja."
                }
            } catch (e: Exception) {
                shoppingMessage =
                    "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                isShoppingLoading = false
            }
        }
    }

    // Menambahkan item belanja manual
    fun addShoppingItem(
        name: String,
        quantity: Double,
        unit: String
    ) {
        val token = accessToken ?: run {
            shoppingMessage = "Silakan login terlebih dahulu."
            return
        }

        if (name.isBlank() || quantity <= 0 || unit.isBlank()) {
            shoppingMessage = "Data belanja belum valid."
            return
        }

        val request = ShoppingRequest(
            name = name.trim(),
            quantity = quantity,
            unit = unit.trim()
        )

        viewModelScope.launch {
            isShoppingLoading = true
            shoppingMessage = ""

            try {
                val response =
                    shoppingRepository.createShoppingItem(token, request)

                if (response.isSuccessful && response.body() != null) {
                    shoppingItems.add(response.body()!!.data)
                    shoppingMessage = "Item belanja berhasil ditambahkan."
                } else {
                    shoppingMessage = "Gagal menambahkan item belanja."
                }
            } catch (e: Exception) {
                shoppingMessage =
                    "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                isShoppingLoading = false
            }
        }
    }

    // Mengubah item belanja
    fun updateShoppingItem(
        item: ShoppingItem,
        name: String,
        quantity: Double,
        unit: String
    ) {
        val token = accessToken ?: run {
            shoppingMessage = "Silakan login terlebih dahulu."
            return
        }

        if (name.isBlank() || quantity <= 0 || unit.isBlank()) {
            shoppingMessage = "Data belanja belum valid."
            return
        }

        val request = ShoppingRequest(
            name = name.trim(),
            quantity = quantity,
            unit = unit.trim()
        )

        viewModelScope.launch {
            isShoppingLoading = true
            shoppingMessage = ""

            try {
                val response = shoppingRepository.updateShoppingItem(
                    token,
                    item.id,
                    request
                )

                if (response.isSuccessful && response.body() != null) {
                    val updatedItem = response.body()!!.data

                    val index = shoppingItems.indexOfFirst {
                        it.id == item.id
                    }

                    if (index >= 0) {
                        shoppingItems[index] = updatedItem
                    }

                    shoppingMessage = "Item belanja berhasil diperbarui."
                } else {
                    shoppingMessage = "Gagal memperbarui item belanja."
                }
            } catch (e: Exception) {
                shoppingMessage =
                    "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                isShoppingLoading = false
            }
        }
    }

    // Menghapus item belanja dari backend
    fun deleteShoppingItem(id: Int) {
        val token = accessToken ?: run {
            shoppingMessage = "Silakan login terlebih dahulu."
            return
        }

        viewModelScope.launch {
            isShoppingLoading = true
            shoppingMessage = ""

            try {
                val response =
                    shoppingRepository.deleteShoppingItem(token, id)

                if (response.isSuccessful) {
                    shoppingItems.removeAll { it.id == id }
                    shoppingMessage = "Item belanja berhasil dihapus."
                } else {
                    shoppingMessage = "Gagal menghapus item belanja."
                }
            } catch (e: Exception) {
                shoppingMessage =
                    "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                isShoppingLoading = false
            }
        }
    }

    // Menandai item sudah dibeli
    // Untuk sekarang, tindakan ini menghapus item dari daftar aktif.
    fun markPurchased(id: Int) {
        deleteShoppingItem(id)
    }

    // ==========================================
    // FITUR RESEP FAVORIT
    // ==========================================

    fun toggleFavorite(recipeId: Int) {
        if (favoriteRecipeIds.contains(recipeId)) {
            favoriteRecipeIds.remove(recipeId)
            personalNotes.remove(recipeId)
        } else {
            favoriteRecipeIds.add(recipeId)
        }
    }

    fun personalNoteFor(recipeId: Int): String {
        return personalNotes[recipeId].orEmpty()
    }

    fun updatePersonalNote(recipeId: Int, note: String) {
        if (recipeId !in favoriteRecipeIds) return

        if (note.isBlank()) {
            personalNotes.remove(recipeId)
        } else {
            personalNotes[recipeId] = note.trim()
        }
    }

    fun selectRecipe(id: Int) {
        selectedRecipeId = id
    }

    fun recipeById(id: Int): Recipe? {
        return recipes.firstOrNull { it.id == id }
    }

    // ==========================================
    // FITUR AUTENTIKASI
    // ==========================================

    fun register(
        name: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (
            name.isBlank() ||
            email.isBlank() ||
            password.isBlank()
        ) {
            authMessage = "Semua data wajib diisi."
            return
        }

        viewModelScope.launch {
            isLoading = true
            authMessage = ""

            try {
                val response = authRepository.register(
                    name.trim(),
                    email.trim(),
                    password
                )

                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!

                    currentUser = result.user
                    accessToken = result.accessToken
                    refreshToken = result.refreshToken
                    isLoggedIn = true
                    authMessage = result.message

                    loadIngredients()
                    loadShoppingItems()
                    onSuccess()
                } else {
                    authMessage =
                        "Registrasi gagal. Periksa kembali data kamu."
                }
            } catch (e: Exception) {
                authMessage = "Tidak dapat terhubung ke server."
            } finally {
                isLoading = false
            }
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (email.isBlank() || password.isBlank()) {
            authMessage = "Email dan password wajib diisi."
            return
        }

        viewModelScope.launch {
            isLoading = true
            authMessage = ""

            try {
                val response = authRepository.login(
                    email.trim(),
                    password
                )

                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!

                    currentUser = result.user
                    accessToken = result.accessToken
                    refreshToken = result.refreshToken
                    isLoggedIn = true
                    authMessage = result.message

                    loadIngredients()
                    loadShoppingItems()
                    onSuccess()
                } else {
                    authMessage = "Email atau password salah."
                }
            } catch (e: Exception) {
                authMessage = "Tidak dapat terhubung ke server."
            } finally {
                isLoading = false
            }
        }
    }
}