package com.example.sisabisa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val HomeGreen = Color(0xFF347A45)
private val HomeMuted = Color(0xFF718075)

@Composable
fun HomeScreen(onLogoutClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAF6)).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SisaBisa", color = HomeGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text("Beranda", color = HomeMuted)
            }
            IconButton(onClick = onLogoutClick) {
                Icon(Icons.Default.Logout, contentDescription = "Logout", tint = HomeGreen)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3E8))
        ) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Default.Spa, contentDescription = null, tint = HomeGreen)
                Spacer(Modifier.height(12.dp))
                Text("Halo, Sobat SisaBisa!", style = MaterialTheme.typography.titleLarge, color = Color(0xFF203126), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Yuk, mulai kelola bahan makanan dengan lebih bijak dan kurangi makanan yang terbuang.", color = Color(0xFF526456))
            }
        }
        Text("Perjalananmu dimulai di sini", style = MaterialTheme.typography.titleMedium, color = Color(0xFF203126))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Icon(Icons.Default.Kitchen, contentDescription = null, tint = HomeGreen)
                Column {
                    Text("Siapkan daftar bahanmu", fontWeight = FontWeight.SemiBold, color = Color(0xFF203126))
                    Text("Fitur manajemen stok akan dibuat pada tahap berikutnya.", color = HomeMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Progress Week 11", color = HomeGreen, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Welcome, Login, Register, Home, dan navigasi dasar sudah tersedia.", color = HomeMuted)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HomeGreen)
        ) {
            Text("Keluar")
        }
    }
}
