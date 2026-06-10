package com.app.multiapp.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetroFitClient {
	private const val BASE_URL = "https://your-backend-service.onrender.com/";

	private val retrofit = Retrofit.Builder()
		.baseUrl(BASE_URL)
		.addConverterFactory(GsonConverterFactory.create())
		.build()

	val apiService: LedgerApiService = retrofit.create(LedgerApiService::class.java)
}