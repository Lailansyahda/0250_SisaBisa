
package com.example.sisabisa.data.repository

import com.example.sisabisa.data.model.Ingredient
import com.example.sisabisa.data.model.Recipe
import com.example.sisabisa.data.model.ShoppingItem

class DummyRepository {

    // Data awal bahan dan stok
    fun initialIngredients() = listOf(
        Ingredient(
            1,
            "Beras",
            3.0,
            "kg",
            "2027-03-10",
            "Karbohidrat"
        ),
        Ingredient(
            2,
            "Telur",
            10.0,
            "butir",
            "2026-12-12",
            "Protein"
        ),
        Ingredient(
            3,
            "Wortel",
            0.5,
            "kg",
            "2026-12-08",
            "Sayuran"
        ),
        Ingredient(
            4,
            "Ayam",
            1.0,
            "kg",
            "2026-12-09",
            "Protein"
        )
    )

    // Data awal resep beserta catatan
    fun initialRecipes() = listOf(
        Recipe(
            id = 1,
            name = "Nasi Goreng Sayur",
            description = "Menu sederhana dari nasi dan sayuran.",
            ingredients = listOf(
                "Nasi",
                "Wortel",
                "Telur",
                "Bawang"
            ),
            steps = listOf(
                "Tumis bawang hingga harum.",
                "Masukkan telur dan sayuran.",
                "Tambahkan nasi dan bumbu, lalu aduk rata."
            ),
            notes = "Gunakan nasi dingin agar tekstur nasi goreng tidak lembek."
        ),

        Recipe(
            id = 2,
            name = "Sup Ayam",
            description = "Hidangan hangat dengan sayuran.",
            ingredients = listOf(
                "Ayam",
                "Wortel",
                "Kentang",
                "Daun bawang"
            ),
            steps = listOf(
                "Rebus ayam hingga matang.",
                "Masukkan sayuran.",
                "Bumbui dan masak hingga matang."
            ),
            notes = "Gunakan api kecil agar kaldu terasa lebih gurih."
        ),

        Recipe(
            id = 3,
            name = "Telur Dadar",
            description = "Lauk praktis untuk sehari-hari.",
            ingredients = listOf(
                "Telur",
                "Daun bawang",
                "Garam"
            ),
            steps = listOf(
                "Kocok telur bersama bumbu.",
                "Panaskan sedikit minyak.",
                "Masak hingga kedua sisi matang."
            ),
            notes = "Tambahkan sedikit irisan bawang agar rasanya lebih harum."
        )
    )

    // Data awal daftar belanja
    fun initialShoppingItems() = listOf(
        ShoppingItem(1, "Minyak goreng", 1.0, "liter"),
        ShoppingItem(2, "Bawang putih", 250.0, "gram"),
        ShoppingItem(3, "Gula pasir", 1.0, "kg")
    )
}
