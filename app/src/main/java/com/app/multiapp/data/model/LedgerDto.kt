package com.app.multiapp.data.model

class LedgerDto {

	data class LedgerRequest (
		val date: String,		// 날짜
		val place: String,		// 장소
		val amount: Long,		// 금액
		val category: String,	// 지출 유형
		val bank: String,		// 은행
		val memo: String,		// 메모

    )

	data class LedgerResponse (
		val id: String,
		val date: String,		// 날짜
		val place: String,		// 장소
		val amount: Long,		// 금액
		val category: String,	// 지출 유형
		val bank: String,		// 은행
		val memo: String,		// 메모

	)
}