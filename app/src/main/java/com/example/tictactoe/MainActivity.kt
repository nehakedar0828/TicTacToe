package com.example.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppRoot() }
    }
}

@Composable
fun AppRoot() {
    var startGame by remember { mutableStateOf(false) }
    var playerX by remember { mutableStateOf("") }
    var playerO by remember { mutableStateOf("") }

    if (!startGame) {
        HomeScreen { x, o ->
            playerX = x
            playerO = o
            startGame = true
        }
    } else {
        GameScreen(playerX, playerO)
    }
}

@Composable
fun HomeScreen(onStart: (String, String) -> Unit) {

    var nameX by remember { mutableStateOf("") }
    var nameO by remember { mutableStateOf("") }
    var xError by remember { mutableStateOf(false) }
    var oError by remember { mutableStateOf(false) }


    val titleGradient = Brush.linearGradient(
        listOf(Color.Magenta, Color.Cyan, Color.Green)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F14))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "TIC TAC TOE",
            style = TextStyle(
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                brush = titleGradient
            )
        )

        Spacer(Modifier.height(40.dp))

        OutlinedTextField(
            value = nameX,
            onValueChange = {
                nameX = it
                xError = false
            },
            label = { Text("Player X Name") },
            isError = xError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.Cyan,
                unfocusedBorderColor = Color.Gray,
                errorBorderColor = Color.Red,
                focusedLabelColor = Color.Cyan,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = Color.Cyan
            )
        )

        if (xError) {
            Text("Required", color = Color.Red, fontSize = 12.sp)
        }



        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = nameO,
            onValueChange = {
                nameO = it
                oError = false
            },
            label = { Text("Player O Name") },
            isError = oError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.Magenta,
                unfocusedBorderColor = Color.Gray,
                errorBorderColor = Color.Red,
                focusedLabelColor = Color.Magenta,
                unfocusedLabelColor = Color.LightGray,
                cursorColor = Color.Magenta
            )
        )

        if (oError) {
            Text("Required", color = Color.Red, fontSize = 12.sp)
        }



        Spacer(Modifier.height(28.dp))

        Button(onClick = {

            xError = nameX.isBlank()
            oError = nameO.isBlank()

            if (!xError && !oError) {
                onStart(nameX.trim(), nameO.trim())
            }

        }) {
            Text("Start Game")
        }

    }
}

@Composable
fun GameScreen(playerX: String, playerO: String) {

    var board by remember { mutableStateOf(List(9) { "" }) }
    var isXTurn by remember { mutableStateOf(true) }
    var xScore by remember { mutableStateOf(0) }
    var oScore by remember { mutableStateOf(0) }
    var winner by remember { mutableStateOf("") }

    fun resetBoard() {
        board = List(9) { "" }
        winner = ""
        isXTurn = true
    }

    fun checkWinner(): String {
        val wins = listOf(
            listOf(0,1,2), listOf(3,4,5), listOf(6,7,8),
            listOf(0,3,6), listOf(1,4,7), listOf(2,5,8),
            listOf(0,4,8), listOf(2,4,6)
        )

        for (p in wins) {
            val (a,b,c) = p
            if (board[a].isNotEmpty() &&
                board[a] == board[b] &&
                board[b] == board[c]
            ) return board[a]//same non empty symbol
        }

        if (board.all { it.isNotEmpty() }) return "Draw"
        return ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F14))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))

        Text("Score", color = Color.White, fontSize = 22.sp)

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ScoreCard(playerX, xScore, listOf(Color.Magenta, Color.Cyan))
            ScoreCard(playerO, oScore, listOf(Color.Yellow, Color.Green))
        }

        Spacer(Modifier.height(20.dp))

        if (winner.isEmpty()) {
            Text(
                text = "Turn: ${if (isXTurn) playerX else playerO}",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        Column {
            for (r in 0..2) {
                Row {
                    for (c in 0..2) {
                        val i = r * 3 + c
                        GameCell(board[i]) {
                            if (board[i].isEmpty() && winner.isEmpty()) {
                                val new = board.toMutableList()
                                new[i] = if (isXTurn) "X" else "O"
                                board = new
                                isXTurn = !isXTurn

                                val res = checkWinner()
                                winner = res
                                if (res == "X") xScore++
                                if (res == "O") oScore++
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (winner.isNotEmpty()) {
            Text(
                if (winner == "Draw") "Draw Game"
                else "Winner: ${if (winner == "X") playerX else playerO}",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        Row {
            Button(onClick = { resetBoard() }) {
                Text("Next Round")
            }
            Spacer(Modifier.width(12.dp))
            Button(onClick = {
                xScore = 0
                oScore = 0
                resetBoard()
            }) {
                Text("Reset Score")
            }
        }
    }
}

@Composable
fun GameCell(value: String, onClick: () -> Unit) {

    val gradX = Brush.linearGradient(listOf(Color.Magenta, Color.Cyan))
    val gradO = Brush.linearGradient(listOf(Color.Yellow, Color.Green))

    Box(
        modifier = Modifier
            .size(100.dp)
            .padding(6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1C1C24))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (value.isNotEmpty()) {
            Text(
                value,
                style = TextStyle(
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    brush = if (value == "X") gradX else gradO
                )
            )
        }
    }
}

@Composable
fun ScoreCard(name: String, score: Int, colors: List<Color>) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors))
            .padding(16.dp)
            .width(140.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name, color = Color.Black, fontWeight = FontWeight.Bold)
            Text(
                score.toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
        }
    }
}
