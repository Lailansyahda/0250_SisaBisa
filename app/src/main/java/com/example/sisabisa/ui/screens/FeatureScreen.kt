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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.sisabisa.data.model.Ingredient
import com.example.sisabisa.data.model.Meal
import com.example.sisabisa.data.model.FavoriteRecipe
import com.example.sisabisa.data.model.RecommendedMeal
import com.example.sisabisa.data.model.ShoppingItem
import com.example.sisabisa.ui.viewmodel.SisaBisaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Green = Color(0xFF347A45)
private val Ink = Color(0xFF203126)
private val Muted = Color(0xFF718075)
private val Page = Color(0xFFF8FAF6)

private val WIB = ZoneId.of("Asia/Jakarta")

private val IndonesianDateFormatter =
    DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale("id", "ID"))

// =====================================================
// HELPER TANGGAL
// =====================================================

private fun parseExpiryDate(value: String?): LocalDate? {
    if (value.isNullOrBlank()) return null

    val cleaned = value.trim()

    return runCatching {
        if (cleaned.length == 10) {
            LocalDate.parse(cleaned)
        } else {
            runCatching {
                Instant.parse(cleaned)
                    .atZone(WIB)
                    .toLocalDate()
            }.getOrElse {
                OffsetDateTime.parse(cleaned)
                    .atZoneSameInstant(WIB)
                    .toLocalDate()
            }
        }
    }.getOrNull()
}

private fun dateToMillis(date: LocalDate): Long {
    return date.atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()
}

private fun millisToDate(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .toString()
}

private fun formatExpiryDate(value: String?): String {
    val date = parseExpiryDate(value) ?: return "Belum diatur"
    return date.format(IndonesianDateFormatter)
}

