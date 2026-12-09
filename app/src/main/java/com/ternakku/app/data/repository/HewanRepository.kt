package com.ternakku.app.data.repository

import com.ternakku.app.data.model.HewanRequest
import com.ternakku.app.data.remote.ApiClient
import com.ternakku.app.data.remote.HewanApiService

class HewanRepository {

    private val apiService = ApiClient.retrofit
        .create(HewanApiService::class.java)

    suspend fun getAllHewan(token: String) =
        apiService.getAllHewan("Bearer $token")

    suspend fun getHewanById(token: String, id: Int) =
        apiService.getHewanById("Bearer $token", id)

    suspend fun createHewan(
        token: String,
        request: HewanRequest
    ) = apiService.createHewan("Bearer $token", request)

    suspend fun updateHewan(
        token: String,
        id: Int,
        request: HewanRequest
    ) = apiService.updateHewan("Bearer $token", id, request)

    suspend fun deleteHewan(token: String, id: Int) =
        apiService.deleteHewan("Bearer $token", id)
}
