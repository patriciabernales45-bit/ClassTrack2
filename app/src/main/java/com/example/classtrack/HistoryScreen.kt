package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

/** HISTORY: classes whose "Valid Until" date has passed, grouped by Academic Year / Semester. */
@Composable
fun HistoryScreen(vm: AppViewModel, nav: NavController) {
    val scope = rememberCoroutineScope()
    val groups = vm.history.groupBy { Util.term(it) }
    var open by remember { mutableStateOf<String?>(null) }            // the group that is expanded
    var deleting by remember { mutableStateOf<List<ClassItem>?>(null) }

    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding()
        .verticalScroll(rememberScrollState()).padding(horizontal = 21.dp)) {
        Header("History", { nav.popBackStack() })
        Spacer(Modifier.height(16.dp))
        if (groups.isEmpty()) Text("There’s no history.", Modifier.fillMaxWidth().padding(top = 200.dp), fontSize = 12.sp, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)

        groups.forEach { (term, list) ->
            FloatCard(Modifier.fillMaxWidth().padding(bottom = 14.dp), elevation = 8.dp, radius = 14.dp, onClick = { open = if (open == term) null else term }) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(term, Modifier.weight(1f), fontSize = 12.sp, fontFamily = FontFamily.Serif)
                        Ic(R.drawable.ic_trash, size = 22.dp, modifier = Modifier.clickable { deleting = list })
                    }
                    Box(Modifier.fillMaxWidth().padding(top = 10.dp).height(90.dp).background(Color(0xFFE7E6E3), RoundedCornerShape(6.dp)).padding(10.dp)) {
                        Text("${list.size} ${if (list.size == 1) "class" else "classes"} • ended ${Util.niceDate(list.maxOf { it.until })}", fontSize = 11.sp, color = Color(0xFF333333))
                    }
                    if (open == term) list.forEach { c ->          // tap the card to see the classes inside
                        Text("${c.subject}\n${c.dayList().joinToString(" ") { Util.SHORT[it - 1] }} ${Util.fmt(c.startMin)}-${Util.fmt(c.endMin)} - ${c.room}\nValid until ${Util.niceDate(c.until)}",
                            Modifier.padding(top = 10.dp), fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    deleting?.let { list ->
        AlertDialog(onDismissRequest = { deleting = null }, containerColor = Color(0xFFF6F3EC),
            title = { Text("Delete this history entry?") },
            confirmButton = { TextButton({ deleting = null; scope.launch { vm.deleteHistory(list.map { it.id }) } }) { Text("Delete", color = PinkText) } },
            dismissButton = { TextButton({ deleting = null }) { Text("Cancel") } })
    }
}
