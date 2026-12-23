package com.rakha.catatanku123.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rakha.catatanku123.data.AuthPreferences
import com.rakha.catatanku123.data.CatatanRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: CatatanRepository,
    private val authPreferences: AuthPreferences
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Email dan password wajib diisi."
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            infoMessage = null
            val result = repository.login(email, password)
            isLoading = false
            result.onFailure {
                errorMessage = it.message ?: "Login gagal."
            }
        }
    }

    fun register(nama: String, email: String, password: String, onSuccess: () -> Unit) {
        if (nama.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Semua kolom registrasi wajib diisi."
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            infoMessage = null
            val result = repository.register(nama, email, password)
            isLoading = false
            result.onSuccess {
                infoMessage = "Pendaftaran berhasil! Silakan login."
                onSuccess()
            }.onFailure {
                errorMessage = it.message ?: "Registrasi gagal."
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authPreferences.hapusSesi()
        }
    }

    fun clearMessages() {
        errorMessage = null
        infoMessage = null
    }
}
