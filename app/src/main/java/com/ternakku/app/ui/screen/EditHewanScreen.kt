package com.ternakku.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.ternakku.app.R
import com.ternakku.app.data.model.HewanRequest
import com.ternakku.app.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun validasiTanggalEdit(tanggal: String): Int? {
    if (tanggal.isBlank()) return null

    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    format.isLenient = false

    val tanggalInput = try {
        format.parse(tanggal)
    } catch (e: Exception) {
        null
    } ?: return R.string.date_format_invalid

    if (format.format(tanggalInput) != tanggal) {
        return R.string.date_format_invalid
    }

    if (tanggal > format.format(Date())) {
        return R.string.date_cannot_be_future
    }

    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    token: String,
    hewanId: Int,
    onBack: () -> Unit,
    hewanViewModel: HewanViewModel
) {
    val jenisSapi = stringResource(R.string.animal_type_cow)

    val jenisHewan = listOf(
        jenisSapi,
        stringResource(R.string.animal_type_goat),
        stringResource(R.string.animal_type_sheep),
        stringResource(R.string.animal_type_buffalo),
        stringResource(R.string.animal_type_chicken)
    )

    val statusTersedia = stringResource(R.string.status_available)
    val statusTerjual = stringResource(R.string.status_sold)

    val daftarStatus = listOf(
        statusTersedia,
        statusTerjual
    )

    var nama by remember { mutableStateOf("") }
    var jenis by remember(jenisSapi) {
        mutableStateOf(jenisSapi)
    }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember(statusTersedia) {
        mutableStateOf(statusTersedia)
    }

    var dropdownJenis by remember { mutableStateOf(false) }
    var dropdownStatus by remember { mutableStateOf(false) }

    var validationMessage by remember {
        mutableStateOf<String?>(null)
    }

    var formTerisi by remember {
        mutableStateOf(false)
    }

    val hewan = hewanViewModel.hewanTerpilih
    val isLoading = hewanViewModel.isLoading
    val errorMessage = hewanViewModel.errorMessage
    val successMessage = hewanViewModel.successMessage

    val errorNama = stringResource(R.string.animal_name_required)
    val errorHargaAngka = stringResource(R.string.price_must_be_number)
    val errorHargaNegatif = stringResource(R.string.price_cannot_be_negative)
    val errorTanggalFormat = stringResource(R.string.date_format_invalid)
    val errorTanggalMasaDepan = stringResource(R.string.date_cannot_be_future)

    // Mengambil data hewan berdasarkan ID.
    LaunchedEffect(token, hewanId) {
        formTerisi = false
        hewanViewModel.clearMessages()
        hewanViewModel.getHewanById(token, hewanId)
    }

    // Mengisi form berdasarkan data dari API.
    LaunchedEffect(hewan) {
        if (hewan != null && hewan.id == hewanId) {
            nama = hewan.nama
            jenis = hewan.jenis
            tanggalLahir = hewan.tanggal_lahir ?: ""
            harga = hewan.harga.toString()
            status = hewan.status
            formTerisi = true
        }
    }

    // Kembali setelah update berhasil.
    LaunchedEffect(successMessage) {
        if (successMessage != null && formTerisi) {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_xlarge)),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_medium)
        )
    ) {
        Text(
            text = stringResource(R.string.edit_animal_title),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(R.string.edit_animal_description)
        )

        if (isLoading && !formTerisi) {
            CircularProgressIndicator()
        } else if (hewan == null && !formTerisi) {

            errorMessage?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.back))
            }

        } else {

            // Nama hewan.
            OutlinedTextField(
                value = nama,
                onValueChange = {
                    nama = it
                    validationMessage = null
                },
                label = {
                    Text(stringResource(R.string.animal_name))
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Dropdown jenis hewan.
            ExposedDropdownMenuBox(
                expanded = dropdownJenis,
                onExpandedChange = {
                    dropdownJenis = !dropdownJenis
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = jenis,
                    onValueChange = {},
                    readOnly = true,
                    label = {
                        Text(stringResource(R.string.animal_type))
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = dropdownJenis
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = dropdownJenis,
                    onDismissRequest = {
                        dropdownJenis = false
                    }
                ) {
                    jenisHewan.forEach { pilihan ->
                        DropdownMenuItem(
                            text = {
                                Text(pilihan)
                            },
                            onClick = {
                                jenis = pilihan
                                dropdownJenis = false
                            }
                        )
                    }
                }
            }

            // Tanggal lahir.
            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = {
                    tanggalLahir = it
                    validationMessage = null
                },
                label = {
                    Text(stringResource(R.string.optional_birth_date))
                },
                placeholder = {
                    Text(stringResource(R.string.birth_date_placeholder))
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text(
                text = stringResource(R.string.birth_date_help),
                style = MaterialTheme.typography.bodySmall
            )

            // Harga hewan.
            OutlinedTextField(
                value = harga,
                onValueChange = {
                    harga = it
                    validationMessage = null
                },
                label = {
                    Text(stringResource(R.string.price))
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )

            // Dropdown status.
            ExposedDropdownMenuBox(
                expanded = dropdownStatus,
                onExpandedChange = {
                    dropdownStatus = !dropdownStatus
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = status,
                    onValueChange = {},
                    readOnly = true,
                    label = {
                        Text(stringResource(R.string.status))
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = dropdownStatus
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = dropdownStatus,
                    onDismissRequest = {
                        dropdownStatus = false
                    }
                ) {
                    daftarStatus.forEach { pilihan ->
                        DropdownMenuItem(
                            text = {
                                Text(pilihan)
                            },
                            onClick = {
                                status = pilihan
                                dropdownStatus = false
                            }
                        )
                    }
                }
            }

            // Pesan validasi.
            validationMessage?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Pesan error API.
            errorMessage?.let { pesan ->
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Tombol simpan perubahan.
            Button(
                onClick = {
                    val hargaAngka = harga.toIntOrNull()
                    val errorTanggalId = validasiTanggalEdit(tanggalLahir)

                    val errorTanggal = when (errorTanggalId) {
                        R.string.date_format_invalid ->
                            errorTanggalFormat

                        R.string.date_cannot_be_future ->
                            errorTanggalMasaDepan

                        else -> null
                    }

                    val error = when {
                        nama.isBlank() -> errorNama
                        errorTanggal != null -> errorTanggal
                        hargaAngka == null -> errorHargaAngka
                        hargaAngka < 0 -> errorHargaNegatif
                        else -> null
                    }

                    validationMessage = error

                    if (error == null) {
                        hewanViewModel.updateHewan(
                            token = token,
                            id = hewanId,
                            request = HewanRequest(
                                nama = nama.trim(),
                                jenis = jenis,
                                tanggal_lahir = tanggalLahir
                                    .trim()
                                    .ifBlank { null },
                                harga = hargaAngka!!,
                                status = status
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && formTerisi
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(stringResource(R.string.save_changes))
                }
            }

            // Tombol kembali.
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(stringResource(R.string.back))
            }
        }
    }
}