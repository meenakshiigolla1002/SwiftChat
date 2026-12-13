
package com.example.swiftchat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.swiftchat.ChatMessage
import com.example.swiftchat.SwiftChatState

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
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
    colors = listOf(
        HeaderBackground,
        PageBackground,
        Color(0xFFFCFBFF)
    )
)

// --------------------------------------------------
// CHAT SCREEN
// --------------------------------------------------

@Composable
fun ChatScreen(
    state: SwiftChatState,
    chatId: Int = -1,
    contactPhone: String? = null,
    onBack: () -> Unit
) {

    // --------------------------------------------------
    // FIREBASE USER
    // --------------------------------------------------

    // Avoid connecting to Firebase during Compose Preview.

    val isPreview = LocalInspectionMode.current

    val userId = if (isPreview) {
        null
    } else {
        FirebaseAuth.getInstance().currentUser?.uid
    }

    // --------------------------------------------------
    // EXISTING LOCAL CHAT / GROUP
    // --------------------------------------------------

    val localChat = if (contactPhone == null) {
        state.chats.find { it.id == chatId }
    } else {
        null
    }

    // --------------------------------------------------
    // SAVED CONTACT STATES
    // --------------------------------------------------

    var savedContactName by remember(contactPhone, userId) {
        mutableStateOf(
            if (isPreview) "Saved Contact" else ""
        )
    }

    var contactLoading by remember(contactPhone, userId) {
        mutableStateOf(
            contactPhone != null && !isPreview && userId != null
        )
    }

    var contactExists by remember(contactPhone, userId) {
        mutableStateOf(isPreview)
    }

    var contactError by remember(contactPhone, userId) {
        mutableStateOf<String?>(null)
    }

    // --------------------------------------------------
    // FIRESTORE MESSAGE STATES
    // --------------------------------------------------

    var savedContactMessages by remember(contactPhone, userId) {
        mutableStateOf<List<ChatMessage>>(emptyList())
    }

    var messagesLoading by remember(contactPhone, userId) {
        mutableStateOf(
            contactPhone != null && !isPreview && userId != null
        )
    }

    var messageError by remember(contactPhone, userId) {
        mutableStateOf<String?>(null)
    }

    var isSending by remember(contactPhone, userId) {
        mutableStateOf(false)
    }

    // --------------------------------------------------
    // LOAD CONTACT DETAILS FROM FIRESTORE
    // --------------------------------------------------

    DisposableEffect(contactPhone, userId, isPreview) {

        if (contactPhone == null || isPreview) {

            onDispose { }

        } else if (userId == null) {

            contactLoading = false
            contactExists = false
            contactError = "Please sign in to view contacts."

            onDispose { }

        } else {

            val listener = FirebaseFirestore
                .getInstance()
                .collection("users")
                .document(userId)
                .collection("contacts")
                .document(contactPhone)
                .addSnapshotListener { snapshot, error ->

                    contactLoading = false

                    if (error != null) {

                        contactExists = false

                        contactError =
                            error.localizedMessage
                                ?: "Unable to load contact."

                        return@addSnapshotListener
                    }

                    if (snapshot == null || !snapshot.exists()) {

                        contactExists = false
                        contactError = "Contact not found."

                        return@addSnapshotListener
                    }

                    savedContactName =
                        snapshot.getString("name")
                            ?: "Saved Contact"

                    contactExists = true
                    contactError = null
                }

            onDispose {
                listener.remove()
            }
        }
    }

    // --------------------------------------------------
    // LOAD PREVIOUS MESSAGES FROM FIRESTORE
    // --------------------------------------------------

    DisposableEffect(contactPhone, userId, isPreview) {

        if (contactPhone == null || isPreview) {

            messagesLoading = false

            onDispose { }

        } else if (userId == null) {

            messagesLoading = false
            messageError = "Please sign in to load messages."

            onDispose { }

        } else {

            // Each saved contact has a messages collection.
            // The messages belong to the signed-in user.

            val listener = FirebaseFirestore
                .getInstance()
                .collection("users")
                .document(userId)
                .collection("contacts")
                .document(contactPhone)
                .collection("messages")
                .orderBy(
                    "createdAt",
                    Query.Direction.ASCENDING
                )
                .addSnapshotListener { snapshot, error ->

                    messagesLoading = false

                    if (error != null) {

                        messageError =
                            error.localizedMessage
                                ?: "Unable to load messages."

                        return@addSnapshotListener
                    }

                    messageError = null

                    // Convert Firestore documents
                    // into the existing ChatMessage model.

                    savedContactMessages =
                        snapshot?.documents
                            ?.mapNotNull { document ->

                                val text =
                                    document.getString("text")

                                val senderUid =
                                    document.getString("senderUid")

                                if (text.isNullOrBlank()) {

                                    null

                                } else {

                                    ChatMessage(
                                        text = text,
                                        fromMe = senderUid == userId
                                    )
                                }
                            }
                            ?: emptyList()
                }

            // Stop listening when the screen closes.

            onDispose {
                listener.remove()
            }
        }
    }

    // --------------------------------------------------
    // CHOOSE WHICH MESSAGES TO DISPLAY
    // --------------------------------------------------

    // Saved contact -> Firestore messages.
    // Existing local group -> SwiftChatState messages.

    val messages: List<ChatMessage> =
        if (contactPhone != null) {
            savedContactMessages
        } else {
            localChat?.messages ?: emptyList()
        }

    // --------------------------------------------------
    // CHAT HEADER DETAILS
    // --------------------------------------------------

    val chatName = when {

        contactPhone != null ->
            savedContactName.ifBlank { contactPhone }

        localChat != null ->
            localChat.name

        else ->
            "Unknown conversation"
    }

    val isGroup =
        contactPhone == null && localChat?.isGroup == true

    val canSend = if (contactPhone != null) {

        contactExists &&
                !contactLoading &&
                !isSending &&
                userId != null

    } else {

        localChat != null
    }

    // --------------------------------------------------
    // MESSAGE INPUT
    // --------------------------------------------------

    var message by remember(chatId, contactPhone) {
        mutableStateOf("")
    }

    val listState = rememberLazyListState()

    val hapticFeedback = LocalHapticFeedback.current

    // --------------------------------------------------
    // AUTOMATIC MESSAGE SCROLLING
    // --------------------------------------------------

    LaunchedEffect(
        chatId,
        contactPhone,
        messages.size
    ) {

        if (messages.isNotEmpty()) {

            listState.animateScrollToItem(
                messages.lastIndex
            )
        }
    }

    // --------------------------------------------------
    // CHAT SCREEN UI
    // --------------------------------------------------

    Scaffold(
        containerColor = Color.Transparent,

        // ------------------------------------------
        // CHAT HEADER
        // ------------------------------------------

        topBar = {

            Surface(
                color = HeaderBackground,
                shadowElevation = 2.dp
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(76.dp)
                        .padding(
                            start = 8.dp,
                            end = 16.dp
                        ),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // BACK BUTTON

                    TextButton(
                        onClick = onBack,

                        contentPadding = PaddingValues(
                            horizontal = 8.dp
                        )
                    ) {

                        Text(
                            text = "‹",
                            fontSize = 30.sp,
                            color = Purple
                        )
                    }

                    // CONTACT AVATAR

                    ChatContactAvatar(
                        name = chatName,
                        isGroup = isGroup
                    )

                    Spacer(Modifier.width(12.dp))

                    // CONTACT NAME AND PHONE

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = chatName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 24.sp
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            text = when {

                                isGroup ->
                                    "Group chat"

                                contactPhone != null ->
                                    contactPhone

                                else ->
                                    "Conversation"
                            },

                            color = Muted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },

        // ------------------------------------------
        // MESSAGE INPUT AREA
        // ------------------------------------------

        bottomBar = {

            Surface(
                color = White,
                shadowElevation = 6.dp
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .padding(
                            horizontal = 10.dp,
                            vertical = 8.dp
                        ),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // MESSAGE TEXT FIELD

                    OutlinedTextField(
                        value = message,

                        onValueChange = {
                            message = it
                            messageError = null
                        },

                        modifier = Modifier.weight(1f),

                        enabled = canSend,

                        placeholder = {
                            Text("Type a message...")
                        },

                        shape = RoundedCornerShape(24.dp),

                        maxLines = 4,

                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple,
                                unfocusedBorderColor = Lavender,
                                focusedContainerColor =
                                    PageBackground,
                                unfocusedContainerColor =
                                    PageBackground
                            )
                    )

                    Spacer(Modifier.width(8.dp))

                    // ----------------------------------
                    // SEND BUTTON
                    // ----------------------------------

                    Button(
                        onClick = {

                            val text = message.trim()

                            if (text.isNotBlank() && canSend) {

                                if (
                                    contactPhone != null &&
                                    userId != null
                                ) {

                                    // ----------------------
                                    // SAVE MESSAGE TO FIRESTORE
                                    // ----------------------

                                    isSending = true
                                    messageError = null

                                    val messageData = hashMapOf(
                                        "text" to text,
                                        "senderUid" to userId,
                                        "createdAt" to
                                                FieldValue.serverTimestamp()
                                    )

                                    FirebaseFirestore
                                        .getInstance()
                                        .collection("users")
                                        .document(userId)
                                        .collection("contacts")
                                        .document(contactPhone)
                                        .collection("messages")
                                        .add(messageData)

                                        .addOnSuccessListener {

                                            // Clear input after
                                            // saving successfully.

                                            isSending = false
                                            message = ""

                                            if (state.vibrationEnabled) {

                                                hapticFeedback
                                                    .performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                    )
                                            }
                                        }

                                        .addOnFailureListener { error ->

                                            isSending = false

                                            // Keep the typed message
                                            // so it can be retried.

                                            messageError =
                                                error.localizedMessage
                                                    ?: "Unable to save message."
                                        }

                                } else {

                                    // ----------------------
                                    // EXISTING LOCAL GROUP CHAT
                                    // ----------------------

                                    state.sendMessage(
                                        chatId = chatId,
                                        text = text
                                    )

                                    if (state.vibrationEnabled) {

                                        hapticFeedback
                                            .performHapticFeedback(
                                                HapticFeedbackType.LongPress
                                            )
                                    }

                                    message = ""
                                }
                            }
                        },

                        enabled =
                            message.isNotBlank() && canSend,

                        shape = RoundedCornerShape(18.dp),

                        contentPadding = PaddingValues(
                            horizontal = 14.dp,
                            vertical = 15.dp
                        )
                    ) {

                        Text(
                            text = if (isSending) {
                                "Saving..."
                            } else {
                                "Send"
                            }
                        )
                    }
                }
            }
        }

    ) { padding ->

        // --------------------------------------------------
        // CHAT BACKGROUND
        // --------------------------------------------------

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
                // CONTACT LOADING
                // ----------------------------------

                if (contactLoading) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = Purple,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // ----------------------------------
                // CONTACT ERRORS
                // ----------------------------------

                if (contactError != null) {

                    Text(
                        text = contactError.orEmpty(),

                        modifier = Modifier.padding(16.dp),

                        color =
                            MaterialTheme.colorScheme.error
                    )
                }

                // ----------------------------------
                // MESSAGE LOADING
                // ----------------------------------

                if (messagesLoading) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),

                        horizontalArrangement =
                            Arrangement.Center,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        CircularProgressIndicator(
                            color = Purple,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = "Loading messages...",
                            color = Muted,
                            fontSize = 13.sp
                        )
                    }
                }

                // ----------------------------------
                // MESSAGE ERRORS
                // ----------------------------------

                if (messageError != null) {

                    Text(
                        text = messageError.orEmpty(),

                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        ),

                        color =
                            MaterialTheme.colorScheme.error,

                        fontSize = 13.sp
                    )
                }

                if (
                    contactPhone == null &&
                    localChat == null
                ) {

                    Text(
                        text = "Conversation not found",

                        modifier = Modifier.padding(16.dp),

                        color = Muted
                    )
                }

                // --------------------------------------------------
                // MESSAGE LIST
                // --------------------------------------------------

                LazyColumn(
                    state = listState,

                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),

                    contentPadding = PaddingValues(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    // ----------------------------------
                    // EMPTY CHAT
                    // ----------------------------------

                    if (
                        messages.isEmpty() &&
                        !messagesLoading &&
                        !contactLoading &&
                        messageError == null &&
                        contactError == null &&
                        canSend
                    ) {

                        item {

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 32.dp),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    text = "No messages yet",
                                    color = Muted,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    // ----------------------------------
                    // MESSAGES
                    // ----------------------------------

                    items(messages) { item ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                if (item.fromMe) {
                                    Arrangement.End
                                } else {
                                    Arrangement.Start
                                }
                        ) {

                            // --------------------------
                            // MESSAGE BUBBLE
                            // --------------------------

                            Surface(
                                color =
                                    if (item.fromMe) {
                                        Purple
                                    } else {
                                        White
                                    },

                                shadowElevation =
                                    if (item.fromMe) {
                                        0.dp
                                    } else {
                                        2.dp
                                    },

                                shape = RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,

                                    bottomStart =
                                        if (item.fromMe) {
                                            18.dp
                                        } else {
                                            4.dp
                                        },

                                    bottomEnd =
                                        if (item.fromMe) {
                                            4.dp
                                        } else {
                                            18.dp
                                        }
                                ),

                                modifier = Modifier.widthIn(
                                    max = 285.dp
                                )
                            ) {

                                Text(
                                    text = item.text,

                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 12.dp
                                    ),

                                    color =
                                        if (item.fromMe) {
                                            White
                                        } else {
                                            Ink
                                        },

                                    fontSize = 15.sp,
                                    lineHeight = 22.sp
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
// CHAT CONTACT AVATAR
// --------------------------------------------------

@Composable
private fun ChatContactAvatar(
    name: String,
    isGroup: Boolean
) {

    Box(
        modifier = Modifier
            .size(44.dp)
            .background(
                color = Lavender,
                shape = CircleShape
            ),

        contentAlignment = Alignment.Center
    ) {

        Text(
            text = if (isGroup) {
                "👥"
            } else {
                name.take(1).uppercase()
            },

            fontSize = if (isGroup) 22.sp else 20.sp,
            fontWeight = FontWeight.Bold,
            color = DeepPurple
        )
    }
}

// --------------------------------------------------
// JETPACK COMPOSE PREVIEW
// --------------------------------------------------

@Preview(
    name = "SwiftChat Saved Contact",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun ChatScreenPreview() {

    MaterialTheme {

        ChatScreen(
            state = remember {
                SwiftChatState()
            },

            contactPhone = "+447123456789",

            onBack = {}
        )
    }
}

// --------------------------------------------------
// LOCAL GROUP CHAT PREVIEW
// --------------------------------------------------

@Preview(
    name = "SwiftChat Group Chat",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun GroupChatScreenPreview() {

    MaterialTheme {

        ChatScreen(
            state = remember {
                SwiftChatState()
            },

            chatId = 3,

            onBack = {}
        )
    }
}
