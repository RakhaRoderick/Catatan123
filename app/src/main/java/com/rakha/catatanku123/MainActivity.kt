package com.rakha.catatanku123

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rakha.catatanku123.data.AuthPreferences
import com.rakha.catatanku123.data.CatatanRepository
import com.rakha.catatanku123.data.PengaturanDataStore
import com.rakha.catatanku123.ui.AuthScreen
import com.rakha.catatanku123.ui.AuthViewModel
import com.rakha.catatanku123.ui.CatatanScreen
import com.rakha.catatanku123.ui.CatatanViewModel
import com.rakha.catatanku123.ui.theme.Catatanku123Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val pengaturan = PengaturanDataStore(applicationContext)
        val authPreferences = AuthPreferences(applicationContext)
        val repository = CatatanRepository(pengaturan, authPreferences)

        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(CatatanViewModel::class.java) -> {
                        CatatanViewModel(repository) as T
                    }
                    modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                        AuthViewModel(repository, authPreferences) as T
                    }
                    else -> throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }

        setContent {
            Catatanku123Theme {
                val token by authPreferences.tokenFlow.collectAsState(initial = null)
                val authViewModel: AuthViewModel = viewModel(factory = factory)

                if (token.isNullOrBlank()) {
                    AuthScreen(viewModel = authViewModel)
                } else {
                    // Pakai key = token biar saat ganti akun, daftar catatan otomatis di-refresh
                    val catatanViewModel: CatatanViewModel = viewModel(
                        key = token,
                        factory = factory
                    )
                    CatatanScreen(
                        viewModel = catatanViewModel,
                        onLogout = { authViewModel.logout() }
                    )
                }
            }
        }
    }
}