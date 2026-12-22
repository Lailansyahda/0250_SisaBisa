package com.example.sisabisa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.sisabisa.ui.viewmodel.SisaBisaViewModel

private val Green = Color(0xFF347A45)
private val PaleGreen = Color(0xFFEAF3E8)
private val Ink = Color(0xFF203126)
private val Muted = Color(0xFF718075)

@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF6))
            .padding(horizontal = 28.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(38.dp))

        Box(
            modifier = Modifier
                .size(116.dp)
                .background(PaleGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Spa,
                contentDescription = "Logo SisaBisa",
                tint = Green,
                modifier = Modifier.size(68.dp)
            )
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "SisaBisa",
            style = MaterialTheme.typography.headlineLarge,
            color = Green,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            "Kelola bahan, kurangi sisa makanan.",
            color = Muted,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(34.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Mulai dari dapurmu",
                    color = Ink,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "Catat persediaan makanan dan manfaatkan bahan yang kamu punya agar tidak terbuang sia-sia.",
                    color = Muted,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(6.dp))

                Button(
                    onClick = onLoginClick,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text("Masuk")
                }

                Button(
                    onClick = onRegisterClick,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PaleGreen,
                        contentColor = Green
                    )
                ) {
                    Text("Buat Akun")
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            "SisaBisa • Teman bijak mengelola bahan makanan",
            color = Muted,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun LoginScreen(
    viewModel: SisaBisaViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF6))
            .padding(24.dp)
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Ink)
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "Selamat datang!",
            style = MaterialTheme.typography.headlineMedium,
            color = Ink,
            fontWeight = FontWeight.Bold
        )

        Text("Masuk untuk melanjutkan ke SisaBisa.", color = Muted)

        Spacer(Modifier.height(28.dp))

        AuthField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            icon = { Icon(Icons.Default.Email, null) },
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(14.dp))

        AuthField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            icon = { Icon(Icons.Default.Lock, null) },
            isPassword = true
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.login(email, password, onLoginSuccess)
            },
            enabled = email.isNotBlank() &&
                    password.isNotBlank() &&
                    !viewModel.isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green)
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Masuk")
            }
        }

        if (viewModel.authMessage.isNotBlank()) {
            Text(
                viewModel.authMessage,
                color = if (viewModel.isLoggedIn) Green else Color(0xFFB3261E),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Belum punya akun?", color = Muted)

            TextButton(onClick = onRegisterClick) {
                Text("Daftar", color = Green, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: SisaBisaViewModel,
    onRegisterSuccess: () -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF6))
            .padding(24.dp)
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Ink)
        }

        Spacer(Modifier.height(12.dp))

        Text(
            "Buat akun",
            style = MaterialTheme.typography.headlineMedium,
            color = Ink,
            fontWeight = FontWeight.Bold
        )

        Text("Yuk, mulai kelola bahan makananmu.", color = Muted)

        Spacer(Modifier.height(24.dp))

        AuthField(
            value = name,
            onValueChange = { name = it },
            label = "Nama lengkap",
            icon = { Icon(Icons.Default.Person, null) }
        )

        Spacer(Modifier.height(12.dp))

        AuthField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            icon = { Icon(Icons.Default.Email, null) },
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(12.dp))

        AuthField(
            value = password,
            onValueChange = { password = it },
            label = "Password (minimal 6 karakter)",
            icon = { Icon(Icons.Default.Lock, null) },
            isPassword = true
        )

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = {
                viewModel.register(name, email, password, onRegisterSuccess)
            },
            enabled = name.isNotBlank() &&
                    email.isNotBlank() &&
                    password.length >= 6 &&
                    !viewModel.isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green)
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Daftar")
            }
        }

        if (viewModel.authMessage.isNotBlank()) {
            Text(
                viewModel.authMessage,
                color = if (viewModel.isLoggedIn) Green else Color(0xFFB3261E),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sudah punya akun?", color = Muted)

            TextButton(onClick = onLoginClick) {
                Text("Masuk", color = Green, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: @Composable () -> Unit,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = icon,
        singleLine = true,
        visualTransformation = if (isPassword) {
            PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Green,
            focusedLabelColor = Green,
            cursorColor = Green
        )
    )
}
