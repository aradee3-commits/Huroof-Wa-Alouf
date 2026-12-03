package com.huroofwaalouf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101A35)
private val Green = Color(0xFF159447)
private val Red = Color(0xFFD93636)
private val Letters = listOf("أ","ب","ت","ث","ج","ح","خ","د","ذ","ر","ز","س","ش","ص","ض","ط","ظ","ع","غ","ف","ق","ك","ل","م","ن")

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { GameScreen() } }
}

@Composable
fun GameScreen() {
 var letters by remember { mutableStateOf(Letters.shuffled()) }
 var colors by remember { mutableStateOf(List(25) { Color.White }) }
 var selected by remember { mutableIntStateOf(0) }
 var dialog by remember { mutableStateOf(false) }
 var winner by remember { mutableStateOf("") }
 var history by remember { mutableStateOf(listOf<Pair<Int, Color>>()) }

 fun paint(team: Color) {
  if (colors[selected] == Color.White) {
   history = history + (selected to colors[selected])
   colors = colors.toMutableList().also { it[selected] = team }
   if (hasPath(colors, team)) winner = if (team == Green) "الفريق الأخضر" else "الفريق الأحمر"
  }
  dialog = false
 }

 MaterialTheme {
  Column(Modifier.fillMaxSize().background(Navy).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
   Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text("الفريق الأخضر ↓", color = Green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text("حروف وألوف", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
    Text("الفريق الأحمر →", color = Red, fontSize = 22.sp, fontWeight = FontWeight.Bold)
   }
   Spacer(Modifier.height(12.dp))
   Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((-8).dp)) {
    repeat(5) { r ->
     Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.offset(x = (if (r % 2 == 1) 24 else 0).dp)) {
      repeat(5) { c ->
       val i = r * 5 + c
       val shape = GenericShape { s, _ ->
        moveTo(s.width*.25f,0f); lineTo(s.width*.75f,0f); lineTo(s.width,s.height*.5f)
        lineTo(s.width*.75f,s.height); lineTo(s.width*.25f,s.height); lineTo(0f,s.height*.5f); close()
       }
       val fr = remember(i) { FocusRequester() }
       Box(Modifier.size(74.dp,68.dp).background(colors[i],shape)
        .border(if (selected==i) 4.dp else 1.dp,if(selected==i) Color.Yellow else Color(0xFF91A0B8),shape)
        .onKeyEvent { e ->
         if(e.type!=KeyEventType.KeyDown) false else when(e.key) {
          Key.DirectionRight -> { selected=(selected+1).coerceAtMost(24); true }
          Key.DirectionLeft -> { selected=(selected-1).coerceAtLeast(0); true }
          Key.DirectionDown -> { selected=(selected+5).coerceAtMost(24); true }
          Key.DirectionUp -> { selected=(selected-5).coerceAtLeast(0); true }
          Key.Enter,Key.NumPadEnter,Key.DirectionCenter -> { if(colors[selected]==Color.White) dialog=true; true }
          else -> false
         }
        }.focusable(), contentAlignment=Alignment.Center) {
        Text(letters[i],color=Navy,fontSize=29.sp,fontWeight=FontWeight.Black)
       }
      }
     }
    }
   }
   Spacer(Modifier.height(14.dp))
   Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
    Button(onClick={ if(history.isNotEmpty()){ val last=history.last(); colors=colors.toMutableList().also{it[last.first]=last.second}; history=history.dropLast(1); winner="" } }) { Text("تراجع") }
    Button(onClick={ letters=Letters.shuffled(); colors=List(25){Color.White}; selected=0; history=emptyList(); winner=""; dialog=false }) { Text("جولة جديدة") }
   }
   if(winner.isNotEmpty()) Text("مبروك! فاز $winner",color=Color.Yellow,fontSize=28.sp,fontWeight=FontWeight.Bold)
  }
  if(dialog) AlertDialog(onDismissRequest={dialog=false},
   title={Text("من أجاب إجابة صحيحة؟")},
   text={Text("اختر الفريق الذي يستحق الحرف " + letters[selected])},
   confirmButton={TextButton(onClick={paint(Green)}){Text("الأخضر")}},
   dismissButton={Row { TextButton(onClick={paint(Red)}){Text("الأحمر")}; TextButton(onClick={dialog=false}){Text("إلغاء")} }})
 }
}

private fun hasPath(board: List<Color>, team: Color): Boolean {
 val q=ArrayDeque<Int>(); val seen=mutableSetOf<Int>()
 if(team==Green) (0..4).forEach{if(board[it]==team)q.add(it)}
 else (0..4).forEach{val i=it*5;if(board[i]==team)q.add(i)}
 while(q.isNotEmpty()) {
  val i=q.removeFirst(); if(!seen.add(i))continue
  val r=i/5; val c=i%5
  if((team==Green&&r==4)||(team==Red&&c==4))return true
  val ns=listOf(r-1 to c,r+1 to c,r to c-1,r to c+1,r-1 to c+(if(r%2==0)-1 else 1),r+1 to c+(if(r%2==0)-1 else 1))
  ns.forEach{(nr,nc)->if(nr in 0..4&&nc in 0..4){val n=nr*5+nc;if(board[n]==team&&n !in seen)q.add(n)}}
 }
 return false
}
