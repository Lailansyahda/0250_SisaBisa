package com.example.sisabisa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sisabisa.data.model.Ingredient
import com.example.sisabisa.data.model.Recipe
import com.example.sisabisa.data.model.ShoppingItem
import com.example.sisabisa.ui.viewmodel.SisaBisaViewModel

private val Green = Color(0xFF347A45)
private val Ink = Color(0xFF203126)
private val Muted = Color(0xFF718075)
private val Page = Color(0xFFF8FAF6)

// =====================================================
// KOMPONEN DASAR
// =====================================================

@Composable
private fun PageFrame(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Page)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Kembali", tint = Ink)
            }

            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            content = content
        )
    }
}

@Composable
private fun EmptyMessage(message: String) {
    Text(
        message,
        color = Muted,
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    )
}

// =====================================================
// DIALOG TAMBAH / EDIT BAHAN
// =====================================================

@Composable
private fun IngredientDialog(
    initial: Ingredient? = null,
    onDismiss: () -> Unit,
    onSave: (String, Double, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var quantity by remember {
        mutableStateOf(initial?.quantity?.toString() ?: "1")
    }
    var unit by remember { mutableStateOf(initial?.unit ?: "pcs") }
    var expiry by remember {
        mutableStateOf(initial?.expiryDate ?: "2026-12-31")
    }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Tambah bahan" else "Edit bahan")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(
                    name, { name = it },
                    label = { Text("Nama bahan") },
                    singleLine = true
                )
                OutlinedTextField(
                    quantity, { quantity = it },
                    label = { Text("Jumlah") },
                    singleLine = true
                )
                OutlinedTextField(
                    unit, { unit = it },
                    label = { Text("Satuan") },
                    singleLine = true
                )
                OutlinedTextField(
                    expiry, { expiry = it },
                    label = {
                        Text("Tanggal kedaluwarsa (YYYY-MM-DD)")
                    },
                    singleLine = true
                )

                if (error) {
                    Text(
                        "Isi nama, jumlah valid, dan satuan.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = quantity.toDoubleOrNull()

                if (
                    name.isBlank() ||
                    amount == null ||
                    amount <= 0 ||
                    unit.isBlank()
                ) {
                    error = true
                } else {
                    onSave(name, amount, unit, expiry)
                }
            }) {
                Text("Simpan", color = Green)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

// =====================================================
// 1. BAHAN DAN STOK
// =====================================================

@Composable
fun StockScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Ingredient?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Ingredient?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Menampilkan notifikasi setelah backend memberikan hasil operasi.
    LaunchedEffect(vm.ingredientMessage) {
        val message = vm.ingredientMessage
        if (message.isNotBlank()) {
            snackbarHostState.showSnackbar(message)
            vm.clearIngredientMessage()
        }
    }

    val filtered = vm.ingredients.filter {
        it.name.contains(query, true) ||
                it.category.contains(query, true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PageFrame("Bahan & Stok", onBack) {
            Text("Kelola persediaan bahan makananmu.", color = Muted)
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari bahan") },
                leadingIcon = {
                    Icon(Icons.Default.Search, null)
                },
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    editing = null
                    showDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green
                )
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Bahan")
            }

            Spacer(Modifier.height(8.dp))

            if (vm.isIngredientLoading && vm.ingredients.isEmpty()) {
                EmptyMessage("Memuat data bahan...")
            } else if (filtered.isEmpty()) {
                EmptyMessage("Bahan tidak ditemukan.")
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Kitchen,
                                null,
                                tint = Green
                            )

                            Column(
                                Modifier
                                    .weight(1f)
                                    .padding(start = 10.dp)
                            ) {
                                Text(
                                    item.name,
                                    color = Ink,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "${item.quantity} ${item.unit} â€¢ Kedaluwarsa ${item.expiryDate ?: "Belum diatur"}",
                                    color = Muted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            IconButton(
                                onClick = {
                                    editing = item
                                    showDialog = true
                                }
                            ) {
                                Icon(Icons.Default.Edit, "Edit", tint = Green)
                            }

                            IconButton(
                                onClick = {
                                    deleting = item
                                }
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    "Hapus",
                                    tint = Muted
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showDialog) {
        IngredientDialog(
            initial = editing,
            onDismiss = { showDialog = false }
        ) { name, qty, unit, expiry ->
            if (editing == null) {
                vm.addIngredient(name, qty, unit, expiry)
            } else {
                vm.updateIngredient(
                    editing!!, name, qty, unit, expiry
                )
            }
            showDialog = false
        }
    }

    val itemToDelete = deleting
    if (itemToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                deleting = null
            },
            title = {
                Text("Hapus bahan?")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus ${itemToDelete.name} dari daftar stok?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteIngredient(itemToDelete.id)
                        deleting = null
                    }
                ) {
                    Text("Ya, Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deleting = null
                    }
                ) {
                    Text("Batal", color = Green)
                }
            }
        )
    }
}

