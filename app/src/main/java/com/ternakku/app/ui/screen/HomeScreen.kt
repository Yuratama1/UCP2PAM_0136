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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ternakku.app.data.model.Hewan
import com.ternakku.app.viewmodel.HewanViewModel

@Composable
fun HomeScreen(
    token: String?,
    hewanViewModel: HewanViewModel,
    onNavigateToTambah: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val daftarHewan = hewanViewModel.daftarHewan
    val isLoading = hewanViewModel.isLoading
    val errorMessage = hewanViewModel.errorMessage
    val successMessage = hewanViewModel.successMessage

    var hewanUntukDihapus by remember {
        mutableStateOf<Hewan?>(null)
    }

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

        Button(
            onClick = onNavigateToTambah,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Tambah Hewan")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (successMessage != null) {
            Text(
                text = successMessage,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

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

            daftarHewan.isEmpty() && errorMessage == null -> {
                Text("Belum ada data hewan")
            }

            daftarHewan.isEmpty() -> {
                Text("Data hewan belum dapat ditampilkan.")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = daftarHewan,
                        key = { hewan -> hewan.id }
                    ) { hewan ->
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
                                Text(
                                    "Tanggal lahir: ${hewan.tanggal_lahir ?: "-"}"
                                )
                                Text("Harga: Rp ${hewan.harga}")
                                Text("Status: ${hewan.status}")

                                Spacer(
                                    modifier = Modifier.height(12.dp)
                                )

                                OutlinedButton(
                                    onClick = {
                                        onNavigateToEdit(hewan.id)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isLoading
                                ) {
                                    Text("Edit")
                                }

                                TextButton(
                                    onClick = {
                                        hewanUntukDihapus = hewan
                                    },
                                    enabled = !isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Hapus",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    hewanUntukDihapus?.let { hewan ->
        AlertDialog(
            onDismissRequest = {
                if (!isLoading) {
                    hewanUntukDihapus = null
                }
            },
            title = {
                Text("Konfirmasi Hapus")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus data " +
                            "\"${hewan.nama}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        if (!token.isNullOrBlank()) {
                            hewanViewModel.deleteHewan(
                                token = token,
                                id = hewan.id
                            )
                        }

                        hewanUntukDihapus = null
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
                    enabled = !isLoading,
                    onClick = {
                        hewanUntukDihapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}