package com.example.sisabisa.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sisabisa.data.api.FavoriteRecipeRequest
import com.example.sisabisa.data.api.IngredientRequest
import com.example.sisabisa.data.api.RetrofitClient
import com.example.sisabisa.data.api.ShoppingRequest
import com.example.sisabisa.data.model.FavoriteRecipe
import com.example.sisabisa.data.model.Ingredient
import com.example.sisabisa.data.model.Meal
import com.example.sisabisa.data.model.Recipe
import com.example.sisabisa.data.model.ShoppingItem
import com.example.sisabisa.data.model.UserResponse
import com.example.sisabisa.data.repository.AuthRepository
import com.example.sisabisa.data.repository.DummyRepository
import com.example.sisabisa.data.repository.FavoriteRepository
import com.example.sisabisa.data.repository.IngredientRepository
import com.example.sisabisa.data.repository.MealRepository
import com.example.sisabisa.data.repository.ShoppingRepository
import kotlinx.coroutines.launch

class SisaBisaViewModel(
    private val repository: DummyRepository = DummyRepository()
) : ViewModel() {

    // ==========================================
    // REPOSITORY
    // ==========================================

    private val authRepository = AuthRepository()
    private val ingredientRepository = IngredientRepository()
    private val shoppingRepository = ShoppingRepository()

    private val mealRepository = MealRepository(
        RetrofitClient.mealDbApi
    )

    private val favoriteRepository = FavoriteRepository(
        RetrofitClient.favoriteApi
    )

    // ==========================================
    // STATUS AUTENTIKASI
    // ==========================================

    var isLoggedIn by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var authMessage by mutableStateOf("")

    var currentUser by mutableStateOf<UserResponse?>(null)
        private set

    var accessToken by mutableStateOf<String?>(null)
        private set

    var refreshToken by mutableStateOf<String?>(null)
        private set

    // ==========================================
    // DATA BAHAN MAKANAN
    // ==========================================

    var isIngredientLoading by mutableStateOf(false)
        private set

    var ingredientMessage by mutableStateOf("")

    fun clearIngredientMessage() {
        ingredientMessage = ""
    }

    val ingredients = mutableStateListOf<Ingredient>().apply {
        addAll(repository.initialIngredients())
    }

    // ==========================================
    // DATA RESEP LAMA
    // ==========================================

    val recipes = repository.initialRecipes()

    // ==========================================
    // DATA RESEP THEMEALDB
    // ==========================================

    val meals = mutableStateListOf<Meal>()

    var isMealLoading by mutableStateOf(false)
        private set

    var mealMessage by mutableStateOf("")
        private set

    var selectedMeal by mutableStateOf<Meal?>(null)
        private set

    fun loadMeals(keyword: String = "chicken") {
        viewModelScope.launch {
            isMealLoading = true
            mealMessage = ""

            try {
                val result = mealRepository.searchMeals(keyword)

                meals.clear()
                meals.addAll(result)

                if (result.isEmpty()) {
                    mealMessage = "Resep tidak ditemukan."
                }
            } catch (e: Exception) {
                mealMessage = "Gagal mengambil resep: ${e.message}"
            } finally {
                isMealLoading = false
            }
        }
    }

    fun searchMeals(keyword: String) {
        if (keyword.isBlank()) {
            loadMeals()
        } else {
            loadMeals(keyword.trim())
        }
    }

    fun loadMealDetail(mealId: String) {
        viewModelScope.launch {
            isMealLoading = true
            mealMessage = ""
            selectedMeal = null

            try {
                selectedMeal = mealRepository.getMealDetail(mealId)
            } catch (e: Exception) {
                mealMessage = "Gagal mengambil detail resep: ${e.message}"
            } finally {
                isMealLoading = false
            }
        }
    }

    fun clearMealMessage() {
        mealMessage = ""
    }

    // ==========================================
    // DATA DAFTAR BELANJA
    // ==========================================

    val shoppingItems = mutableStateListOf<ShoppingItem>()

    var isShoppingLoading by mutableStateOf(false)
        private set

    var shoppingMessage by mutableStateOf("")

    fun clearShoppingMessage() {
        shoppingMessage = ""
    }

    // ==========================================
    // DATA RESEP FAVORIT - BACKEND API
    // ==========================================

    val favoriteRecipes = mutableStateListOf<FavoriteRecipe>()

    var isFavoriteLoading by mutableStateOf(false)
        private set

    var favoriteMessage by mutableStateOf("")

    fun clearFavoriteMessage() {
        favoriteMessage = ""
    }

    // Mengambil daftar favorit dari backend.
    fun loadFavorites() {
        val token = accessToken ?: return

        viewModelScope.launch {
            isFavoriteLoading = true
            favoriteMessage = ""

            try {
                val result = favoriteRepository.getFavorites(token)

                favoriteRecipes.clear()
                favoriteRecipes.addAll(result)
            } catch (e: Exception) {
                favoriteMessage = "Gagal mengambil favorit: ${e.message}"
            } finally {
                isFavoriteLoading = false
            }
        }
    }

    // Memeriksa apakah resep sudah menjadi favorit.
    fun isFavorite(mealId: String): Boolean {
        return favoriteRecipes.any {
            it.externalRecipeId == mealId
        }
    }

    // Menambah atau menghapus resep favorit.
    fun toggleFavorite(meal: Meal) {
        val token = accessToken

        if (token == null) {
            favoriteMessage = "Silakan login terlebih dahulu."
            return
        }

        viewModelScope.launch {
            favoriteMessage = ""

            try {
                val existing = favoriteRecipes.firstOrNull {
                    it.externalRecipeId == meal.idMeal
                }

                if (existing != null) {
                    favoriteRepository.deleteFavorite(
                        token,
                        existing.id
                    )

                    favoriteRecipes.removeAll {
                        it.externalRecipeId == meal.idMeal
                    }

                    favoriteMessage = "Resep dihapus dari favorit."
                } else {
                    val request = FavoriteRecipeRequest(
                        external_recipe_id = meal.idMeal,
                        recipe_name = meal.strMeal,
                        image_url = meal.strMealThumb,
                        source_url = meal.strSource,
                        personal_note = null
                    )

                    val result = favoriteRepository.addFavorite(
                        token,
                        request
                    )

                    favoriteRecipes.add(result)
                    favoriteMessage = "Resep berhasil disimpan."
                }
            } catch (e: Exception) {
                favoriteMessage = "Operasi favorit gagal: ${e.message}"
            }
        }
    }

    // Memperbarui catatan pribadi resep favorit.
    fun updateFavoriteNote(
        mealId: String,
        note: String
    ) {
        val token = accessToken

        if (token == null) {
            favoriteMessage = "Silakan login terlebih dahulu."
            return
        }

        val favorite = favoriteRecipes.firstOrNull {
            it.externalRecipeId == mealId
        }

        if (favorite == null) {
            favoriteMessage = "Resep belum tersimpan di favorit."
            return
        }

        viewModelScope.launch {
            favoriteMessage = ""

            try {
                val updated = favoriteRepository.updateFavorite(
                    token,
                    favorite.id,
                    note.trim().ifBlank { null }
                )

                val index = favoriteRecipes.indexOfFirst {
                    it.id == favorite.id
                }

                if (index >= 0) {
                    favoriteRecipes[index] = updated
                }

                favoriteMessage = "Catatan berhasil disimpan."
            } catch (e: Exception) {
                favoriteMessage = "Gagal menyimpan catatan: ${e.message}"
            }
        }
    }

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
                    ingredients.removeAll {
                        it.id == id
                    }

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
                    shoppingItems.removeAll {
                        it.id == id
                    }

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

    fun markPurchased(id: Int) {
        deleteShoppingItem(id)
    }

    // ==========================================
    // FITUR RESEP FAVORIT LAMA
    // Dipertahankan agar kode lama tidak rusak.
    // ==========================================

    val favoriteRecipeIds = mutableStateListOf<Int>()

    val personalNotes = mutableStateMapOf<Int, String>()

    var selectedRecipeId by mutableStateOf<Int?>(null)
        private set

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
        return recipes.firstOrNull {
            it.id == id
        }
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
                    loadMeals()
                    loadFavorites()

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
                    loadMeals()
                    loadFavorites()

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
