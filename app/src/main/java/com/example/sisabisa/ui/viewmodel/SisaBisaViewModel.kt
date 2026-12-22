package com.example.sisabisa.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sisabisa.data.model.Ingredient
import com.example.sisabisa.data.model.Recipe
import com.example.sisabisa.data.model.ShoppingItem
import com.example.sisabisa.data.model.UserResponse
import com.example.sisabisa.data.repository.AuthRepository
import com.example.sisabisa.data.repository.DummyRepository
import kotlinx.coroutines.launch

class SisaBisaViewModel(
    private val repository: DummyRepository = DummyRepository()
) : ViewModel() {

    // Repository autentikasi
    private val authRepository = AuthRepository()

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

    // Menambahkan bahan makanan
    fun addIngredient(
        name: String,
        quantity: Double,
        unit: String,
        expiryDate: String
    ) {
        if (name.isBlank() || quantity < 0 || unit.isBlank()) return

        ingredients.add(
            Ingredient(
                nextIngredientId++,
                name.trim(),
                quantity,
                unit.trim(),
                expiryDate
            )
        )
    }

    // Mengubah bahan makanan
    fun updateIngredient(
        item: Ingredient,
        name: String,
        quantity: Double,
        unit: String,
        expiryDate: String
    ) {
        val index = ingredients.indexOfFirst { it.id == item.id }

        if (
            index >= 0 &&
            name.isNotBlank() &&
            quantity >= 0 &&
            unit.isNotBlank()
        ) {
            ingredients[index] = item.copy(
                name = name.trim(),
                quantity = quantity,
                unit = unit.trim(),
                expiryDate = expiryDate
            )
        }
    }

    // Menghapus bahan makanan
    fun deleteIngredient(id: Int) {
        ingredients.removeAll { it.id == id }
    }

    // Menambahkan item belanja
    fun addShoppingItem(
        name: String,
        quantity: Double,
        unit: String
    ) {
        if (name.isNotBlank() && quantity >= 0 && unit.isNotBlank()) {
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
        val index = shoppingItems.indexOfFirst { it.id == item.id }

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


    // Registrasi akun
    fun register(
        name: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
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

                    onSuccess()
                } else {
                    authMessage = "Registrasi gagal. Periksa kembali data kamu."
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
