package com.example.aiassitantcomposeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EmojiDodgeGame() }
    }
}

enum class Screen {
    HOME, GAME, GAME_OVER
}

data class Obstacle(
    var x: Float,
    var y: Float
)

@Composable
fun EmojiDodgeGame() {

    var screen by remember { mutableStateOf(Screen.HOME) }
    var score by remember { mutableStateOf(0) }

    when (screen) {

        Screen.HOME -> HomeScreen {
            score = 0
            screen = Screen.GAME
        }

        Screen.GAME -> GameScreen {
            score = it
            screen = Screen.GAME_OVER
        }

        Screen.GAME_OVER -> GameOverScreen(score) {
            screen = Screen.GAME
        }
    }
}

@Composable
fun HomeScreen(start: () -> Unit) {

    Box(
        Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Text("Emoji Dodge", color = Color.White, fontSize = 36.sp)

            Spacer(Modifier.height(20.dp))

            Button(onClick = start) {
                Text("Start Game")
            }
        }
    }
}

@Composable
fun GameScreen(onGameOver: (Int) -> Unit) {

    val obstacles = remember { mutableListOf<Obstacle>() }

    var score by remember { mutableStateOf(0) }

    var width by remember { mutableStateOf(0f) }
    var height by remember { mutableStateOf(0f) }

    var playerX by remember { mutableStateOf(0f) }

    val playerSize = 120f
    val obstacleSize = 70f

    var speed by remember { mutableStateOf(10f) }

    LaunchedEffect(Unit) {

        var spawnTimer = 0L

        while (isActive) {

            delay(16)

            spawnTimer++

            if (spawnTimer % 40L == 0L && width > 0) {

                obstacles.add(
                    Obstacle(
                        x = Random.nextFloat() * (width - obstacleSize),
                        y = -obstacleSize
                    )
                )
            }

            val iterator = obstacles.iterator()

            val playerY = height - playerSize - 40

            while (iterator.hasNext()) {

                val o = iterator.next()

                o.y += speed

                val hitX =
                    o.x < playerX + playerSize &&
                            o.x + obstacleSize > playerX

                val hitY =
                    o.y < playerY + playerSize &&
                            o.y + obstacleSize > playerY

                if (hitX && hitY) {
                    onGameOver(score)
                }

                if (o.y > height) {
                    iterator.remove()
                    score++
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged {

                width = it.width.toFloat()
                height = it.height.toFloat()

                playerX = width / 2 - playerSize / 2
            }
            .pointerInput(Unit) {

                detectDragGestures { _, drag ->
                    playerX += drag.x
                    playerX = playerX.coerceIn(0f, width - playerSize)
                }
            }
    ) {

        Canvas(Modifier.fillMaxSize()) {

            obstacles.forEach {

                drawCircle(
                    color = Color.Red,
                    radius = obstacleSize,
                    center = Offset(it.x, it.y)
                )
            }

            drawCircle(
                color = Color.Green,
                radius = playerSize / 2,
                center = Offset(playerX + playerSize / 2, height - playerSize)
            )
        }

        Text(
            "Score: $score",
            color = Color.White,
            fontSize = 20.sp,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun GameOverScreen(score: Int, restart: () -> Unit) {

    Box(
        Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Text("Game Over", color = Color.Red, fontSize = 40.sp)

            Spacer(Modifier.height(20.dp))

            Text("Score: $score", color = Color.White, fontSize = 24.sp)

            Spacer(Modifier.height(20.dp))

            Button(onClick = restart) {
                Text("Play Again")
            }
        }
    }
}