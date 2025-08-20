package com.example.realtimechatapplication.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.realtimechatapplication.data.model.ChatListItem
import com.example.realtimechatapplication.data.model.Message
import com.example.realtimechatapplication.data.model.User
import com.example.realtimechatapplication.data.service.FirebaseService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class ChatViewModel : ViewModel() {
    private val firebaseService = FirebaseService()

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

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    companion object {
        private const val TAG = "ChatViewModel"
    }

    init {
        Log.d(TAG, "ChatViewModel initialized")
        initializeData()
    }

    private fun initializeData() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting data initialization...")
                _isLoading.value = true
                _errorMessage.value = null

                Log.d(TAG, "Initializing user and creating dummy data (skipping Firebase connection test)...")
                firebaseService.initializeCurrentUser()
                Log.d(TAG, "Creating dummy users...")
                firebaseService.createDummyUsers()

                // Add small delay to ensure data is written
                delay(1000)

                Log.d(TAG, "Loading users and chats...")
                loadUsers()
                loadChats()

                // Set loading to false after a reasonable timeout
                delay(2000)
                _isLoading.value = false
                Log.d(TAG, "Data initialization completed")

            } catch (e: Exception) {
                Log.e(TAG, "Error during initialization", e)
                _errorMessage.value = "Initialization failed: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    private fun loadUsers() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting to load users...")
                firebaseService.getUsers().collect { userList ->
                    Log.d(TAG, "Received ${userList.size} users from Firebase")
                    _users.value = userList
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading users", e)
                _errorMessage.value = "Failed to load users: ${e.message}"
            }
        }
    }

    private fun loadChats() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting to load chats...")
                firebaseService.getChats().collect { chatList ->
                    Log.d(TAG, "Received ${chatList.size} chats from Firebase")
                    _chats.value = chatList
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading chats", e)
                _errorMessage.value = "Failed to load chats: ${e.message}"
            }
        }
    }

    fun loadMessages(chatId: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Loading messages for chatId: $chatId")
                firebaseService.getMessages(chatId).collect { messageList ->
                    Log.d(TAG, "Received ${messageList.size} messages for chat $chatId")
                    _messages.value = messageList
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading messages for chat $chatId", e)
                _errorMessage.value = "Failed to load messages: ${e.message}"
            }
        }
    }

    fun sendMessage(receiverId: String, text: String) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Attempting to send message to $receiverId")
                _isSending.value = true
                val success = firebaseService.sendMessage(receiverId, text.trim())

                if (success) {
                    Log.d(TAG, "Message sent successfully")
                } else {
                    Log.w(TAG, "Message sending failed")
                    _errorMessage.value = "Failed to send message"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending message", e)
                _errorMessage.value = "Error sending message: ${e.message}"
            } finally {
                _isSending.value = false
            }
        }
    }

    fun getChatId(userId1: String, userId2: String): String {
        return if (userId1 < userId2) "${userId1}_${userId2}" else "${userId2}_${userId1}"
    }

    fun getCurrentUserId(): String = firebaseService.getCurrentUserId()

    fun clearError() {
        _errorMessage.value = null
    }

    fun retryInitialization() {
        Log.d(TAG, "Retrying initialization...")
        initializeData()
    }
}