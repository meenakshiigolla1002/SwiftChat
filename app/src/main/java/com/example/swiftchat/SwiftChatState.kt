
package com.example.swiftchat

import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList

// --------------------------------------------------
// CHAT MESSAGE MODEL
// --------------------------------------------------

data class ChatMessage(
    val text: String,
    val fromMe: Boolean
)

// --------------------------------------------------
// CHAT THREAD MODEL
// --------------------------------------------------

class ChatThread(
    val id: Int,
    val name: String,
    val isGroup: Boolean = false,
    val messages: SnapshotStateList<ChatMessage> =
        mutableStateListOf()
)

// --------------------------------------------------
// SHARED APPLICATION STATE
// --------------------------------------------------

class SwiftChatState {

    // User settings

    var displayName by mutableStateOf("SwiftChat User")

    var showMessagePreviews by mutableStateOf(true)

    var vibrationEnabled by mutableStateOf(true)

    // --------------------------------------------------
    // TEMPORARY CHAT DATA
    // --------------------------------------------------

    val chats = mutableStateListOf(

        ChatThread(
            id = 1,
            name = "Alex",
            messages = mutableStateListOf(
                ChatMessage(
                    text = "Hey! How are you?",
                    fromMe = false
                ),
                ChatMessage(
                    text = "I'm good, thanks!",
                    fromMe = true
                )
            )
        ),

        ChatThread(
            id = 2,
            name = "Priya",
            messages = mutableStateListOf(
                ChatMessage(
                    text = "Are we meeting tomorrow?",
                    fromMe = false
                )
            )
        ),

        ChatThread(
            id = 3,
            name = "Study Group",
            isGroup = true,
            messages = mutableStateListOf(
                ChatMessage(
                    text = "Welcome to the study group!",
                    fromMe = false
                )
            )
        )
    )

    // --------------------------------------------------
    // SEND MESSAGE
    // --------------------------------------------------

    fun sendMessage(
        chatId: Int,
        text: String
    ) {

        if (text.isBlank()) return

        chats.find { it.id == chatId }
            ?.messages
            ?.add(
                ChatMessage(
                    text = text.trim(),
                    fromMe = true
                )
            )
    }

    // --------------------------------------------------
    // CREATE GROUP
    // --------------------------------------------------

    fun createGroup(name: String): Int {

        val newId =
            (chats.maxOfOrNull { it.id } ?: 0) + 1

        chats.add(
            index = 0,

            element = ChatThread(
                id = newId,
                name = name.trim(),
                isGroup = true,

                messages = mutableStateListOf(
                    ChatMessage(
                        text = "Group created successfully!",
                        fromMe = false
                    )
                )
            )
        )

        return newId
    }

    // --------------------------------------------------
    // RESET SETTINGS
    // --------------------------------------------------

    fun resetSettings() {

        displayName = "SwiftChat User"

        showMessagePreviews = true

        vibrationEnabled = true
    }
}
