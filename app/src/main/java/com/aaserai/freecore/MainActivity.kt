package com.aaserai.freecore
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
private val ink=Color(0xFF17202A);private val gold=Color(0xFFC9A34A);private val paper=Color(0xFFF7F4EF)
private data class Line(val text:String,val user:Boolean)
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val keys=SecureKeyStore(this);val gateway=AiGateway(keys)
  setContent{MaterialTheme(colorScheme=lightColorScheme(primary=ink,secondary=gold,background=paper,surface=Color.White)){
   var provider by remember{mutableStateOf(AiProvider.GROQ)};var draft by remember{mutableStateOf("")};var keyDialog by remember{mutableStateOf(false)};var busy by remember{mutableStateOf(false)}
   val lines=remember{mutableStateListOf(Line("مرحباً، أنا AASER AI. اختر المزود وأضف مفتاح API للبدء.",false))}
   Column(Modifier.fillMaxSize().background(paper).statusBarsPadding()){
    Row(Modifier.fillMaxWidth().background(ink).padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("AASER AI",color=gold,fontSize=23.sp,fontWeight=FontWeight.Bold);Text("FREE INTELLIGENCE CORE",color=Color.White,fontSize=10.sp)};TextButton(onClick={keyDialog=true}){Text("المفاتيح",color=Color.White)}}
    Row(Modifier.fillMaxWidth().padding(8.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)){AiProvider.entries.forEach{p->FilterChip(selected=provider==p,onClick={provider=p},label={Text(p.label,fontSize=11.sp)})}}
    LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){items(lines){m->Row(Modifier.fillMaxWidth(),horizontalArrangement=if(m.user)Arrangement.Start else Arrangement.End){Surface(color=if(m.user)ink else Color.White,shape=RoundedCornerShape(16.dp),modifier=Modifier.widthIn(max=320.dp)){Text(m.text,color=if(m.user)Color.White else ink,modifier=Modifier.padding(14.dp),fontSize=14.sp)}}};if(busy)item{Text("AASER يفكر...")}}
    Row(Modifier.fillMaxWidth().navigationBarsPadding().background(Color.White).padding(8.dp),verticalAlignment=Alignment.CenterVertically){OutlinedTextField(draft,{draft=it},Modifier.weight(1f),placeholder={Text("اكتب رسالتك...")},maxLines=4);IconButton(enabled=draft.isNotBlank()&&!busy,onClick={val q=draft.trim();draft="";lines.add(Line(q,true));busy=true;lifecycleScope.launch{val a=runCatching{gateway.reply(q,provider)}.getOrElse{"تعذر إكمال الطلب: ${it.message}"};lines.add(Line(a,false));busy=false}}){Icon(Icons.Default.Send,contentDescription="إرسال",tint=gold)}}
   }
   if(keyDialog){var key by remember(provider){mutableStateOf("")};AlertDialog(onDismissRequest={keyDialog=false},title={Text("مفتاح API — ${provider.label}")},text={Column{Text("يحفظ المفتاح مشفراً على الجهاز ولا يضاف إلى GitHub.",fontSize=12.sp);OutlinedTextField(key,{key=it},label={Text("API Key")},singleLine=true);Text(if(keys.get(provider).isNotBlank())"يوجد مفتاح محفوظ." else "لا يوجد مفتاح محفوظ.",fontSize=11.sp,color=gold)}},confirmButton={TextButton(onClick={if(key.isNotBlank())keys.save(provider,key.trim());keyDialog=false}){Text("حفظ")}},dismissButton={TextButton(onClick={keyDialog=false}){Text("إغلاق")}})}
  }}
 }
}