// =====================================================
// 2. PEMANTAUAN KEDALUWARSA
// =====================================================

@Composable
fun ExpiryScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit
) {
    PageFrame("Pemantauan Kedaluwarsa", onBack) {
        Text(
            "Daftar bahan dan tanggal kedaluwarsanya.",
            color = Muted
        )
        Spacer(Modifier.height(12.dp))

        vm.ingredients.sortedBy { it.expiryDate.orEmpty() }.forEach { item ->
            val expiryDate = item.expiryDate.orEmpty()

            val status = when {
                expiryDate.isBlank() ->
                    "Tanggal belum diatur"
                expiryDate <= "2026-12-05" ->
                    "Perlu diperiksa"
                expiryDate <= "2026-12-10" ->
                    "Segera digunakan"
                else ->
                    "Masih aman"
            }

            val statusColor = when (status) {
                "Masih aman" -> Green
                "Tanggal belum diatur" -> Muted
                else -> Color(0xFFB56A16)
            }

            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Event,
                        null,
                        tint = statusColor
                    )

                    Column(
                        Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Text(
                            item.name,
                            color = Ink,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (expiryDate.isBlank()) {
                                "Kedaluwarsa: Belum diatur"
                            } else {
                                "Kedaluwarsa: $expiryDate"
                            },
                            color = Muted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        status,
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            "Catatan: status contoh menggunakan tanggal acuan demo 5 Desember 2026.",
            color = Muted,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

// =====================================================
// 3. HALAMAN RESEP
// =====================================================

@Composable
fun RecipeScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onDetail: (Int) -> Unit
) {
    PageFrame("Resep", onBack) {
        Text(
            "Temukan ide masakan dari bahan yang tersedia.",
            color = Muted
        )
        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = onSearch,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Search, null)
            Spacer(Modifier.width(8.dp))
            Text("Cari resep")
        }

        Text(
            "Rekomendasi resep",
            modifier = Modifier.padding(vertical = 12.dp),
            color = Ink,
            fontWeight = FontWeight.Bold
        )

        RecipeList(vm.recipes, vm, onDetail)
    }
}

// =====================================================
// 4. PENCARIAN RESEP
// =====================================================

@Composable
fun RecipeSearchScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit,
    onDetail: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }

    PageFrame("Cari Resep", onBack) {
        OutlinedTextField(
            query,
            { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nama resep atau bahan") },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            singleLine = true
        )

        val results = vm.recipes.filter { recipe ->
            recipe.name.contains(query, true) ||
                    recipe.ingredients.any {
                        it.contains(query, true)
                    }
        }

        Text(
            "${results.size} resep ditemukan",
            color = Muted,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(vertical = 10.dp)
        )

        RecipeList(results, vm, onDetail)
    }
}

// =====================================================
// KOMPONEN DAFTAR RESEP
// =====================================================

