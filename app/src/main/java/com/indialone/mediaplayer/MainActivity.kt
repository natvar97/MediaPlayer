package com.indialone.mediaplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.indialone.mediaplayer.models.common.Screen
import com.indialone.mediaplayer.screens.AudioScreen
import com.indialone.mediaplayer.screens.PlaylistScreen
import com.indialone.mediaplayer.screens.MediaPlayerScreen
import com.indialone.mediaplayer.screens.VideoPlayerScreen
import com.indialone.mediaplayer.screens.VideoScreen
import com.indialone.mediaplayer.ui.theme.MediaPlayerTheme
import com.indialone.mediaplayer.viewmodels.MediaLibraryViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediaPlayerTheme {
                MediaLibraryApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun MediaLibraryApp(modifier: Modifier) {
    val bottomBarVisibility = remember { mutableStateOf(true) }
    val navController = rememberNavController()
    val navItems = listOf(
        Screen.Videos,
        Screen.Audio,
        Screen.Playlists
    )
    Scaffold(
        modifier = modifier,
        bottomBar = {
            AnimatedVisibility(visible = bottomBarVisibility.value) {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    navItems.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(20.dp),
                                    painter = painterResource(screen.icon),
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(text = screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            bottomBarVisibility = bottomBarVisibility
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier,
    bottomBarVisibility: MutableState<Boolean>
) {
    val viewModel: MediaLibraryViewModel = viewModel()
    val context = LocalContext.current
    viewModel.fetchAllMediaItemsFromLocal(context.contentResolver, true)
    viewModel.fetchAllMediaItemsFromLocal(context.contentResolver)
    NavHost(
        navController = navController,
        startDestination = Screen.Videos.route,
        modifier = modifier
    ) {
        composable(Screen.Videos.route) {
            bottomBarVisibility.value = true
            VideoScreen(viewModel, navController)
        }
        composable(Screen.Audio.route) {
            bottomBarVisibility.value = true
            AudioScreen(viewModel, navController)
        }
        composable(Screen.Playlists.route) {
            bottomBarVisibility.value = true
            PlaylistScreen(viewModel)
        }
        composable(Screen.MediaPlayer.route) {
            bottomBarVisibility.value = false
            if (viewModel.isVideo)
                VideoPlayerScreen(viewModel)
            else
                MediaPlayerScreen(viewModel)
        }
    }
}