package com.example.corpaliv.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.Repository.FraseRepository
import com.example.corpaliv.model.FraseResponse
import kotlinx.coroutines.launch

class FraseViewModel(private val repository: FraseRepository = FraseRepository()) : ViewModel() {


    var frase by mutableStateOf<FraseResponse?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    fun cargarFrase() {
        viewModelScope.launch {
            cargando = true
            error = null

            try {
                frase = repository.obtenerFrase()
            } catch (e: Exception) {
                error = "No se pudo cargar la frase."
            } finally {
                cargando = false
            }
        }
    }
}