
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.swiftchat.SwiftChatState

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

// --------------------------------------------------
// SWIFTCHAT COLOURS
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
    listOf(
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

    // --------------------------------------------------
    // FIREBASE USER
    // --------------------------------------------------

    val isPreview = LocalInspectionMode.current

    val currentUser = if (isPreview) {
        null
    } else {
        FirebaseAuth.getInstance().currentUser
    }

    val userId = currentUser?.uid

    val userEmail = if (isPreview) {
        "preview@swiftchat.com"
    } else {
        currentUser?.email ?: "Signed-in account"
    }

    // --------------------------------------------------
    // DIALOG STATES
    // --------------------------------------------------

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

    // --------------------------------------------------
    // FIRESTORE STATES
    // --------------------------------------------------

    var isProfileLoading by remember(userId) {
        mutableStateOf(userId != null)
    }

    var isSavingName by remember {
        mutableStateOf(false)
    }

    var isResetting by remember {
        mutableStateOf(false)
    }

    var profileError by remember(userId) {
        mutableStateOf<String?>(null)
    }

    var saveError by remember {
        mutableStateOf<String?>(null)
    }

    var resetError by remember {
        mutableStateOf<String?>(null)
    }

    val hapticFeedback = LocalHapticFeedback.current

    // --------------------------------------------------
    // LOAD PROFILE FROM FIRESTORE
    // --------------------------------------------------

    // Firestore path:
    //
    // users
    //   └── {userId}
    //        └── displayName
    //
    // The name is loaded when Settings opens.
    // The listener also receives future changes.

    DisposableEffect(userId, isPreview) {

        if (isPreview || userId == null) {

            isProfileLoading = false

            onDispose { }

        } else {

            val listener = FirebaseFirestore
                .getInstance()
                .collection("users")
                .document(userId)
                .addSnapshotListener { snapshot, error ->

                    isProfileLoading = false

                    if (error != null) {

                        profileError =
                            error.localizedMessage
                                ?: "Unable to load profile."

                        return@addSnapshotListener
                    }

                    profileError = null

                    val savedName =
                        snapshot?.getString("displayName")

                    if (!savedName.isNullOrBlank()) {

                        state.displayName = savedName
                    }
                }

            onDispose {
                listener.remove()
            }
        }
    }

    // --------------------------------------------------
    // SETTINGS UI
    // --------------------------------------------------

    Scaffold(
        containerColor = Color.Transparent,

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
                            Lavender,
                            CircleShape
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

                // ----------------------------------
                // PROFILE LOADING
                // ----------------------------------

                if (isProfileLoading) {

                    Spacer(Modifier.height(12.dp))

                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Purple,
                        strokeWidth = 2.dp
                    )
                }

                // ----------------------------------
                // FIRESTORE PROFILE ERROR
                // ----------------------------------

                if (profileError != null) {

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = profileError.orEmpty(),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.height(18.dp))

                // ----------------------------------
                // EDIT PROFILE BUTTON
                // ----------------------------------

                OutlinedButton(
                    onClick = {

                        editedName = state.displayName

                        saveError = null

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

                                    hapticFeedback
                                        .performHapticFeedback(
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

                        SettingsOptionRow(
                            title = "Reset Settings",

                            description =
                                "Restore default preferences",

                            onClick = {
                                resetError = null
                                showResetConfirmation = true
                            }
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                // ----------------------------------
                // SIGN OUT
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
                // APP VERSION
                // ----------------------------------

                Text(
                    text = "SwiftChat",
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Version 1.0 • Firebase Prototype",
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

                if (!isSavingName) {
                    showEditProfile = false
                }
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
                                saveError = null
                            }
                        },

                        label = {
                            Text("Display Name")
                        },

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(14.dp)
                    )

                    if (saveError != null) {

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = saveError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }
                }
            },

            // ----------------------------------
            // SAVE NAME TO FIRESTORE
            // ----------------------------------

            confirmButton = {

                TextButton(
                    enabled = editedName.isNotBlank() &&
                            !isSavingName,

                    onClick = {

                        val newName = editedName.trim()

                        when {

                            newName.isBlank() -> {

                                saveError =
                                    "Please enter a display name."
                            }

                            isPreview -> {

                                // Preview does not use Firebase.

                                state.displayName = newName

                                showEditProfile = false
                            }

                            userId == null -> {

                                saveError =
                                    "Please sign in to save your profile."
                            }

                            else -> {

                                isSavingName = true
                                saveError = null

                                // Store the display name under
                                // the current user's UID.
                                //
                                // merge() preserves other fields.

                                FirebaseFirestore
                                    .getInstance()
                                    .collection("users")
                                    .document(userId)
                                    .set(
                                        mapOf(
                                            "displayName" to newName
                                        ),
                                        SetOptions.merge()
                                    )
                                    .addOnSuccessListener {

                                        state.displayName = newName

                                        isSavingName = false

                                        showEditProfile = false
                                    }
                                    .addOnFailureListener { error ->

                                        isSavingName = false

                                        saveError =
                                            error.localizedMessage
                                                ?: "Unable to save profile."
                                    }
                            }
                        }
                    }
                ) {

                    Text(
                        text = if (isSavingName) {
                            "Saving..."
                        } else {
                            "Save"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !isSavingName,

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
                        text = "SwiftChat is a messaging application " +
                                "designed for personal conversations " +
                                "and group chats."
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Built using Kotlin, Jetpack Compose, " +
                                "Material Design 3, Firebase Authentication " +
                                "and Cloud Firestore."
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
    // RESET SETTINGS DIALOG
    // --------------------------------------------------

    if (showResetConfirmation) {

        AlertDialog(
            onDismissRequest = {

                if (!isResetting) {
                    showResetConfirmation = false
                }
            },

            title = {

                Text("Reset Settings?")
            },

            text = {

                Column {

                    Text(
                        text = "This will reset your display name, " +
                                "message previews and vibration preferences. " +
                                "Your contacts and messages will not be deleted."
                    )

                    if (resetError != null) {

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = resetError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    enabled = !isResetting,

                    onClick = {

                        if (isPreview) {

                            state.resetSettings()
                            editedName = state.displayName

                            showResetConfirmation = false

                        } else if (userId == null) {

                            resetError = "Please sign in."

                        } else {

                            isResetting = true
                            resetError = null

                            // Reset the saved display name.
                            // Local preferences reset after
                            // Firestore confirms success.

                            FirebaseFirestore
                                .getInstance()
                                .collection("users")
                                .document(userId)
                                .set(
                                    mapOf(
                                        "displayName" to "SwiftChat User"
                                    ),
                                    SetOptions.merge()
                                )
                                .addOnSuccessListener {

                                    state.resetSettings()

                                    editedName = state.displayName

                                    isResetting = false

                                    showResetConfirmation = false
                                }
                                .addOnFailureListener { error ->

                                    isResetting = false

                                    resetError =
                                        error.localizedMessage
                                            ?: "Unable to reset settings."
                                }
                        }
                    }
                ) {

                    Text(
                        text = if (isResetting) {
                            "Resetting..."
                        } else {
                            "Reset"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !isResetting,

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
                    text = "Are you sure you want to sign out " +
                            "of your SwiftChat account?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showSignOutConfirmation = false

                        // MainActivity handles Firebase
                        // sign out and navigation.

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

// --------------------------------------------------
// JETPACK COMPOSE PREVIEW
// --------------------------------------------------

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
