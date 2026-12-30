package com.alamnalkhas.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alamnalkhas.app.data.model.UserPrefs
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.screens.AuthScreen
import com.alamnalkhas.app.ui.screens.CallsScreen
import com.alamnalkhas.app.ui.screens.ChatRoomScreen
import com.alamnalkhas.app.ui.screens.ChatsScreen
import com.alamnalkhas.app.ui.screens.ContactsScreen
import com.alamnalkhas.app.ui.screens.CreateChannelScreen
import com.alamnalkhas.app.ui.screens.CreateGroupScreen
import com.alamnalkhas.app.ui.screens.NewChatScreen
import com.alamnalkhas.app.ui.screens.ProfileScreen
import com.alamnalkhas.app.ui.screens.SearchScreen
import com.alamnalkhas.app.ui.screens.SettingsScreen

@Composable
fun AppNavHost(
    container: AppContainer,
    prefs: UserPrefs
) {
    val navController = rememberNavController()
    val currentUser by container.authRepository.authStateFlow.collectAsState(
        initial = container.authRepository.currentUser
    )
    val startDestination = if (currentUser != null) Routes.CHATS else Routes.AUTH

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(220)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(220)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(220)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(220)
            )
        }
    ) {
        composable(Routes.AUTH) {
            AuthScreen(
                authRepository = container.authRepository,
                onAuthenticated = {
                    navController.navigate(Routes.CHATS) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.CHATS) {
            ChatsScreen(
                container = container,
                prefs = prefs,
                onOpenChat = { chatId -> navController.navigate(Routes.chatRoom(chatId)) },
                onNavigate = { route -> navController.navigate(route) },
                onSignedOut = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.CONTACTS) {
            ContactsScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenChat = { chatId -> navController.navigate(Routes.chatRoom(chatId)) },
                onOpenNewGroup = { navController.navigate(Routes.CREATE_GROUP) },
                onOpenNewChannel = { navController.navigate(Routes.CREATE_CHANNEL) }
            )
        }

        composable(Routes.CALLS) {
            CallsScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenProfile = { uid -> navController.navigate(Routes.profile(uid)) }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                container = container,
                prefs = prefs,
                onBack = { navController.popBackStack() },
                onOpenProfile = {
                    val uid = currentUser?.uid ?: return@SettingsScreen
                    navController.navigate(Routes.profile(uid))
                },
                onSignedOut = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.NEW_CHAT) {
            NewChatScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenChat = { chatId ->
                    navController.navigate(Routes.chatRoom(chatId)) {
                        popUpTo(Routes.NEW_CHAT) { inclusive = true }
                    }
                },
                onCreateGroup = { navController.navigate(Routes.CREATE_GROUP) },
                onCreateChannel = { navController.navigate(Routes.CREATE_CHANNEL) }
            )
        }

        composable(Routes.CREATE_GROUP) {
            CreateGroupScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onGroupCreated = { chatId ->
                    navController.navigate(Routes.chatRoom(chatId)) {
                        popUpTo(Routes.CHATS)
                    }
                }
            )
        }

        composable(Routes.CREATE_CHANNEL) {
            CreateChannelScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onChannelCreated = { chatId ->
                    navController.navigate(Routes.chatRoom(chatId)) {
                        popUpTo(Routes.CHATS)
                    }
                }
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenChat = { chatId -> navController.navigate(Routes.chatRoom(chatId)) }
            )
        }

        composable(
            route = Routes.CHAT_ROOM,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { entry ->
            val chatId = entry.arguments?.getString("chatId").orEmpty()
            ChatRoomScreen(
                chatId = chatId,
                container = container,
                prefs = prefs,
                onBack = { navController.popBackStack() },
                onOpenProfile = { uid -> navController.navigate(Routes.profile(uid)) }
            )
        }

        composable(
            route = Routes.PROFILE,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { entry ->
            val userId = entry.arguments?.getString("userId").orEmpty()
            ProfileScreen(
                userId = userId,
                container = container,
                onBack = { navController.popBackStack() },
                onOpenChat = { chatId -> navController.navigate(Routes.chatRoom(chatId)) }
            )
        }
    }
}
