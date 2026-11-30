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

/** Holds the 4 main tabs (Home, Schedule, Reminders, Profile) and the floating bottom bar. */
@Composable
fun MainScreen(vm: AppViewModel, nav: NavController) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current

    // REAL-TIME: every 30 seconds reload everything from MySQL
    LaunchedEffect(Unit) { while (true) { vm.refresh(); delay(30_000) } }

    // phone Back button: from Schedule / Reminders / Profile go to Home first
    BackHandler(enabled = tab != 0) { tab = 0 }

    Box(Modifier.fillMaxSize().background(Cream)) {
        Box(Modifier.fillMaxSize().padding(bottom = 92.dp)) {
            when (tab) {
                0 -> HomeScreen(vm, nav) { tab = it }
                1 -> ScheduleScreen(vm, nav)
                2 -> RemindersScreen(vm, nav)
                else -> ProfileScreen(vm, nav) { tab = it }
            }
        }
        // ----- floating bottom bar -----
        FloatCard(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp).fillMaxWidth().height(60.dp),
            color = androidx.compose.ui.graphics.Color.White, elevation = 12.dp, radius = 30.dp) {
            Row(Modifier.fillMaxSize()) {
                listOf(R.drawable.ic_home, R.drawable.ic_calendar, R.drawable.ic_bell, R.drawable.ic_person).forEachIndexed { i, icon ->
                    Box(Modifier.weight(1f).fillMaxHeight().clickable {
                        if (vm.prefs.flag("hap")) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)   // Settings > Haptics
                        tab = i
                    }, Alignment.Center) { Ic(icon, if (tab == i) Navy else GrayIcon, 28.dp) }
                }
            }
        }
    }
}
