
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
    listOf(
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

    val isPreview = LocalInspectionMode.current

    // Existing local chats and groups.
    val localChat = if (contactPhone == null) {
        state.chats.find { it.id == chatId }
    } else {
        null
    }

    // Saved contact information from Firestore.
    var savedContactName by remember(contactPhone) {
        mutableStateOf(
            if (isPreview) "Saved Contact" else ""
        )
    }

    var contactLoading by remember(contactPhone) {
        mutableStateOf(
            contactPhone != null && !isPreview
        )
    }

    var contactExists by remember(contactPhone) {
        mutableStateOf(isPreview)
    }

    var contactError by remember(contactPhone) {
        mutableStateOf<String?>(null)
    }

    val userId = if (isPreview) {
        null
    } else {
        FirebaseAuth.getInstance().currentUser?.uid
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
    // TEMPORARY MESSAGES
    // --------------------------------------------------

    // Messages for a saved contact are temporary.
    // Only the contact details are read from Firestore.

    val savedContactMessages = remember(contactPhone) {
        mutableStateListOf<ChatMessage>()
    }

    val messages: List<ChatMessage> =
        if (contactPhone != null) {
            savedContactMessages
        } else {
            localChat?.messages ?: emptyList()
        }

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

    val canSend =
        if (contactPhone != null) {
            contactExists && !contactLoading
        } else {
            localChat != null
        }

    // --------------------------------------------------
    // MESSAGE INPUT AND SCROLLING
    // --------------------------------------------------

    var message by remember(chatId, contactPhone) {
        mutableStateOf("")
    }

    val listState = rememberLazyListState()

    val hapticFeedback = LocalHapticFeedback.current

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
    // SCREEN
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

                    ChatContactAvatar(
                        name = chatName,
                        isGroup = isGroup
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = chatName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
        // MESSAGE INPUT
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

                    OutlinedTextField(
                        value = message,

                        onValueChange = {
                            message = it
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

                    Button(
                        onClick = {

                            val text = message.trim()

                            if (text.isNotBlank() && canSend) {

                                if (contactPhone != null) {

                                    // Saved contact chat.
                                    // Messages are local only.

                                    savedContactMessages.add(
                                        ChatMessage(
                                            text = text,
                                            fromMe = true
                                        )
                                    )

                                } else {

                                    // Existing local group/chat.

                                    state.sendMessage(
                                        chatId = chatId,
                                        text = text
                                    )
                                }

                                if (state.vibrationEnabled) {

                                    hapticFeedback
                                        .performHapticFeedback(
                                            HapticFeedbackType.LongPress
                                        )
                                }

                                message = ""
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

                        Text("Send")
                    }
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
                // CONTACT LOADING AND ERRORS
                // ----------------------------------

                if (contactLoading) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = Purple
                        )
                    }
                }

                if (contactError != null) {

                    Text(
                        text = contactError.orEmpty(),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (contactPhone == null && localChat == null) {

                    Text(
                        text = "Conversation not found",
                        modifier = Modifier.padding(16.dp),
                        color = Muted
                    )
                }

                // ----------------------------------
                // MESSAGE LIST
                // ----------------------------------

                LazyColumn(
                    state = listState,

                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),

                    contentPadding = PaddingValues(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    // Empty state for saved contacts.

                    if (
                        messages.isEmpty() &&
                        !contactLoading &&
                        contactError == null &&
                        canSend
                    ) {

                        item {

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 32.dp),

                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = "No messages yet",
                                    color = Muted,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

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
// CHAT AVATAR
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
                Lavender,
                CircleShape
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
// COMPOSE PREVIEW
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
