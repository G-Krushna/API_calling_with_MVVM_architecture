package com.example.apicalling.viewmodel

import com.example.apicalling.model.Product

sealed class ProductUIState {

    object Idle : ProductUIState()

    object Loading : ProductUIState()

    data class Success(
        val products: List<Product>
    ) : ProductUIState()

    data class Error(
        val message: String
    ) : ProductUIState()
}