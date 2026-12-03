package com.huroofwaalouf
import android.media.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.exp
import kotlin.random.Random

private val Navy=Color(0xFF102B78)
private val Green=Color(0xFF08BFA5)
private val Red=Color(0xFFF05A83)
private val Arabic=listOf("أ","ب","ت","ث","ج","ح","خ","د","ذ","ر","ز","س","ش","ص","ض","ط","ظ","ع","غ","ف","ق","ك","ل","م","ن","هـ","و","ي")

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{GameScreen()}}
}
private object GameSounds{
 fun applause(){ Thread {
  try {
   val rate=22050; val data=ShortArray(rate); val rng=Random(System.nanoTime())
   repeat(34){
    val start=rng.nextInt(0,data.size-900); val len=rng.nextInt(250,850)
    for(i in 0 until len){val p=start+i;val v=(rng.nextDouble(-1.0,1.0)*exp(-i/135.0)*12500).toInt()
     data[p]=(data[p].toInt()+v).coerceIn(-32768,32767).toShort()}
   }
   val t=AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
    .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(data.size*2).build()
   t.write(data,0,data.size);t.play();Thread.sleep(1150);t.release()
  }catch(_:Exception){}
 }.start() }
}
@Composable fun GameScreen(){
 var letters by remember{mutableStateOf(List(49){Arabic.random()})}
 var colors by remember{mutableStateOf(List(49){Color.White})}
 var selected by remember{mutableIntStateOf(0)}
 var dialog by remember{mutableStateOf(false)}
 var winner by remember{mutableStateOf("")}
 var history by remember{mutableStateOf(listOf<Pair<Int,Color>>())}
 fun paint(team:Color){
  if(colors[selected]==Color.White){
   history=history+(selected to Color.White)
   colors=colors.toMutableList().also{it[selected]=team}
   GameSounds.applause()
   if(hasPath(colors,team))winner=if(team==Green)"الفريق الأخضر" else "الفريق الأحمر"
  };dialog=false
 }
 MaterialTheme{
  Column(Modifier.fillMaxSize().background(Navy).padding(horizontal=24.dp,vertical=10.dp),
   horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceBetween){
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
    Surface(color=Green,shape=MaterialTheme.shapes.extraLarge){Text("الفريق الأخضر",Modifier.padding(horizontal=22.dp,vertical=7.dp),color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)}
    Text("حروف وألوف",color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Bold)
    Surface(color=Red,shape=MaterialTheme.shapes.extraLarge){Text("الفريق الأحمر",Modifier.padding(horizontal=22.dp,vertical=7.dp),color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)}
   }
   BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){
    val w=minOf(maxWidth/8.15f,maxHeight/6.45f/0.86f);val h=w*0.86f
    Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){
     Box(Modifier.width(w*7.6f).height(9.dp).background(Green))
     Row(verticalAlignment=Alignment.CenterVertically){
      Box(Modifier.width(10.dp).height(h*6.8f).background(Red))
      Spacer(Modifier.width(6.dp))
      Column(verticalArrangement=Arrangement.spacedBy(-h*0.15f)){
       repeat(7){r->
        Row(Modifier.offset(x=if(r%2==1)w*0.48f else 0.dp),horizontalArrangement=Arrangement.spacedBy(w*0.035f)){
         repeat(7){c->
          val i=r*7+c
          val hex=GenericShape{s,_->moveTo(s.width*.25f,0f);lineTo(s.width*.75f,0f);lineTo(s.width,s.height*.5f);lineTo(s.width*.75f,s.height);lineTo(s.width*.25f,s.height);lineTo(0f,s.height*.5f);close()}
          Box(Modifier.size(w,h).background(colors[i],hex)
           .border(if(selected==i)3.dp else 1.dp,if(selected==i)Color.Yellow else Color(0xFFB8C7E8),hex)
           .onKeyEvent{e->if(e.type!=KeyEventType.KeyDown)false else when(e.key){
            Key.DirectionRight->{selected=(selected+1).coerceAtMost(48);true}
            Key.DirectionLeft->{selected=(selected-1).coerceAtLeast(0);true}
            Key.DirectionDown->{selected=(selected+7).coerceAtMost(48);true}
            Key.DirectionUp->{selected=(selected-7).coerceAtLeast(0);true}
            Key.Enter,Key.NumPadEnter,Key.DirectionCenter->{if(colors[selected]==Color.White)dialog=true;true}
            else->false
           }}.focusable(),contentAlignment=Alignment.Center){
           Text(letters[i],color=if(colors[i]==Color.White)Navy else Color.White,fontSize=(w.value*.34f).sp,fontWeight=FontWeight.Bold)
          }
         }
        }
       }
      }
      Spacer(Modifier.width(6.dp));Box(Modifier.width(10.dp).height(h*6.8f).background(Red))
     }
     Box(Modifier.width(w*7.6f).height(9.dp).background(Green))
    }
   }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){
    OutlinedButton(onClick={if(history.isNotEmpty()){val last=history.last();colors=colors.toMutableList().also{it[last.first]=last.second};history=history.dropLast(1);winner=""}}){Text("تراجع",color=Color.White)}
    Spacer(Modifier.width(14.dp))
    Button(onClick={letters=List(49){Arabic.random()};colors=List(49){Color.White};selected=0;history=emptyList();winner="";dialog=false}){Text("جولة جديدة")}
    Spacer(Modifier.width(18.dp));Text("اختر حرفاً بالأسهم ثم OK",color=Color.White,fontSize=16.sp)
    if(winner.isNotEmpty()){Spacer(Modifier.width(16.dp));Text("مبروك! فاز $winner",color=Color.Yellow,fontSize=21.sp,fontWeight=FontWeight.Bold)}
   }
  }
  if(dialog)AlertDialog(onDismissRequest={dialog=false},title={Text("من أجاب إجابة صحيحة؟")},
   text={Text("اختر الفريق الذي يستحق الحرف "+letters[selected])},
   confirmButton={TextButton(onClick={paint(Green)}){Text("الأخضر")}},
   dismissButton={Row{TextButton(onClick={paint(Red)}){Text("الأحمر")};TextButton(onClick={dialog=false}){Text("إلغاء")}}})
 }
}
private fun hasPath(board:List<Color>,team:Color):Boolean{
 val q=ArrayDeque<Int>();val seen=mutableSetOf<Int>()
 if(team==Green)(0..6).forEach{if(board[it]==team)q.add(it)} else (0..6).forEach{val i=it*7;if(board[i]==team)q.add(i)}
 while(q.isNotEmpty()){
  val i=q.removeFirst();if(!seen.add(i))continue
  val r=i/7;val c=i%7
  if((team==Green&&r==6)||(team==Red&&c==6))return true
  val shift=if(r%2==0)-1 else 1
  listOf(r-1 to c,r+1 to c,r to c-1,r to c+1,r-1 to c+shift,r+1 to c+shift).forEach{(nr,nc)->
   if(nr in 0..6&&nc in 0..6){val n=nr*7+nc;if(board[n]==team&&n !in seen)q.add(n)}
  }
 }
 return false
}
