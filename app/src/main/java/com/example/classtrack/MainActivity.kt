
package com.example.classtrack

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            App()
        }
    }
}

@Composable
fun App() {

    val context = LocalContext.current
    val vm: AppViewModel = viewModel()
    val navController = rememberNavController()

    // APP-WIDE FONT SIZE
    val fontScale = when (vm.settings.font) {
        0 -> 0.85f
        1 -> 1.0f
        2 -> 1.15f
        3 -> 1.30f
        else -> 1.0f
    }

    // APPLY SAVED DARK MODE
    AppTheme(darkMode = vm.settings.dark) {

        val backgroundColor = MaterialTheme.colorScheme.background
        val view = LocalView.current
        val currentDensity = LocalDensity.current

        // UPDATE SYSTEM BARS
        LaunchedEffect(vm.settings.dark) {

            val window = (context as? ComponentActivity)?.window

            window?.let {

                val barColor = if (vm.settings.dark) {
                    android.graphics.Color.rgb(18, 22, 33)
                } else {
                    android.graphics.Color.rgb(247, 244, 238)
                }

                it.statusBarColor = barColor
                it.navigationBarColor = barColor

                val controller =
                    WindowCompat.getInsetsController(it, view)

                controller.isAppearanceLightStatusBars =
                    !vm.settings.dark

                controller.isAppearanceLightNavigationBars =
                    !vm.settings.dark
            }
        }

        // APPLY FONT SIZE THROUGHOUT THE APP
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = currentDensity.density,
                fontScale = fontScale
            )
        ) {

            // CHECK SAVED LOGIN SESSION
            val startDestination = remember {
                if (SessionManager.isLoggedIn(context)) {
                    "main"
                } else {
                    "splash"
                }
            }

            // ANDROID 13+ NOTIFICATION PERMISSION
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

            fun int(name: String) = navArgument(name) {
                type = NavType.IntType
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
            ) {

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {

                    // 1. SPLASH SCREEN
                    composable("splash") {
                        SplashScreen(
                            onStart = {
                                navController.navigate("auth") {
                                    popUpTo("splash") {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }

                    // 2. LOGIN AND REGISTER
                    composable("auth") {
                        AuthScreen(
                            vm = vm,
                            onDone = {
                                navController.navigate("main") {
                                    popUpTo("auth") {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                            onClose = {
                                navController.navigate("splash") {
                                    popUpTo("auth") {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }

                    // 3. MAIN APPLICATION
                    composable("main") {
                        MainScreen(
                            vm = vm,
                            nav = navController
                        )
                    }

                    // 4. SCHEDULE
                    composable(
                        route = "schedule/{mode}",
                        arguments = listOf(
                            navArgument("mode") {
                                type = NavType.StringType
                                defaultValue = "daily"
                            }
                        )
                    ) { backStackEntry ->

                        val mode = backStackEntry.arguments
                            ?.getString("mode") ?: "daily"

                        ScheduleScreen(
                            vm = vm,
                            nav = navController,
                            initialMode = mode
                        )
                    }

                    // 5. ADD CLASS
                    composable(
                        route = "add/{id}",
                        arguments = listOf(int("id"))
                    ) { backStackEntry ->

                        AddClassScreen(
                            vm,
                            navController,
                            backStackEntry.arguments!!.getInt("id")
                        )
                    }

                    // 6. SUBJECT DETAILS
                    composable(
                        route = "detail/{id}",
                        arguments = listOf(int("id"))
                    ) { backStackEntry ->

                        SubjectDetailScreen(
                            vm,
                            navController,
                            backStackEntry.arguments!!.getInt("id")
                        )
                    }

                    // 7. NOTES
                    composable(
                        route = "note/{classId}/{noteId}",
                        arguments = listOf(
                            int("classId"),
                            int("noteId")
                        )
                    ) { backStackEntry ->

                        NoteScreen(
                            vm,
                            navController,
                            backStackEntry.arguments!!.getInt("classId"),
                            backStackEntry.arguments!!.getInt("noteId")
                        )
                    }

                    // 8. SETTINGS
                    composable("settings") {
                        SettingsScreen(
                            vm = vm,
                            nav = navController
                        )
                    }


                    // 9. HISTORY
                    composable("history") {
                        HistoryScreen(vm, navController)
                    }

                    // 10. EDIT PROFILE
                    composable("editprofile") {
                        EditProfileScreen(vm, navController)
                    }
                }
            }
        }
    }
}
