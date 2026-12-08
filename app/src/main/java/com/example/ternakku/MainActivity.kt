package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.TernakRepository
import com.example.ternakku.ui.navigation.TernakNavGraph
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel
import com.example.ternakku.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val apiService = RetrofitClient.getApiService(sessionManager)
        val repository = TernakRepository(apiService, sessionManager)
        val factory = ViewModelFactory(repository)

        setContent {
            TernakKUTheme {
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                val hewanViewModel: HewanViewModel = viewModel(factory = factory)

                TernakNavGraph(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}