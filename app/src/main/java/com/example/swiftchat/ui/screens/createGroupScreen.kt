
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.swiftchat.SwiftChatState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// --------------------------------------------------
// COLOURS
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
// FIRESTORE CONTACT MODEL
// --------------------------------------------------

private data class GroupContact(
    val id: String,
    val name: String,
    val phone: String
)

// --------------------------------------------------
// CREATE GROUP SCREEN
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    state: SwiftChatState,
    onBack: () -> Unit,
    onCreated: (Int) -> Unit
) {

    // Group name

    var groupName by remember {
        mutableStateOf("")
    }

    // Avoid Firebase calls during Compose Preview.

    val isPreview = LocalInspectionMode.current

    val userId = if (isPreview) {
        null
    } else {
        FirebaseAuth.getInstance().currentUser?.uid
    }

    // Contacts loaded from Firestore.

    var contacts by remember(userId) {
        mutableStateOf<List<GroupContact>>(emptyList())
    }

    // Selected contact IDs.

    val selected = remember(userId) {
        mutableStateListOf<String>()
    }

    var isLoading by remember(userId) {
        mutableStateOf(userId != null)
    }

    var loadError by remember(userId) {
        mutableStateOf<String?>(null)
    }

    // --------------------------------------------------
    // LOAD SAVED CONTACTS FROM FIRESTORE
    // --------------------------------------------------

    DisposableEffect(userId) {

        if (userId == null) {

            onDispose { }

        } else {

            val listener = FirebaseFirestore
                .getInstance()
                .collection("users")
                .document(userId)
                .collection("contacts")
                .addSnapshotListener { snapshot, error ->

                    isLoading = false

                    if (error != null) {

                        loadError = error.localizedMessage
                            ?: "Unable to load contacts."

                        return@addSnapshotListener
                    }

                    loadError = null

                    contacts = snapshot?.documents
                        ?.mapNotNull { document ->

                            val name =
                                document.getString("name")

                            val phone =
                                document.getString("phone")

                            if (
                                name.isNullOrBlank() ||
                                phone.isNullOrBlank()
                            ) {

                                null

                            } else {

                                GroupContact(
                                    id = document.id,
                                    name = name,
                                    phone = phone
                                )
                            }
                        }
                        ?.sortedBy {
                            it.name.lowercase()
                        }
                        ?: emptyList()
                }

            onDispose {
                listener.remove()
            }
        }
    }

    // --------------------------------------------------
    // SCREEN UI
    // --------------------------------------------------

    Scaffold(
        containerColor = Color.Transparent,

        // ------------------------------------------
        // TOP APP BAR
        // ------------------------------------------

        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = "Create a group",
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
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = 18.dp,
                        vertical = 20.dp
                    )
            ) {

                // ----------------------------------
                // INTRODUCTION
                // ----------------------------------

                Text(
                    text = "Bring everyone together",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Name your group and choose its members.",
                    color = Muted,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(24.dp))

                // ----------------------------------
                // GROUP NAME
                // ----------------------------------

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

                    OutlinedTextField(
                        value = groupName,

                        onValueChange = {
                            groupName = it
                        },

                        label = {
                            Text("Group name")
                        },

                        placeholder = {
                            Text("e.g. Weekend Friends")
                        },

                        singleLine = true,

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),

                        shape = RoundedCornerShape(15.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                // ----------------------------------
                // SELECT PARTICIPANTS
                // ----------------------------------

                Text(
                    text = "Select participants",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "${selected.size} selected",
                    fontSize = 13.sp,
                    color = Muted
                )

                Spacer(Modifier.height(12.dp))

                // ----------------------------------
                // CONTACT LOADING
                // ----------------------------------

                if (isLoading) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = Purple
                        )
                    }

                } else if (loadError != null) {

                    Text(
                        text = "Unable to load contacts: $loadError",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp
                    )

                } else if (contacts.isEmpty()) {

                    // ----------------------------------
                    // NO SAVED CONTACTS
                    // ----------------------------------

                    Card(
                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(20.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = White
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "👥",
                                fontSize = 42.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "No saved contacts",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Ink
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "Save contacts from the Home Screen " +
                                        "to select them for a group.",

                                color = Muted,
                                fontSize = 13.sp
                            )
                        }
                    }

                } else {

                    // ----------------------------------
                    // FIRESTORE CONTACT LIST
                    // ----------------------------------

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(9.dp)
                    ) {

                        contacts.forEach { contact ->

                            val checked =
                                contact.id in selected

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {

                                        if (checked) {

                                            selected.remove(
                                                contact.id
                                            )

                                        } else {

                                            selected.add(
                                                contact.id
                                            )
                                        }
                                    },

                                shape = RoundedCornerShape(18.dp),

                                colors = CardDefaults.cardColors(
                                    containerColor = White
                                ),

                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 1.dp
                                )
                            ) {

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = 12.dp,
                                            vertical = 7.dp
                                        ),

                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    // CONTACT AVATAR

                                    GroupContactAvatar(
                                        name = contact.name
                                    )

                                    Spacer(Modifier.width(12.dp))

                                    // CONTACT DETAILS

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            text = contact.name,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 16.sp,
                                            color = Ink
                                        )

                                        Spacer(Modifier.height(4.dp))

                                        Text(
                                            text = contact.phone,
                                            fontSize = 13.sp,
                                            color = Muted
                                        )
                                    }

                                    // CONTACT CHECKBOX

                                    Checkbox(
                                        checked = checked,

                                        onCheckedChange = { isSelected ->

                                            if (isSelected) {

                                                if (
                                                    contact.id !in selected
                                                ) {

                                                    selected.add(
                                                        contact.id
                                                    )
                                                }

                                            } else {

                                                selected.remove(
                                                    contact.id
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                // ----------------------------------
                // CREATE GROUP BUTTON
                // ----------------------------------

                Button(
                    onClick = {

                        // Keep existing local group creation.

                        val id = state.createGroup(
                            name = groupName.trim()
                        )

                        onCreated(id)
                    },

                    enabled = groupName.isNotBlank() &&
                            selected.any { selectedId ->
                                contacts.any { contact ->
                                    contact.id == selectedId
                                }
                            },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    shape = RoundedCornerShape(18.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple
                    )
                ) {

                    Text(
                        text = "Create Group",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

// --------------------------------------------------
// GROUP CONTACT AVATAR
// --------------------------------------------------

@Composable
private fun GroupContactAvatar(
    name: String
) {

    Box(
        modifier = Modifier
            .size(42.dp)
            .background(
                color = Lavender,
                shape = CircleShape
            ),

        contentAlignment = Alignment.Center
    ) {

        Text(
            text = name.take(1).uppercase(),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DeepPurple
        )
    }
}

// --------------------------------------------------
// JETPACK COMPOSE PREVIEW
// --------------------------------------------------

@Preview(
    name = "SwiftChat Create Group",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun CreateGroupScreenPreview() {

    val previewState = remember {
        SwiftChatState()
    }

    MaterialTheme {

        CreateGroupScreen(
            state = previewState,
            onBack = {},
            onCreated = {}
        )
    }
}
