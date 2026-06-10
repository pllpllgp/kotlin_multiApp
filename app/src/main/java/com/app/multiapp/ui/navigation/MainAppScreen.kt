package com.app.multiapp.ui.navigation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.multiapp.ui.calender.LedgerCalendarScreen
import com.app.multiapp.ui.health.HealthScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
	val navController = rememberNavController()
	val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
	val scope = rememberCoroutineScope()

	ModalNavigationDrawer(
		drawerState = drawerState,
		drawerContent = {
			ModalDrawerSheet {
				Spacer(Modifier.height(24.dp))
				Text(text = "용쿠의 앱 메뉴", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
				HorizontalDivider()

				NavigationDrawerItem(
					label = { Text("가계부") },
					selected = false,
					onClick = {
						navController.navigate("ledger") { launchSingleTop = true }
						scope.launch { drawerState.close() }
					},
					modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
				)

				NavigationDrawerItem(
					label = { Text("새로운 기능") },
					selected = false,
					onClick = {
						navController.navigate("new_feature") { launchSingleTop = true }
						scope.launch { drawerState.close() }
					},
					modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
				)
			}
		}
	) {
		Scaffold (
			topBar = {
				TopAppBar(
					title = { Text("나의 종합 관리 앱", fontWeight = FontWeight.Bold) },
					colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
					navigationIcon = {
						IconButton(onClick = { scope.launch { drawerState.open() } }) {
							Icon(Icons.Filled.Menu, contentDescription = "메뉴 열기")
						}
					}
				)
			}
		) { innerPadding ->
			NavHost(
				navController = navController,
				startDestination = "ledger",
				modifier = Modifier.padding(innerPadding)
			) {
				composable("ledger") { LedgerCalendarScreen() }
				composable("new_feature") { HealthScreen() }
			}
		}
	}
}