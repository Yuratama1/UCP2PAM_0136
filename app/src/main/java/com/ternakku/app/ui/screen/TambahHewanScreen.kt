package com.ternakku.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ternakku.app.data.model.HewanRequest
import com.ternakku.app.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun validasiTanggal(tanggal: String): String? {
    if (tanggal.isBlank()) {
        return null
    }

    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    format.isLenient = false

    val tanggalInput = try {
        format.parse(tanggal)
    } catch (e: Exception) {
        null
    } ?: return "Format tanggal tidak valid (YYYY-MM-DD)"

    if (format.format(tanggalInput) != tanggal) {
        return "Format tanggal tidak valid (YYYY-MM-DD)"
    }

    val tanggalHariIni = format.format(Date())

    if (tanggal > tanggalHariIni) {
        return "Tanggal lahir tidak boleh melebihi hari ini"
    }

    return null
}

@Composable
fun TambahHewanScreen(
    token: String,
    onBack: () -> Unit,
    hewanViewModel: HewanViewModel
) {
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("Sapi") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }

    var dropdownJenis by remember { mutableStateOf(false) }
    var dropdownStatus by remember { mutableStateOf(false) }

    var validationMessage by remember {
        mutableStateOf<String?>(null)
    }

    val jenisHewan = listOf(
        "Sapi",
        "Kambing",
        "Domba",
        "Kerbau",
        "Ayam"
    )

    val daftarStatus = listOf(
        "tersedia",
        "terjual"
    )

    val isLoading = hewanViewModel.isLoading
    val errorMessage = hewanViewModel.errorMessage
    val successMessage = hewanViewModel.successMessage

    // Membersihkan pesan lama ketika halaman dibuka
    LaunchedEffect(Unit) {
        hewanViewModel.clearMessages()
    }

    // Kembali setelah data berhasil ditambahkan
    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Tambah Data Hewan",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Lengkapi informasi hewan yang ingin ditambahkan."
        )

        OutlinedTextField(
            value = nama,
            onValueChange = {
                nama = it
                validationMessage = null
            },
            label = { Text("Nama Hewan") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Dropdown jenis hewan
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = jenis,
                onValueChange = {},
                readOnly = true,
                label = { Text("Jenis Hewan") },
                trailingIcon = {
                    Text("▼")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        dropdownJenis = true
                    }
            )

            DropdownMenu(
                expanded = dropdownJenis,
                onDismissRequest = {
                    dropdownJenis = false
                }
            ) {
                jenisHewan.forEach { pilihan ->
                    DropdownMenuItem(
                        text = { Text(pilihan) },
                        onClick = {
                            jenis = pilihan
                            dropdownJenis = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = tanggalLahir,
            onValueChange = {
                tanggalLahir = it
                validationMessage = null
            },
            label = { Text("Tanggal Lahir (Opsional)") },
            placeholder = { Text("YYYY-MM-DD") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text(
            text = "Kosongkan jika tanggal lahir tidak diketahui.",
            style = MaterialTheme.typography.bodySmall
        )

        OutlinedTextField(
            value = harga,
            onValueChange = {
                harga = it
                validationMessage = null
            },
            label = { Text("Harga (Rp)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )

        // Dropdown status
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = status,
                onValueChange = {},
                readOnly = true,
                label = { Text("Status") },
                trailingIcon = {
                    Text("▼")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        dropdownStatus = true
                    }
            )

            DropdownMenu(
                expanded = dropdownStatus,
                onDismissRequest = {
                    dropdownStatus = false
                }
            ) {
                daftarStatus.forEach { pilihan ->
                    DropdownMenuItem(
                        text = { Text(pilihan) },
                        onClick = {
                            status = pilihan
                            dropdownStatus = false
                        }
                    )
                }
            }
        }

        // Pesan validasi
        if (validationMessage != null) {
            Text(
                text = validationMessage!!,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Pesan error dari API
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Tombol simpan
        Button(
            onClick = {
                val hargaAngka = harga.toIntOrNull()
                val errorTanggal = validasiTanggal(tanggalLahir)

                val error = when {
                    nama.isBlank() ->
                        "Nama hewan wajib diisi"

                    errorTanggal != null ->
                        errorTanggal

                    hargaAngka == null ->
                        "Harga harus berupa angka"

                    hargaAngka < 0 ->
                        "Harga tidak boleh negatif"

                    else -> null
                }

                validationMessage = error

                if (error == null) {
                    hewanViewModel.createHewan(
                        token = token,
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
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text("Simpan Data")
            }
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Kembali")
        }
    }
}