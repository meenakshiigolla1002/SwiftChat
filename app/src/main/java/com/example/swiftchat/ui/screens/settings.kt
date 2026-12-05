
package com.example.swiftchat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalInspectionMode

import com.example.swiftchat.SwiftChatState
import com.google.firebase.auth.FirebaseAuth

// --------------------------------------------------
// SETTINGS SCREEN COLOUR PALETTE
// --------------------------------------------------

private val DeepPurple = Color(0xFF4F32A1)
private val Purple = Color(0xFF7754D8)
private val Lavender = Color(0xFFEEE7FF)
private val PageBackground = Color(0xFFF6F3FF)
private val HeaderBackground = Color(0xFFF1EBFF)
private val Ink = Color(0xFF25213B)
private val Muted = Color(0xFF777188)
private val White = Color.White

private val PageGradient = Brush.verticalGradient(
    colors = listOf(
        HeaderBackground,
        PageBackground,
        Color(0xFFFCFBFF)
    )
)

// --------------------------------------------------
// SETTINGS SCREEN
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SwiftChatState,
    onBack: () -> Unit,
    onSignOut: () -> Unit
) {

    // ----------------------------------------------
    // DIALOG STATES
    // ----------------------------------------------

    var showEditProfile by remember {
        mutableStateOf(false)
    }

    var showAbout by remember {
        mutableStateOf(false)
    }

    var showResetConfirmation by remember {
        mutableStateOf(false)
    }

    var showSignOutConfirmation by remember {
        mutableStateOf(false)
    }

    var editedName by remember {
        mutableStateOf(state.displayName)
    }

    // Device vibration
    val hapticFeedback = LocalHapticFeedback.current

    // Current Firebase account
    val userEmail = if (LocalInspectionMode.current) {
        "preview@swiftchat.com"
    } else {
        FirebaseAuth.getInstance().currentUser?.email
            ?: "Signed-in account"
    }

    Scaffold(
        containerColor = Color.Transparent,

        // ------------------------------------------
        // TOP APP BAR
        // ------------------------------------------

        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = "Settings",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )
                },

                navigationIcon = {

                    TextButton(
                        onClick = onBack
                    ) {

                        Text(
                            text = "‹ Back",
                            color = Purple
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HeaderBackground
                )
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PageGradient)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = 18.dp,
                        vertical = 20.dp
                    ),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ----------------------------------
                // PROFILE AVATAR
                // ----------------------------------

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            color = Lavender,
                            shape = CircleShape
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = state.displayName
                            .take(1)
                            .uppercase(),

                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepPurple
                    )
                }

                Spacer(Modifier.height(14.dp))

                // ----------------------------------
                // DISPLAY NAME
                // ----------------------------------

                Text(
                    text = state.displayName,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Spacer(Modifier.height(4.dp))

                // ----------------------------------
                // FIREBASE EMAIL
                // ----------------------------------

                Text(
                    text = userEmail,
                    color = Muted,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(18.dp))

                // ----------------------------------
                // EDIT PROFILE BUTTON
                // ----------------------------------

                OutlinedButton(
                    onClick = {
                        editedName = state.displayName
                        showEditProfile = true
                    },

                    shape = RoundedCornerShape(16.dp)
                ) {

                    Text("Edit Profile")
                }

                Spacer(Modifier.height(30.dp))

                // ----------------------------------
                // CHAT PREFERENCES
                // ----------------------------------

                Text(
                    text = "Chat Preferences",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Spacer(Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(22.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = White
                    ),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 10.dp
                        )
                    ) {

                        // MESSAGE PREVIEWS

                        SettingsToggleRow(
                            title = "Message Previews",

                            description =
                                "Show recent messages on the home screen",

                            checked = state.showMessagePreviews,

                            onCheckedChange = {
                                state.showMessagePreviews = it
                            }
                        )

                        HorizontalDivider(
                            color = Lavender
                        )

                        // VIBRATION

                        SettingsToggleRow(
                            title = "Vibration",

                            description =
                                "Enable haptic feedback in the app",

                            checked = state.vibrationEnabled,

                            onCheckedChange = {
                                state.vibrationEnabled = it
                            }
                        )

                        // TEST VIBRATION

                        if (state.vibrationEnabled) {

                            TextButton(
                                onClick = {

                                    hapticFeedback.performHapticFeedback(
                                        HapticFeedbackType.LongPress
                                    )
                                }
                            ) {

                                Text(
                                    text = "Test Vibration",
                                    color = DeepPurple
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                // ----------------------------------
                // APPLICATION SECTION
                // ----------------------------------

                Text(
                    text = "Application",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Spacer(Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(22.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = White
                    ),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        // ABOUT SWIFTCHAT

                        SettingsOptionRow(
                            title = "About SwiftChat",

                            description =
                                "App information and version",

                            onClick = {
                                showAbout = true
                            }
                        )

                        HorizontalDivider(
                            color = Lavender
                        )

                        // RESET SETTINGS

                        SettingsOptionRow(
                            title = "Reset Settings",

                            description =
                                "Restore default preferences",

                            onClick = {
                                showResetConfirmation = true
                            }
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                // ----------------------------------
                // FIREBASE SIGN OUT
                // ----------------------------------

                OutlinedButton(
                    onClick = {
                        showSignOutConfirmation = true
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    shape = RoundedCornerShape(18.dp),

                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFB3261E)
                    )
                ) {

                    Text(
                        text = "Sign Out",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.height(30.dp))

                // ----------------------------------
                // APPLICATION VERSION
                // ----------------------------------

                Text(
                    text = "SwiftChat",
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Version 1.0 • Local Prototype",
                    color = Muted,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // --------------------------------------------------
    // EDIT PROFILE DIALOG
    // --------------------------------------------------

    if (showEditProfile) {

        AlertDialog(
            onDismissRequest = {
                showEditProfile = false
            },

            title = {
                Text("Edit Profile")
            },

            text = {

                Column {

                    Text(
                        text = "Change your display name.",
                        color = Muted
                    )

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = editedName,

                        onValueChange = {

                            if (it.length <= 30) {
                                editedName = it
                            }
                        },

                        label = {
                            Text("Display Name")
                        },

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        state.displayName = editedName.trim()

                        showEditProfile = false
                    },

                    enabled = editedName.isNotBlank()
                ) {

                    Text("Save")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showEditProfile = false
                    }
                ) {

                    Text("Cancel")
                }
            },

            shape = RoundedCornerShape(24.dp)
        )
    }

    // --------------------------------------------------
    // ABOUT SWIFTCHAT DIALOG
    // --------------------------------------------------

    if (showAbout) {

        AlertDialog(
            onDismissRequest = {
                showAbout = false
            },

            title = {
                Text("About SwiftChat")
            },

            text = {

                Column {

                    Text(
                        text = "SwiftChat is a lightweight " +
                                "messaging application designed " +
                                "for personal conversations " +
                                "and small group chats."
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Built with Kotlin, Jetpack Compose, " +
                                "Material Design 3 and Firebase Authentication."
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Version 1.0 • Prototype",
                        color = Muted
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showAbout = false
                    }
                ) {

                    Text("Close")
                }
            },

            shape = RoundedCornerShape(24.dp)
        )
    }

    // --------------------------------------------------
    // RESET SETTINGS CONFIRMATION
    // --------------------------------------------------

    if (showResetConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showResetConfirmation = false
            },

            title = {
                Text("Reset Settings?")
            },

            text = {

                Text(
                    text = "This will restore your display " +
                            "name and preferences to their default " +
                            "values. Your conversations will not " +
                            "be deleted."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        state.resetSettings()

                        editedName = state.displayName

                        showResetConfirmation = false
                    }
                ) {

                    Text("Reset")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showResetConfirmation = false
                    }
                ) {

                    Text("Cancel")
                }
            },

            shape = RoundedCornerShape(24.dp)
        )
    }

    // --------------------------------------------------
    // SIGN OUT CONFIRMATION
    // --------------------------------------------------

    if (showSignOutConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showSignOutConfirmation = false
            },

            title = {
                Text("Sign Out?")
            },

            text = {

                Text(
                    text = "Are you sure you want to " +
                            "sign out of your SwiftChat account?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showSignOutConfirmation = false

                        // MainActivity performs Firebase sign out
                        // and navigates to the Sign In page.

                        onSignOut()
                    }
                ) {

                    Text(
                        text = "Sign Out",
                        color = Color(0xFFB3261E)
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showSignOutConfirmation = false
                    }
                ) {

                    Text("Cancel")
                }
            },

            shape = RoundedCornerShape(24.dp)
        )
    }
}

// --------------------------------------------------
// REUSABLE SETTINGS TOGGLE
// --------------------------------------------------

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onCheckedChange(!checked)
            }
            .padding(vertical = 12.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = description,
                fontSize = 13.sp,
                color = Muted,
                lineHeight = 19.sp
            )
        }

        Spacer(Modifier.width(8.dp))

        Switch(
            checked = checked,

            onCheckedChange = onCheckedChange,

            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = Purple,
                uncheckedTrackColor = Lavender,
                uncheckedThumbColor = Muted
            )
        )
    }
}

// --------------------------------------------------
// REUSABLE SETTINGS OPTION
// --------------------------------------------------

@Composable
private fun SettingsOptionRow(
    title: String,
    description: String,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = Ink
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = description,
                color = Muted,
                fontSize = 13.sp
            )
        }

        Text(
            text = "›",
            fontSize = 26.sp,
            color = Purple
        )
    }
}


@Preview(
    name = "SwiftChat Settings Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SettingsScreenPreview() {

    val previewState = remember {
        SwiftChatState()
    }

    MaterialTheme {

        SettingsScreen(
            state = previewState,

            onBack = {},
            onSignOut = {}
        )
    }
}



