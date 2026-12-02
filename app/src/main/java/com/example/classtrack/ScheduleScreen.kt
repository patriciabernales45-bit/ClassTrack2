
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

/**
 * SCHEDULE: Daily / Weekly
 * Small day tiles that scroll sideways.
 * Calendar icon and ONE Add Class button.
 */
@Composable
fun ScheduleScreen(
    vm: AppViewModel,
    nav: NavController,
    initialMode: String = "daily"
) {
    var weekly by remember(initialMode) {
        mutableStateOf(initialMode == "weekly")
    }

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
                .padding(
                    top = 8.dp,
                    bottom = 20.dp
                )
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
    val monthNames = listOf(
        "January", "February", "March", "April",
        "May", "June", "July", "August",
        "September", "October", "November", "December"
    )

    var displayedMonth by remember {
        mutableStateOf(
            Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
            }
        )
    }

    var selectedDate by remember {
        mutableStateOf(Calendar.getInstance())
    }

    val monthCalendar = displayedMonth.clone() as Calendar
    val firstDayOffset =
        monthCalendar.get(Calendar.DAY_OF_WEEK) - 1

    val daysInMonth =
        monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val totalCells =
        ((firstDayOffset + daysInMonth + 6) / 7) * 7

    val selectedYmd = Util.ymd(
        selectedDate.get(Calendar.YEAR),
        selectedDate.get(Calendar.MONTH),
        selectedDate.get(Calendar.DAY_OF_MONTH)
    )

    val selectedDow =
        selectedDate.get(Calendar.DAY_OF_WEEK)

    val selectedClasses = classes
        .filter {
            it.hasDay(selectedDow) &&
                    it.from <= selectedYmd &&
                    it.until >= selectedYmd
        }
        .sortedBy { it.startMin }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF6F3EC)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {

                // CALENDAR HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Calendar",
                        modifier = Modifier.weight(1f),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    TextButton(
                        onClick = onDismiss
                    ) {
                        Text("Close", color = Navy)
                    }
                }

                // MONTH NAVIGATION
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            displayedMonth =
                                (displayedMonth.clone() as Calendar).apply {
                                    add(Calendar.MONTH, -1)
                                }
                        }
                    ) {
                        Text("<", fontSize = 22.sp, color = Navy)
                    }

                    Text(
                        "${monthNames[displayedMonth.get(Calendar.MONTH)]} " +
                                "${displayedMonth.get(Calendar.YEAR)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    TextButton(
                        onClick = {
                            displayedMonth =
                                (displayedMonth.clone() as Calendar).apply {
                                    add(Calendar.MONTH, 1)
                                }
                        }
                    ) {
                        Text(">", fontSize = 22.sp, color = Navy)
                    }
                }

                // WEEKDAY HEADERS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf(
                        "SUN", "MON", "TUE", "WED",
                        "THU", "FRI", "SAT"
                    ).forEach { day ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                day,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy
                            )
                        }
                    }
                }

                // ALL DATES - 7 COLUMNS
                for (week in 0 until totalCells / 7) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (column in 0..6) {
                            val index = week * 7 + column
                            val dayNumber =
                                index - firstDayOffset + 1

                            if (dayNumber in 1..daysInMonth) {

                                val isSelected =
                                    selectedDate.get(Calendar.YEAR) ==
                                            displayedMonth.get(Calendar.YEAR) &&
                                            selectedDate.get(Calendar.MONTH) ==
                                            displayedMonth.get(Calendar.MONTH) &&
                                            selectedDate.get(Calendar.DAY_OF_MONTH) ==
                                            dayNumber

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .padding(2.dp)
                                        .background(
                                            if (isSelected) Navy
                                            else Color.Transparent,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            selectedDate =
                                                (displayedMonth.clone() as Calendar).apply {
                                                    set(
                                                        Calendar.DAY_OF_MONTH,
                                                        dayNumber
                                                    )
                                                }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        dayNumber.toString(),
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected)
                                            FontWeight.Bold
                                        else FontWeight.Normal,
                                        color = if (isSelected)
                                            Color.White
                                        else Color.Black
                                    )
                                }

                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = Color(0xFFD9D3C4)
                )

                // SELECTED DATE
                Text(
                    "${Util.DAYS[selectedDow - 1]}, " +
                            Util.niceDate(selectedYmd),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                Spacer(Modifier.height(8.dp))

                if (selectedClasses.isEmpty()) {
                    Text(
                        "No subject scheduled for this day.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                } else {
                    selectedClasses.forEach { item ->
                        Text(
                            "• ${item.subject} (${Util.fmt(item.startMin)})",
                            modifier = Modifier.padding(vertical = 4.dp),
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}