private fun todayWib(): LocalDate {
    return LocalDate.now(WIB)
}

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
    var name by remember(initial?.id) {
        mutableStateOf(initial?.name.orEmpty())
    }

    var quantity by remember(initial?.id) {
        mutableStateOf(initial?.quantity?.toString() ?: "1")
    }

    var unit by remember(initial?.id) {
        mutableStateOf(initial?.unit ?: "pcs")
    }

    var expiry by remember(initial?.id, initial?.expiryDate) {
        mutableStateOf(
            parseExpiryDate(initial?.expiryDate)?.toString().orEmpty()
        )
    }

    var error by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }

    val today = todayWib()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Tambah bahan" else "Edit bahan")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama bahan") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Jumlah") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Satuan") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = expiry,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showDatePicker = true
                        },
                    label = { Text("Tanggal kedaluwarsa") },
                    placeholder = {
                        Text("Pilih tanggal kedaluwarsa")
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                showDatePicker = true
                            }
                        ) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = "Pilih tanggal"
                            )
                        }
                    },
                    singleLine = true
                )

                if (error) {
                    Text(
                        "Isi nama, jumlah valid, dan satuan dengan benar.",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (dateError) {
                    Text(
                        "Tanggal kedaluwarsa tidak boleh sebelum hari ini.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = quantity.toDoubleOrNull()
                    val parsedExpiry = parseExpiryDate(expiry)

                    val invalidExpiry = expiry.isNotBlank() &&
                            (
                                    parsedExpiry == null ||
                                            parsedExpiry.isBefore(today)
                                    )

                    if (
                        name.isBlank() ||
                        amount == null ||
                        amount < 0 ||
                        unit.isBlank()
                    ) {
                        error = true
                        dateError = false
                    } else if (invalidExpiry) {
                        dateError = true
                        error = false
                    } else {
                        onSave(name, amount, unit, expiry)
                    }
                }
            ) {
                Text("Simpan", color = Green)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )

    if (showDatePicker) {
        val initialDate = parseExpiryDate(expiry) ?: today

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateToMillis(
                if (initialDate.isBefore(today)) today else initialDate
            ),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(
                    utcTimeMillis: Long
                ): Boolean {
                    val selectedDate = LocalDate.parse(
                        millisToDate(utcTimeMillis)
                    )

                    return !selectedDate.isBefore(today)
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selected ->
                            expiry = millisToDate(selected)
                            dateError = false
                        }

                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = Green)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text("Pilih tanggal kedaluwarsa")
                },
                headline = {
                    Text("Tanggal EXP")
                },
                showModeToggle = false
            )
        }
    }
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

    LaunchedEffect(vm.accessToken) {
        if (vm.accessToken != null) {
            vm.loadIngredients()
        }
    }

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
            Text(
                "Kelola persediaan bahan makananmu.",
                color = Muted
            )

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
                                    "${item.quantity} ${item.unit} • Kedaluwarsa ${formatExpiryDate(item.expiryDate)}",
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
                                    "Edit",
                                    tint = Green
                                )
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
            onDismiss = {
                showDialog = false
            }
        ) { name, qty, unit, expiry ->
            if (editing == null) {
                vm.addIngredient(name, qty, unit, expiry)
            } else {
                vm.updateIngredient(
                    editing!!,
                    name,
                    qty,
                    unit,
                    expiry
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
                    Text(
                        "Ya, Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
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
    LaunchedEffect(vm.accessToken) {
        if (vm.accessToken != null) {
            vm.loadIngredients()
        }
    }

    val today = todayWib()

    PageFrame("Pemantauan Kedaluwarsa", onBack) {
        Text(
            "Daftar bahan dan tanggal kedaluwarsanya.",
            color = Muted
        )

        Spacer(Modifier.height(12.dp))

        if (vm.ingredients.isEmpty()) {
            EmptyMessage("Belum ada bahan yang tersimpan.")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(
                items = vm.ingredients.sortedBy {
                    parseExpiryDate(it.expiryDate) ?: LocalDate.MAX
                },
                key = { it.id }
            ) { item ->

                val expiryDate = parseExpiryDate(item.expiryDate)

                val status = when {
                    expiryDate == null ->
                        "Tanggal belum diatur"

                    !expiryDate.isAfter(today) ->
                        "Sudah kedaluwarsa"

                    !expiryDate.isAfter(today.plusDays(3)) ->
                        "Segera kedaluwarsa"

                    else ->
                        "Aman"
                }

                val statusColor = when (status) {
                    "Aman" -> Green
                    "Tanggal belum diatur" -> Muted
                    "Sudah kedaluwarsa" -> Color(0xFFC62828)
                    else -> Color(0xFFB56A16)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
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
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                item.name,
                                color = Ink,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                "Kedaluwarsa: ${formatExpiryDate(item.expiryDate)}",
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
        }
    }
}

// =====================================================
// KOMPONEN KARTU RESEP THEMEALDB
// =====================================================

@Composable
private fun MealCard(
    meal: Meal,
    vm: SisaBisaViewModel,
    onDetail: (String) -> Unit,
    recommendedMeal: RecommendedMeal? = null
) {
    val isFavorite = vm.isFavorite(meal.idMeal)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onDetail(meal.idMeal)
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = meal.strMealThumb,
                    contentDescription = meal.strMeal,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        meal.strMeal,
                        color = Ink,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        listOfNotNull(
                            meal.strCategory,
                            meal.strArea
                        ).joinToString(" • "),
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                IconButton(
                    onClick = {
                        vm.toggleFavorite(meal)
                    }
                ) {
                    Icon(
                        if (isFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = "Favorit",
                        tint = if (isFavorite) {
                            Color(0xFFE05B67)
                        } else {
                            Green
                        }
                    )
                }
            }

            if (recommendedMeal != null) {
                Spacer(Modifier.height(10.dp))

                HorizontalDivider(
                    color = Color(0xFFE8EEE8)
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Kecocokan bahan: ${recommendedMeal.matchPercentage}%",
                    color = Green,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )

                LinearProgressIndicator(
                    progress = {
                        (recommendedMeal.matchPercentage / 100f)
                            .coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    color = Green,
                    trackColor = Color(0xFFE7EEE7)
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "Bahan tersedia yang cocok:",
                    color = Ink,
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    recommendedMeal.matchedIngredients.joinToString(", "),
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// =====================================================
// 3. HALAMAN RESEP - REKOMENDASI BERDASARKAN STOK
// =====================================================

@Composable
fun RecipeScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onDetail: (String) -> Unit
) {
    LaunchedEffect(Unit) {
        vm.loadRecommendedMeals()
        vm.loadFavorites()
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm.favoriteMessage) {
        val message = vm.favoriteMessage

        if (message.isNotBlank()) {
            snackbarHostState.showSnackbar(message)
            vm.clearFavoriteMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PageFrame("Resep", onBack) {
            Text(
                "Temukan ide masakan dari bahan yang tersedia di dapurmu.",
                color = Muted
            )

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onSearch,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Search, null)
                Spacer(Modifier.width(8.dp))
                Text("Cari Resep")
            }

            Text(
                "Rekomendasi Berdasarkan Stok",
                modifier = Modifier.padding(vertical = 12.dp),
                color = Ink,
                fontWeight = FontWeight.Bold
            )

            when {
                vm.isRecommendationLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Green)

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "Mencocokkan bahan dengan resep...",
                                color = Muted
                            )
                        }
                    }
                }

                vm.recommendedMeals.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            vm.recommendationMessage.ifBlank {
                                "Belum ada rekomendasi resep."
                            },
                            color = Muted
                        )
                    }
                }

                else -> {
                    Text(
                        "${vm.recommendedMeals.size} resep ditemukan berdasarkan stok bahanmu.",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(
                            items = vm.recommendedMeals,
                            key = { it.meal.idMeal }
                        ) { recommendation ->
                            MealCard(
                                meal = recommendation.meal,
                                vm = vm,
                                onDetail = onDetail,
                                recommendedMeal = recommendation
                            )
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
}

// =====================================================
// 4. PENCARIAN RESEP MANUAL
// =====================================================

@Composable
fun RecipeSearchScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit,
    onDetail: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.loadMeals()
        vm.loadFavorites()
    }

    LaunchedEffect(query) {
        delay(500)

        if (query.isBlank()) {
            vm.loadMeals()
        } else {
            vm.searchMeals(query)
        }
    }

    PageFrame("Cari Resep", onBack) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nama resep") },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            singleLine = true
        )

        Spacer(Modifier.height(10.dp))

        when {
            vm.isMealLoading && vm.meals.isEmpty() -> {
                CircularProgressIndicator(color = Green)
            }

            vm.meals.isEmpty() -> {
                EmptyMessage(
                    vm.mealMessage.ifBlank {
                        "Resep tidak ditemukan."
                    }
                )
            }
        }

        Text(
            "${vm.meals.size} resep ditemukan",
            color = Muted,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(
                items = vm.meals,
                key = { it.idMeal }
            ) { meal ->
                MealCard(
                    meal = meal,
                    vm = vm,
                    onDetail = onDetail
                )
            }
        }
    }
}

// =====================================================
// 5. DETAIL RESEP THEMEALDB
// =====================================================

@Composable
fun RecipeDetailScreen(
    recipeId: String,
    vm: SisaBisaViewModel,
    onBack: () -> Unit
) {
    var noteText by remember(recipeId) {
        mutableStateOf("")
    }

    val favorite = vm.favoriteRecipes.firstOrNull {
        it.externalRecipeId == recipeId
    }

    LaunchedEffect(recipeId) {
        vm.loadMealDetail(recipeId)
        vm.loadFavorites()
    }

    LaunchedEffect(favorite?.personalNote) {
        noteText = favorite?.personalNote.orEmpty()
    }

    val meal = vm.selectedMeal
    val isFavorite = vm.isFavorite(recipeId)

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm.favoriteMessage) {
        val message = vm.favoriteMessage

        if (message.isNotBlank()) {
            snackbarHostState.showSnackbar(message)
            vm.clearFavoriteMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PageFrame("Detail Resep", onBack) {
            when {
                vm.isMealLoading && meal == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Green)
                    }
                }

                meal == null -> {
                    EmptyMessage(
                        vm.mealMessage.ifBlank {
                            "Detail resep tidak ditemukan."
                        }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            Text(
                                meal.strMeal,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Ink,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                listOfNotNull(
                                    meal.strCategory,
                                    meal.strArea
                                ).joinToString(" • "),
                                color = Muted
                            )
                        }

                        item {
                            AsyncImage(
                                model = meal.strMealThumb,
                                contentDescription = meal.strMeal,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }

                        item {
                            Button(
                                onClick = {
                                    vm.toggleFavorite(meal)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Green
                                )
                            ) {
                                Icon(
                                    if (isFavorite) {
                                        Icons.Default.Favorite
                                    } else {
                                        Icons.Default.FavoriteBorder
                                    },
                                    null
                                )

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    if (isFavorite) {
                                        "Hapus dari Favorit"
                                    } else {
                                        "Simpan ke Favorit"
                                    }
                                )
                            }
                        }

                        item {
                            Text(
                                "Bahan-bahan",
                                color = Ink,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(5.dp))

                            val ingredients = meal.getIngredientDetails()

                            if (ingredients.isEmpty()) {
                                Text(
                                    "Informasi bahan belum tersedia.",
                                    color = Muted
                                )
                            } else {
                                ingredients.forEach { ingredient ->
                                    Text(
                                        "• $ingredient",
                                        color = Muted,
                                        modifier = Modifier.padding(vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                "Cara Memasak",
                                color = Ink,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(5.dp))

                            val steps = meal.strInstructions
                                .orEmpty()
                                .split("\n")
                                .map { it.trim() }
                                .filter { it.isNotBlank() }

                            if (steps.isEmpty()) {
                                Text(
                                    "Instruksi memasak belum tersedia.",
                                    color = Muted
                                )
                            } else {
                                steps.forEachIndexed { index, step ->
                                    Text(
                                        "${index + 1}. $step",
                                        color = Muted,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        if (isFavorite) {
                            item {
                                HorizontalDivider()

                                Text(
                                    "Catatan Saya",
                                    color = Ink,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    "Simpan catatan pribadi untuk resep ini.",
                                    color = Muted,
                                    style = MaterialTheme.typography.bodySmall
                                )

                                OutlinedTextField(
                                    value = noteText,
                                    onValueChange = {
                                        noteText = it
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text(
                                            "Contoh: Kurangi garam, tambah cabai..."
                                        )
                                    },
                                    minLines = 3,
                                    maxLines = 5
                                )

                                Button(
                                    onClick = {
                                        vm.updateFavoriteNote(
                                            recipeId,
                                            noteText
                                        )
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
                            }
                        }

                        if (!meal.strSource.isNullOrBlank()) {
                            item {
                                Text(
                                    "Sumber resep: ${meal.strSource}",
                                    color = Muted,
                                    style = MaterialTheme.typography.bodySmall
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
}

// =====================================================
// 6. HALAMAN FAVORIT
// =====================================================

@Composable
fun FavoritesScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit,
    onDetail: (String) -> Unit
) {
    LaunchedEffect(Unit) {
        vm.loadFavorites()
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm.favoriteMessage) {
        val message = vm.favoriteMessage

        if (message.isNotBlank()) {
            snackbarHostState.showSnackbar(message)
            vm.clearFavoriteMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PageFrame("Resep Favorit", onBack) {
            Text(
                "Kumpulan resep yang kamu simpan.",
                color = Muted
            )

            Spacer(Modifier.height(12.dp))

            when {
                vm.isFavoriteLoading && vm.favoriteRecipes.isEmpty() -> {
                    CircularProgressIndicator(color = Green)
                }

                vm.favoriteRecipes.isEmpty() -> {
                    EmptyMessage(
                        "Belum ada resep favorit. Simpan resep dari halaman Resep."
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(
                    items = vm.favoriteRecipes,
                    key = { it.id }
                ) { favorite ->
                    FavoriteCard(
                        favorite = favorite,
                        onClick = {
                            onDetail(favorite.externalRecipeId)
                        }
                    )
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
}

@Composable
private fun FavoriteCard(
    favorite: FavoriteRecipe,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Favorite,
                contentDescription = null,
                tint = Color(0xFFE05B67),
                modifier = Modifier.size(30.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    favorite.recipeName,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    favorite.personalNote
                        ?.takeIf { it.isNotBlank() }
                        ?: "Belum ada catatan pribadi",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Lihat detail",
                tint = Green
            )
        }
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
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama item") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Jumlah") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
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
            TextButton(
                onClick = {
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
                }
            ) {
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

@Composable
fun ShoppingScreen(
    vm: SisaBisaViewModel,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ShoppingItem?>(null) }

    val checkedItems = remember {
        mutableStateListOf<Int>()
    }

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm.accessToken) {
        if (vm.accessToken != null) {
            vm.loadShoppingItems()
        }
    }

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
                                    color = if (
                                        checkedItems.contains(item.id)
                                    ) Muted else Ink,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (
                                        checkedItems.contains(item.id)
                                    ) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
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

                            Checkbox(
                                checked = checkedItems.contains(item.id),
                                onCheckedChange = { checked ->
                                    if (
                                        checked &&
                                        !checkedItems.contains(item.id)
                                    ) {
                                        checkedItems.add(item.id)

                                        coroutineScope.launch {
                                            delay(1000)
                                            vm.markPurchased(item.id)
                                            checkedItems.remove(item.id)
                                        }
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Green,
                                    uncheckedColor = Green
                                )
                            )
                        }
                    }
                }
            }

            Text(
                text = "Centang item jika sudah dibeli. Tanda centang akan muncul sebentar sebelum item dihapus dari daftar aktif. Stok tidak otomatis bertambah.",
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
}
