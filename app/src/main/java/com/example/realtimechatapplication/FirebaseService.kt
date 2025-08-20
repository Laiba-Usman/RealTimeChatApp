package com.example.realtimechatapplication.data.service

import android.util.Log
import com.example.realtimechatapplication.data.model.*
import com.google.firebase.database.*
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FirebaseService {
    private val database = FirebaseDatabase.getInstance()
    private val usersRef = database.getReference("users")
    private val chatsRef = database.getReference("chats")
    private val messagesRef = database.getReference("messages")

    private val currentUserId = "user1" // In real app, get from authentication

    // Simulate network delay for fake responses
    private val fakeResponseDelayMs = 3200L // This is 3.2 seconds

    companion object {
        private const val TAG = "FirebaseService"
    }

    // Toggle to serve dummy data instead of Firebase
    private val useFakeData = true

    // In-memory state for fake data mode
    private val usersState = MutableStateFlow<List<User>>(emptyList())
    private val chatItemsState = MutableStateFlow<List<ChatListItem>>(emptyList())
    private val messagesStateByChatId = mutableMapOf<String, MutableStateFlow<List<Message>>>()

    // Coroutine scope for scheduling fake replies
    private val fakeScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // Scripted replies used in fake mode
    private val baseReplies: List<Pair<String, (String) -> String>> = listOf(
        "hello" to { _: String -> "Hi there!" },
        "hey" to { _: String -> "Hey!" },
        "how are you" to { _: String -> "I'm good, thanks! How about you?" },
        "what's up" to { _: String -> "All good here. What's up with you?" },
        "who are you" to { name: String -> "I'm $name." },
        "help" to { _: String -> "Sure, what do you need help with?" },
        "assalam o alaikum" to { _: String -> "W. Salam" },
        "kaise ho" to { _: String -> "Main Theek, Howr'e U" },
        "main bhi theek. kia karna aj?" to { _: String -> "Kuch khas ni" },
        "can you do all my 5th sem assignments?" to { _: String -> "Just say it 🙂" },
        "sachi?" to { _: String -> "Yeah, assignment bhi or saray quiz bhi" },
        "thank you" to { _: String -> "Np😊✨" },
        "sai hai" to { _: String -> "Theek, Ba-Bye (I'm born ready🐥)" },
        "bye" to { _: String -> "Bye!" }
    )

    private fun chooseAutoReplyText(otherName: String, incomingText: String): String {
        val normalized = incomingText.trim().lowercase()
        baseReplies.firstOrNull { (key, _) -> normalized.contains(key) }?.let { (_, responder) ->
            return responder(otherName)
        }
        return "Got it!"
    }

    suspend fun initializeCurrentUser() {
        if (useFakeData) {
            val user = User(
                id = currentUserId,
                name = "You",
                email = "you@example.com",
                isOnline = true,
                lastSeen = System.currentTimeMillis()
            )
            val others = usersState.value.filter { it.id != currentUserId }
            usersState.value = listOf(user) + others
            return
        }
        try {
            Log.d(TAG, "Initializing current user...")
            val user = User(
                id = currentUserId,
                name = "You",
                email = "you@example.com",
                isOnline = true,
                lastSeen = System.currentTimeMillis()
            )
            usersRef.child(currentUserId).setValue(user).await()
            Log.d(TAG, "Current user initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing current user", e)
            throw e
        }
    }

    suspend fun createDummyUsers() {
        if (useFakeData) {
            val users = listOf(
                User(id = "user2", name = "Test User", email = "alice@example.com", isOnline = true, lastSeen = System.currentTimeMillis()),
                User(id = "user3", name = "Abdullah", email = "Abdullah@example.com", isOnline = false, lastSeen = System.currentTimeMillis() - 3600000),
                User(id = "user4", name = "Waris", email = "Waris@example.com", isOnline = true, lastSeen = System.currentTimeMillis())
            )
            val me = usersState.value.find { it.id == currentUserId } ?: User(
                id = currentUserId,
                name = "You",
                email = "you@example.com",
                isOnline = true,
                lastSeen = System.currentTimeMillis()
            )
            usersState.value = listOf(me) + users

            val now = System.currentTimeMillis()
            val chatWithAlice = getChatId(currentUserId, "user2")
            val chatWithBob = getChatId(currentUserId, "user3")
            val chatWithEmma = getChatId(currentUserId, "user4")

            messagesStateByChatId[chatWithAlice] = MutableStateFlow(
                listOf(
                    Message(id = "m1", senderId = "user2", receiverId = currentUserId, text = "Hey there!", timestamp = now - 600000, chatId = chatWithAlice),
                    Message(id = "m2", senderId = currentUserId, receiverId = "user2", text = "Hi Alice!", timestamp = now - 550000, chatId = chatWithAlice)
                )
            )
            messagesStateByChatId[chatWithBob] = MutableStateFlow(
                listOf(
                    Message(id = "m3", senderId = "user3", receiverId = currentUserId, text = "Kia karna hai phir?", timestamp = now - 400000, chatId = chatWithBob)
                )
            )
            messagesStateByChatId[chatWithEmma] = MutableStateFlow(emptyList())

            fun lastOf(chatId: String): Pair<String, Long> {
                val list = messagesStateByChatId[chatId]?.value.orEmpty()
                return if (list.isEmpty()) "" to 0L else list.last().text to list.last().timestamp
            }
            val (aliceLast, aliceTime) = lastOf(chatWithAlice)
            val (bobLast, bobTime) = lastOf(chatWithBob)
            val (emmaLast, emmaTime) = lastOf(chatWithEmma)

            val chats = listOf(
                Chat(id = chatWithAlice, participants = listOf(currentUserId, "user2"), lastMessage = aliceLast, lastMessageTimestamp = aliceTime, lastMessageSenderId = if (aliceTime == 0L) "" else messagesStateByChatId[chatWithAlice]!!.value.last().senderId),
                Chat(id = chatWithBob, participants = listOf(currentUserId, "user3"), lastMessage = bobLast, lastMessageTimestamp = bobTime, lastMessageSenderId = if (bobTime == 0L) "" else messagesStateByChatId[chatWithBob]!!.value.last().senderId),
                Chat(id = chatWithEmma, participants = listOf(currentUserId, "user4"), lastMessage = emmaLast, lastMessageTimestamp = emmaTime, lastMessageSenderId = if (emmaTime == 0L) "" else messagesStateByChatId[chatWithEmma]!!.value.last().senderId)
            )

            val usersById = usersState.value.associateBy { it.id }
            chatItemsState.value = chats.mapNotNull { chat ->
                val otherId = chat.participants.firstOrNull { it != currentUserId }
                val other = otherId?.let { usersById[it] }
                other?.let { ChatListItem(chat, it) }
            }.sortedByDescending { it.chat.lastMessageTimestamp }
            return
        }
        try {
            Log.d(TAG, "Creating dummy users...")
            val users = listOf(
                User(
                    id = "user2",
                    name = "Test User",
                    email = "testuser@example.com",
                    isOnline = true,
                    lastSeen = System.currentTimeMillis()
                ),
                User(
                    id = "user3",
                    name = "Abdullah",
                    email = "abdullah@example.com",
                    isOnline = false,
                    lastSeen = System.currentTimeMillis() - 3600000
                ),
                User(
                    id = "user4",
                    name = "Waris",
                    email = "Waris@example.com",
                    isOnline = true,
                    lastSeen = System.currentTimeMillis()
                )
            )

            users.forEach { user ->
                usersRef.child(user.id).setValue(user).await()
                Log.d(TAG, "Created user: ${user.name}")
            }
            Log.d(TAG, "All dummy users created successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error creating dummy users", e)
            throw e
        }
    }

    fun getUsers(): Flow<List<User>> = if (useFakeData) {
        usersState.asStateFlow()
    } else callbackFlow {
        Log.d(TAG, "Setting up users listener...")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    Log.d(TAG, "Users data changed. Children count: ${snapshot.childrenCount}")
                    val users = snapshot.children.mapNotNull {
                        val user = it.getValue(User::class.java)
                        Log.d(TAG, "Parsed user: ${user?.name}")
                        user
                    }.filter { it.id != currentUserId }
                    Log.d(TAG, "Sending ${users.size} users to UI")
                    trySend(users)
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing users data", e)
                    trySend(emptyList())
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Users listener cancelled", error.toException())
                close(error.toException())
            }
        }
        usersRef.addValueEventListener(listener)
        awaitClose {
            Log.d(TAG, "Removing users listener")
            usersRef.removeEventListener(listener)
        }
    }

    fun getChats(): Flow<List<ChatListItem>> = if (useFakeData) {
        chatItemsState.asStateFlow()
    } else callbackFlow {
        Log.d(TAG, "Setting up chats listener...")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    Log.d(TAG, "Chats data changed. Children count: ${snapshot.childrenCount}")
                    val chatItems = mutableListOf<ChatListItem>()
                    if (snapshot.childrenCount == 0L) {
                        Log.d(TAG, "No chats found, sending empty list")
                        trySend(emptyList())
                        return
                    }
                    var processedChats = 0
                    val totalChats = snapshot.childrenCount.toInt()
                    snapshot.children.forEach { chatSnapshot ->
                        val chat = chatSnapshot.getValue(Chat::class.java)
                        chat?.let {
                            val otherUserId = it.participants.find { id -> id != currentUserId }
                            otherUserId?.let { userId ->
                                usersRef.child(userId).get().addOnSuccessListener { userSnapshot ->
                                    val user = userSnapshot.getValue(User::class.java)
                                    user?.let { u ->
                                        chatItems.add(ChatListItem(it, u))
                                        processedChats++
                                        if (processedChats == totalChats) {
                                            Log.d(TAG, "Sending ${chatItems.size} chat items to UI")
                                            trySend(chatItems.sortedByDescending { item ->
                                                item.chat.lastMessageTimestamp
                                            })
                                        }
                                    }
                                }.addOnFailureListener { e ->
                                    Log.e(TAG, "Error fetching user data for chat", e)
                                    processedChats++
                                    if (processedChats == totalChats) {
                                        trySend(chatItems.sortedByDescending { item ->
                                            item.chat.lastMessageTimestamp
                                        })
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing chats data", e)
                    trySend(emptyList())
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Chats listener cancelled", error.toException())
                close(error.toException())
            }
        }
        chatsRef.addValueEventListener(listener)
        awaitClose {
            Log.d(TAG, "Removing chats listener")
            chatsRef.removeEventListener(listener)
        }
    }

    fun getMessages(chatId: String): Flow<List<Message>> = if (useFakeData) {
        messagesStateByChatId.getOrPut(chatId) { MutableStateFlow(emptyList()) }.asStateFlow()
    } else callbackFlow {
        Log.d(TAG, "Setting up messages listener for chatId: $chatId")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    Log.d(TAG, "Messages data changed for chat $chatId. Count: ${snapshot.childrenCount}")
                    val messages = snapshot.children.mapNotNull {
                        it.getValue(Message::class.java)
                    }.sortedBy { it.timestamp }
                    Log.d(TAG, "Sending ${messages.size} messages to UI")
                    trySend(messages)
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing messages data", e)
                    trySend(emptyList())
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Messages listener cancelled for chat $chatId", error.toException())
                close(error.toException())
            }
        }
        messagesRef.child(chatId).addValueEventListener(listener)
        awaitClose {
            Log.d(TAG, "Removing messages listener for chat $chatId")
            messagesRef.child(chatId).removeEventListener(listener)
        }
    }

    suspend fun sendMessage(receiverId: String, text: String): Boolean {
        if (useFakeData) {
            val chatId = getChatId(currentUserId, receiverId)
            val flow = messagesStateByChatId.getOrPut(chatId) { MutableStateFlow(emptyList()) }
            val newMessage = Message(
                id = "m_" + System.currentTimeMillis(),
                senderId = currentUserId,
                receiverId = receiverId,
                text = text,
                timestamp = System.currentTimeMillis(),
                chatId = chatId
            )
            val updated = flow.value + newMessage
            flow.value = updated.sortedBy { it.timestamp }

            val usersById = usersState.value.associateBy { it.id }
            val other = usersById[receiverId] ?: return true
            val chat = Chat(
                id = chatId,
                participants = listOf(currentUserId, receiverId),
                lastMessage = newMessage.text,
                lastMessageTimestamp = newMessage.timestamp,
                lastMessageSenderId = newMessage.senderId
            )
            val existing = chatItemsState.value.toMutableList()
            val idx = existing.indexOfFirst { it.chat.id == chatId }
            val item = ChatListItem(chat, other)
            if (idx >= 0) existing[idx] = item else existing.add(item)
            chatItemsState.value = existing.sortedByDescending { it.chat.lastMessageTimestamp }

            // Schedule a scripted auto-reply from the other user
            scheduleAutoReply(receiverId = receiverId, incomingText = text)
            return true
        }
        return try {
            Log.d(TAG, "Sending message to $receiverId: $text")
            val chatId = getChatId(currentUserId, receiverId)
            val messageId = messagesRef.child(chatId).push().key ?: return false
            val message = Message(
                id = messageId,
                senderId = currentUserId,
                receiverId = receiverId,
                text = text,
                timestamp = System.currentTimeMillis(),
                chatId = chatId
            )
            messagesRef.child(chatId).child(messageId).setValue(message).await()
            val chat = Chat(
                id = chatId,
                participants = listOf(currentUserId, receiverId),
                lastMessage = text,
                lastMessageTimestamp = message.timestamp,
                lastMessageSenderId = currentUserId
            )
            chatsRef.child(chatId).setValue(chat).await()
            Log.d(TAG, "Message sent successfully")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error sending message", e)
            false
        }
    }

    private fun scheduleAutoReply(receiverId: String, incomingText: String) {
        val usersById = usersState.value.associateBy { it.id }
        val other = usersById[receiverId]
        val otherName = other?.name ?: "Friend"
        val replyText = chooseAutoReplyText(otherName, incomingText)
        val chatId = getChatId(currentUserId, receiverId)
        val flow = messagesStateByChatId.getOrPut(chatId) { MutableStateFlow(emptyList()) }

        fakeScope.launch {
            delay(fakeResponseDelayMs)
            val reply = Message(
                id = "m_" + System.currentTimeMillis(),
                senderId = receiverId,
                receiverId = currentUserId,
                text = replyText,
                timestamp = System.currentTimeMillis(),
                chatId = chatId
            )
            val updated = flow.value + reply
            flow.value = updated.sortedBy { it.timestamp }

            val chat = Chat(
                id = chatId,
                participants = listOf(currentUserId, receiverId),
                lastMessage = reply.text,
                lastMessageTimestamp = reply.timestamp,
                lastMessageSenderId = reply.senderId
            )
            val existing = chatItemsState.value.toMutableList()
            val idx = existing.indexOfFirst { it.chat.id == chatId }
            val item = ChatListItem(chat, other ?: User(id = receiverId, name = otherName))
            if (idx >= 0) existing[idx] = item else existing.add(item)
            chatItemsState.value = existing.sortedByDescending { it.chat.lastMessageTimestamp }
        }
    }

    private fun getChatId(userId1: String, userId2: String): String {
        return if (userId1 < userId2) "${userId1}_${userId2}" else "${userId2}_${userId1}"
    }

    fun getCurrentUserId(): String = currentUserId

    // Add method to test Firebase connection
    suspend fun testFirebaseConnection(): Boolean {
        return try {
            Log.d(TAG, "Testing Firebase connection...")
            val testRef = database.getReference("test")
            testRef.setValue("connection_test").await()
            testRef.removeValue().await()
            Log.d(TAG, "Firebase connection test successful")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firebase connection test failed", e)
            false
        }
    }
}