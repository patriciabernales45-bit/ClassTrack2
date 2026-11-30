
package com.example.classtrack

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

    var tab by rememberSaveable { mutableIntStateOf(0) }

    // Controls whether Schedule opens in Daily or Weekly mode
    var scheduleMode by rememberSaveable {
        mutableStateOf("daily")
    }

    val haptic = LocalHapticFeedback.current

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
            .background(Cream)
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
            color = androidx.compose.ui.graphics.Color.White,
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

                                if (vm.prefs.flag("hap")) {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.TextHandleMove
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
                            if (tab == i) Navy else GrayIcon,
                            28.dp
                        )
                    }
                }
            }
        }
    }
}
