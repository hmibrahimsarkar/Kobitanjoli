package com.example.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AuthRepository
import com.example.data.ThemePreferences
import com.example.data.database.PoemRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.detail.PoemDetailScreen
import com.example.ui.editor.AddEditPoemScreen
import com.example.ui.home.HomeScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.splash.SplashScreen
import com.example.ui.theme.KobitanjoliTheme
import kotlinx.coroutines.launch

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val poemRepository = remember { PoemRepository(context) }
    val authRepository = remember { AuthRepository(context) }
    val themePreferences = remember { ThemePreferences(context) }

    val systemDark = isSystemInDarkTheme()
    val savedDark by themePreferences.darkModeFlow.collectAsState(initial = null)
    var isDarkTheme by remember(savedDark, systemDark) {
        mutableStateOf(savedDark ?: systemDark)
    }

    val userSession by authRepository.userSession.collectAsState(initial = com.example.data.UserSession())

    KobitanjoliTheme(
        darkTheme = isDarkTheme
    ) {
        NavHost(
            navController = navController,
            startDestination = "splash"
        ) {
            composable("splash") {
                SplashScreen(
                    onSplashFinished = {
                        val target = if (userSession.isLoggedIn) "home" else "auth"
                        navController.navigate(target) {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            composable("auth") {
                AuthScreen(
                    authRepository = authRepository,
                    onAuthSuccess = {
                        navController.navigate("home") {
                            popUpTo("auth") { inclusive = true }
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            composable("home") {
                if (!userSession.isLoggedIn) {
                    LaunchedEffect(Unit) {
                        navController.navigate("auth") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                } else {
                    HomeScreen(
                        repository = poemRepository,
                        userSession = userSession,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            val nextTheme = !isDarkTheme
                            isDarkTheme = nextTheme
                            coroutineScope.launch {
                                themePreferences.setDarkMode(nextTheme)
                            }
                        },
                        onNavigateToDetail = { poemId ->
                            navController.navigate("poem_detail/$poemId")
                        },
                        onNavigateToAddEdit = { poemId ->
                            if (poemId.isNullOrEmpty()) {
                                navController.navigate("add_edit_poem")
                            } else {
                                navController.navigate("add_edit_poem?poemId=$poemId")
                            }
                        },
                        onNavigateToProfile = {
                            navController.navigate("profile")
                        }
                    )
                }
            }

            composable(
                route = "poem_detail/{poemId}",
                arguments = listOf(navArgument("poemId") { type = NavType.StringType })
            ) { backStackEntry ->
                if (!userSession.isLoggedIn) {
                    LaunchedEffect(Unit) {
                        navController.navigate("auth") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                } else {
                    val poemId = backStackEntry.arguments?.getString("poemId") ?: ""
                    PoemDetailScreen(
                        poemId = poemId,
                        repository = poemRepository,
                        userSession = userSession,
                        onBackClick = { navController.popBackStack() },
                        onEditClick = { id ->
                            navController.navigate("add_edit_poem?poemId=$id")
                        }
                    )
                }
            }

            composable(
                route = "add_edit_poem?poemId={poemId}",
                arguments = listOf(
                    navArgument("poemId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                if (!userSession.isLoggedIn) {
                    LaunchedEffect(Unit) {
                        navController.navigate("auth") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                } else if (!userSession.isAdmin) {
                    LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                } else {
                    val poemId = backStackEntry.arguments?.getString("poemId")
                    AddEditPoemScreen(
                        poemId = poemId,
                        repository = poemRepository,
                        onBackClick = { navController.popBackStack() },
                        onSavedOrDeleted = { navController.popBackStack() }
                    )
                }
            }

            composable("profile") {
                if (!userSession.isLoggedIn) {
                    LaunchedEffect(Unit) {
                        navController.navigate("auth") {
                            popUpTo("profile") { inclusive = true }
                        }
                    }
                } else {
                    ProfileScreen(
                        authRepository = authRepository,
                        poemRepository = poemRepository,
                        onBackClick = { navController.popBackStack() },
                        onNavigateToAddPoem = {
                            navController.navigate("add_edit_poem")
                        },
                        onNavigateToPoemDetail = { id ->
                            navController.navigate("poem_detail/$id")
                        },
                        onLoggedOut = {
                            navController.navigate("auth") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}
