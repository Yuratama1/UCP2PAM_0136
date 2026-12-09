package com.ternakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.ternakku.app.data.model.Hewan
import com.ternakku.app.data.model.HewanRequest
import com.ternakku.app.data.repository.HewanRepository
import kotlinx.coroutines.launch

class HewanViewModel : ViewModel() {

    private val repository = HewanRepository()

    var daftarHewan by mutableStateOf<List<Hewan>>(emptyList())
        private set

    var hewanTerpilih by mutableStateOf<Hewan?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    // Mengambil seluruh data hewan
    fun getAllHewan(token: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val response = repository.getAllHewan(token)

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {
                        daftarHewan = result.data
                    } else {
                        errorMessage = "Respons server kosong"
                    }
                } else {
                    errorMessage =
                        "Gagal mengambil data (${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }

    // Mengambil detail satu hewan
    fun getHewanById(token: String, id: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            hewanTerpilih = null

            try {
                val response = repository.getHewanById(token, id)

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {
                        hewanTerpilih = result.data
                    } else {
                        errorMessage = "Respons detail hewan kosong"
                    }
                } else {
                    errorMessage =
                        "Gagal mengambil detail (${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }

    // Menambahkan data hewan
    fun createHewan(token: String, request: HewanRequest) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            try {
                val response = repository.createHewan(token, request)

                if (response.isSuccessful) {
                    successMessage = response.body()?.message
                        ?: "Data hewan berhasil ditambahkan"

                    val listResponse = repository.getAllHewan(token)

                    if (listResponse.isSuccessful) {
                        listResponse.body()?.let {
                            daftarHewan = it.data
                        }
                    }
                } else {
                    errorMessage =
                        "Gagal menambahkan data (${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }

    // Memperbarui data hewan
    fun updateHewan(
        token: String,
        id: Int,
        request: HewanRequest
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            try {
                val response =
                    repository.updateHewan(token, id, request)

                if (response.isSuccessful) {
                    successMessage = response.body()?.message
                        ?: "Data hewan berhasil diperbarui"

                    val listResponse = repository.getAllHewan(token)

                    if (listResponse.isSuccessful) {
                        listResponse.body()?.let {
                            daftarHewan = it.data
                        }
                    }
                } else {
                    errorMessage =
                        "Gagal memperbarui data (${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }

    // Menghapus data hewan
    fun deleteHewan(token: String, id: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            try {
                val response =
                    repository.deleteHewan(token, id)

                if (response.isSuccessful) {
                    successMessage = response.body()?.message
                        ?: "Data hewan berhasil dihapus"

                    val listResponse = repository.getAllHewan(token)

                    if (listResponse.isSuccessful) {
                        listResponse.body()?.let {
                            daftarHewan = it.data
                        }
                    }
                } else {
                    errorMessage =
                        "Gagal menghapus data (${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }
}