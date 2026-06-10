package com.app.multiapp.data.api

import com.app.multiapp.data.model.LedgerDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface LedgerApiService {

	@GET("/api/ledger")
	suspend fun getLedgerList(
		@Query("year") year: Int,
		@Query("month") month: Int,
	): List<LedgerDto.LedgerResponse>

	@POST("/api/ledger")
	suspend fun saveLedgerItem(
		@Body request: LedgerDto.LedgerRequest
	): LedgerDto.LedgerResponse

}