@Composable
private fun RecipeList(
    recipes: List<Recipe>,
    vm: SisaBisaViewModel,
    onDetail: (Int) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        items(recipes, key = { it.id }) { recipe ->
            Card(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDetail(recipe.id)
                    },
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Restaurant,
                        null,
                        tint = Green
                    )

                    Column(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                    ) {
                        Text(
                            recipe.name,
                            color = Ink,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            recipe.description,
                            color = Muted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    IconButton(onClick = {
                        vm.toggleFavorite(recipe.id)
                    }) {
                        Icon(
                            if (recipe.id in vm.favoriteRecipeIds)
                                Icons.Default.Favorite
                            else
                                Icons.Default.FavoriteBorder,
                            "Favorit",
                            tint = Green
                        )
                    }
                }
            }
        }
    }
}

// =====================================================
// 5. DETAIL RESEP + CATATAN PRIBADI (FR-FAV-06)
// =====================================================

@Composable
fun RecipeDetailScreen(
    recipe: Recipe?,
    isFavorite: Boolean,
    personalNote: String,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onSavePersonalNote: (String) -> Unit
) {
    if (recipe == null) {
        PageFrame("Detail Resep", onBack) {
            EmptyMessage("Resep tidak ditemukan.")
        }
        return
    }

    var noteText by remember(recipe.id) {
        mutableStateOf(personalNote)
    }

    var noteSaved by remember(recipe.id) {
        mutableStateOf(false)
    }

    PageFrame("Detail Resep", onBack) {
        Text(
            recipe.name,
            style = MaterialTheme.typography.headlineSmall,
            color = Ink,
            fontWeight = FontWeight.Bold
        )

        Text(recipe.description, color = Muted)

        Spacer(Modifier.height(16.dp))

        Text(
            "Bahan-bahan",
            color = Ink,
            fontWeight = FontWeight.Bold
        )

        recipe.ingredients.forEach {
            Text(
                "â€¢ $it",
                color = Muted,
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Langkah memasak",
            color = Ink,
            fontWeight = FontWeight.Bold
        )

        recipe.steps.forEachIndexed { index, step ->
            Text(
                "${index + 1}. $step",
                color = Muted,
                modifier = Modifier.padding(top = 7.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = onFavorite,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            )
        ) {
            Icon(
                if (isFavorite)
                    Icons.Default.Favorite
                else
                    Icons.Default.FavoriteBorder,
                null
            )
            Spacer(Modifier.width(8.dp))
            Text(
                if (isFavorite)
                    "Hapus dari Favorit"
                else
                    "Simpan ke Favorit"
            )
        }

        // Catatan pribadi hanya tersedia untuk resep favorit.
        if (isFavorite) {
            Spacer(Modifier.height(22.dp))

            Text(
                "Catatan Saya",
                color = Ink,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Tambahkan atau ubah catatan pribadi untuk resep favorit ini.",
                color = Muted,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    noteSaved = false
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Contoh: Kurangi garam, tambahkan cabai...")
                },
                minLines = 3,
                maxLines = 5
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    onSavePersonalNote(noteText)
                    noteSaved = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green
                )
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text("Simpan Catatan")
            }

            if (noteSaved) {
                Text(
                    "Catatan berhasil disimpan.",
                    color = Green,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// =====================================================
// 6. HALAMAN FAVORIT
// =====================================================

@Composable
fun FavoritesScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit,
    onDetail: (Int) -> Unit
) {
    val favorites = vm.recipes.filter {
        it.id in vm.favoriteRecipeIds
    }

    PageFrame("Favorit", onBack) {
        Text("Resep yang kamu simpan.", color = Muted)
        Spacer(Modifier.height(12.dp))

        if (favorites.isEmpty()) {
            EmptyMessage(
                "Belum ada resep favorit. Simpan resep dari halaman Resep."
            )
        }

        RecipeList(favorites, vm, onDetail)
    }
}

// =====================================================
// DIALOG TAMBAH / EDIT DAFTAR BELANJA
// =====================================================

@Composable
private fun ShoppingDialog(
    initial: ShoppingItem? = null,
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit
) {
    var name by remember {
        mutableStateOf(initial?.name.orEmpty())
    }
    var quantity by remember {
        mutableStateOf(initial?.quantity?.toString() ?: "1")
    }
    var unit by remember {
        mutableStateOf(initial?.unit ?: "pcs")
    }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Tambah item" else "Edit item")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(
                    name, { name = it },
                    label = { Text("Nama item") },
                    singleLine = true
                )
                OutlinedTextField(
                    quantity, { quantity = it },
                    label = { Text("Jumlah") },
                    singleLine = true
                )
                OutlinedTextField(
                    unit, { unit = it },
                    label = { Text("Satuan") },
                    singleLine = true
                )

                if (error) {
                    Text(
                        "Lengkapi data dengan jumlah yang valid.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = quantity.toDoubleOrNull()

                if (
                    name.isBlank() ||
                    amount == null ||
                    amount <= 0 ||
                    unit.isBlank()
                ) {
                    error = true
                } else {
                    onSave(name, amount, unit)
                }
            }) {
                Text("Simpan", color = Green)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

// =====================================================
// 7. HALAMAN DAFTAR BELANJA
// =====================================================

// =====================================================
// 7. HALAMAN DAFTAR BELANJA
// =====================================================

@Composable
fun ShoppingScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ShoppingItem?>(null) }
    var deletingItem by remember { mutableStateOf<ShoppingItem?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Muat ulang daftar belanja ketika token login tersedia/berubah.
    LaunchedEffect(vm.accessToken) {
        if (vm.accessToken != null) {
            vm.loadShoppingItems()
        }
    }

    // Tampilkan pesan sukses atau gagal dari ViewModel.
    LaunchedEffect(vm.shoppingMessage) {
        val message = vm.shoppingMessage
        if (message.isNotBlank()) {
            snackbarHostState.showSnackbar(message)
            vm.clearShoppingMessage()
        }
    }

    val filtered = vm.shoppingItems.filter {
        it.name.contains(query, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PageFrame("Daftar Belanja", onBack) {
            Text(
                "Catat kebutuhan belanja dapurmu.",
                color = Muted
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari item belanja") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    editing = null
                    showDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tambah Item")
            }

            Spacer(Modifier.height(8.dp))

            when {
                vm.isShoppingLoading && vm.shoppingItems.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Green)
                    }
                }

                filtered.isEmpty() -> {
                    EmptyMessage(
                        if (query.isBlank()) {
                            "Daftar belanja masih kosong."
                        } else {
                            "Item tidak ditemukan."
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.id }
                ) { item ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = item.name,
                                    color = Ink,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = "${item.quantity} ${item.unit} • ${item.source}",
                                    color = Muted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            IconButton(
                                onClick = {
                                    editing = item
                                    showDialog = true
                                }
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = Green
                                )
                            }

                            IconButton(
                                onClick = {
                                    deletingItem = item
                                }
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Hapus",
                                    tint = Muted
                                )
                            }

                            IconButton(
                                onClick = {
                                    vm.markPurchased(item.id)
                                }
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Tandai dibeli",
                                    tint = Green
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Menandai dibeli menghapus item dari daftar aktif dan tidak otomatis menambah stok.",
                color = Muted,
                style = MaterialTheme.typography.labelSmall
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    // Dialog tambah dan edit item belanja.
    if (showDialog) {
        ShoppingDialog(
            initial = editing,
            onDismiss = {
                showDialog = false
            }
        ) { name, quantity, unit ->
            if (editing == null) {
                vm.addShoppingItem(name, quantity, unit)
            } else {
                vm.updateShoppingItem(
                    item = editing!!,
                    name = name,
                    quantity = quantity,
                    unit = unit
                )
            }

            showDialog = false
        }
    }

    // Dialog konfirmasi sebelum menghapus item.
    deletingItem?.let { item ->
        AlertDialog(
            onDismissRequest = {
                deletingItem = null
            },
            title = {
                Text("Hapus Item?")
            },
            text = {
                Text(
                    "Yakin ingin menghapus ${item.name} dari daftar belanja?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteShoppingItem(item.id)
                        deletingItem = null
                    }
                ) {
                    Text(
                        "Ya, Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deletingItem = null
                    }
                ) {
                    Text("Batal", color = Green)
                }
            }
        )
    }
}
