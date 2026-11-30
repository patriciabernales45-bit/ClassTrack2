
package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

/**
 * SCHEDULE: Daily / Weekly
 * Small day tiles that scroll sideways.
 * Calendar icon and ONE Add Class button.
 */
@Composable
fun ScheduleScreen(vm: AppViewModel, nav: NavController) {

    var weekly by remember { mutableStateOf(false) }

    // 1 = Sunday ... 7 = Saturday
    var sel by remember {
        mutableIntStateOf(
            Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        )
    }

    var showCal by remember { mutableStateOf(false) }

    var now by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }

    val all = vm.classes

    val currentCalendar = Calendar.getInstance().apply {
        timeInMillis = now
    }

    val todayDow = currentCalendar.get(Calendar.DAY_OF_WEEK)

    val nowMin =
        currentCalendar.get(Calendar.HOUR_OF_DAY) * 60 +
                currentCalendar.get(Calendar.MINUTE)

    val rowState = rememberLazyListState()

    LaunchedEffect(sel) {
        rowState.animateScrollToItem(maxOf(0, sel - 3))
    }

    // Start of the current week (Sunday first)
    val start = Calendar.getInstance().apply {
        add(
            Calendar.DAY_OF_YEAR,
            -(get(Calendar.DAY_OF_WEEK) - 1)
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 21.dp)
            .padding(top = 20.dp)
    ) {

        // HEADER
        Row(verticalAlignment = Alignment.CenterVertically) {

            TitleText(
                "Schedule",
                modifier = Modifier.weight(1f)
            )

            Ic(
                R.drawable.ic_calendar,
                Navy,
                25.dp,
                Modifier.clickable {
                    showCal = true
                }
            )
        }

        // DAILY / WEEKLY SWITCH
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(50.dp)
                .background(
                    Color(0xFFE6E1D3),
                    RoundedCornerShape(26.dp)
                )
                .border(
                    1.dp,
                    Color(0xFFD9D3C4),
                    RoundedCornerShape(26.dp)
                )
                .padding(4.dp)
        ) {

            SegItem("Daily", !weekly) {
                weekly = false
            }

            SegItem("Weekly", weekly) {
                weekly = true
            }
        }

        // HORIZONTAL DAY TILES
        LazyRow(
            state = rowState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 10.dp)
        ) {

            items(7) { i ->

                val day = i + 1

                val d = (start.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, i)
                }

                val hasClasses = all.any {
                    it.hasDay(day)
                }

                val selected = if (weekly) {
                    hasClasses || day == sel
                } else {
                    day == sel
                }

                DayTile(
                    label = Util.SHORT[i],
                    date = d.get(Calendar.DAY_OF_MONTH),
                    on = selected
                ) {
                    sel = day
                }
            }
        }

        // CLASS LIST
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {

            var any = false

            for (day in 1..7) {

                if (!weekly && day != sel) continue

                val list = all
                    .filter { it.hasDay(day) }
                    .sortedBy { it.startMin }

                if (list.isEmpty()) continue

                any = true

                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .then(
                            if (weekly) {
                                Modifier
                                    .background(
                                        Color(0xFFEFEBE3),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(10.dp)
                            } else {
                                Modifier
                            }
                        )
                ) {

                    Text(
                        Util.DAYS[day - 1],
                        Modifier.padding(bottom = 8.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Find the next class for today
                    val nextClass = if (day == todayDow) {
                        list.firstOrNull {
                            it.startMin > nowMin
                        }
                    } else {
                        null
                    }

                    list.forEach { c ->

                        UnifiedClassCard(
                            item = c,
                            nowMin = if (day == todayDow) nowMin else -1,
                            onClick = {
                                nav.navigate("detail/${c.id}")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            isNext = c == nextClass
                        )
                    }
                }
            }

            if (!any) {
                EmptyBox()
            }
        }

        // ONLY ONE ADD CLASS BUTTON
        NavyButton(
            "+ Add Class",
            onClick = {
                nav.navigate("add/0")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp)
        )
    }

    if (showCal) {
        CalendarDialog(all) {
            showCal = false
        }
    }
}

@Composable
private fun RowScope.SegItem(
    text: String,
    on: Boolean,
    onClick: () -> Unit
) {

    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .background(
                if (on) Navy else Color.Transparent,
                RoundedCornerShape(22.dp)
            )
            .clickable {
                onClick()
            },
        Alignment.Center
    ) {

        Text(
            text,
            fontSize = 13.sp,
            color = if (on) Color.White else Color.Black
        )
    }
}

@Composable
private fun DayTile(
    label: String,
    date: Int,
    on: Boolean,
    onClick: () -> Unit
) {

    FloatCard(
        Modifier
            .width(54.dp)
            .height(66.dp),
        if (on) Navy else Color.White,
        3.dp,
        12.dp,
        onClick
    ) {

        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (on) Color.White else Color.Black
            )

            Text(
                "$date",
                Modifier.padding(top = 4.dp),
                fontSize = 15.sp,
                color = if (on) Color.White else Color.Black
            )
        }
    }
}

/**
 * MONTH CALENDAR
 * Tap a date to see the subjects scheduled for that day.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarDialog(
    classes: List<ClassItem>,
    onDismiss: () -> Unit
) {

    val state = rememberDatePickerState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {

        Card(
            Modifier.padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF6F3EC)
            )
        ) {

            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {

                DatePicker(
                    state,
                    showModeToggle = false,
                    title = null,
                    headline = null,
                    colors = DatePickerDefaults.colors(
                        containerColor = Color(0xFFF6F3EC),
                        selectedDayContainerColor = Navy,
                        todayDateBorderColor = Navy,
                        todayContentColor = Navy
                    )
                )

                val ms = state.selectedDateMillis

                Column(
                    Modifier.padding(horizontal = 16.dp)
                ) {

                    if (ms == null) {

                        Text(
                            "Tap a date to see its subjects",
                            fontSize = 12.5.sp
                        )

                    } else {

                        // DatePicker returns midnight UTC
                        val c = Calendar.getInstance(
                            TimeZone.getTimeZone("UTC")
                        ).apply {
                            timeInMillis = ms
                        }

                        val ymd = Util.ymd(
                            c.get(Calendar.YEAR),
                            c.get(Calendar.MONTH),
                            c.get(Calendar.DAY_OF_MONTH)
                        )

                        val dow = c.get(Calendar.DAY_OF_WEEK)

                        // Include only classes within their valid dates
                        val list = classes
                            .filter {
                                it.hasDay(dow) &&
                                        it.from <= ymd &&
                                        it.until >= ymd
                            }
                            .sortedBy { it.startMin }

                        Text(
                            "${Util.DAYS[dow - 1]}, ${Util.niceDate(ymd)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        if (list.isEmpty()) {

                            Text(
                                "No subject",
                                Modifier.padding(top = 4.dp),
                                fontSize = 12.5.sp,
                                color = Color(0xFF777777)
                            )

                        } else {

                            list.forEach {

                                Text(
                                    "• ${it.subject} (${Util.fmt(it.startMin)})",
                                    Modifier.padding(top = 4.dp),
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        "Close",
                        color = Navy
                    )
                }
            }
        }
    }
}
