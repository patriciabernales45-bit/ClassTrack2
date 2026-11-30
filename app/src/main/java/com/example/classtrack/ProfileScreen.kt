
package com.example.classtrack

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * PROFILE:
 * - Profile picture with edit icon
 * - Edit profile
 * - Settings gear
 * - Log out
 * - Delete account
 */

@Composable
fun ProfileScreen(
    vm: AppViewModel,
    nav: NavController,
    openTab: (Int) -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    val avatar = remember(vm.avatarVersion, vm.user.id) {
        Util.loadAvatar(ctx, vm.user.id)
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }

    var askDelete by remember {
        mutableStateOf(false)
    }

    // PHOTO PICKER
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            if (Util.saveAvatar(ctx, uri, vm.user.id)) {
                vm.avatarVersion++
            } else {
                Toast.makeText(
                    ctx,
                    "Could not use that photo",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // NAVIGATE TO SPLASH SCREEN
    fun goToSplash() {
        nav.navigate("splash") {
            popUpTo(0) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // TAN HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .background(HeaderTan)
        )

        // PROFILE CONTENT
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 145.dp)
                .padding(horizontal = 24.dp)
        ) {

            // PROFILE CARD
            FloatCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(109.dp),
                elevation = 12.dp
            ) {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // PROFILE PICTURE
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clickable {
                                    picker.launch("image/*")
                                }
                        ) {

                            Avatar(
                                avatar,
                                76.dp,
                                Modifier.align(Alignment.Center)
                            )

                            // EDIT PHOTO ICON
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(
                                        Gold,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Ic(
                                    R.drawable.ic_edit,
                                    Color.White,
                                    14.dp
                                )
                            }
                        }

                        // USER INFORMATION
                        Column(
                            modifier = Modifier.padding(start = 14.dp)
                        ) {
                            Text(
                                vm.user.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                vm.user.email,
                                fontSize = 15.sp,
                                color = Cyan
                            )
                        }
                    }

                    // EDIT PROFILE ICON
                    Ic(
                        R.drawable.ic_edit,
                        Color.Black,
                        18.dp,
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(14.dp)
                            .clickable {
                                nav.navigate("editprofile")
                            }
                    )
                }
            }

            // LOG OUT CARD
            FloatCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 38.dp)
                    .height(61.dp),
                elevation = 10.dp,
                onClick = {

                    message = "Logging out..."

                    scope.launch {
                        delay(1000)

                        // CLEAR ACTIVE LOGIN SESSION
                        SessionManager.setLoggedIn(ctx, false)

                        // LOGOUT FROM BACKEND
                        vm.logout()

                        message = null

                        // RETURN TO SPLASH SCREEN
                        goToSplash()
                    }
                }
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Ic(
                        R.drawable.ic_logout,
                        size = 22.dp
                    )

                    Text(
                        "Log out",
                        modifier = Modifier.padding(start = 14.dp),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // DELETE ACCOUNT CARD
            FloatCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .height(61.dp),
                elevation = 10.dp,
                onClick = {
                    askDelete = true
                }
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Ic(
                        R.drawable.ic_trash,
                        Color(0xFFD33333),
                        22.dp
                    )

                    Text(
                        "Delete Account",
                        modifier = Modifier.padding(start = 14.dp),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )
        }

        // HEADER AND SETTINGS GEAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    horizontal = 21.dp,
                    vertical = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TitleText(
                "Profile",
                31.sp,
                Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            )

            // SETTINGS BUTTON
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clickable {
                        nav.navigate("settings")
                    },
                contentAlignment = Alignment.Center
            ) {

                Ic(
                    R.drawable.ic_gear,
                    size = 26.dp
                )
            }
        }
    }

    // DELETE ACCOUNT CONFIRMATION DIALOG
    if (askDelete) {

        Dialog(
            onDismissRequest = {
                askDelete = false
            }
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFF6F3EC),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // CLOSE ICON
                Ic(
                    R.drawable.ic_close,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable {
                            askDelete = false
                        }
                )

                Text(
                    "Are you sure you want to delete your account ?",
                    modifier = Modifier.padding(top = 10.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    "This action cannot be undone.",
                    modifier = Modifier.padding(
                        top = 10.dp,
                        bottom = 20.dp
                    ),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF777777)
                )

                // CONFIRM DELETE
                NavyButton(
                    "Yes",
                    onClick = {

                        askDelete = false

                        scope.launch {

                            val err = vm.deleteAccount()

                            if (err == null) {

                                // CLEAR LOGIN AND ACCOUNT STATUS
                                SessionManager.clearAccount(ctx)

                                // CLEAR LOCAL SESSION
                                vm.logout()

                                message = "Account Deleted."

                                delay(1200)

                                message = null

                                // RETURN TO SPLASH SCREEN
                                goToSplash()

                            } else {

                                Toast.makeText(
                                    ctx,
                                    err,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    container = Pink,
                    content = PinkText,
                    radius = 6.dp,
                    size = 18.sp
                )
            }
        }
    }

    // STATUS MESSAGE DIALOG
    message?.let {
        MessageDialog(it)
    }
}
