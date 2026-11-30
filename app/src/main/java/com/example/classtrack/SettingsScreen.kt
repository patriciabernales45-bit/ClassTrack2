
package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun SettingsScreen(
    vm: AppViewModel,
    nav: NavController
) {
    var info by remember {
        mutableStateOf<Pair<String, String>?>(null)
    }

    var showLanguage by remember { mutableStateOf(false) }
    var showFontSize by remember { mutableStateOf(false) }

    val settings = vm.settings

    fun st(on: Boolean) = if (on) "ON" else "OFF"

    val languageName = if (settings.lang == "fil") {
        "Filipino"
    } else {
        "English (US)"
    }

    val fontName = when (settings.font) {
        0 -> "Small"
        2 -> "Large"
        3 -> "Extra Large"
        else -> "Default"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 21.dp)
    ) {
        Header("Settings", {
            nav.popBackStack()
        })

        Spacer(Modifier.height(16.dp))

        FloatCard(
            Modifier.fillMaxWidth(),
            elevation = 2.dp,
            radius = 14.dp
        ) {

            // LANGUAGE
            SettingRow(
                title = "Languages",
                icon = R.drawable.ic_globe,
                sub = languageName
            ) {
                showLanguage = true
            }
        }

        Spacer(Modifier.height(16.dp))

        FloatCard(
            Modifier.fillMaxWidth(),
            elevation = 2.dp,
            radius = 14.dp
        ) {

            // HAPTICS
            SettingRow(
                title = "Haptics",
                icon = R.drawable.ic_vibration,
                switch = settings.haptics,
                onSwitch = {
                    vm.updateSettings(
                        settings.copy(haptics = it)
                    )
                }
            ) {
                info = "Haptics" to
                        "Haptics gives a short vibration when you tap the bottom navigation icons.\n\nStatus: ${st(settings.haptics)}"
            }

            // DARK MODE
            SettingRow(
                title = "Dark mode",
                icon = R.drawable.ic_moon,
                switch = settings.dark,
                onSwitch = {
                    vm.updateSettings(
                        settings.copy(dark = it)
                    )
                }
            ) {
                info = "Dark mode" to
                        "Dark mode changes the app theme to darker colors.\n\nStatus: ${st(settings.dark)}"
            }

            // DO NOT DISTURB
            SettingRow(
                title = "Do not disturb",
                icon = R.drawable.ic_block,
                switch = settings.dnd,
                onSwitch = {
                    vm.updateSettings(
                        settings.copy(dnd = it)
                    )
                    vm.prefs.setFlag("dnd", it)
                }
            ) {
                info = "Do not disturb" to
                        "When ON, Class Track will not show class and note reminder notifications.\n\nStatus: ${st(settings.dnd)}"
            }

            // REMINDERS
            SettingRow(
                title = "Reminders",
                icon = R.drawable.ic_bell,
                switch = settings.remind,
                onSwitch = {
                    vm.updateSettings(
                        settings.copy(
                            remind = it,
                            noteRemind = it
                        )
                    )
                    vm.prefs.setFlag("cr", it)
                }
            ) {
                info = "Reminders" to
                        "Reminders send a notification before your classes and for your notes.\n\nStatus: ${st(settings.remind)}\n\nYou can configure reminder times in the Reminders tab."
            }

            // FONT SIZE
            SettingRow(
                title = "Font size",
                icon = R.drawable.ic_textsize,
                sub = fontName
            ) {
                showFontSize = true
            }

            // HISTORY
            SettingRow(
                title = "History",
                icon = R.drawable.ic_history
            ) {
                nav.navigate("history")
            }

            // ACCOUNT INFORMATION
            SettingRow(
                title = "Account information",
                icon = R.drawable.ic_info
            ) {
                info = "Account information" to
                        "Name: ${vm.user.name}\nEmail / Username: ${vm.user.email}\n\nActive classes: ${vm.classes.size}\nClasses in History: ${vm.history.size}\n\nYour data is saved in the Class Track database (MySQL).\nTo change your name, email, password or picture, go to Profile > edit icon."
            }

            // ABOUT
            SettingRow(
                title = "About Class Track",
                icon = R.drawable.ic_doc
            ) {
                info = "About Class Track" to
                        "Class Track keeps your class schedule and reminds you before each class starts.\n\nFEATURES\n• Create an account and log in\n• Add, edit and delete classes\n• Daily and weekly schedule\n• Calendar with subject schedules\n• Class reminders\n• Subject notes with pin and reminders\n• Finished subjects move to History\n\nVersion 1.0"
            }
        }

        Text(
            "Privacy policy",
            Modifier
                .fillMaxWidth()
                .padding(top = 26.dp)
                .clickable {
                    info = "Privacy policy" to
                            "Your information is kept in the Class Track database.\n\n• Your name, email, classes and notes are stored in the MySQL database of your Class Track server.\n• Your password is stored hashed, never as plain text.\n• Your profile picture stays on this phone and is removed when you delete your account.\n• Delete Account (Profile) erases your data.\n\nClass Track never sells or shares your data."
                }
                .padding(12.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            "Terms of use",
            Modifier
                .fillMaxWidth()
                .clickable {
                    info = "Terms of use" to
                            "By using Class Track you agree to the following:\n\n1. The app is a personal schedule helper. Please double-check your schedule with your school.\n2. Reminders depend on your phone settings and may arrive late.\n3. Keep your login details private. You are responsible for your account.\n4. You may delete your account and data at any time."
                }
                .padding(12.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(24.dp))
    }

    // LANGUAGE DIALOG
    if (showLanguage) {
        AlertDialog(
            onDismissRequest = {
                showLanguage = false
            },
            title = {
                Text("Choose language")
            },
            text = {
                Column {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                vm.updateSettings(
                                    settings.copy(lang = "en")
                                )
                                showLanguage = false
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.lang == "en",
                            onClick = {
                                vm.updateSettings(
                                    settings.copy(lang = "en")
                                )
                                showLanguage = false
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("English (US)")
                    }

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                vm.updateSettings(
                                    settings.copy(lang = "fil")
                                )
                                showLanguage = false
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.lang == "fil",
                            onClick = {
                                vm.updateSettings(
                                    settings.copy(lang = "fil")
                                )
                                showLanguage = false
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Filipino")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showLanguage = false
                }) {
                    Text("Close")
                }
            }
        )
    }

    // FONT SIZE DIALOG
    if (showFontSize) {
        AlertDialog(
            onDismissRequest = {
                showFontSize = false
            },
            title = {
                Text("Choose font size")
            },
            text = {
                Column {
                    listOf(
                        0 to "Small",
                        1 to "Default",
                        2 to "Large",
                        3 to "Extra Large"
                    ).forEach { (value, label) ->

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    vm.updateSettings(
                                        settings.copy(font = value)
                                    )
                                    showFontSize = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.font == value,
                                onClick = {
                                    vm.updateSettings(
                                        settings.copy(font = value)
                                    )
                                    showFontSize = false
                                }
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                label,
                                fontSize = when (value) {
                                    0 -> 13.sp
                                    2 -> 17.sp
                                    3 -> 20.sp
                                    else -> 15.sp
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showFontSize = false
                }) {
                    Text("Close")
                }
            }
        )
    }

    // INFORMATION DIALOG
    info?.let {
        InfoDialog(it.first, it.second) {
            info = null
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    icon: Int,
    sub: String? = null,
    switch: Boolean? = null,
    onSwitch: (Boolean) -> Unit = {},
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clickable { onClick() }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Ic(
            icon,
            MaterialTheme.colorScheme.primary,
            24.dp
        )

        Column(
            Modifier
                .weight(1f)
                .padding(start = 16.dp)
        ) {
            Text(
                title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (sub != null) {
                Text(
                    sub,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (switch != null) {
            Switch(
                checked = switch,
                onCheckedChange = onSwitch,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        } else {
            Ic(
                R.drawable.ic_chevron,
                MaterialTheme.colorScheme.onSurface,
                24.dp
            )
        }
    }
}
