package com.example.classtrack

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** NEW NOTE / EDIT NOTE (noteId = 0 means a new note). The reminder can be as short as 30 seconds. */
@Composable
fun NoteScreen(vm: AppViewModel, nav: NavController, classId: Int, noteId: Int) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var pinned by remember { mutableStateOf(false) }
    var whenMs by remember { mutableLongStateOf(0L) }       // the note's related date/time (0 = none)
    var leadSec by remember { mutableIntStateOf(0) }        // 0 = no reminder, otherwise 30 seconds or more
    var warning by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    // editing: load the note
    LaunchedEffect(noteId) {
        if (noteId > 0) vm.notes(classId).find { it.id == noteId }?.let { text = it.text; pinned = it.pinned == 1; whenMs = it.remindAt; leadSec = it.leadSec }
    }

    /** Changes only the date or only the time of [whenMs] */
    fun edit(change: Calendar.() -> Unit) {
        val c = Calendar.getInstance()
        if (whenMs > 0) c.timeInMillis = whenMs else { c.set(Calendar.HOUR_OF_DAY, 9); c.set(Calendar.MINUTE, 0) }
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        c.change()
        whenMs = c.timeInMillis; warning = null
    }

    fun save() {
        warning = when {
            text.isBlank() -> "Please write the note first"
            leadSec > 0 && whenMs == 0L -> "Pick a date and time first, the reminder needs one"
            leadSec > 0 && whenMs - leadSec * 1000L <= System.currentTimeMillis() ->
                "That reminder time has already passed. Choose a later date/time or a shorter reminder (minimum ${Util.MIN_LEAD_SEC} seconds)."
            else -> null
        }
        if (warning != null) return
        scope.launch {
            val err = vm.saveNote(NoteItem(id = noteId, classId = classId, text = text.trim(), pinned = if (pinned) 1 else 0, remindAt = whenMs, leadSec = leadSec))
            if (err == null) nav.popBackStack() else warning = err
        }
    }

    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(horizontal = 21.dp)) {
        Header(if (noteId > 0) "Edit Note" else "New Note", { nav.popBackStack() })
        Text("Note", Modifier.padding(top = 26.dp, bottom = 8.dp), fontSize = 13.sp)
        Box(Modifier.fillMaxWidth().height(100.dp).background(Color(0xFFF9F7F3), RoundedCornerShape(12.dp)).padding(12.dp)) {
            if (text.isEmpty()) Text("e.g. Presentation  of midterm project", fontSize = 12.5.sp, color = Color(0xFF555555))
            BasicTextField(text, { text = it; warning = null }, Modifier.fillMaxSize(), textStyle = TextStyle(fontSize = 12.5.sp, color = Color.Black))
        }

        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PickBox(R.drawable.ic_calendar, if (whenMs > 0) SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(whenMs)) else "Date (Optional)", Modifier.weight(1f)) {
                Util.pickDate(ctx, futureOnly = true) { y, m, d -> edit { set(Calendar.YEAR, y); set(Calendar.MONTH, m); set(Calendar.DAY_OF_MONTH, d) } }
            }
            PickBox(R.drawable.ic_clock, if (whenMs > 0) SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(whenMs)) else "Time (Optional)", Modifier.weight(1f)) {
                val cur = Calendar.getInstance().apply { timeInMillis = if (whenMs > 0) whenMs else System.currentTimeMillis() }
                TimePickerDialog(ctx, { _, h, min -> edit { set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, min) } },
                    cur.get(Calendar.HOUR_OF_DAY), cur.get(Calendar.MINUTE), false).show()
            }
        }

        // reminder: from 30 seconds before
        Row(Modifier.fillMaxWidth().padding(top = 10.dp).background(TileBg, RoundedCornerShape(9.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Ic(R.drawable.ic_bell, Color.Black, 22.dp)
            Spacer(Modifier.weight(1f))
            LeadPicker(leadSec, { leadSec = it; warning = null }, none = true)
        }
        if (leadSec > 0) Text("You will be reminded ${Util.leadWords(leadSec)} before the date/time above.", Modifier.padding(top = 6.dp), fontSize = 11.5.sp, color = Color(0xFF555555))

        Row(Modifier.fillMaxWidth().padding(top = 10.dp).background(TileBg, RoundedCornerShape(9.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Ic(R.drawable.ic_pin, Color.Black, 22.dp)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("Pin to top", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Keeps this note visible", fontSize = 11.5.sp, color = Color(0xFF222222))
            }
            Switch(pinned, { pinned = it }, colors = SwitchDefaults.colors(checkedTrackColor = Navy))
        }


        Spacer(Modifier.height(16.dp))

        Warning(warning, box = true)

        Spacer(Modifier.height(24.dp))

// SAVE NOTE BUTTON
        NavyButton(
            "Save Note",
            { save() },
            Modifier.fillMaxWidth(),
            height = 46.dp,
            size = 17.sp
        )

// DELETE NOTE BUTTON
// Only show when editing an existing note
        if (noteId > 0) {
            Spacer(Modifier.height(14.dp))

            NavyButton(
                "Delete Note",
                {
                    showDeleteDialog = true
                },
                Modifier.fillMaxWidth(),
                container = Pink,
                content = PinkText,
                height = 46.dp,
                size = 17.sp
            )
        }

// DELETE CONFIRMATION DIALOG
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                },
                title = {
                    Text("Delete Note?")
                },
                text = {
                    Text("Are you sure you want to delete this note? This action cannot be undone.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false

                            scope.launch {
                                vm.deleteNote(noteId)
                                nav.popBackStack()
                            }
                        }
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        Spacer(Modifier.height(24.dp))

    } // Closes Column

} // Closes NoteScreen


// PickBox must be outside NoteScreen
@Composable
private fun PickBox(
    icon: Int,
    text: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier
            .height(50.dp)
            .background(TileBg, RoundedCornerShape(9.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Ic(icon, Color.Black, 20.dp)

        Text(
            text,
            Modifier.padding(start = 8.dp),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
