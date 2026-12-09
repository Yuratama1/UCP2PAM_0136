package com.ternakku.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.ternakku.app.R
import com.ternakku.app.data.model.Hewan
import com.ternakku.app.viewmodel.HewanViewModel

@Composable
fun HomeScreen(
    token: String,
    hewanViewModel: HewanViewModel,
    onNavigateToTambah: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {

    // State dari ViewModel
    val daftarHewan = hewanViewModel.daftarHewan
    val isLoading = hewanViewModel.isLoading
    val errorMessage = hewanViewModel.errorMessage
    val successMessage = hewanViewModel.successMessage

    // State dialog penghapusan
    val hewanUntukDihapus = remember {
        mutableStateOf<Hewan?>(null)
    }

    // State pencarian
    val kataKunci = remember {
        mutableStateOf("")
    }

    // Filter berdasarkan nama dan jenis
    val keyword = kataKunci.value.trim()

    val hasilPencarian = daftarHewan.filter { hewan ->
        hewan.nama.contains(keyword, ignoreCase = true) ||
                hewan.jenis.contains(keyword, ignoreCase = true)
    }

    // Mengambil data katalog dari API
    LaunchedEffect(token) {
        if (token.isNotBlank()) {
            hewanViewModel.getAllHewan(token)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_large))
    ) {

        // Header aplikasi
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_small)
            )
        )

        Text(
            text = stringResource(R.string.catalog_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        // Pencarian hewan
        OutlinedTextField(
            value = kataKunci.value,
            onValueChange = {
                kataKunci.value = it
            },
            label = {
                Text(stringResource(R.string.search_animal))
            },
            placeholder = {
                Text(stringResource(R.string.search_hint))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        // Tombol tambah
        Button(
            onClick = onNavigateToTambah,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_animal))
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        // Pesan berhasil
        if (successMessage != null) {
            Text(
                text = successMessage,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )
        }

        // Pesan error
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )
        }

        // Kondisi tampilan katalog
        when {

            token.isBlank() -> {
                Text(
                    text = stringResource(R.string.auth_token_missing),
                    color = MaterialTheme.colorScheme.error
                )
            }

            isLoading && daftarHewan.isEmpty() -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )
            }

            daftarHewan.isEmpty() && errorMessage == null -> {
                Text(
                    text = stringResource(R.string.empty_catalog)
                )
            }

            daftarHewan.isEmpty() -> {
                Text(
                    text = stringResource(R.string.data_unavailable)
                )
            }

            hasilPencarian.isEmpty() -> {
                Text(
                    text = stringResource(R.string.empty_search)
                )
            }

            else -> {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.spacing_medium)
                    )
                ) {

                    items(
                        items = hasilPencarian,
                        key = { hewan -> hewan.id }
                    ) { hewan ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = dimensionResource(
                                    R.dimen.spacing_xsmall
                                )
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(
                                    dimensionResource(R.dimen.spacing_large)
                                )
                            ) {

                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(
                                    modifier = Modifier.height(
                                        dimensionResource(R.dimen.spacing_small)
                                    )
                                )

                                Text(
                                    text = stringResource(
                                        R.string.type_label,
                                        hewan.jenis
                                    )
                                )

                                Text(
                                    text = stringResource(
                                        R.string.date_label,
                                        hewan.tanggal_lahir
                                            ?: stringResource(R.string.date_unknown)
                                    )
                                )

                                Text(
                                    text = stringResource(
                                        R.string.price_label,
                                        hewan.harga.toString()
                                    )
                                )

                                Text(
                                    text = stringResource(
                                        R.string.status_label,
                                        hewan.status
                                    )
                                )

                                Spacer(
                                    modifier = Modifier.height(
                                        dimensionResource(R.dimen.spacing_large)
                                    )
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.spacing_small)
                                    )
                                ) {

                                    OutlinedButton(
                                        onClick = {
                                            onNavigateToEdit(hewan.id)
                                        }
                                    ) {
                                        Text(stringResource(R.string.edit))
                                    }

                                    Button(
                                        onClick = {
                                            hewanUntukDihapus.value = hewan
                                        }
                                    ) {
                                        Text(stringResource(R.string.delete))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog konfirmasi penghapusan
    hewanUntukDihapus.value?.let { hewan ->

        AlertDialog(
            onDismissRequest = {
                hewanUntukDihapus.value = null
            },
            title = {
                Text(
                    text = stringResource(
                        R.string.delete_confirmation_title
                    )
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.delete_confirmation_message,
                        hewan.nama
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        hewanViewModel.deleteHewan(
                            token = token,
                            id = hewan.id
                        )

                        hewanUntukDihapus.value = null
                    }
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        hewanUntukDihapus.value = null
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}