package com.example.sisabisa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val HomeGreen = Color(0xFF347A45)
private val HomeMuted = Color(0xFF718075)

@Composable
private fun HomeFeature(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                null,
                tint = HomeGreen,
                modifier = Modifier.size(28.dp)
            )

            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(
                    title,
                    color = Color(0xFF203126),
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    description,
                    color = HomeMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = HomeMuted
            )
        }
    }
}

@Composable
fun HomeScreen(
    onLogoutClick: () -> Unit,
    onStockClick: () -> Unit,
    onExpiryClick: () -> Unit,
    onRecipeClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onShoppingClick: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF6))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {

        // HEADER
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "SisaBisa",
                    color = HomeGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                Text("Beranda", color = HomeMuted)
            }

            IconButton(onClick = onLogoutClick) {
                Icon(
                    Icons.Default.Logout,
                    "Keluar",
                    tint = HomeGreen
                )
            }
        }

        // WELCOME CARD
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFEAF3E8)
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Icon(
                    Icons.Default.Spa,
                    null,
                    tint = HomeGreen
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Halo, Sobat SisaBisa!",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF203126),
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Kelola bahan makanan, pantau kedaluwarsa, " +
                            "dan kurangi makanan terbuang.",
                    color = Color(0xFF526456)
                )
            }
        }

        Text(
            "Fitur SisaBisa",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF203126),
            fontWeight = FontWeight.Bold
        )

        HomeFeature(
            "Bahan & Stok",
            "Catat dan kelola persediaan bahan",
            Icons.Default.Kitchen,
            onStockClick
        )

        HomeFeature(
            "Pemantauan Kedaluwarsa",
            "Pantau bahan yang perlu segera digunakan",
            Icons.Default.Event,
            onExpiryClick
        )

        HomeFeature(
            "Resep",
            "Temukan inspirasi masakan",
            Icons.Default.Restaurant,
            onRecipeClick
        )

        HomeFeature(
            "Favorit",
            "Lihat resep yang disimpan",
            Icons.Default.Favorite,
            onFavoriteClick
        )

        HomeFeature(
            "Daftar Belanja",
            "Catat kebutuhan belanja dapur",
            Icons.Default.ShoppingCart,
            onShoppingClick
        )

        Text(
            "Week 12 • Data demo lokal",
            color = HomeMuted,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        OutlinedButton(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Keluar")
        }
    }
}