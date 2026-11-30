package com.example.classtrack

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            AppTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    val context = LocalContext.current

    val vm: AppViewModel = viewModel()
    val nav = rememberNavController()

    // Check whether the user has an active login session.
    val startDestination =
        if (SessionManager.isLoggedIn(context)) {
            "main"
        } else {
            "splash"
        }

    // Android 13+: request notification permission.
    val askNotifications =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            askNotifications.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    val int = { name: String ->
        navArgument(name) {
            type = NavType.IntType
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        NavHost(
            navController = nav,
            startDestination = startDestination
        ) {

            // 1. Landing page
            composable("splash") {
                SplashScreen {
                    nav.navigate(
                        if (SessionManager.isLoggedIn(context)) {
                            "main"
                        } else {
                            "auth"
                        }
                    ) {
                        popUpTo("splash") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            // 2. Login / Register
            composable("auth") {
                AuthScreen(
                    vm = vm,
                    onDone = {
                        SessionManager.setLoggedIn(context, true)

                        nav.navigate("main") {
                            popUpTo("auth") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onClose = {
                        nav.navigate("splash") {
                            popUpTo("auth") {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            // 3. Main screen / Home
            composable("main") {
                MainScreen(vm, nav)
            }

            // 4. Add class
            composable(
                "add/{id}",
                listOf(int("id"))
            ) {
                AddClassScreen(
                    vm,
                    nav,
                    it.arguments!!.getInt("id")
                )
            }

            // 5. Subject details
            composable(
                "detail/{id}",
                listOf(int("id"))
            ) {
                SubjectDetailScreen(
                    vm,
                    nav,
                    it.arguments!!.getInt("id")
                )
            }

            // 6. Notes
            composable(
                "note/{classId}/{noteId}",
                listOf(int("classId"), int("noteId"))
            ) {
                NoteScreen(
                    vm,
                    nav,
                    it.arguments!!.getInt("classId"),
                    it.arguments!!.getInt("noteId")
                )
            }

            // 7. Settings
            composable("settings") {
                SettingsScreen(vm, nav)
            }

            // 8. History
            composable("history") {
                HistoryScreen(vm, nav)
            }

            // 9. Edit profile
            composable("editprofile") {
                EditProfileScreen(vm, nav)
            }
        }
    }
}