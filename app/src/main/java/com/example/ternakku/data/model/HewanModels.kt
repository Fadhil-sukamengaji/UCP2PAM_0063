package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class HewanItem(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<HewanItem>?
)

data class HewanSingleResponse(
    val success: Boolean,
    val message: String,
    val data: HewanItem?
)

data class DeleteResponse(
    val success: Boolean,
    val message: String
)