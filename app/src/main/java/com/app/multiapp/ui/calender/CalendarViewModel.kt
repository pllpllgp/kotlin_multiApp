package com.app.multiapp.ui.calender

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.multiapp.data.model.LedgerDto
import com.app.multiapp.data.api.LedgerApiService
import com.app.multiapp.data.api.RetroFitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDate
import java.time.YearMonth

class CalendarViewModel : ViewModel() {
	var currentMonth = MutableStateFlow(YearMonth.now())

	private val _selectedDate = MutableStateFlow<LocalDate?>(null)
	val selectedDate: StateFlow<LocalDate?> = _selectedDate.asStateFlow()

	private val _showDialog = MutableStateFlow(false)
	val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

	private val _ledgerList = MutableStateFlow<List<LedgerDto.LedgerResponse>>(emptyList())
	val ledgerList: StateFlow<List<LedgerDto.LedgerResponse>> = _ledgerList.asStateFlow()

	// [3] 사용자 이벤트 처리 및 서버 통신 비즈니스 로직
	fun onDateSelected(date: LocalDate) {
		_selectedDate.value = date
		_showDialog.value = true
	}

	fun dismissDialog() {
		_showDialog.value = false
	}

	fun fetchLedgerItems() {
		val year = currentMonth.value.year
		val month = currentMonth.value.monthValue

		viewModelScope.launch() {
			try {
				val response = RetroFitClient.apiService.getLedgerList(year, month)
				_ledgerList.value = response
			} catch (e: Exception) {
				e.printStackTrace()
			}
		}
	}

	fun saveLedgerItem(place: String, amount: Long, category: String, bank: String, memo: String) {
		val dateString = _selectedDate.value?.toString() ?: return
		val request = LedgerDto.LedgerRequest(dateString, place, amount, category, bank, memo)

		viewModelScope.launch {
			try {
				RetroFitClient.apiService.saveLedgerItem(request)
				_showDialog.value = false
				fetchLedgerItems()
			} catch (e: Exception) {
				e.printStackTrace()
			}
		}
	}

	fun changeMonth(increment: Int) {
		currentMonth.value =
		if (increment > 0) {
			currentMonth.value.plusMonths(1)
		} else {
			currentMonth.value.minusMonths(1)
		}

		fetchLedgerItems()
	}
}