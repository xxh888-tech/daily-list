package com.studyflow.app

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Green=Color(0xFF285B45); private val Leaf=Color(0xFFB7D7A8)
private val Paper=Color(0xFFF7F6F0); private val Ink=Color(0xFF1B2821); private val Gray=Color(0xFF778179)
data class Word(val word:String,val phonetic:String,val meaning:String,val frequency:Int)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val words=assets.open("cet6_top600.json").bufferedReader().use{r->
   val a=JSONArray(r.readText()); (0 until a.length()).map{ i->a.getJSONObject(i).let{Word(it.getString("word"),it.optString("phonetic"),it.getString("meaning"),it.optInt("frequency"))}}
  }
  setContent{MaterialTheme{App(words,getSharedPreferences("li_jiaxing_cet6",MODE_PRIVATE))}}
 }
}

@Composable private fun App(words:List<Word>,prefs:SharedPreferences){
 val today=LocalDate.now()
 val start=remember{prefs.getString("start",null)?.let(LocalDate::parse)?:today.also{prefs.edit().putString("start",it.toString()).apply()}}
 var page by remember{mutableStateOf(false)}
 var month by remember{mutableStateOf(YearMonth.from(today))}
 var date by remember{mutableStateOf(today)}
 var checkins by remember{mutableStateOf(prefs.getStringSet("checkins",emptySet())?.toSet()?:emptySet())}
 var known by remember{mutableStateOf(prefs.getStringSet("known",emptySet())?.toSet()?:emptySet())}
 val day=((date.toEpochDay()-start.toEpochDay()).toInt()+1).coerceIn(1,30)
 var pos by remember(date){mutableIntStateOf(prefs.getInt("pos_$date",0).coerceIn(0,20))}
 val dayWords=words.drop((day-1)*20).take(20)
 val word=dayWords.getOrNull(pos)
 val monthCheckins=checkins.count{it.startsWith(month.toString())}
 Surface(color=Paper){Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=22.dp)){
  Spacer(Modifier.height(24.dp))
  Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){
   Text("LI JIAXING · CET-6",color=Green,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
   Text("六级高频词汇",color=Ink,fontSize=27.sp,fontWeight=FontWeight.Bold)
  };Text("A+",color=Green,fontSize=19.sp,fontWeight=FontWeight.ExtraBold,modifier=Modifier.background(Color(0xFFE5EEE5),CircleShape).padding(13.dp))}
  Text("李佳兴的六级背词 APP · 600词计划",color=Gray,fontSize=13.sp)
  Spacer(Modifier.height(14.dp))
  Row(verticalAlignment=Alignment.CenterVertically){
   FilterChip(selected=!page,onClick={page=false},label={Text("背单词")})
   Spacer(Modifier.width(8.dp))
   FilterChip(selected=page,onClick={page=true},label={Text("学习日历")})
   Spacer(Modifier.weight(1f))
   Text("连续打卡 ${streak(checkins,today)} 天",color=Green,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
  }
  if(!page){
   Spacer(Modifier.height(12.dp));Text(date.format(DateTimeFormatter.ofPattern("M月d日 · EEEE",Locale.CHINA)),color=Gray)
   Spacer(Modifier.height(12.dp))
   Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(22.dp)){
    Column(Modifier.fillMaxWidth().padding(18.dp)){
     Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){
      Text("第 $day / 30 天",color=Leaf,fontSize=13.sp);Text("今日学习进度",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
     };Text("${pos.coerceAtMost(20)} / 20",color=Color.White,fontWeight=FontWeight.Bold)}
     Spacer(Modifier.height(12.dp));LinearProgressIndicator(progress={pos.coerceAtMost(20)/20f},modifier=Modifier.fillMaxWidth().height(7.dp),color=Leaf,trackColor=Color(0xFF557561))
    }
   }
   Spacer(Modifier.height(14.dp))
   if(word!=null){
    Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(22.dp)){
     Column(Modifier.fillMaxWidth().padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally){
      Text("WORD ${pos+1}",color=Gray,fontSize=11.sp,letterSpacing=1.5.sp);Spacer(Modifier.height(20.dp))
      Text(word.word,color=Ink,fontSize=34.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
      Text(word.phonetic,color=Gray,fontSize=14.sp);Spacer(Modifier.height(20.dp))
      HorizontalDivider(color=Color(0xFFE9EAE3))
      Spacer(Modifier.height(18.dp));Text(word.meaning,color=Green,fontSize=20.sp,fontWeight=FontWeight.SemiBold,textAlign=TextAlign.Center)
      Spacer(Modifier.height(12.dp));Text("历年真题词频 ${word.frequency}",color=Gray,fontSize=12.sp)
     }
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
     OutlinedButton(onClick={next(date,pos,prefs,checkins){checkins=it};pos=(pos+1).coerceAtMost(20)},modifier=Modifier.weight(1f).height(50.dp),shape=RoundedCornerShape(15.dp)){Text("再复习",color=Green)}
     Button(onClick={known=known+word.word;prefs.edit().putStringSet("known",known).apply();next(date,pos,prefs,checkins){checkins=it};pos=(pos+1).coerceAtMost(20)},modifier=Modifier.weight(1f).height(50.dp),shape=RoundedCornerShape(15.dp),colors=ButtonDefaults.buttonColors(containerColor=Green)){Text("记住了 →")}
    }
   }else{
    Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFE5EEE5)),shape=RoundedCornerShape(20.dp)){
     Column(Modifier.fillMaxWidth().padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally){
      Text("今日20词完成！",color=Green,fontSize=20.sp,fontWeight=FontWeight.Bold)
      Text("已记录学习打卡，明天继续。",color=Gray)
     }
    }
   }
   Spacer(Modifier.height(12.dp));Text("已掌握 ${known.size} / 600 词",color=Gray,fontSize=13.sp)
  }else{
   Spacer(Modifier.height(12.dp))
   Row(verticalAlignment=Alignment.CenterVertically){Text(month.format(DateTimeFormatter.ofPattern("yyyy年 M月",Locale.CHINA)),color=Ink,fontSize=20.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));TextButton(onClick={month=month.minusMonths(1)}){Text("‹",fontSize=22.sp)};TextButton(onClick={month=month.plusMonths(1)}){Text("›",fontSize=22.sp)}}
   Row(Modifier.fillMaxWidth()){listOf("一","二","三","四","五","六","日").forEach{Text(it,color=Gray,textAlign=TextAlign.Center,modifier=Modifier.weight(1f).padding(vertical=8.dp))}}
   val cells=(0 until (month.atDay(1).dayOfWeek.value-1)).map { null as Int? }+(1..month.lengthOfMonth()).map{it}
   repeat((cells.size+6)/7){r->Row(Modifier.fillMaxWidth()){repeat(7){c->
    val n=cells.getOrNull(r*7+c);val d=n?.let{month.atDay(it)};val checked=d?.toString() in checkins
    Box(Modifier.weight(1f).height(44.dp),contentAlignment=Alignment.Center){if(d!=null)Box(Modifier.size(34.dp).background(if(checked)Green else Color.Transparent,CircleShape).then(if(d==date&&!checked)Modifier.border(1.dp,Green,CircleShape)else Modifier),contentAlignment=Alignment.Center){Text("$n",color=if(checked)Color.White else Ink,fontWeight=if(checked||d==today)FontWeight.Bold else FontWeight.Normal)}}
   }}}
   Spacer(Modifier.height(14.dp));Text("本月打卡 $monthCheckins 天",color=Green,fontSize=18.sp,fontWeight=FontWeight.Bold)
   Text("累计掌握 ${known.size} 个单词 · 600词 / 30天",color=Gray,fontSize=13.sp)
   Spacer(Modifier.height(10.dp));Button(onClick={page=false},colors=ButtonDefaults.buttonColors(containerColor=Green)){Text("继续学习")}
  }
  Spacer(Modifier.height(16.dp));Text("词表来源：CETVocabulary / exam-data · CC BY-NC-SA 4.0",color=Gray,fontSize=10.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
  Spacer(Modifier.height(20.dp))
 }}
}

private fun next(date:LocalDate,pos:Int,prefs:SharedPreferences,checkins:Set<String>,changed:(Set<String>)->Unit){
 val n=pos+1;prefs.edit().putInt("pos_$date",n).apply()
 if(n>=20&&date.toString() !in checkins){val s=checkins+date.toString();prefs.edit().putStringSet("checkins",s).apply();changed(s)}
}
private fun streak(s:Set<String>,today:LocalDate):Int{var d=if(today.toString() in s)today else today.minusDays(1);var n=0;while(d.toString() in s){n++;d=d.minusDays(1)};return n}
