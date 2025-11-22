package com.indialone.mediaplayer.common

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.indialone.mediaplayer.common.models.Screen
import com.indialone.mediaplayer.common.utils.AppConstants
import com.indialone.mediaplayer.common.utils.PermissionUtils.getRequiredPermissions
import com.indialone.mediaplayer.medialist.screens.AudioScreen
import com.indialone.mediaplayer.medialist.screens.VideoScreen
import com.indialone.mediaplayer.medialist.viewmodels.MediaLibraryViewModel
import com.indialone.mediaplayer.mediaplayer.MediaPlayerScreen
import com.indialone.mediaplayer.mediaplayer.VideoPlayerScreen
import com.indialone.mediaplayer.playlist.screens.CreatePlaylistScreen
import com.indialone.mediaplayer.playlist.screens.PlaylistDetailsScreen
import com.indialone.mediaplayer.playlist.screens.PlaylistScreen
import com.indialone.mediaplayer.ui.theme.MediaPlayerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediaPlayerTheme {
                PermissionWrapper(Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun PermissionWrapper(fillMaxSize: Modifier) {
    val context = LocalContext.current
    // This state will hold whether the permissions are granted
    var hasPermissions by remember {
        mutableStateOf(
            getRequiredPermissions().all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissionsMap ->
            hasPermissions = permissionsMap.values.all { it }
        }
    )

    LaunchedEffect(Unit) {
        if (!hasPermissions) {
            launcher.launch(getRequiredPermissions())
        }
    }

    if (hasPermissions) {
        MediaLibraryApp(modifier = fillMaxSize)
    } else {
        PermissionRequestScreen() {
            launcher.launch(getRequiredPermissions())
        }
    }
}

@Composable
fun MediaLibraryApp(modifier: Modifier) {
    val viewModel: MediaLibraryViewModel = viewModel()
    val context = LocalContext.current
    viewModel.fetchAllMediaItemsFromLocal(context.contentResolver, true)
    viewModel.fetchAllMediaItemsFromLocal(context.contentResolver)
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
            bottomBarVisibility = bottomBarVisibility,
            viewModel
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier,
    bottomBarVisibility: MutableState<Boolean>,
    viewModel: MediaLibraryViewModel = viewModel()
) {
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
            PlaylistScreen(navController)
        }
        composable(
            Screen.PlaylistDetails.route,
            arguments = listOf(navArgument(AppConstants.ARG_PLAYLIST_ID) { type = NavType.LongType })
        ) {
            bottomBarVisibility.value = false
            PlaylistDetailsScreen(
                navController = navController,
                viewModel = viewModel
            )
        }
        composable(Screen.CreatePlaylist.route) {
            bottomBarVisibility.value = false
            CreatePlaylistScreen(navController, viewModel)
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

@Composable
fun PermissionRequestScreen(onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "This app needs media permissions to access your videos, photos, and audio. Please grant the required permissions to continue.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRequest) {
            Text(text = "Grant Permissions")
        }
    }
}