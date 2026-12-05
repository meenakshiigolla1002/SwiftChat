
package com.example.swiftchat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.swiftchat.SwiftChatState


// --------------------------------------------------
// HOME PAGE COLOUR PALETTE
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
// HOME PAGE
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    state: SwiftChatState,
    onChatClick: (Int) -> Unit,
    onNewGroup: () -> Unit,
    onSettings: () -> Unit
) {

    Scaffold(
        containerColor = Color.Transparent,

        // ------------------------------------------
        // TOP APP BAR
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
                            color = DeepPurple,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HeaderBackground
                )
            )
        },

        // ------------------------------------------
        // CREATE GROUP BUTTON
        // ------------------------------------------

        floatingActionButton = {

            ExtendedFloatingActionButton(
                onClick = onNewGroup,

                containerColor = Purple,
                contentColor = White,

                shape = RoundedCornerShape(20.dp)
            ) {

                Text(
                    text = "＋ New Group",
                    fontWeight = FontWeight.SemiBold
                )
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
                        text = "Your conversations",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = "Stay close to your favourite people",
                        color = Muted,
                        fontSize = 14.sp
                    )
                }

                // ----------------------------------
                // CHAT LIST
                // ----------------------------------

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),

                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 105.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = state.chats,
                        key = { it.id }
                    ) { chat ->

                        Card(
                            onClick = {
                                onChatClick(chat.id)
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

                                // ----------------------
                                // CONTACT AVATAR
                                // ----------------------

                                HomeChatAvatar(
                                    name = chat.name,
                                    isGroup = chat.isGroup
                                )

                                Spacer(Modifier.width(14.dp))

                                // ----------------------
                                // NAME AND MESSAGE PREVIEW
                                // ----------------------

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = chat.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = Ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(Modifier.height(5.dp))

                                    // Message preview setting
                                    // is connected to Settings.

                                    Text(
                                        text = if (
                                            state.showMessagePreviews
                                        ) {

                                            chat.messages
                                                .lastOrNull()
                                                ?.text
                                                ?: "No messages yet"

                                        } else {

                                            "Message preview hidden"
                                        },

                                        color = Muted,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // ----------------------
                                // NAVIGATION ARROW
                                // ----------------------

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
// REUSABLE HOME PAGE AVATAR
// --------------------------------------------------

@Composable
private fun HomeChatAvatar(
    name: String,
    isGroup: Boolean
) {

    Box(
        modifier = Modifier
            .size(54.dp)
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

            fontSize = if (isGroup) 23.sp else 22.sp,
            fontWeight = FontWeight.Bold,
            color = DeepPurple
        )
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "SwiftChat Home Screen"
)
@Composable
fun HomePagePreview() {

    MaterialTheme {

        HomePage(
            state = SwiftChatState(),

            onChatClick = {},
            onNewGroup = {},
            onSettings = {}
        )
    }
}

