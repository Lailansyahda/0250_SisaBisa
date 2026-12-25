package com.example.sisabisa.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sisabisa.data.api.IngredientRequest
import com.example.sisabisa.data.model.Ingredient
import com.example.sisabisa.data.model.Recipe
import com.example.sisabisa.data.model.ShoppingItem
import com.example.sisabisa.data.model.UserResponse
import com.example.sisabisa.data.repository.AuthRepository
import com.example.sisabisa.data.repository.DummyRepository
import com.example.sisabisa.data.repository.IngredientRepository
import kotlinx.coroutines.launch

class SisaBisaViewModel(
    private val repository: DummyRepository = DummyRepository()
) : ViewModel() {

    // Repository
    private val authRepository = AuthRepository()
    private val ingredientRepository = IngredientRepository()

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

    // Mengosongkan pesan setelah ditampilkan sebagai notifikasi.
    fun clearIngredientMessage() {
        ingredientMessage = ""
    }

    // Data bahan makanan
    val ingredients = mutableStateListOf<Ingredient>().apply {
        addAll(repository.initialIngredients())
    }

    // Data resep
    val recipes = repository.initialRecipes()

    // Data daftar belanja
    val shoppingItems = mutableStateListOf<ShoppingItem>().apply {
        addAll(repository.initialShoppingItems())
    }

    // Data resep favorit
    val favoriteRecipeIds = mutableStateListOf<Int>()

    // Catatan pribadi berdasarkan ID resep
    val personalNotes = mutableStateMapOf<Int, String>()

    var selectedRecipeId by mutableStateOf<Int?>(null)
        private set

    private var nextIngredientId =
        (ingredients.maxOfOrNull { it.id } ?: 0) + 1

    private var nextShoppingId =
        (shoppingItems.maxOfOrNull { it.id } ?: 0) + 1

    // ==========================================
    // FITUR BAHAN MAKANAN - BACKEND API
    // ==========================================

    // Mengambil data bahan dari backend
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

                    nextIngredientId =
                        (ingredients.maxOfOrNull { it.id } ?: 0) + 1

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

    // Menambahkan bahan makanan ke backend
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

        if (
            name.isBlank() ||
            quantity < 0 ||
            unit.isBlank()
        ) {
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
                val response = ingredientRepository.createIngredient(
                    token,
                    request
                )

                if (response.isSuccessful && response.body() != null) {
                    ingredients.add(response.body()!!.data)

                    nextIngredientId =
                        (ingredients.maxOfOrNull { it.id } ?: 0) + 1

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

    // Mengubah bahan makanan di backend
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

        if (
            name.isBlank() ||
            quantity < 0 ||
            unit.isBlank()
        ) {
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

    // Menghapus bahan makanan dari backend
    fun deleteIngredient(id: Int) {
        val token = accessToken ?: run {
            ingredientMessage = "Silakan login terlebih dahulu."
            return
        }

        viewModelScope.launch {
            isIngredientLoading = true
            ingredientMessage = ""

            try {
                val response = ingredientRepository.deleteIngredient(
                    token,
                    id
                )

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
    // FITUR DAFTAR BELANJA - DUMMY
    // ==========================================

    // Menambahkan item belanja
    fun addShoppingItem(
        name: String,
        quantity: Double,
        unit: String
    ) {
        if (
            name.isNotBlank() &&
            quantity >= 0 &&
            unit.isNotBlank()
        ) {
            shoppingItems.add(
                ShoppingItem(
                    nextShoppingId++,
                    name.trim(),
                    quantity,
                    unit
                )
            )
        }
    }

    // Mengubah item belanja
    fun updateShoppingItem(
        item: ShoppingItem,
        name: String,
        quantity: Double,
        unit: String
    ) {
        val index = shoppingItems.indexOfFirst {
            it.id == item.id
        }

        if (
            index >= 0 &&
            name.isNotBlank() &&
            quantity >= 0 &&
            unit.isNotBlank()
        ) {
            shoppingItems[index] = item.copy(
                name = name.trim(),
                quantity = quantity,
                unit = unit.trim()
            )
        }
    }

    // Menghapus item belanja
    fun deleteShoppingItem(id: Int) {
        shoppingItems.removeAll { it.id == id }
    }

    // Menandai item sudah dibeli
    fun markPurchased(id: Int) {
        deleteShoppingItem(id)
    }

    // ==========================================
    // FITUR RESEP FAVORIT
    // ==========================================

    // Menambahkan atau menghapus resep favorit
    fun toggleFavorite(recipeId: Int) {
        if (favoriteRecipeIds.contains(recipeId)) {
            favoriteRecipeIds.remove(recipeId)
            personalNotes.remove(recipeId)
        } else {
            favoriteRecipeIds.add(recipeId)
        }
    }

    // Mengambil catatan pribadi resep
    fun personalNoteFor(recipeId: Int): String {
        return personalNotes[recipeId].orEmpty()
    }

    // Mengubah catatan pribadi resep
    fun updatePersonalNote(recipeId: Int, note: String) {
        if (recipeId !in favoriteRecipeIds) return

        if (note.isBlank()) {
            personalNotes.remove(recipeId)
        } else {
            personalNotes[recipeId] = note.trim()
        }
    }

    // Memilih resep
    fun selectRecipe(id: Int) {
        selectedRecipeId = id
    }

    // Mengambil resep berdasarkan ID
    fun recipeById(id: Int): Recipe? {
        return recipes.firstOrNull { it.id == id }
    }

    // ==========================================
    // FITUR AUTENTIKASI
    // ==========================================

    // Registrasi akun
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

    // Login akun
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
