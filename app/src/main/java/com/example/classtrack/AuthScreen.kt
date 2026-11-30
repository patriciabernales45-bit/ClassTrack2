package com.example.classtrack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/**
 * LOGIN and REGISTER (one screen, a true/false switch changes the mode).
 * What the user types is checked BEFORE it is sent: a problem shows a red warning under the field.
 * Problems found by the server (wrong password, email already used ...) show in a red warning box.
 */
@Composable
fun AuthScreen(vm: AppViewModel, onDone: () -> Unit, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var register by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var agree by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    // warning messages (null = no problem)
    var nameErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }
    var agreeErr by remember { mutableStateOf<String?>(null) }
    var serverErr by remember { mutableStateOf<String?>(null) }

    /** Checks every field. Returns true only when everything is valid. */
    fun validate(): Boolean {
        nameErr = if (register) Util.nameError(name) else null
        emailErr = Util.emailError(email)
        passErr = if (register) Util.passwordError(pass) else if (pass.isEmpty()) "Please enter your password" else null
        agreeErr = if (register && !agree) "Please agree to the terms & conditions" else null
        return listOf(nameErr, emailErr, passErr, agreeErr).all { it == null }
    }

    fun switchMode() { register = !register; nameErr = null; emailErr = null; passErr = null; agreeErr = null; serverErr = null }

    Column(
        Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        FloatCard(Modifier.fillMaxWidth(), radius = 24.dp, elevation = 8.dp) {
            Column(Modifier.padding(26.dp)) {
                Ic(R.drawable.ic_close, modifier = Modifier.align(Alignment.End).clickable { onClose() })
                Text(if (register) "Register" else "Login", Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 22.dp),
                    fontSize = 25.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)

                Warning(serverErr, box = true)
                if (serverErr != null) Spacer(Modifier.height(12.dp))

                if (register) {
                    Field(name, { name = it; nameErr = null; serverErr = null }, "Username", error = nameErr != null)
                    Warning(nameErr)
                    Spacer(Modifier.height(14.dp))
                }
                Field(email, { email = it; emailErr = null; serverErr = null }, "Email", keyboard = KeyboardType.Email, error = emailErr != null)
                Warning(emailErr)
                Spacer(Modifier.height(14.dp))
                Field(pass, { pass = it; passErr = null; serverErr = null }, "Password", password = true, error = passErr != null)
                Warning(passErr)
                if (register && passErr == null) {
                    Text("At least 8 characters with a letter and a number", Modifier.padding(top = 3.dp), fontSize = 10.5.sp, color = Color(0xFF666666))
                }
                Spacer(Modifier.height(8.dp))

                if (register) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(agree, { agree = it; agreeErr = null }); Text("Agree to terms & conditions", fontSize = 11.sp)
                    }
                    Warning(agreeErr)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        var keep by remember { mutableStateOf(false) }
                        Checkbox(keep, { keep = it })
                        Text("Remember me", Modifier.weight(1f), fontSize = 11.sp)
                        Text("Forgot Password", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(14.dp))

                NavyButton(if (busy) "Please wait..." else if (register) "Register" else "Login", onClick = {
                    if (busy) return@NavyButton
                    serverErr = null
                    if (!validate()) return@NavyButton            // something is not valid -> warnings are shown, stop here
                    scope.launch {
                        busy = true
                        val err = if (register) vm.register(name.trim(), email.trim(), pass) else vm.login(email.trim(), pass)
                        busy = false
                        if (err == null) onDone() else serverErr = err
                    }
                }, modifier = Modifier.fillMaxWidth(), radius = 10.dp, height = 48.dp, size = 14.sp)

                Text(if (register) "Already have an account? Login" else "Don’t have an account? Register",
                    Modifier.fillMaxWidth().padding(top = 24.dp).clickable { switchMode() },
                    fontSize = 11.5.sp, textAlign = TextAlign.Center, color = Color.Black)
            }
        }
    }
}
