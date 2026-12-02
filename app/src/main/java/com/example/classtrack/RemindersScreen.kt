package com.example.classtrack

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

/** REMINDERS: master switch, default lead time and a lead time for each subject (minimum 30 seconds). */
@Composable
fun RemindersScreen(vm: AppViewModel, nav: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var on by remember { mutableStateOf(vm.prefs.flag("cr", true)) }
    var defaultLead by remember { mutableIntStateOf(vm.prefs.lead) }
    var warning by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 21.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        TitleText("Reminders")

        Spacer(Modifier.height(20.dp))

        // Android 12 only: exact alarms need a permission the user must allow
        if (!ReminderScheduler.canExact(ctx) && Build.VERSION.SDK_INT >= 31) {
            Warning("For on-time reminders (even 30 seconds before), allow “Alarms & reminders” for Class Track.", box = true)
            NavyButton("Allow exact alarms", {
                ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}")))
            }, Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp), height = 40.dp, size = 13.sp)
        }
        Warning(warning, box = true)

        // (flat card: no floating effect)
        FloatCard(Modifier.fillMaxWidth(), Color.White, 1.dp, 14.dp) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).background(Gold, CircleShape), Alignment.Center) { Ic(R.drawable.ic_bell, GoldLight, 30.dp) }
                    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                        Text("Class reminders", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Notifications are supported", fontSize = 12.5.sp, color = Color(0xFF222222))
                    }
                    Switch(on, { on = it; vm.prefs.setFlag("cr", it) }, colors = SwitchDefaults.colors(checkedTrackColor = Navy))
                }
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x14000000)))
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Default led time", fontSize = 15.sp, fontWeight = FontWeight.Bold)   // (spelling as in the Figma design)
                        Text("Notifications are supported", fontSize = 11.5.sp, color = Color(0xFF222222))
                    }
                    LeadPicker(defaultLead, { defaultLead = it; vm.prefs.lead = it })              // used for NEW classes
                }
            }
        }

        SectionTitle("Per-class reminders", Modifier.padding(top = 26.dp, bottom = 12.dp))
        if (vm.classes.isEmpty()) {
            FloatCard(Modifier.fillMaxWidth(), Color.White) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(52.dp).background(Gold, CircleShape), Alignment.Center) { Ic(R.drawable.ic_bell, GoldLight, 30.dp) }
                    Text("No per-class reminders yet", Modifier.padding(top = 12.dp), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Add a class to set up reminders for it", Modifier.padding(top = 3.dp, bottom = 14.dp), fontSize = 12.5.sp, color = Color(0xFF222222))
                    NavyButton(
                        "+ Add Class",
                        { nav.navigate("add/0") },
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        container = Navy,
                        content = Color.White,
                        height = 44.dp,
                        size = 14.sp
                    )
                }
            }
        } else vm.classes.forEach { c ->
            FloatCard(Modifier.fillMaxWidth().padding(bottom = 10.dp), Color.White) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(c.subject, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${Util.fmt(c.startMin)}-${Util.fmt(c.endMin)} - ${c.room}", Modifier.padding(top = 4.dp), fontSize = 11.5.sp, color = Color(0xFF222222))
                    }
                    LeadPicker(c.leadSec, { v ->
                        scope.launch {
                            val err = vm.saveClass(c.copy(leadSec = v))      // saved in MySQL + alarms are set again
                            warning = err
                        }
                    })
                }
            }
        }
    }
}
