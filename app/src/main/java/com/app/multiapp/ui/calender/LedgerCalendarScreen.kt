package com.app.multiapp.ui.calender

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LedgerCalendarScreen(
	viewModel: CalendarViewModel = viewModel()
) {
	val currentMonth by viewModel.currentMonth.collectAsState()
	val selectedDate by viewModel.selectedDate.collectAsState()
	val showDialog by viewModel.showDialog.collectAsState()
	val ledgerList by viewModel.ledgerList.collectAsState()

	LaunchedEffect(Unit) {
		viewModel.fetchLedgerItems()
	}

	Column(
		modifier = Modifier
		.fillMaxSize()
		.padding(16.dp),
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalAlignment = Alignment.CenterVertically
		) {
			IconButton(onClick = { viewModel.changeMonth(-1) }) {
				Text("<", fontSize = 20.sp, fontWeight = FontWeight.Bold)
			}
			Text(
				text = "${currentMonth.year}년 ${currentMonth.monthValue}월",
				fontSize = 22.sp,
				fontWeight = FontWeight.Bold
			)
			IconButton(onClick = { viewModel.changeMonth(1) }) {
				Text(">", fontSize = 20.sp, fontWeight = FontWeight.Bold)
			}
		}

		Spacer(modifier = Modifier.height(16.dp))

		val daysOfWeek = listOf("일", "월", "화", "수", "목", "금", "토")
		Row(modifier = Modifier.fillMaxWidth()) {
			daysOfWeek.forEach { day ->
				Text(
					text = day,
					modifier = Modifier.weight(1f),
					textAlign = TextAlign.Center,
					fontWeight = FontWeight.Bold,
					color = when (day) {
						"일" -> Color.Red
						"토" -> Color.Blue
						else -> MaterialTheme.colorScheme.onBackground
					}
				)
			}
		}

		Spacer(modifier = Modifier.height(8.dp))

		val firstDayOfWeek = currentMonth.atDay(1).dayOfWeek.value % 7
		val daysInMonth = currentMonth.lengthOfMonth()
		val totalSlots = firstDayOfWeek + daysInMonth

		LazyVerticalGrid(
			columns = GridCells.Fixed(7),
			modifier = Modifier.fillMaxWidth()
		) {
			items(totalSlots) { index ->
				if (index >= firstDayOfWeek) {
					val day = index - firstDayOfWeek + 1
					val date = currentMonth.atDay(day)

					val todaysItems = ledgerList.filter { it.date == date.toString() }

					Box(
						modifier = Modifier
							.aspectRatio(0.8f) // 칸 비율 (살짝 길쭉하게)
							.padding(2.dp)
							.background(
								color = if (selectedDate == date) MaterialTheme.colorScheme.primaryContainer
								else Color.Transparent
							)
							.clickable { viewModel.onDateSelected(date) }, // 날짜 클릭 이벤트
						contentAlignment = Alignment.TopCenter
					) {
						Column(horizontalAlignment = Alignment.CenterHorizontally) {
							Text(
								text = day.toString(),
								color = if (selectedDate == date) MaterialTheme.colorScheme.primary
								else MaterialTheme.colorScheme.onBackground,
								fontWeight = if (selectedDate == date) FontWeight.Bold else FontWeight.Normal,
								modifier = Modifier.padding(top = 4.dp)
							)
							// 서버에서 받아온 데이터가 있다면 빨간 점 표시
							if (todaysItems.isNotEmpty()) {
								Spacer(modifier = Modifier.height(4.dp))
								Box(
									modifier = Modifier
										.size(6.dp)
										.background(Color.Red, shape = CircleShape)
								)
							}
						}
					}
				} else {
					Spacer(modifier = Modifier.aspectRatio(0.8f))
				}
			}
		}
	}

	if (showDialog) {
		LedgerInputDialog(
			onDismiss = { viewModel.dismissDialog() },
			onSave = { place, amount, category, bank, memo ->
				viewModel.saveLedgerItem(place, amount, category, bank, memo)
			}
		)
	}
}

@Composable
fun LedgerInputDialog(
	onDismiss: () -> Unit,
	onSave: (String, Long, String, String, String) -> Unit
) {
	var place by remember { mutableStateOf("") }
	var amount by remember { mutableStateOf("") }
	var isExpense by remember { mutableStateOf(true) }
	var category by remember { mutableStateOf("") }
	var bank by remember { mutableStateOf("") }
	var memo by remember { mutableStateOf("") }

	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text("가계부 내역 입력", fontWeight = FontWeight.Bold) },
		text = {
			Column {
				Row(verticalAlignment = Alignment.CenterVertically) {
					RadioButton(selected = isExpense, onClick = { isExpense = true })
					Text("지출")
					Spacer(modifier = Modifier.width(16.dp))
					RadioButton(selected = !isExpense, onClick = { isExpense = false })
					Text("수입")
				}

				OutlinedTextField(
					value = amount,
					onValueChange = { amount = it },
					label = { Text("금액 (원)") },
					keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
					singleLine = true,
					modifier = Modifier.fillMaxWidth()
				)
				Spacer(modifier = Modifier.height(8.dp))

				OutlinedTextField(
					value = category,
					onValueChange = { category = it },
					label = { Text("카테고리 (예: 식비, 교통비)") },
					singleLine = true,
					modifier = Modifier.fillMaxWidth()
				)
				Spacer(modifier = Modifier.height(8.dp))

				// [메모 입력]
				OutlinedTextField(
					value = memo,
					onValueChange = { memo = it },
					label = { Text("메모") },
					modifier = Modifier.fillMaxWidth()
				)
			}
		},
		confirmButton = {
			Button(
				onClick = {
					val amountLong = amount.toLongOrNull() ?: 0L
					if (amountLong > 0) {
						onSave(place, amountLong, category, bank, memo)
					}
				}
			) {
				Text("저장")
			}
		},
		dismissButton = {
			TextButton(onClick = onDismiss) {
				Text("취소")
			}
		}
	)
}