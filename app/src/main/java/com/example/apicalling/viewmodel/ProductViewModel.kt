package com.example.apicalling.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apicalling.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<ProductUIState>(
            ProductUIState.Idle
        )

    val uiState: StateFlow<ProductUIState> =
        _uiState.asStateFlow()

    fun loadProducts() {

        viewModelScope.launch {

            _uiState.value =
                ProductUIState.Loading

            try {

                val products =
                    repository.getProducts()

                _uiState.value =
                    ProductUIState.Success(products)

            } catch (e: Exception) {

                Log.e(
                    "API_ERROR",
                    e.stackTraceToString()
                )

                _uiState.value =
                    ProductUIState.Error(
                        e.message ?: "Error"
                    )
            }
        }
    }
}