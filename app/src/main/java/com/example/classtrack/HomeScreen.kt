
package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * HOME / DASHBOARD
 * Greeting, Class Now / Next Up, counters,
 * pinned notes and today's classes.
 */

@Composable
fun HomeScreen(
    vm: AppViewModel,
    nav: NavController,
    openTab: (Int) -> Unit,
    openSchedule: (String) -> Unit
){
    // Refresh the clock every 30 seconds
    var now by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }

    // Remember the device locale
    val currentLocale = remember {
        Locale.getDefault()
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }

    val cal = Calendar.getInstance().apply {
        timeInMillis = now
    }

    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val nowMin = hour * 60 + cal.get(Calendar.MINUTE)

    // Get today's classes
    val today = vm.classes
        .filter { it.hasDay(dow) }
        .sortedBy { it.startMin }

    // Find currently ongoing class
    val current = today.firstOrNull {
        it.startMin <= nowMin && nowMin < it.endMin
    }

    // Find next class
    val next = today.firstOrNull {
        it.startMin > nowMin
    }

    val show = current ?: next

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 21.dp)
            .padding(bottom = 24.dp)
    ) {

        // DATE, GREETING AND NOTIFICATION
        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = SimpleDateFormat(
                        "EEEE, MMMM d",
                        currentLocale
                    ).format(cal.time),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF444444)
                )

                Text(
                    text = if (hour < 12) "Good Morning"
                    else if (hour < 18) "Good Afternoon"
                    else "Good Evening",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Navy
                )
            }

            Ic(
                R.drawable.ic_bell,
                Navy,
                26.dp,
                Modifier
                    .padding(bottom = 6.dp)
                    .clickable {
                        openTab(2)
                    }
            )
        }

        // SERVER CONNECTION WARNING
        vm.serverError?.let {
            Warning(
                it,
                Modifier.padding(top = 10.dp),
                box = true
            )
        }

        // CLASS NOW / NEXT UP CARD
        FloatCard(
            Modifier
                .fillMaxWidth()
                .padding(top = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Ic(
                        R.drawable.ic_check,
                        Color.White
                    )
                }

                Spacer(
                    modifier = Modifier.width(16.dp)
                )

                Column {
                    Text(
                        text = if (show == null) "Today"
                        else if (current != null) "Class now"
                        else "Next up",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Navy
                    )

                    Text(
                        text = show?.subject ?: "No more classes today",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Text(
                        text = if (show == null) {
                            "Enjoy the rest of your day."
                        } else {
                            "${Util.fmt(show.startMin)} - ${Util.fmt(show.endMin)}"
                        },
                        fontSize = 15.sp,
                        color = Color(0xFF222222)
                    )
                }
            }
        }
        // STATISTICS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            StatCard(
                R.drawable.ic_calendar_plus,
                today.size,
                "Classes today",
                Modifier.weight(1f),
                onClick = {
                    openSchedule("daily")
                }
            )

            StatCard(
                R.drawable.ic_list,
                vm.classes.size,
                "Total classes",
                Modifier.weight(1f),
                onClick = {
                    openSchedule("weekly")
                }
            )

        }

        // PINNED NOTES
        if (vm.pinned.isNotEmpty()) {

            Row(
                modifier = Modifier.padding(
                    top = 18.dp,
                    bottom = 8.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Ic(
                    R.drawable.ic_pin,
                    Color(0xFFD9534F),
                    22.dp,
                    Modifier.rotate(35f)
                )

                SectionTitle(
                    "Pinned notes",
                    Modifier.padding(start = 8.dp)
                )
            }

            if (vm.pinned.size == 1) {

                val n = vm.pinned.first()

                NoteCard(
                    n.subject,
                    n.text,
                    Modifier.fillMaxWidth(),
                    onClick = {
                        nav.navigate("detail/${n.classId}")
                    }
                )

            } else {

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(vm.pinned) { n ->

                        NoteCard(
                            n.subject,
                            n.text,
                            Modifier.width(270.dp),
                            onClick = {
                                nav.navigate("detail/${n.classId}")
                            }
                        )
                    }
                }
            }
        }

        // TODAY'S CLASSES
        SectionTitle(
            "Today's Classes",
            Modifier.padding(
                top = 20.dp,
                bottom = 10.dp
            )
        )

        if (today.isEmpty()) {

            EmptyBox(
                button = {
                    NavyButton(
                        "+ Add Class",
                        onClick = {
                            nav.navigate("add/0")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        radius = 10.dp
                    )
                }
            )

        } else {

            val nextClass = today.firstOrNull {
                it.startMin > nowMin
            }

            // No nested verticalScroll here
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                today.forEach { c ->

                    UnifiedClassCard(
                        item = c,
                        nowMin = nowMin,
                        onClick = {
                            nav.navigate("detail/${c.id}")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isNext = c == nextClass
                    )
                }
            }
        }
    }
}

// STATISTICS CARD
@Composable
private fun StatCard(
    icon: Int,
    number: Int,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    FloatCard(
        modifier = modifier.height(130.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Ic(icon, Gold, 30.dp)

            Text(
                text = number.toString(),
                fontSize = 50.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = label,
                fontSize = 13.sp
            )
        }
    }
}
