package com.aaserai.freecore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
class AiGateway(private val keys:SecureKeyStore){
 private val client=OkHttpClient.Builder().connectTimeout(25,TimeUnit.SECONDS).readTimeout(90,TimeUnit.SECONDS).build()
 suspend fun reply(prompt:String,p:AiProvider):String=withContext(Dispatchers.IO){
  val key=keys.get(p); require(key.isNotBlank()){"أضف مفتاح API أولاً."}
  when(p){
   AiProvider.GROQ->compatible(prompt,key,"https://api.groq.com/openai/v1/chat/completions","llama-3.3-70b-versatile")
   AiProvider.OPENROUTER->compatible(prompt,key,"https://openrouter.ai/api/v1/chat/completions","meta-llama/llama-3.3-70b-instruct:free")
   AiProvider.GEMINI->gemini(prompt,key)
  }
 }
 private fun compatible(prompt:String,key:String,url:String,model:String):String{
  val messages=JSONArray().put(JSONObject().put("role","system").put("content","أنت AASER AI، مساعد عربي دقيق. أجب بلغة المستخدم.")).put(JSONObject().put("role","user").put("content",prompt))
  val body=JSONObject().put("model",model).put("messages",messages)
  val req=Request.Builder().url(url).header("Authorization","Bearer $key").post(body.toString().toRequestBody("application/json".toMediaType())).build()
  return client.newCall(req).execute().use{r->val raw=r.body?.string().orEmpty();if(!r.isSuccessful)error("HTTP ${r.code}: ${err(raw)}");JSONObject(raw).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")}
 }
 private fun gemini(prompt:String,key:String):String{
  val body=JSONObject().put("contents",JSONArray().put(JSONObject().put("role","user").put("parts",JSONArray().put(JSONObject().put("text","أنت AASER AI، مساعد عربي دقيق. أجب بلغة المستخدم.\n$prompt")))))
  val req=Request.Builder().url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent").header("x-goog-api-key",key).post(body.toString().toRequestBody("application/json".toMediaType())).build()
  return client.newCall(req).execute().use{r->val raw=r.body?.string().orEmpty();if(!r.isSuccessful)error("HTTP ${r.code}: ${err(raw)}");JSONObject(raw).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")}
 }
 private fun err(raw:String)=runCatching{JSONObject(raw).optJSONObject("error")?.optString("message")}.getOrNull()?.takeIf{!it.isNullOrBlank()}?:raw.take(200)
}
