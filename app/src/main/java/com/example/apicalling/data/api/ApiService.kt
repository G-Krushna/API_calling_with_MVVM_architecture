package com.example.apicalling.data.api

import com.example.apicalling.model.Product
import retrofit2.http.GET

interface ApiService {

    @GET("products")
    suspend fun getProducts(): List<Product>
}