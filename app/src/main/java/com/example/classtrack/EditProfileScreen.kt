package com.example.classtrack

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

/** EDIT PROFILE: picture, name, username (email) and password. Everything is checked before saving. */
@Composable
fun EditProfileScreen(vm: AppViewModel, nav: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(vm.user.name) }
    var email by remember { mutableStateOf(vm.user.email) }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var nameErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }
    var confirmErr by remember { mutableStateOf<String?>(null) }
    var serverErr by remember { mutableStateOf<String?>(null) }
    val avatar = remember(vm.avatarVersion, vm.user.id) { Util.loadAvatar(ctx, vm.user.id) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { if (Util.saveAvatar(ctx, uri, vm.user.id)) vm.avatarVersion++ else Toast.makeText(ctx, "Could not use that photo", Toast.LENGTH_SHORT).show() }
    }

    fun save() {
        nameErr = Util.nameError(name)
        emailErr = Util.emailError(email)
        passErr = if (newPass.isEmpty()) null else Util.passwordError(newPass)             // empty = keep the old password
        confirmErr = if (newPass.isNotEmpty() && confirm != newPass) "Passwords do not match" else null
        if (listOf(nameErr, emailErr, passErr, confirmErr).any { it != null }) return
        scope.launch {
            val err = vm.updateUser(name.trim(), email.trim(), newPass)
            if (err == null) { Toast.makeText(ctx, "Saved", Toast.LENGTH_SHORT).show(); nav.popBackStack() } else serverErr = err
        }
    }

    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(horizontal = 21.dp)) {
        Header("Edit Profile", { nav.popBackStack() }, 30.sp)

        // picture + edit icon
        Box(Modifier.padding(vertical = 26.dp).size(120.dp).align(Alignment.CenterHorizontally).clickable { picker.launch("image/*") }) {
            Avatar(avatar, 112.dp, Modifier.align(Alignment.Center))
            Box(Modifier.size(32.dp).align(Alignment.BottomEnd).background(Gold, CircleShape), Alignment.Center) { Ic(R.drawable.ic_edit, Color.White, 16.dp) }
        }

        Warning(serverErr, box = true)
        if (serverErr != null) Spacer(Modifier.height(10.dp))
        Text("Name", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
        Field(name, { name = it; nameErr = null; serverErr = null }, "Your name", color = CardBg, error = nameErr != null)
        Warning(nameErr)
        Text("Username (email)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
        Field(email, { email = it; emailErr = null; serverErr = null }, "name@gmail.com", keyboard = KeyboardType.Email, color = CardBg, error = emailErr != null)
        Warning(emailErr)

        Text("Change password", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 22.dp, bottom = 6.dp))
        Field(newPass, { newPass = it; passErr = null }, "Enter new password", password = true, color = CardBg, error = passErr != null)
        Warning(passErr)
        Spacer(Modifier.height(10.dp))
        Field(confirm, { confirm = it; confirmErr = null }, "Confirm password", password = true, color = CardBg, error = confirmErr != null)
        Warning(confirmErr)

        Spacer(Modifier.height(30.dp))
        NavyButton("Save Changes", { save() }, Modifier.fillMaxWidth(), height = 46.dp, size = 16.sp)
        Spacer(Modifier.height(24.dp))
    }
}
