
package com.example.swiftchat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

// Separate application screens
import com.example.swiftchat.ui.screens.HomePage
import com.example.swiftchat.ui.screens.ChatScreen
import com.example.swiftchat.ui.screens.CreateGroupScreen
import com.example.swiftchat.ui.screens.SettingsScreen
import com.example.swiftchat.ui.screens.SigninPage

import kotlinx.coroutines.delay

// --------------------------------------------------
// APPLICATION COLOURS
// --------------------------------------------------

private val DeepPurple = Color(0xFF4F32A1)
private val Purple = Color(0xFF7754D8)
private val PageBackground = Color(0xFFF6F3FF)
private val Ink = Color(0xFF25213B)
private val White = Color.White

private val SplashGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF9578EC),
        Purple,
        DeepPurple
    )
)

// --------------------------------------------------
// MAIN ACTIVITY
// --------------------------------------------------

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialise Firebase.
        // If configuration is missing, the app displays
        // an error instead of crashing after the splash.

        val firebaseReady =
            FirebaseApp.initializeApp(applicationContext) != null

        setContent {

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Purple,
                    onPrimary = White,
                    secondary = DeepPurple,
                    background = PageBackground,
                    surface = White,
                    onSurface = Ink
                )
            ) {

                // Shared temporary application state.
                // This model is stored in SwiftChatState.kt.

                var state by remember {
                    mutableStateOf(SwiftChatState())
                }

                SwiftChatApp(
                    state = state,
                    firebaseReady = firebaseReady,

                    onSessionReset = {
                        state = SwiftChatState()
                    }
                )
            }
        }
    }
}

// --------------------------------------------------
// APPLICATION NAVIGATION
// --------------------------------------------------

@Composable
fun SwiftChatApp(
    state: SwiftChatState,
    firebaseReady: Boolean,
    onSessionReset: () -> Unit
) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        // ------------------------------------------
        // 1. SPLASH SCREEN
        // ------------------------------------------

        composable("splash") {

            SplashScreen(
                onFinished = {

                    val destination = when {

                        !firebaseReady -> {
                            "firebase_error"
                        }

                        FirebaseAuth.getInstance()
                            .currentUser != null -> {
                            "home"
                        }

                        else -> {
                            "signin"
                        }
                    }

                    navController.navigate(destination) {

                        popUpTo("splash") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // ------------------------------------------
        // 2. FIREBASE CONFIGURATION ERROR
        // ------------------------------------------

        composable("firebase_error") {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageBackground)
                    .safeDrawingPadding()
                    .padding(24.dp),

                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Firebase Setup Required",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepPurple
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Firebase could not be initialised.",
                        color = Ink
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Check google-services.json, " +
                                "the Google Services Gradle plugin " +
                                "and your Firebase package name.",
                        color = Ink
                    )
                }
            }
        }

        // ------------------------------------------
        // 3. SIGN IN / SIGN UP
        // ------------------------------------------

        composable("signin") {

            if (firebaseReady) {

                SigninPage(
                    onSignInSuccess = {

                        navController.navigate("home") {

                            popUpTo("signin") {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                )

            } else {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Firebase configuration is missing.")
                }
            }
        }

        // ------------------------------------------
        // 4. HOME PAGE
        // ------------------------------------------

        composable("home") {

            HomePage(
                state = state,

                onChatClick = { chatId ->

                    navController.navigate(
                        "chat/$chatId"
                    )
                },

                onNewGroup = {

                    navController.navigate(
                        "new_group"
                    )
                },

                onSettings = {

                    navController.navigate(
                        "settings"
                    )
                }
            )
        }

        // ------------------------------------------
        // 5. CHAT SCREEN
        // ------------------------------------------

        composable(
            route = "chat/{chatId}",

            arguments = listOf(
                navArgument("chatId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val chatId =
                entry.arguments?.getInt("chatId") ?: -1

            ChatScreen(
                state = state,
                chatId = chatId,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ------------------------------------------
        // 6. CREATE GROUP SCREEN
        // ------------------------------------------

        composable("new_group") {

            CreateGroupScreen(
                state = state,

                onBack = {
                    navController.popBackStack()
                },

                onCreated = { groupId ->

                    navController.navigate(
                        "chat/$groupId"
                    ) {

                        popUpTo("home")
                    }
                }
            )
        }

        // ------------------------------------------
        // 7. SETTINGS SCREEN
        // ------------------------------------------

        composable("settings") {

            SettingsScreen(
                state = state,

                onBack = {
                    navController.popBackStack()
                },

                onSignOut = {

                    // Sign out from Firebase.
                    FirebaseAuth.getInstance().signOut()

                    // Clear current local chat data.
                    onSessionReset()

                    // Navigate to Sign In.
                    navController.navigate("signin") {

                        popUpTo("home") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

// --------------------------------------------------
// SPLASH SCREEN
// --------------------------------------------------

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {

    // Show splash screen for 1.5 seconds.
    LaunchedEffect(Unit) {

        delay(1500)

        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashGradient),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Application icon

            Box(
                modifier = Modifier
                    .size(108.dp)
                    .background(
                        White.copy(alpha = 0.17f),
                        RoundedCornerShape(30.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "💬",
                    fontSize = 58.sp
                )
            }

            Spacer(Modifier.height(25.dp))

            // Application name

            Text(
                text = "SwiftChat",
                color = White,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(8.dp))

            // Tagline

            Text(
                text = "Connect. Chat. Share.",
                color = White.copy(alpha = 0.85f),
                fontSize = 16.sp
            )

            Spacer(Modifier.height(34.dp))

            // Loading indicator

            CircularProgressIndicator(
                color = White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
