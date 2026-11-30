
package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@Composable
fun AddClassScreen(
    vm: AppViewModel,
    nav: NavController,
    classId: Int
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    val existing = vm.classes.find { it.id == classId }

    var year by remember { mutableStateOf(existing?.year ?: "") }
    var sem by remember { mutableStateOf(existing?.sem ?: "") }
    var section by remember { mutableStateOf(existing?.section ?: "") }
    var code by remember { mutableStateOf(existing?.code ?: "") }
    var subject by remember { mutableStateOf(existing?.subject ?: "") }
    var room by remember { mutableStateOf(existing?.room ?: "") }
    var ins by remember { mutableStateOf(existing?.instructor ?: "") }

    // 1 = Sunday, 2 = Monday, ..., 7 = Saturday
    val days = remember {
        mutableStateListOf<Int>().apply {
            addAll(
                existing?.dayList()?.filter { it in 1..7 }
                    ?: emptyList()
            )
        }
    }

    var start by remember {
        mutableIntStateOf(existing?.startMin ?: -1)
    }

    var end by remember {
        mutableIntStateOf(existing?.endMin ?: -1)
    }

    var until by remember {
        mutableStateOf(existing?.until ?: "")
    }

    var warning by remember { mutableStateOf<String?>(null) }
    var conflictPopup by remember { mutableStateOf<String?>(null) }
    var askDelete by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var scanWarning by remember {
        mutableStateOf<String?>(null)
    }

    fun build(): ClassItem {
        return ClassItem(
            id = classId,
            subject = subject.trim(),
            days = days
                .distinct()
                .sorted()
                .joinToString(","),
            startMin = start,
            endMin = end,
            room = room.trim(),
            instructor = ins.trim(),
            section = section.trim(),
            year = year.trim(),
            sem = sem.trim(),
            code = code.trim(),
            from = existing?.from ?: Util.todayStr(),
            until = until,
            leadSec = existing?.leadSec ?: vm.prefs.lead,
            remind = 1
        )
    }

    // Live schedule-overlap check.
    val liveConflict = if (
        start >= 0 &&
        end > start &&
        days.isNotEmpty() &&
        until.isNotEmpty()
    ) {
        val current = build()
        Util.findConflict(vm.classes, current)?.let {
            Util.conflictText(it, current)
        }
    } else {
        null
    }

    fun save() {
        val current = build()

        warning = when {
            current.subject.isEmpty() ->
                "Please enter the subject"

            current.dayList().isEmpty() ->
                "Pick at least one day"

            start < 0 || end < 0 ->
                "Set the start time and the end time"

            end <= start ->
                "The end time must be later than the start time"

            until.isEmpty() ->
                "Set the Valid Until date"

            until < Util.todayStr() ->
                "Valid Until cannot be a past date"

            else -> null
        }

        if (warning != null) return

        // Check for overlapping schedules before saving.
        val conflict = Util.findConflict(vm.classes, current)

        if (conflict != null) {
            conflictPopup = Util.conflictText(conflict, current)
            return
        }

        scope.launch {
            busy = true

            try {
                val error = vm.saveClass(current)

                if (error == null) {
                    nav.popBackStack()
                } else if (error.startsWith("Schedule conflict")) {
                    conflictPopup = error
                } else {
                    warning = error
                }
            } catch (e: Exception) {
                warning = e.message ?: "Unable to save the class"
            } finally {
                busy = false
            }
        }
    }
    fun applyScannedText(text: String) {
        fun findValue(vararg labels: String): String? {
            for (label in labels) {
                val regex = Regex(
                    "^${Regex.escape(label)}\\s*[:\\-]\\s*(.+)$",
                    RegexOption.IGNORE_CASE
                )

                val match = regex.findAll(text).firstOrNull()
                if (match != null) return match.groupValues[1].trim()
            }
            return null
        }

        findValue("Subject", "Course", "Class Name")
            ?.let { subject = it }

        findValue("Academic Year", "School Year")
            ?.let { year = it }

        findValue("Semester", "Term")
            ?.let { sem = it }

        findValue("Section")
            ?.let { section = it }

        findValue("Class ID", "Code", "Subject Code")
            ?.let { code = it }

        findValue("Room", "Location")
            ?.let { room = it }

        findValue("Instructor", "Teacher")
            ?.let { ins = it }

        scanWarning = "Scan complete. Please review the detected information."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 21.dp)
    ) {
        val title = if (existing == null) "New Class" else existing.subject

        Header(
            title,
            null,
            if (existing != null && title.length > 20) 18.sp
            else if (existing != null) 24.sp
            else 29.sp,
            right = {
                Ic(
                    R.drawable.ic_close,
                    size = 26.dp,
                    modifier = Modifier.clickable {
                        nav.popBackStack()
                    }
                )
            }
        )

        Spacer(Modifier.height(16.dp))

        ClassImageScanner(
            modifier = Modifier.padding(vertical = 12.dp),
            onTextRecognized = { recognized ->
                applyScannedText(recognized)
            },
            onError = { message ->
                scanWarning = message
            }
        )

        Warning(scanWarning, box = true)

        Text(
            "Class Details",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        // Academic year and semester.
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Tile(
                R.drawable.ic_school,
                "Academic Year",
                year,
                "e.g. 2026-2027",
                Modifier.weight(1f),
                onChange = { year = it }
            )

            Tile(
                R.drawable.ic_layers,
                "Semester",
                sem,
                "e.g. 1st Semester",
                Modifier.weight(1f),
                onChange = { sem = it }
            )
        }

        Spacer(Modifier.height(8.dp))

        // Section and class ID.
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Tile(
                R.drawable.ic_group,
                "Year / Section",
                section,
                "e.g. 4th - Section F",
                Modifier.weight(1f),
                onChange = { section = it }
            )

            Tile(
                R.drawable.ic_hash,
                "Class ID",
                code,
                "e.g. 123456",
                Modifier.weight(1f),
                onChange = { code = it }
            )
        }

        Spacer(Modifier.height(8.dp))

        Tile(
            R.drawable.ic_book,
            "Subject",
            subject,
            "e.g. Mobile Application Development",
            onChange = {
                subject = it
                warning = null
            }
        )

        // Schedule section.
        Text(
            "Schedule",
            Modifier.padding(top = 14.dp, bottom = 10.dp),
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        // Day selection.
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (d in 1..7) {
                DayChip(
                    Util.SHORT[d - 1],
                    d in days
                ) {
                    if (d in days) {
                        days.remove(d)
                    } else {
                        days.add(d)
                    }

                    warning = null
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Start and end time.
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Tile(
                R.drawable.ic_clock,
                "Start Time",
                if (start >= 0) Util.fmt(start) else "",
                "e.g. 8:30 AM",
                Modifier.weight(1f),
                pick = true,
                onClick = {
                    Util.pickTime(ctx, start) {
                        start = it
                        warning = null
                    }
                }
            )

            Tile(
                R.drawable.ic_clock,
                "End Time",
                if (end >= 0) Util.fmt(end) else "",
                "e.g. 10:30 AM",
                Modifier.weight(1f),
                pick = true,
                onClick = {
                    Util.pickTime(ctx, end) {
                        end = it
                        warning = null
                    }
                }
            )
        }

        Spacer(Modifier.height(8.dp))

        // Valid Until date.
        Tile(
            R.drawable.ic_calendar,
            "Valid Until",
            if (until.isEmpty()) "" else Util.niceDate(until),
            "Month / Day / Year",
            pick = true,
            onClick = {
                Util.pickDate(ctx) { y, m, d ->
                    until = Util.ymd(y, m, d)
                    warning = null
                }
            }
        )

        Spacer(Modifier.height(8.dp))

        // Room.
        Tile(
            R.drawable.ic_location,
            "Room / Location",
            room,
            "e.g. Room 101 - Academic Building",
            onChange = { room = it }
        )

        Spacer(Modifier.height(8.dp))

        // Instructor.
        Tile(
            R.drawable.ic_person,
            "Instructor (Optional)",
            ins,
            "e.g. Instructor name",
            onChange = { ins = it }
        )

        Spacer(Modifier.height(12.dp))

        // Show live overlap warning.
        Warning(
            liveConflict,
            box = true
        )

        if (liveConflict == null) {
            Warning(warning, box = true)
        }

        Spacer(Modifier.height(8.dp))

        // Save button.
        NavyButton(
            if (busy) "Saving..." else "Save Class",
            onClick = {
                if (!busy) save()
            },
            modifier = Modifier.fillMaxWidth(),
            height = 46.dp,
            size = 17.sp
        )

        // Delete button appears only when editing.
        if (existing != null) {
            Spacer(Modifier.height(14.dp))

            NavyButton(
                "Delete Class",
                onClick = {
                    askDelete = true
                },
                modifier = Modifier.fillMaxWidth(),
                container = Pink,
                content = PinkText,
                height = 46.dp,
                size = 17.sp
            )
        }

        Spacer(Modifier.height(24.dp))
    }

    // Schedule conflict dialog.
    conflictPopup?.let { msg ->
        AlertDialog(
            onDismissRequest = {
                conflictPopup = null
            },
            containerColor = Color(0xFFF6F3EC),
            title = {
                Text(
                    "⚠ Schedule conflict",
                    color = Color(0xFFB42318),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    msg.removePrefix("Schedule conflict: "),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                NavyButton(
                    "OK, change time",
                    onClick = {
                        conflictPopup = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 42.dp
                )
            }
        )
    }

    // Delete confirmation dialog.
    if (askDelete) {
        AlertDialog(
            onDismissRequest = {
                askDelete = false
            },
            containerColor = Color(0xFFF6F3EC),
            title = {
                Text("Delete this class?")
            },
            text = {
                Text("Its notes will be deleted too.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        askDelete = false

                        scope.launch {
                            busy = true

                            try {
                                val error = vm.deleteClass(classId)

                                if (error == null) {
                                    nav.popBackStack()
                                } else {
                                    warning = error
                                }
                            } catch (e: Exception) {
                                warning = e.message
                                    ?: "Unable to delete the class"
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) {
                    Text(
                        "Delete",
                        color = PinkText
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        askDelete = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
