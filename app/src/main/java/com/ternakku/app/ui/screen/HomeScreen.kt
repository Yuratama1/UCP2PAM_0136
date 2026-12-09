package com.ternakku.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ternakku.app.viewmodel.HewanViewModel

@Composable
fun HomeScreen(
    token: String?,
    hewanViewModel: HewanViewModel = viewModel()
) {
    val daftarHewan = hewanViewModel.daftarHewan
    val isLoading = hewanViewModel.isLoading
    val errorMessage = hewanViewModel.errorMessage

    LaunchedEffect(token) {
        if (!token.isNullOrBlank()) {
            hewanViewModel.getAllHewan(token)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "TernakKU",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Katalog Hewan",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            token.isNullOrBlank() -> {
                Text("Token autentikasi tidak ditemukan")
            }

            isLoading && daftarHewan.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Memuat data hewan...")
                }
            }

            errorMessage != null && daftarHewan.isEmpty() -> {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            daftarHewan.isEmpty() -> {
                Text("Belum ada data hewan")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftarHewan) { hewan ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text("Jenis: ${hewan.jenis}")
                                Text("Tanggal lahir: ${hewan.tanggal_lahir ?: "-"}")
                                Text("Harga: Rp ${hewan.harga}")
                                Text("Status: ${hewan.status}")
                            }
                        }
                    }
                }
            }
        }
    }
}
