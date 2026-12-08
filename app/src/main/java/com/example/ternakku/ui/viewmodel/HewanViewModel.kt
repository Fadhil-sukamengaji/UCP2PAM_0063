package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanItem
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val allHewan: List<HewanItem> = emptyList(),
    val filteredHewan: List<HewanItem> = emptyList(),
    val searchQuery: String = "",
    val selectedHewan: HewanItem? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {
    var uiState by mutableStateOf(HewanUiState())
        private set

    fun getUsername(): String = repository.getUsername()

    fun loadHewan() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.getAllHewan()
            uiState = result.fold(
                onSuccess = { list ->
                    val filtered = filterList(list, uiState.searchQuery)
                    uiState.copy(isLoading = false, allHewan = list, filteredHewan = filtered)
                },
                onFailure = {
                    uiState.copy(isLoading = false, errorMessage = it.message)
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        val filtered = filterList(uiState.allHewan, query)
        uiState = uiState.copy(searchQuery = query, filteredHewan = filtered)
    }

    private fun filterList(list: List<HewanItem>, query: String): List<HewanItem> {
        if (query.isBlank()) return list
        return list.filter {
            it.nama.contains(query, ignoreCase = true) ||
                    it.jenis.contains(query, ignoreCase = true) ||
                    it.status.contains(query, ignoreCase = true)
        }
    }

    fun getHewanById(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, selectedHewan = null)
            val result = repository.getHewanById(id)
            uiState = result.fold(
                onSuccess = { uiState.copy(isLoading = false, selectedHewan = it) },
                onFailure = { uiState.copy(isLoading = false, errorMessage = it.message) }
            )
        }
    }

    fun clearSelectedHewan() {
        uiState = uiState.copy(selectedHewan = null)
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            uiState = uiState.copy(errorMessage = "Nama, jenis, dan harga (> 0) wajib diisi dengan benar")
            return
        }
        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifEmpty { null },
            harga = harga,
            status = status
        )
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.createHewan(request)
            uiState = result.fold(
                onSuccess = { msg ->
                    loadHewan()
                    onSuccess()
                    uiState.copy(isLoading = false, actionMessage = msg)
                },
                onFailure = { uiState.copy(isLoading = false, errorMessage = it.message) }
            )
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            uiState = uiState.copy(errorMessage = "Nama, jenis, dan harga (> 0) wajib diisi dengan benar")
            return
        }
        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifEmpty { null },
            harga = harga,
            status = status
        )
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.updateHewan(id, request)
            uiState = result.fold(
                onSuccess = { msg ->
                    loadHewan()
                    onSuccess()
                    uiState.copy(isLoading = false, actionMessage = msg)
                },
                onFailure = { uiState.copy(isLoading = false, errorMessage = it.message) }
            )
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repository.deleteHewan(id)
            uiState = result.fold(
                onSuccess = { msg ->
                    loadHewan()
                    uiState.copy(isLoading = false, actionMessage = msg)
                },
                onFailure = { uiState.copy(isLoading = false, errorMessage = it.message) }
            )
        }
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, actionMessage = null)
    }
}