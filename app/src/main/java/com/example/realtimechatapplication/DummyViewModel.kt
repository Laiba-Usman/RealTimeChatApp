package com.example.realtimechatapplication.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.realtimechatapplication.data.model.Chat
import com.example.realtimechatapplication.data.model.ChatListItem
import com.example.realtimechatapplication.data.model.Message
import com.example.realtimechatapplication.data.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DummyViewModel : ViewModel() {

    private val currentUserId = "user1"

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _chats = MutableStateFlow<List<ChatListItem>>(emptyList())
    val chats: StateFlow<List<ChatListItem>> = _chats.asStateFlow()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    // Store all messages for different chats
    private val allMessages = mutableMapOf<String, MutableList<Message>>()

    init {
        loadDummyData()
    }

    private fun loadDummyData() {
        viewModelScope.launch {
            Log.d("DummyViewModel", "Loading dummy data...")

            // Simulate loading time
            delay(1500)

            // Create dummy users
            val dummyUsers = listOf(
                User(
                    id = "user2",
                    name = "Alice Johnson",
                    email = "alice@example.com",
                    isOnline = true,
                    lastSeen = System.currentTimeMillis()
                ),
                User(
                    id = "user3",
                    name = "Abdullah",
                    email = "Abdullah@example.com",
                    isOnline = false,
                    lastSeen = System.currentTimeMillis() - 1800000 // 30 min ago
                ),
                User(
                    id = "user4",
                    name = "Emma Wilson",
                    email = "emma@example.com",
                    isOnline = true,
                    lastSeen = System.currentTimeMillis()
                ),
                User(
                    id = "user5",
                    name = "John Doe",
                    email = "john@example.com",
                    isOnline = false,
                    lastSeen = System.currentTimeMillis() - 7200000 // 2 hours ago
                )
            )

            _users.value = dummyUsers

            // Create dummy chats with recent conversations
            val dummyChats = listOf(
                ChatListItem(
                    chat = Chat(
                        id = getChatId(currentUserId, "user2"),
                        participants = listOf(currentUserId, "user2"),
                        lastMessage = "Hey! How are you doing today? 😊",
                        lastMessageTimestamp = System.currentTimeMillis() - 300000, // 5 min ago
                        lastMessageSenderId = "user2"
                    ),
                    otherUser = dummyUsers[0]
                ),
                ChatListItem(
                    chat = Chat(
                        id = getChatId(currentUserId, "user4"),
                        participants = listOf(currentUserId, "user4"),
                        lastMessage = "Thanks for helping me with the project!",
                        lastMessageTimestamp = System.currentTimeMillis() - 900000, // 15 min ago
                        lastMessageSenderId = currentUserId
                    ),
                    otherUser = dummyUsers[2]
                ),
                ChatListItem(
                    chat = Chat(
                        id = getChatId(currentUserId, "user3"),
                        participants = listOf(currentUserId, "user3"),
                        lastMessage = "Let's meet up tomorrow at the coffee shop",
                        lastMessageTimestamp = System.currentTimeMillis() - 3600000, // 1 hour ago
                        lastMessageSenderId = "user3"
                    ),
                    otherUser = dummyUsers[1]
                )
            )

            _chats.value = dummyChats

            // Create dummy messages for each chat
            createDummyMessages()

            _isLoading.value = false
            Log.d("DummyViewModel", "Dummy data loaded successfully")
        }
    }

    private fun createDummyMessages() {
        val now = System.currentTimeMillis()

        // Messages with Alice (user2)
        val aliceMessages = mutableListOf(
            Message("1", "user2", currentUserId, "Hi there! 👋", now - 1800000, getChatId(currentUserId, "user2")),
            Message("2", currentUserId, "user2", "Hello Alice! How's your day going?", now - 1700000, getChatId(currentUserId, "user2")),
            Message("3", "user2", currentUserId, "Pretty good! Just finished a big project at work", now - 1600000, getChatId(currentUserId, "user2")),
            Message("4", currentUserId, "user2", "That's awesome! What kind of project?", now - 1500000, getChatId(currentUserId, "user2")),
            Message("5", "user2", currentUserId, "A mobile app actually, similar to what we're building here! 😄", now - 1400000, getChatId(currentUserId, "user2")),
            Message("6", currentUserId, "user2", "No way! That's such a coincidence", now - 1300000, getChatId(currentUserId, "user2")),
            Message("7", "user2", currentUserId, "Hey! How are you doing today? 😊", now - 300000, getChatId(currentUserId, "user2"))
        )

        // Messages with Emma (user4)
        val emmaMessages = mutableListOf(
            Message("8", currentUserId, "user4", "Emma, I need help with something", now - 1200000, getChatId(currentUserId, "user4")),
            Message("9", "user4", currentUserId, "Sure! What's up?", now - 1100000, getChatId(currentUserId, "user4")),
            Message("10", currentUserId, "user4", "Can you review my code changes?", now - 1000000, getChatId(currentUserId, "user4")),
            Message("11", "user4", currentUserId, "Of course! Send me the GitHub link", now - 950000, getChatId(currentUserId, "user4")),
            Message("12", currentUserId, "user4", "Thanks for helping me with the project!", now - 900000, getChatId(currentUserId, "user4"))
        )

        // Messages with Bob (user3)
        val bobMessages = mutableListOf(
            Message("13", "user3", currentUserId, "Hey, want to grab coffee tomorrow?", now - 4000000, getChatId(currentUserId, "user3")),
            Message("14", currentUserId, "user3", "Sounds great! What time?", now - 3900000, getChatId(currentUserId, "user3")),
            Message("15", "user3", currentUserId, "How about 2 PM at the usual place?", now - 3800000, getChatId(currentUserId, "user3")),
            Message("16", currentUserId, "user3", "Perfect! See you there", now - 3700000, getChatId(currentUserId, "user3")),
            Message("17", "user3", currentUserId, "Let's meet up tomorrow at the coffee shop", now - 3600000, getChatId(currentUserId, "user3"))
        )

        // Store messages
        allMessages[getChatId(currentUserId, "user2")] = aliceMessages
        allMessages[getChatId(currentUserId, "user4")] = emmaMessages
        allMessages[getChatId(currentUserId, "user3")] = bobMessages
    }

    private fun loadUsers() {
        // Users are already loaded in loadDummyData()
    }

    private fun loadChats() {
        // Chats are already loaded in loadDummyData()
    }

    fun loadMessages(chatId: String) {
        viewModelScope.launch {
            Log.d("DummyViewModel", "Loading messages for chat: $chatId")
            val messages = allMessages[chatId] ?: mutableListOf()
            _messages.value = messages.sortedBy { it.timestamp }
            Log.d("DummyViewModel", "Loaded ${messages.size} messages")
        }
    }

    fun sendMessage(receiverId: String, text: String) {
        viewModelScope.launch {
            if (text.isBlank()) return@launch

            _isSending.value = true
            Log.d("DummyViewModel", "Sending message: $text")

            // Simulate network delay
            delay(800)

            val chatId = getChatId(currentUserId, receiverId)
            val messageId = "msg_${System.currentTimeMillis()}"

            val newMessage = Message(
                id = messageId,
                senderId = currentUserId,
                receiverId = receiverId,
                text = text,
                timestamp = System.currentTimeMillis(),
                chatId = chatId
            )

            // Add to messages
            val currentMessages = allMessages[chatId] ?: mutableListOf()
            currentMessages.add(newMessage)
            allMessages[chatId] = currentMessages

            // Update UI
            _messages.value = currentMessages.sortedBy { it.timestamp }

            // Update chat list
            updateChatList(chatId, text, receiverId)

            _isSending.value = false

            // Simulate receiving a response after 2-4 seconds
            simulateResponse(receiverId, chatId)

            Log.d("DummyViewModel", "Message sent successfully")
        }
    }

    private fun updateChatList(chatId: String, lastMessage: String, receiverId: String) {
        val currentChats = _chats.value.toMutableList()
        val existingChatIndex = currentChats.indexOfFirst { it.chat.id == chatId }

        if (existingChatIndex != -1) {
            // Update existing chat
            val existingChat = currentChats[existingChatIndex]
            val updatedChat = existingChat.copy(
                chat = existingChat.chat.copy(
                    lastMessage = lastMessage,
                    lastMessageTimestamp = System.currentTimeMillis(),
                    lastMessageSenderId = currentUserId
                )
            )
            currentChats[existingChatIndex] = updatedChat
        } else {
            // Create new chat
            val user = _users.value.find { it.id == receiverId }
            if (user != null) {
                val newChatItem = ChatListItem(
                    chat = Chat(
                        id = chatId,
                        participants = listOf(currentUserId, receiverId),
                        lastMessage = lastMessage,
                        lastMessageTimestamp = System.currentTimeMillis(),
                        lastMessageSenderId = currentUserId
                    ),
                    otherUser = user
                )
                currentChats.add(0, newChatItem)
            }
        }

        _chats.value = currentChats.sortedByDescending { it.chat.lastMessageTimestamp }
    }

    private fun simulateResponse(fromUserId: String, chatId: String) {
        viewModelScope.launch {
            delay(2000) // Delay 2 seconds

            val responses = listOf(
                "That's interesting! 🤔",
                "I totally agree with you!",
                "Thanks for sharing that 😊",
                "Haha, that's funny! 😂",
                "Let me think about that...",
                "Absolutely! Great point",
                "I'll get back to you on that",
                "Sounds like a plan! 👍",
                "That makes sense",
                "Thanks for letting me know!"
            )

            val responseText = responses.random()
            val responseMessage = Message(
                id = "response_${System.currentTimeMillis()}",
                senderId = fromUserId,
                receiverId = currentUserId,
                text = responseText,
                timestamp = System.currentTimeMillis(),
                chatId = chatId
            )

            // Add response to messages
            val currentMessages = allMessages[chatId] ?: mutableListOf()
            currentMessages.add(responseMessage)
            allMessages[chatId] = currentMessages

            // Update UI if we're viewing this chat
            if (_messages.value.isNotEmpty() && _messages.value.first().chatId == chatId) {
                _messages.value = currentMessages.sortedBy { it.timestamp }
            }

            // Update chat list
            val user = _users.value.find { it.id == fromUserId }
            if (user != null) {
                updateChatListWithResponse(chatId, responseText, fromUserId)
            }

            Log.d("DummyViewModel", "Simulated response: $responseText")
        }
    }

    private fun updateChatListWithResponse(chatId: String, lastMessage: String, senderId: String) {
        val currentChats = _chats.value.toMutableList()
        val existingChatIndex = currentChats.indexOfFirst { it.chat.id == chatId }

        if (existingChatIndex != -1) {
            val existingChat = currentChats[existingChatIndex]
            val updatedChat = existingChat.copy(
                chat = existingChat.chat.copy(
                    lastMessage = lastMessage,
                    lastMessageTimestamp = System.currentTimeMillis(),
                    lastMessageSenderId = senderId
                )
            )
            currentChats[existingChatIndex] = updatedChat
            _chats.value = currentChats.sortedByDescending { it.chat.lastMessageTimestamp }
        }
    }

    fun getChatId(userId1: String, userId2: String): String {
        return if (userId1 < userId2) "${userId1}_${userId2}" else "${userId2}_${userId1}"
    }

    fun getCurrentUserId(): String = currentUserId
}