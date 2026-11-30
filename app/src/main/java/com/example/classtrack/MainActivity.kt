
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
    import androidx.compose.runtime.remember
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

        val navController = rememberNavController()

        // Check saved login session
        val startDestination = remember {
            if (SessionManager.isLoggedIn(context)) {
                "main"
            } else {
                "splash"
            }
        }

        // Android 13+ notification permission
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
            Modifier
                .fillMaxSize()
                .background(Cream)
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

                // 4. SCHEDULE - DAILY / WEEKLY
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
                    "add/{id}",
                    arguments = listOf(int("id"))
                ) {
                    AddClassScreen(
                        vm,
                        navController,
                        it.arguments!!.getInt("id")
                    )
                }

                // 6. SUBJECT DETAILS
                composable(
                    "detail/{id}",
                    arguments = listOf(int("id"))
                ) {
                    SubjectDetailScreen(
                        vm,
                        navController,
                        it.arguments!!.getInt("id")
                    )
                }

                // 7. NOTES
                composable(
                    "note/{classId}/{noteId}",
                    arguments = listOf(
                        int("classId"),
                        int("noteId")
                    )
                ) {
                    NoteScreen(
                        vm,
                        navController,
                        it.arguments!!.getInt("classId"),
                        it.arguments!!.getInt("noteId")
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
