
package com.example.swiftchat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.swiftchat.SwiftChatState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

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
// SAVED CONTACT MODEL
// --------------------------------------------------

private data class SavedContact(
    val id: String,
    val name: String,
    val phone: String
)

// --------------------------------------------------
// HOME PAGE
// --------------------------------------------------

@Suppress("UNUSED_PARAMETER")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    state: SwiftChatState,
    onChatClick: (Int) -> Unit,
    onNewGroup: () -> Unit,
    onSettings: () -> Unit,
    onContactClick: (String) -> Unit = {}
) {

    // --------------------------------------------------
    // CURRENT FIREBASE USER
    // --------------------------------------------------

    val isPreview = LocalInspectionMode.current

    val userId = if (isPreview) {
        null
    } else {
        FirebaseAuth.getInstance().currentUser?.uid
    }

    // --------------------------------------------------
    // CONTACT LIST
    // --------------------------------------------------

    // Sample contacts appear only inside Compose Preview.
    // Real app contacts come from Firestore.

    var contacts by remember(userId, isPreview) {
        mutableStateOf(
            if (isPreview) {
                listOf(
                    SavedContact(
                        id = "+447700900001",
                        name = "Alex",
                        phone = "+447700900001"
                    ),
                    SavedContact(
                        id = "+447700900002",
                        name = "Priya",
                        phone = "+447700900002"
                    )
                )
            } else {
                emptyList()
            }
        )
    }

    var isLoading by remember(userId) {
        mutableStateOf(userId != null)
    }

    var loadError by remember(userId) {
        mutableStateOf<String?>(null)
    }

    // --------------------------------------------------
    // LATEST MESSAGE FOR EACH CONTACT
    // --------------------------------------------------

    // Key: Contact document ID
    // Value: Latest saved message text

    val latestMessages = remember(userId, isPreview) {
        mutableStateMapOf<String, String>().apply {

            if (isPreview) {
                put(
                    "+447700900001",
                    "Hello! How are you?"
                )

                put(
                    "+447700900002",
                    "Are we meeting tomorrow?"
                )
            }
        }
    }

    // --------------------------------------------------
    // SAVE CONTACT DIALOG STATES
    // --------------------------------------------------

    var showAddContact by remember {
        mutableStateOf(false)
    }

    var contactName by remember {
        mutableStateOf("")
    }

    var contactPhone by remember {
        mutableStateOf("")
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var saveError by remember {
        mutableStateOf<String?>(null)
    }

    // --------------------------------------------------
    // LOAD SAVED CONTACTS FROM FIRESTORE
    // --------------------------------------------------

    DisposableEffect(userId, isPreview) {

        if (userId == null || isPreview) {

            isLoading = false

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

                        loadError =
                            error.localizedMessage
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

                                SavedContact(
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
    // LOAD LATEST MESSAGE FOR EACH CONTACT
    // --------------------------------------------------

    // This uses the same Firestore messages collection
    // created in ChatScreen.kt.
    //
    // Only the newest message is retrieved.

    val contactIds = contacts.map { it.id }

    DisposableEffect(userId, contactIds, isPreview) {

        if (userId == null || isPreview) {

            onDispose { }

        } else {

            val firestore = FirebaseFirestore.getInstance()

            val listeners = contacts.map { contact ->

                firestore
                    .collection("users")
                    .document(userId)
                    .collection("contacts")
                    .document(contact.id)
                    .collection("messages")
                    .orderBy(
                        "createdAt",
                        Query.Direction.DESCENDING
                    )
                    .limit(1L)
                    .addSnapshotListener { snapshot, error ->

                        if (error != null) {

                            latestMessages[contact.id] =
                                "Unable to load latest message"

                            return@addSnapshotListener
                        }

                        val latestText =
                            snapshot?.documents
                                ?.firstOrNull()
                                ?.getString("text")
                                .orEmpty()

                        latestMessages[contact.id] = latestText
                    }
            }

            // Remove listeners when the contacts change
            // or the user leaves the Home Screen.

            onDispose {
                listeners.forEach { it.remove() }
            }
        }
    }

    // --------------------------------------------------
    // HOME SCREEN
    // --------------------------------------------------

    Scaffold(
        containerColor = Color.Transparent,

        // ------------------------------------------
        // TOP BAR
        // ------------------------------------------

        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = "SwiftChat",
                        color = DeepPurple,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 25.sp
                    )
                },

                actions = {

                    TextButton(
                        onClick = onSettings
                    ) {

                        Text(
                            text = "Settings ⚙",
                            color = DeepPurple
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HeaderBackground
                )
            )
        },

        // ------------------------------------------
        // FLOATING BUTTONS
        // ------------------------------------------

        floatingActionButton = {

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                // NEW GROUP BUTTON

                OutlinedButton(
                    onClick = onNewGroup,

                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = White
                    )
                ) {

                    Text(
                        text = "＋ New Group",
                        color = DeepPurple
                    )
                }

                // SAVE CONTACT BUTTON

                ExtendedFloatingActionButton(
                    onClick = {

                        contactName = ""
                        contactPhone = ""
                        saveError = null

                        showAddContact = true
                    },

                    containerColor = Purple,
                    contentColor = White,
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Text(
                        text = "＋ Save Contact",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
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
            ) {

                // ----------------------------------
                // PAGE HEADING
                // ----------------------------------

                Column(
                    modifier = Modifier.padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 22.dp,
                        bottom = 16.dp
                    )
                ) {

                    Text(
                        text = "Your contacts",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = "Contacts saved in SwiftChat",
                        color = Muted,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "${contacts.size} saved contacts",
                        color = Purple,
                        fontSize = 13.sp
                    )
                }

                // ----------------------------------
                // LOADING CONTACTS
                // ----------------------------------

                if (isLoading) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = Purple
                        )
                    }

                } else if (loadError != null) {

                    // ----------------------------------
                    // FIRESTORE ERROR
                    // ----------------------------------

                    Text(
                        text = "Unable to load contacts: $loadError",

                        modifier = Modifier.padding(20.dp),

                        color = MaterialTheme.colorScheme.error
                    )

                } else if (contacts.isEmpty()) {

                    // ----------------------------------
                    // NO SAVED CONTACTS
                    // ----------------------------------

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "👤",
                            fontSize = 48.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = "No saved contacts yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Tap Save Contact to add your first contact.",
                            color = Muted,
                            fontSize = 14.sp
                        )
                    }

                } else {

                    // ----------------------------------
                    // CONTACT LIST
                    // ----------------------------------

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),

                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 145.dp
                        ),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            items = contacts,
                            key = { it.id }
                        ) { contact ->

                            // ----------------------------------
                            // CLICKABLE CONTACT CARD
                            // ----------------------------------

                            Card(
                                onClick = {
                                    onContactClick(contact.phone)
                                },

                                modifier = Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(22.dp),

                                colors = CardDefaults.cardColors(
                                    containerColor = White
                                ),

                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),

                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    // --------------------------
                                    // CONTACT AVATAR
                                    // --------------------------

                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .background(
                                                Lavender,
                                                CircleShape
                                            ),

                                        contentAlignment =
                                            Alignment.Center
                                    ) {

                                        Text(
                                            text = contact.name
                                                .take(1)
                                                .uppercase(),

                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepPurple
                                        )
                                    }

                                    Spacer(Modifier.width(14.dp))

                                    // --------------------------
                                    // CONTACT NAME AND
                                    // LATEST SAVED MESSAGE
                                    // --------------------------

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            text = contact.name,

                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Ink,

                                            maxLines = 1,
                                            overflow =
                                                TextOverflow.Ellipsis
                                        )

                                        Spacer(Modifier.height(5.dp))

                                        // Latest message from Firestore.

                                        val latestMessage =
                                            latestMessages[contact.id]
                                                .orEmpty()

                                        Text(
                                            text = if (
                                                latestMessage.isNotBlank()
                                            ) {
                                                latestMessage
                                            } else {
                                                "No messages yet"
                                            },

                                            fontSize = 13.sp,
                                            color = Muted,

                                            maxLines = 1,
                                            overflow =
                                                TextOverflow.Ellipsis
                                        )

                                        Spacer(Modifier.height(4.dp))

                                        // Contact number remains visible.

                                        Text(
                                            text = contact.phone,
                                            fontSize = 11.sp,
                                            color = Muted.copy(
                                                alpha = 0.8f
                                            ),

                                            maxLines = 1,
                                            overflow =
                                                TextOverflow.Ellipsis
                                        )
                                    }

                                    // --------------------------
                                    // CHAT NAVIGATION
                                    // --------------------------

                                    Text(
                                        text = "›",
                                        fontSize = 30.sp,
                                        color = Purple
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --------------------------------------------------
    // SAVE CONTACT DIALOG
    // --------------------------------------------------

    if (showAddContact) {

        AlertDialog(
            onDismissRequest = {

                if (!isSaving) {
                    showAddContact = false
                }
            },

            title = {

                Text(
                    text = "Save Contact",
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text = "Enter the contact's details.",
                        color = Muted
                    )

                    Spacer(Modifier.height(18.dp))

                    // ----------------------------------
                    // CONTACT NAME
                    // ----------------------------------

                    OutlinedTextField(
                        value = contactName,

                        onValueChange = {
                            contactName = it
                            saveError = null
                        },

                        label = {
                            Text("Contact Name")
                        },

                        placeholder = {
                            Text("Enter name")
                        },

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(14.dp))

                    // ----------------------------------
                    // PHONE NUMBER
                    // ----------------------------------

                    OutlinedTextField(
                        value = contactPhone,

                        onValueChange = {
                            contactPhone = it
                            saveError = null
                        },

                        label = {
                            Text("Phone Number")
                        },

                        placeholder = {
                            Text("e.g. +447123456789")
                        },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        ),

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth()
                    )

                    // ----------------------------------
                    // SAVE ERROR
                    // ----------------------------------

                    if (saveError != null) {

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = saveError.orEmpty(),

                            color =
                                MaterialTheme.colorScheme.error,

                            fontSize = 13.sp
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    enabled = !isSaving,

                    onClick = {

                        val name = contactName.trim()

                        // Normalise phone number.

                        val phone = contactPhone.trim()
                            .replace(
                                Regex("[\\s()\\-]"),
                                ""
                            )

                        // Simple validation.

                        val validPhone =
                            Regex("^\\+?[0-9]{7,15}$")
                                .matches(phone)

                        when {

                            name.isBlank() -> {

                                saveError =
                                    "Please enter a contact name."
                            }

                            !validPhone -> {

                                saveError =
                                    "Enter a valid phone number (7–15 digits)."
                            }

                            userId == null -> {

                                saveError =
                                    "Please sign in before saving contacts."
                            }

                            else -> {

                                isSaving = true
                                saveError = null

                                FirebaseFirestore
                                    .getInstance()
                                    .collection("users")
                                    .document(userId)
                                    .collection("contacts")
                                    .document(phone)
                                    .set(
                                        mapOf(
                                            "name" to name,
                                            "phone" to phone
                                        )
                                    )

                                    .addOnSuccessListener {

                                        isSaving = false
                                        showAddContact = false

                                        contactName = ""
                                        contactPhone = ""
                                    }

                                    .addOnFailureListener { error ->

                                        isSaving = false

                                        saveError =
                                            error.localizedMessage
                                                ?: "Unable to save contact."
                                    }
                            }
                        }
                    }
                ) {

                    Text(
                        text = if (isSaving) {
                            "Saving..."
                        } else {
                            "Save"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !isSaving,

                    onClick = {
                        showAddContact = false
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
// JETPACK COMPOSE PREVIEW
// --------------------------------------------------

@Preview(
    name = "SwiftChat Home Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomePagePreview() {

    MaterialTheme {

        HomePage(
            state = remember {
                SwiftChatState()
            },

            onChatClick = {},
            onNewGroup = {},
            onSettings = {},
            onContactClick = {}
        )
    }
}
