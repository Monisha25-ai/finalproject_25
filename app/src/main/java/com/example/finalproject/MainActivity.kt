package com.example.finalproject

import android.annotation.SuppressLint
import android.media.MediaPlayer
import android.os.Bundle
import androidx.compose.material3.HorizontalDivider
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.finalproject.data.PoemRepository
import com.example.finalproject.ui.PoemCard
import com.example.finalproject.ui.PoemViewModel
import com.example.finalproject.ui.Screen
import com.example.finalproject.ui.theme.Cream
import com.example.finalproject.ui.theme.FinalProjectTheme
import com.example.finalproject.ui.theme.NotoSansKannada
import com.example.finalproject.ui.theme.Saffron
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val repository = PoemRepository(applicationContext)
        val viewModel = PoemViewModel(repository)
        
        enableEdgeToEdge()
        setContent {
            FinalProjectTheme {
                val navController = rememberNavController()
                val screens = listOf(Screen.Home, Screen.Listen, Screen.PoetsCorner)
                
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentDestination = navBackStackEntry?.destination
                            screens.forEach { screen ->
                                NavigationBarItem(
                                    icon = { Icon(screen.icon, contentDescription = null) },
                                    label = { Text(screen.title) },
                                    selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Saffron,
                                        selectedTextColor = Saffron,
                                        indicatorColor = Saffron.copy(alpha = 0.1f)
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(viewModel)
                        }
                        composable(Screen.Listen.route) {
                            ListenScreen(viewModel)
                        }
                        composable(Screen.PoetsCorner.route) {
                            PoetsCornerScreen()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: PoemViewModel) {
    // Observing state from ViewModel
    val poem by viewModel.poemOfTheDay.collectAsState()
    val explanation by viewModel.aiExplanation.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    val sheetState = rememberModalBottomSheetState()
    var showSheet by remember { mutableStateOf(false) }

    // Automatically show the bottom sheet when the AI returns an explanation
    LaunchedEffect(explanation) {
        if (explanation != null) {
            showSheet = true
        }
    }

    // Use a Box to layer the background, the content, and the loading overlays
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream) // NFR-03: Manuscript-inspired Cream background
    ) {
        // 1. DATA LAYER: Show Poem or Loading Spinner
        if (poem != null) {
            PoemCard(
                poem = poem!!,
                onWordClick = { word ->
                    viewModel.explainWord(word, poem!!)
                }
            )
        } else {
            // SC-05: Show responsive loader while JSON is parsing in background
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Saffron)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Fetching today's verse...", color = Color.Gray)
            }
        }

        // 2. AI OVERLAY: Show semi-transparent loading screen during Gemini analysis
        if (isAnalyzing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)), // Dim the background
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Saffron)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Gemini AI is analyzing...",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 3. BOTTOM SHEET: Display the AI explanation
        if (showSheet && explanation != null) {
            ModalBottomSheet(
                onDismissRequest = {
                    showSheet = false
                    viewModel.clearExplanation() // Clean up state on dismiss
                },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 8.dp, bottom = 48.dp)
                ) {
                    Text(
                        text = "AI Word Meaning",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Saffron,
                        fontWeight = FontWeight.Bold
                    )
                    // In the ModalBottomSheet Column
                    Text(
                        text = "AI Word Meaning",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Saffron,
                        fontWeight = FontWeight.Bold
                    )

// CHANGE THIS LINE:
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        thickness = 0.5.dp,
                        color = Color.LightGray // Or Saffron.copy(alpha = 0.3f) for a themed look
                    )

                    Text(
                        text = explanation!!,
                        // ... rest of the code
                    )
                    Text(
                        text = explanation!!,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 28.sp,
                        fontFamily = NotoSansKannada
                    )
                }
            }
        }
    }
}

@SuppressLint("LocalContextResourcesRead")
@Composable
fun ListenScreen(viewModel: PoemViewModel) {
    val poem by viewModel.poemOfTheDay.collectAsState()
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    // Inside ListenScreen Composable
    DisposableEffect(poem) {
        if (poem != null) {
            try {
                val assetFileDescriptor = context.assets.openFd("audio/${poem!!.audioPath}")
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(
                        assetFileDescriptor.fileDescriptor,
                        assetFileDescriptor.startOffset,
                        assetFileDescriptor.length
                    )
                    // CHANGE: Use prepareAsync() to avoid freezing the System UI
                    prepareAsync()

                    setOnPreparedListener {
                        // Audio is ready, but we don't start it until user clicks Play
                        android.util.Log.d("MediaPlayer", "Ready to play")
                    }

                    setOnCompletionListener {
                        isPlaying = false
                        progress = 0f
                    }
                }
                assetFileDescriptor.close()
            } catch (e: Exception) {
                android.util.Log.e("MediaPlayer", "Error loading audio", e)
            }
        }
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            mediaPlayer?.let { player ->
                if (player.duration > 0) {
                    progress = player.currentPosition.toFloat() / player.duration
                }
            }
            delay(500)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Listen & Learn",
            style = MaterialTheme.typography.headlineMedium,
            color = Saffron,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(32.dp))

        poem?.let { currentPoem ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = currentPoem.verse,
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 20.sp,
                            fontFamily = NotoSansKannada,
                            lineHeight = 32.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Slider(
                value = progress,
                onValueChange = { newProgress ->
                    progress = newProgress
                    mediaPlayer?.let { player ->
                        val seekTo = (newProgress * player.duration).toInt()
                        player.seekTo(seekTo)
                    }
                },
                colors = SliderDefaults.colors(
                    thumbColor = Saffron,
                    activeTrackColor = Saffron
                ),
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            IconButton(
                onClick = {
                    mediaPlayer?.let { player ->
                        if (player.isPlaying) player.pause() else player.start()
                        isPlaying = player.isPlaying
                    }
                },
                modifier = Modifier
                    .size(80.dp)
                    .background(Saffron, CircleShape)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Refresh else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.Black,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            Text(
                text = if (isPlaying) "Playing: ${currentPoem.title}" else "Tap to Play Recitation",
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.labelMedium
            )
        } ?: Text("Loading poem for playback...")
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun PoetsCornerScreen() {
    val poets = listOf(
        "Kuvempu", "D. R. Bendre", "Shivaram Karanth", "Masti Venkatesha Iyengar",
        "V. K. Gokak", "U. R. Ananthamurthy", "Girish Karnad", "Chandrashekhara Kambara"
    )
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Text(
                "Jnanpith Award Winners",
                style = MaterialTheme.typography.headlineSmall,
                color = Saffron,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp, start = 8.dp)
            )
        }
        items(poets) { poet ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = null,
                        tint = Saffron,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = poet, 
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = NotoSansKannada,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
