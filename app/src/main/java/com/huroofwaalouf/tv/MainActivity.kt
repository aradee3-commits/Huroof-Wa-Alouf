package com.huroofwaalouf.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Navy = Color(0xFF101B35)
private val Green = Color(0xFF159447)
private val Red = Color(0xFFD83A42)
private val letters = listOf("ا","ب","ت","ث","ج","ح","خ","د","ذ","ر","ز","س","ش","ص","ض","ط","ظ","ع","غ","ف","ق","ك","ل","م","ن","هـ","و","ي")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameScreen() }
    }
}

private data class Tile(val letter: String, val owner: Int = 0)

private val HexShape = GenericShape { size, _ ->
    moveTo(size.width * .25f, 0f)
    lineTo(size.width * .75f, 0f)
    lineTo(size.width, size.height * .5f)
    lineTo(size.width * .75f, size.height)
    lineTo(size.width * .25f, size.height)
    lineTo(0f, size.height * .5f)
    close()
}

@Composable
private fun GameScreen() {
    var tiles by remember { mutableStateOf(newTiles()) }
    var selected by remember { mutableIntStateOf(-1) }
    var dialog by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf<Pair<Int, Int>>()) }
    var winner by remember { mutableIntStateOf(0) }
    var focusIndex by remember { mutableIntStateOf(0) }

    fun award(team: Int) {
        if (selected >= 0 && tiles[selected].owner == 0 && winner == 0) {
            val old = tiles[selected].owner
            tiles = tiles.toMutableList().also { it[selected] = it[selected].copy(owner = team) }
            history = history + (selected to old)
            winner = findWinner(tiles)
        }
        dialog = false
        selected = -1
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Navy).padding(horizontal = 28.dp, vertical = 16.dp)) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TeamLabel("الفريق الأخضر", Green)
                    Text("حُرُوف وأُلُوف", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    TeamLabel("الفريق الأحمر", Red)
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((-5).dp)) {
                        for (r in 0 until 7) {
                            Row(
                                modifier = Modifier.offset(x = if (r % 2 == 0) 0.dp else 25.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                for (c in 0 until 7) {
                                    val index = r * 7 + c
                                    val tile = tiles[index]
                                    HexTile(
                                        letter = tile.letter,
                                        owner = tile.owner,
                                        selected = selected == index,
                                        focused = focusIndex == index,
                                        onFocus = { focusIndex = index },
                                        onClick = {
                                            if (tile.owner == 0 && winner == 0) {
                                                selected = index
                                                dialog = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = {
                        if (history.isNotEmpty()) {
                            val last = history.last()
                            tiles = tiles.toMutableList().also { it[last.first] = it[last.first].copy(owner = last.second) }
                            history = history.dropLast(1)
                            winner = findWinner(tiles)
                        }
                    }, border = BorderStroke(1.dp, Color.LightGray)) { Text("تراجع", color = Color.White, fontSize = 18.sp) }
                    Button(onClick = {
                        tiles = newTiles()
                        selected = -1
                        history = emptyList()
                        winner = 0
                        focusIndex = 0
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF315078))) {
                        Text("جولة جديدة", fontSize = 18.sp)
                    }
                    if (winner != 0) {
                        Text(if (winner == 1) "الفريق الأخضر فاز!" else "الفريق الأحمر فاز!", color = if (winner == 1) Color(0xFF63E69A) else Color(0xFFFF777D), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text("اختر حرفاً باستخدام الأسهم ثم OK", color = Color(0xFFD6DEEF), fontSize = 16.sp)
                    }
                }
            }
        }

        if (dialog) {
            AlertDialog(
                onDismissRequest = { dialog = false; selected = -1 },
                containerColor = Color(0xFF1D2B49),
                title = { Text("من حصل على الحرف؟", color = Color.White, fontSize = 23.sp) },
                text = { Text("الحرف: " + (tiles.getOrNull(selected)?.letter ?: ""), color = Color.White, fontSize = 30.sp) },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { award(1) }, colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("الأخضر") }
                        Button(onClick = { award(2) }, colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("الأحمر") }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { dialog = false; selected = -1 }) { Text("إلغاء", color = Color.White) }
                }
            )
        }
    }
}

@Composable
private fun TeamLabel(text: String, color: Color) {
    Surface(color = color, shape = RoundedCornerShape(18.dp)) {
        Text(text, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HexTile(
    letter: String,
    owner: Int,
    selected: Boolean,
    focused: Boolean,
    onFocus: () -> Unit,
    onClick: () -> Unit
) {
    val bg = when (owner) { 1 -> Green; 2 -> Red; else -> Color(0xFFF4F5F8) }
    val border = if (focused || selected) Color(0xFFFFD54F) else Color(0xFFB9C4D8)
    Box(
        Modifier.size(width = 49.dp, height = 54.dp)
            .clip(HexShape)
            .background(bg)
            .onFocusChanged { if (it.isFocused) onFocus() }
            .focusable()
            .onKeyEvent {
                if (it.type == KeyEventType.KeyUp && (it.key == Key.Enter || it.key == Key.DirectionCenter || it.key == Key.NumPadEnter)) {
                    onClick(); true
                } else false
            }
            .padding(2.dp)
            .clip(HexShape)
            .background(if (focused || selected) border else bg)
            .padding(2.dp)
            .clip(HexShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, color = if (owner == 0) Color(0xFF17233B) else Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    }
}

private fun newTiles(): List<Tile> {
    val shuffled = letters.shuffled(Random(System.nanoTime()))
    return List(49) { Tile(shuffled[it % shuffled.size]) }
}

private fun findWinner(tiles: List<Tile>): Int {
    fun connected(team: Int, starts: List<Int>, isGoal: (Int) -> Boolean): Boolean {
        val seen = BooleanArray(49)
        val queue = ArrayDeque<Int>()
        starts.filter { tiles[it].owner == team }.forEach { seen[it] = true; queue.add(it) }
        while (queue.isNotEmpty()) {
            val i = queue.removeFirst()
            if (isGoal(i)) return true
            val r = i / 7
            val c = i % 7
            val neighbors = if (r % 2 == 0) {
                listOf(r to c-1, r to c+1, r-1 to c-1, r-1 to c, r+1 to c-1, r+1 to c)
            } else {
                listOf(r to c-1, r to c+1, r-1 to c, r-1 to c+1, r+1 to c, r+1 to c+1)
            }
            neighbors.forEach { (nr, nc) ->
                if (nr in 0..6 && nc in 0..6) {
                    val n = nr * 7 + nc
                    if (!seen[n] && tiles[n].owner == team) { seen[n] = true; queue.add(n) }
                }
            }
        }
        return false
    }
    if (connected(1, (0..6).toList()) { it / 7 == 6 }) return 1
    if (connected(2, (0..6).map { it * 7 + 6 }) { it % 7 == 0 }) return 2
    return 0
}
