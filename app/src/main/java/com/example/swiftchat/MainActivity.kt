
package com.example.swiftchat

import android.net.Uri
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

// SEPARATE SCREENS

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

        // Initialise Firebase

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

                // Shared application state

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
                    horizontalAlignment =
                        Alignment.CenterHorizontally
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
        // 3. SIGN IN / SIGN UP SCREEN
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

                    Text(
                        text = "Firebase configuration is missing."
                    )
                }
            }
        }

        // ------------------------------------------
        // 4. HOME SCREEN
        // ------------------------------------------

        composable("home") {

            HomePage(
                state = state,

                // Existing local conversation navigation

                onChatClick = { chatId ->

                    navController.navigate(
                        "chat/$chatId"
                    )
                },

                // Create group

                onNewGroup = {

                    navController.navigate(
                        "new_group"
                    )
                },

                // Settings

                onSettings = {

                    navController.navigate(
                        "settings"
                    )
                },

                // NEW: OPEN A SAVED FIRESTORE CONTACT

                onContactClick = { phone ->

                    navController.navigate(
                        "contact_chat/${Uri.encode(phone)}"
                    )
                }
            )
        }

        // ------------------------------------------
        // 5. EXISTING LOCAL CHAT / GROUP CHAT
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
        // 6. NEW: FIRESTORE SAVED CONTACT CHAT
        // ------------------------------------------

        composable(
            route = "contact_chat/{phone}",

            arguments = listOf(
                navArgument("phone") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            // Retrieve the saved contact's phone number

            val phone =
                entry.arguments
                    ?.getString("phone")
                    .orEmpty()

            // Open Chat Screen using the phone number

            ChatScreen(
                state = state,
                contactPhone = phone,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ------------------------------------------
        // 7. CREATE GROUP SCREEN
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
        // 8. SETTINGS SCREEN
        // ------------------------------------------

        composable("settings") {

            SettingsScreen(
                state = state,

                onBack = {
                    navController.popBackStack()
                },

                onSignOut = {

                    // Sign out of Firebase

                    FirebaseAuth.getInstance().signOut()

                    // Clear temporary local app state

                    onSessionReset()

                    // Navigate to Sign In screen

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

    // Splash duration: 1.5 seconds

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

            // Application tagline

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

// --------------------------------------------------
// JETPACK COMPOSE SPLASH PREVIEW
// --------------------------------------------------

@Preview(
    name = "SwiftChat Splash Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SplashScreenPreview() {

    MaterialTheme {

        SplashScreen(
            onFinished = {}
        )
    }
}
