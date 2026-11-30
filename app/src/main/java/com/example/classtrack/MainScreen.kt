
package com.example.classtrack

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@Composable
fun MainScreen(vm: AppViewModel, nav: NavController) {

    var tab by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Controls whether Schedule opens in Daily or Weekly mode
    var scheduleMode by rememberSaveable {
        mutableStateOf("daily")
    }

    val haptic = LocalHapticFeedback.current
    val backgroundColor = MaterialTheme.colorScheme.background
    val navBarColor = MaterialTheme.colorScheme.surface
    val selectedColor = MaterialTheme.colorScheme.primary
    val unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant

    LaunchedEffect(Unit) {
        while (true) {
            vm.refresh()
            delay(30_000)
        }
    }

    BackHandler(enabled = tab != 0) {
        tab = 0
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {

        Box(
            Modifier
                .fillMaxSize()
                .padding(bottom = 92.dp)
        ) {

            when (tab) {

                0 -> HomeScreen(
                    vm = vm,
                    nav = nav,
                    openTab = { tab = it },
                    openSchedule = { mode ->
                        scheduleMode = mode
                        tab = 1
                    }
                )

                1 -> ScheduleScreen(
                    vm = vm,
                    nav = nav,
                    initialMode = scheduleMode
                )

                2 -> RemindersScreen(vm, nav)

                else -> ProfileScreen(vm, nav) {
                    tab = it
                }
            }
        }

        // FLOATING BOTTOM NAVIGATION BAR
        FloatCard(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
                .fillMaxWidth()
                .height(60.dp),
            color = navBarColor,
            elevation = 12.dp,
            radius = 30.dp
        ) {

            Row(Modifier.fillMaxSize()) {

                listOf(
                    R.drawable.ic_home,
                    R.drawable.ic_calendar,
                    R.drawable.ic_bell,
                    R.drawable.ic_person
                ).forEachIndexed { i, icon ->

                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {

                                // Actual haptic feedback follows Settings
                                if (vm.settings.haptics) {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.LongPress
                                    )
                                }

                                if (i == 1) {
                                    scheduleMode = "daily"
                                }

                                tab = i
                            },
                        Alignment.Center
                    ) {

                        Ic(
                            icon,
                            if (tab == i) selectedColor
                            else unselectedColor,
                            28.dp
                        )
                    }
                }
            }
        }
    }
}
