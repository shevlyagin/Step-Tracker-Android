package com.shevlyagin.steptracker.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.shevlyagin.steptracker.R
import com.shevlyagin.steptracker.rememberStepTrackerState
import com.shevlyagin.steptracker.ui.AddStepsScreen
import com.shevlyagin.steptracker.ui.DashboardScreen
import com.shevlyagin.steptracker.ui.GoalsScreen
import com.shevlyagin.steptracker.ui.StatisticsScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationWrapper(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(Routes.Dashboard)
    val stepTrackerState = rememberStepTrackerState()
    var selectedMonth by remember { mutableStateOf(1) }
    var selectedDay by remember { mutableStateOf(1) }
    val currentRoute = backStack.last() as Routes

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    fun selectRoute(route: Routes) {
        navigateTo(backStack, route)
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        modifier = modifier.fillMaxSize(),
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Step Tracker", modifier = Modifier.padding(16.dp))
                HorizontalDivider()
                DrawerItem(
                    label = "Dashboard",
                    iconResource = R.drawable.ic_dashboard,
                    selected = currentRoute == Routes.Dashboard,
                    onClick = { selectRoute(Routes.Dashboard) }
                )
                DrawerItem(
                    label = "Add Steps",
                    iconResource = R.drawable.ic_add_steps,
                    selected = currentRoute == Routes.AddSteps,
                    onClick = { selectRoute(Routes.AddSteps) }
                )
                DrawerItem(
                    label = "Statistics",
                    iconResource = R.drawable.ic_statistics,
                    selected = currentRoute == Routes.Statistics,
                    onClick = { selectRoute(Routes.Statistics) }
                )
                DrawerItem(
                    label = "Goals",
                    iconResource = R.drawable.ic_goals,
                    selected = currentRoute == Routes.Goals,
                    onClick = { selectRoute(Routes.Goals) }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Step Tracker") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_menu),
                                contentDescription = "Open navigation menu"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.padding(innerPadding),
                onBack = {
                    if (backStack.size > 1) backStack.removeLastOrNull()
                },
                entryProvider = entryProvider {
                    entry<Routes.Dashboard> {
                        DashboardScreen(
                            steps = stepTrackerState.getSteps(selectedMonth, selectedDay),
                            dailyGoal = stepTrackerState.dailyGoal,
                            selectedMonth = selectedMonth,
                            selectedDay = selectedDay,
                            onMonthChange = { selectedMonth = it },
                            onDayChange = { selectedDay = it }
                        )
                    }
                    entry<Routes.AddSteps> {
                        AddStepsScreen(
                            selectedMonth = selectedMonth,
                            selectedDay = selectedDay,
                            savedSteps = stepTrackerState.getSteps(selectedMonth, selectedDay),
                            onMonthChange = { selectedMonth = it },
                            onDayChange = { selectedDay = it },
                            onSaveSteps = { steps ->
                                stepTrackerState.saveSteps(selectedMonth, selectedDay, steps)
                            }
                        )
                    }
                    entry<Routes.Statistics> {
                        StatisticsScreen(
                            selectedMonth = selectedMonth,
                            totalSteps = stepTrackerState.totalSteps(selectedMonth),
                            averageSteps = stepTrackerState.averageSteps(selectedMonth),
                            maximumSteps = stepTrackerState.maximumSteps(selectedMonth),
                            bestStreak = stepTrackerState.bestStreak(selectedMonth),
                            distanceInKilometers =
                                stepTrackerState.distanceInKilometers(selectedMonth),
                            caloriesBurned = stepTrackerState.caloriesBurned(selectedMonth),
                            onMonthChange = { selectedMonth = it }
                        )
                    }
                    entry<Routes.Goals> {
                        GoalsScreen(
                            currentGoal = stepTrackerState.dailyGoal,
                            onSaveGoal = stepTrackerState::updateDailyGoal
                        )
                    }
                }
            )
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
}

@Composable
private fun DrawerItem(
    label: String,
    iconResource: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                painter = painterResource(iconResource),
                contentDescription = null
            )
        },
        label = { Text(label) }
    )
}

internal fun navigateTo(backStack: MutableList<NavKey>, route: Routes) {
    if (backStack.lastOrNull() == route) return

    val existingIndex = backStack.indexOf(route)
    if (existingIndex >= 0) {
        while (backStack.lastIndex > existingIndex) {
            backStack.removeLastOrNull()
        }
    } else {
        backStack.add(route)
    }
}
