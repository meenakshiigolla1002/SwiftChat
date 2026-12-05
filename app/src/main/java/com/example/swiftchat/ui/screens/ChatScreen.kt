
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.swiftchat.SwiftChatState
import androidx.compose.ui.tooling.preview.Preview

// --------------------------------------------------
// CHAT SCREEN COLOUR PALETTE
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
    chatId: Int,
    onBack: () -> Unit
) {

    // Find selected conversation
    val chat = state.chats.find {
        it.id == chatId
    }

    // Handle invalid conversation
    if (chat == null) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "Conversation not found",
                color = Ink
            )
        }

        return
    }

    // Message input
    var message by remember(chatId) {
        mutableStateOf("")
    }

    // Chat list scrolling
    val listState = rememberLazyListState()

    // Device vibration feedback
    val hapticFeedback = LocalHapticFeedback.current

    // Automatically scroll when a message is added
    LaunchedEffect(chatId, chat.messages.size) {

        if (chat.messages.isNotEmpty()) {

            listState.animateScrollToItem(
                chat.messages.lastIndex
            )
        }
    }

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
                        name = chat.name,
                        isGroup = chat.isGroup
                    )

                    Spacer(Modifier.width(12.dp))

                    // CONTACT NAME AND STATUS

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = chat.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 24.sp
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            text = if (chat.isGroup) {
                                "Group chat"
                            } else {
                                "Conversation"
                            },

                            color = Muted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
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
                        },

                        modifier = Modifier.weight(1f),

                        placeholder = {
                            Text("Type a message...")
                        },

                        shape = RoundedCornerShape(24.dp),

                        maxLines = 4,

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Purple,
                            unfocusedBorderColor = Lavender,
                            focusedContainerColor = PageBackground,
                            unfocusedContainerColor = PageBackground
                        )
                    )

                    Spacer(Modifier.width(8.dp))

                    // SEND BUTTON

                    Button(
                        onClick = {

                            if (message.isNotBlank()) {

                                // Add message to local chat
                                state.sendMessage(
                                    chatId = chatId,
                                    text = message
                                )

                                // Vibration based on settings
                                if (state.vibrationEnabled) {

                                    hapticFeedback.performHapticFeedback(
                                        HapticFeedbackType.LongPress
                                    )
                                }

                                // Clear message input
                                message = ""
                            }
                        },

                        enabled = message.isNotBlank(),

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

        // ------------------------------------------
        // CHAT BACKGROUND
        // ------------------------------------------

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PageGradient)
        ) {

            // --------------------------------------
            // MESSAGE LIST
            // --------------------------------------

            LazyColumn(
                state = listState,

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding = PaddingValues(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(chat.messages) { item ->

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement = if (item.fromMe) {
                            Arrangement.End
                        } else {
                            Arrangement.Start
                        }
                    ) {

                        // --------------------------------
                        // MESSAGE BUBBLE
                        // --------------------------------

                        Surface(
                            color = if (item.fromMe) {
                                Purple
                            } else {
                                White
                            },

                            shadowElevation = if (item.fromMe) {
                                0.dp
                            } else {
                                2.dp
                            },

                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,

                                bottomStart = if (item.fromMe) {
                                    18.dp
                                } else {
                                    4.dp
                                },

                                bottomEnd = if (item.fromMe) {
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

                                color = if (item.fromMe) {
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


@Preview(
    name = "SwiftChat Chat Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun ChatScreenPreview() {

    val previewState = remember {
        SwiftChatState()
    }

    MaterialTheme {

        ChatScreen(
            state = previewState,
            chatId = 1,

            onBack = {}
        )
    }
}

