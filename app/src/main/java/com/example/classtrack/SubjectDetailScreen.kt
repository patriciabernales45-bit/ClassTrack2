package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** SUBJECT DETAIL: the class info (one card per day) + this subject's notes. */
@Composable
fun SubjectDetailScreen(vm: AppViewModel, nav: NavController, classId: Int) {
    val scope = rememberCoroutineScope()
    val c = vm.classes.find { it.id == classId }
    var notes by remember { mutableStateOf(emptyList<NoteItem>()) }
    LaunchedEffect(classId, vm.notesVersion) { notes = vm.notes(classId) }      // reload when a note changes

    if (c == null) { LaunchedEffect(Unit) { nav.popBackStack() }; return }       // the class was deleted or moved to History

    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding()
        .verticalScroll(rememberScrollState()).padding(horizontal = 21.dp)) {
        Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Ic(R.drawable.ic_back, size = 26.dp, modifier = Modifier.clickable { nav.popBackStack() })
            TitleText(c.subject, if (c.subject.length > 20) 18.sp else 25.sp, Modifier.weight(1f).padding(horizontal = 12.dp))
            Ic(R.drawable.ic_edit, size = 22.dp, modifier = Modifier.clickable { nav.navigate("add/${c.id}") })    // Edit / Delete Class
        }

        // one card per day of the class
        c.dayList().forEach { d ->
            FloatCard(Modifier.fillMaxWidth().padding(top = 12.dp), Color.White, 2.dp) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Line(R.drawable.ic_calendar, Util.DAYS[d - 1], bold = true)
                    Line(R.drawable.ic_clock, "${Util.fmt(c.startMin)}-${Util.fmt(c.endMin)}")
                    Line(R.drawable.ic_location, c.room)
                    Line(R.drawable.ic_calendar, "Valid until ${Util.niceDate(c.until)}")
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 6.dp)) {
            Text("Notes", Modifier.weight(1f), fontSize = 14.sp)
            Text("+ Add notes", Modifier.clickable { nav.navigate("note/${c.id}/0") }, fontSize = 14.sp, color = Color(0xFFF2C318))
        }

        val pinned = notes.filter { it.pinned == 1 }
        val others = notes.filter { it.pinned != 1 }
        if (pinned.isNotEmpty()) {
            Row(Modifier.padding(top = 10.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Ic(R.drawable.ic_pin, Color(0xFFD9534F), 22.dp, Modifier.rotate(35f))
                SectionTitle("Pinned notes", Modifier.padding(start = 8.dp))
            }
        }
        (pinned + others).forEach { n ->
            val line = n.text + if (n.remindAt > 0) "\n⏰ " + SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()).format(Date(n.remindAt)) +
                    (if (n.leadSec > 0) " (reminder ${Util.leadWords(n.leadSec)} before)" else "") else ""
            NoteCard(c.subject, line, Modifier.padding(bottom = 8.dp), if (n.pinned == 1) PinBg else Color.White,
                onClick = { scope.launch { vm.setPinned(n.id, n.pinned != 1) } },          // tap = pin / unpin instantly
                trailing = { Ic(R.drawable.ic_edit, size = 20.dp, modifier = Modifier.clickable { nav.navigate("note/${c.id}/${n.id}") }) })
        }

        if (notes.isEmpty()) {
            Column(Modifier.fillMaxWidth().padding(top = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).background(Gold, CircleShape), Alignment.Center) { Ic(R.drawable.ic_doc, GoldLight, 34.dp) }
                Text("No notes yet. Add quiz reminders, key topics, or tasks for this subject.", Modifier.padding(top = 16.dp, start = 26.dp, end = 26.dp),
                    fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Line(icon: Int, text: String, bold: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Ic(icon, Color.Black, 18.dp)
        Text(text, Modifier.padding(start = 10.dp), fontSize = 13.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
    }
}
