package com.example.wackamole

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.random.Random
import androidx.core.content.edit
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "game") {
                    composable("game") { GameScreen(navController) }
                    composable("settings") { SettingsScreen(navController) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(navController: NavController) {
    var moleIndex by remember { mutableStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }

    var score by remember { mutableStateOf(0) }
    var highScore by remember { mutableStateOf(0) }

    var timeLeft by remember { mutableStateOf(30) }
    var showGameOver by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("wackamole_prefs", android.content.Context.MODE_PRIVATE)
    }

    // High Score
    LaunchedEffect(Unit) {
        highScore = prefs.getInt("HIGH_SCORE", 0)
    }

    // Timer
    LaunchedEffect(isRunning, timeLeft) {
        if (!isRunning) return@LaunchedEffect

        while (isRunning && timeLeft > 0) {
            kotlinx.coroutines.delay(1000L)
            timeLeft -= 1
        }

        // Time's Up
        if (timeLeft <= 0) {
            isRunning = false
            showGameOver = true

            // Update High Score
            if (score > highScore) {
                highScore = score
                prefs.edit { putInt("HIGH_SCORE", highScore) }
            }
        }
    }

    // Mole's Position
    LaunchedEffect(isRunning, timeLeft) {
        if (!isRunning) return@LaunchedEffect

        while (isRunning && timeLeft > 0) {
            val interval = Random.nextLong(700L, 1001L)
            kotlinx.coroutines.delay(interval)
            moleIndex = Random.nextInt(0, 9)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wack-a-Mole") },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Score: $score")
                Text("Time: $timeLeft")
            }
            Text(
                text = "High score: $highScore",
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Game
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items((0 until 9).toList()) { index ->
                    val isMole = index == moleIndex
                    Button(
                        onClick = {
                            if (isRunning && isMole) score += 1
                        },
                        modifier = Modifier
                            .aspectRatio(1f)
                    ) {
                        Text(if (isMole) "M" else "")
                    }
                }
            }

            // Start Button
            Button(
                onClick = {
                    score = 0
                    timeLeft = 30
                    moleIndex = Random.nextInt(0, 9)
                    showGameOver = false
                    isRunning = true
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (isRunning) "Restart" else "Start")            }

            if (showGameOver) {
                AlertDialog(
                    onDismissRequest = { },
                    title = { Text("Game Over") },
                    text = { Text("Final score: $score") },
                    confirmButton = {
                        TextButton(onClick = {
                            showGameOver = false
                        }) { Text("OK") }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Settings")
        }
    }
}