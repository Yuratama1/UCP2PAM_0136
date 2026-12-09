package com.ternakku.app.data.remote

import com.ternakku.app.data.model.HewanRequest
import com.ternakku.app.data.model.HewanResponse
import com.ternakku.app.data.model.HewanDetailResponse
import com.ternakku.app.data.model.DeleteHewanResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface HewanApiService {

    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String
    ): Response<HewanResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun createHewan(
        @Header("Authorization") token: String,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<DeleteHewanResponse>
}
