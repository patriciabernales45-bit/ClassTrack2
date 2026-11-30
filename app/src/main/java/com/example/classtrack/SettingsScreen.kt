package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/** SETTINGS: every row opens an information pop-up that explains the feature (or opens its screen). */
@Composable
fun SettingsScreen(
    vm: AppViewModel,
    nav: NavController) {

    var info by remember { mutableStateOf<Pair<String, String>?>(null) }
    var hap by remember { mutableStateOf(vm.prefs.flag("hap")) }
    var dnd by remember { mutableStateOf(vm.prefs.flag("dnd")) }
    var cr by remember { mutableStateOf(vm.prefs.flag("cr", true)) }
    fun st(on: Boolean) = if (on) "ON" else "OFF"

    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding()
        .verticalScroll(rememberScrollState()).padding(horizontal = 21.dp)) {
        Header("Settings", { nav.popBackStack() })
        Spacer(Modifier.height(16.dp))

        FloatCard(Modifier.fillMaxWidth(), elevation = 2.dp, radius = 14.dp) {
            SettingRow("Languages", R.drawable.ic_globe, "English (US)") {
                info = "Languages" to "Current language: English (US)\n\nClass Track is available in English for now. More languages, such as Filipino, are planned for a future update."
            }
        }
        Spacer(Modifier.height(16.dp))
        FloatCard(Modifier.fillMaxWidth(), elevation = 2.dp, radius = 14.dp) {
            SettingRow("Haptics", R.drawable.ic_vibration, switch = hap, onSwitch = { hap = it; vm.prefs.setFlag("hap", it) }) {
                info = "Haptics" to "Haptics gives a short vibration when you tap the icons of the bottom bar (Home, Schedule, Reminders, Profile).\n\nStatus: ${st(hap)}\nUse the switch on the right to change it."
            }
            SettingRow("Dark mode", R.drawable.ic_moon) {
                info = "Dark mode" to "Dark mode changes the app to dark colors that are easier on the eyes at night.\n\nStatus: not available yet. Class Track currently uses the light design. Dark mode is planned for a future update."
            }
            SettingRow("Do not disturb", R.drawable.ic_block, switch = dnd, onSwitch = { dnd = it; vm.prefs.setFlag("dnd", it) }) {
                info = "Do not disturb" to "When this is ON, Class Track will not show any reminder notification (classes and notes), so nothing interrupts you.\n\nStatus: ${st(dnd)}\nTurn it OFF to receive your reminders again."
            }
            SettingRow("Reminders", R.drawable.ic_bell, switch = cr, onSwitch = { cr = it; vm.prefs.setFlag("cr", it) }) {
                info = "Reminders" to "Reminders send a notification before each class starts. The reminder time (as short as 30 seconds, up to 1 day) is set in the Reminders tab, for all classes or for each class.\n\nStatus: ${st(cr)}\nNote reminders are sent too, unless Do not disturb is ON."
            }
            SettingRow("Font size", R.drawable.ic_textsize, "Default") {
                info = "Font size" to "Current size: Default\n\nClass Track follows the font size of your phone. To make the text bigger or smaller, open your phone’s Settings > Display > Font size."
            }
            SettingRow("History", R.drawable.ic_history) { nav.navigate("history") }
            SettingRow("Account information", R.drawable.ic_info) {
                info = "Account information" to "Name: ${vm.user.name}\nEmail / Username: ${vm.user.email}\n\nActive classes: ${vm.classes.size}\nClasses in History: ${vm.history.size}\n\nYour data is saved in the Class Track database (MySQL).\nTo change your name, email, password or picture, go to Profile > edit icon."
            }
            SettingRow("About Class Track", R.drawable.ic_doc) {
                info = "About Class Track" to "Class Track keeps your class schedule and reminds you before each class.\n\nFEATURES\n• Create an account and log in\n• Add, edit and delete classes (no overlapping times)\n• Daily and weekly schedule\n• Calendar: tap a date to see its subjects\n• Reminders from 30 seconds to 1 day before\n• Subject notes with pin and note reminders\n• Valid Until date: finished subjects move to History\n\nVersion 1.0"
            }
        }

        Text("Privacy policy", Modifier.fillMaxWidth().padding(top = 26.dp).clickable {
            info = "Privacy policy" to "Your information is kept in the Class Track database.\n\n• Your name, email, classes and notes are stored in the MySQL database of your Class Track server.\n• Your password is stored scrambled (hashed), never as plain text.\n• Your profile picture stays on this phone and is removed when you delete your account.\n• Delete Account (Profile) erases all your data.\n\nClass Track never sells or shares your data."
        }.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("Terms of use", Modifier.fillMaxWidth().clickable {
            info = "Terms of use" to "By using Class Track you agree to the following:\n\n1. The app is a personal schedule helper. Please double-check your schedule with your school.\n2. Reminders depend on your phone (battery saver, Do not disturb and notification settings) and may arrive late. Class Track cannot guarantee every notification.\n3. Keep your login details private. You are responsible for your account.\n4. You may delete your account and data at any time."
        }.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
    }
    info?.let { InfoDialog(it.first, it.second) { info = null } }
}

/** One settings row: icon, title, (small text), and either a switch or a ">" arrow. Tapping the row runs [onClick]. */
@Composable
private fun SettingRow(title: String, icon: Int, sub: String? = null, switch: Boolean? = null, onSwitch: (Boolean) -> Unit = {}, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(62.dp).clickable { onClick() }.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Ic(icon, Navy, 24.dp)
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            if (sub != null) Text(sub, fontSize = 11.sp, color = Color(0xFF222222))
        }
        if (switch != null) Switch(switch, onSwitch, colors = SwitchDefaults.colors(checkedTrackColor = Navy)) else Ic(R.drawable.ic_chevron, Color.Black, 24.dp)
    }
}