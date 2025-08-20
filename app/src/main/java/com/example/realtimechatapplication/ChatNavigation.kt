package com.example.realtimechatapplication.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.realtimechatapplication.ui.screen.ChatDetailScreen
import com.example.realtimechatapplication.ui.screen.ChatListScreen
import com.example.realtimechatapplication.viewmodel.ChatViewModel

@Composable
fun ChatNavigation(
    navController: NavHostController,
    viewModel: ChatViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = "chat_list"
    ) {
        composable("chat_list") {
            ChatListScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable("chat_detail/{userId}/{userName}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val userName = backStackEntry.arguments?.getString("userName") ?: ""

            ChatDetailScreen(
                navController = navController,
                viewModel = viewModel,
                otherUserId = userId,
                otherUserName = userName
            )
        }
    }
}