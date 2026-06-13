package com.example.apicalling.data.repository

import com.example.apicalling.data.api.ApiService

class ProductRepository(
    private val api: ApiService
) {

    suspend fun getProducts() =
        api.getProducts()
}