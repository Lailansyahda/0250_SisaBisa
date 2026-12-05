package com.example.sisabisa.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.sisabisa.data.model.Ingredient
import com.example.sisabisa.data.model.Recipe
import com.example.sisabisa.data.model.ShoppingItem
import com.example.sisabisa.data.repository.DummyRepository

class SisaBisaViewModel(
    private val repository: DummyRepository = DummyRepository()
) : ViewModel() {

    val ingredients = mutableStateListOf<Ingredient>().apply {
        addAll(repository.initialIngredients())
    }

    val recipes = repository.initialRecipes()

    val shoppingItems = mutableStateListOf<ShoppingItem>().apply {
        addAll(repository.initialShoppingItems())
    }

    val favoriteRecipeIds = mutableStateListOf<Int>()

    // Catatan pribadi disimpan berdasarkan ID resep favorit.
    val personalNotes = mutableStateMapOf<Int, String>()

    var selectedRecipeId by mutableStateOf<Int?>(null)
        private set

    private var nextIngredientId =
        (ingredients.maxOfOrNull { it.id } ?: 0) + 1

    private var nextShoppingId =
        (shoppingItems.maxOfOrNull { it.id } ?: 0) + 1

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

    fun updateIngredient(
        item: Ingredient,
        name: String,
        quantity: Double,
        unit: String,
        expiryDate: String
    ) {
        val index = ingredients.indexOfFirst { it.id == item.id }

        if (index >= 0 && name.isNotBlank() &&
            quantity >= 0 && unit.isNotBlank()
        ) {
            ingredients[index] = item.copy(
                name = name.trim(),
                quantity = quantity,
                unit = unit.trim(),
                expiryDate = expiryDate
            )
        }
    }

    fun deleteIngredient(id: Int) {
        ingredients.removeAll { it.id == id }
    }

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

    fun updateShoppingItem(
        item: ShoppingItem,
        name: String,
        quantity: Double,
        unit: String
    ) {
        val index = shoppingItems.indexOfFirst { it.id == item.id }

        if (index >= 0 && name.isNotBlank() &&
            quantity >= 0 && unit.isNotBlank()
        ) {
            shoppingItems[index] = item.copy(
                name = name.trim(),
                quantity = quantity,
                unit = unit.trim()
            )
        }
    }

    fun deleteShoppingItem(id: Int) {
        shoppingItems.removeAll { it.id == id }
    }

    fun markPurchased(id: Int) {
        // Item dihapus dari daftar aktif.
        // Stok bahan tidak otomatis bertambah.
        deleteShoppingItem(id)
    }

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
}