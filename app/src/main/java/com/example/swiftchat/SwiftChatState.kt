
package com.example.swiftchat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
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

    // --------------------------------------------------
    // USER SETTINGS
    // --------------------------------------------------

    var displayName by mutableStateOf("SwiftChat User")

    var showMessagePreviews by mutableStateOf(true)

    var vibrationEnabled by mutableStateOf(true)

    // --------------------------------------------------
    // LOCAL GROUP CHAT DATA
    // --------------------------------------------------

    // Removed hard-coded contacts:
    // Alex, Priya and Study Group.
    //
    // Saved contacts are loaded from Firestore
    // in HomePage.kt.
    //
    // Saved contact messages are loaded from Firestore
    // in ChatScreen.kt.
    //
    // This list keeps locally created group chats.

    val chats = mutableStateListOf<ChatThread>()

    // --------------------------------------------------
    // SEND LOCAL GROUP MESSAGE
    // --------------------------------------------------

    fun sendMessage(
        chatId: Int,
        text: String
    ) {

        if (text.isBlank()) return

        val chat = chats.find {
            it.id == chatId
        }

        chat?.messages?.add(
            ChatMessage(
                text = text.trim(),
                fromMe = true
            )
        )
    }

    // --------------------------------------------------
    // CREATE LOCAL GROUP
    // --------------------------------------------------

    fun createGroup(name: String): Int {

        val newId =
            (chats.maxOfOrNull { it.id } ?: 0) + 1

        val newGroup = ChatThread(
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

        chats.add(
            index = 0,
            element = newGroup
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
