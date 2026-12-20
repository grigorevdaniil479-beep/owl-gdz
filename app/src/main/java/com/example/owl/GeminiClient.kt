package com.example.owl

import okhttp3.*
import org.json.JSONArray
import org.json.JSONObject

object GeminiClient {
    private val client = OkHttpClient()

    fun ask(key: String, question: String, cb: (String) -> Unit) {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$key"
        val body = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text",
                    "Ты сова-помощник. Реши задание пошагово: $question")))
            }))
        }.toString()

        val req = Request.Builder().url(url)
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: java.io.IOException) {
                cb("Ошибка: ${e.message}")
            }
            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val txt = it.body?.string() ?: return cb("пусто")
                    val json = JSONObject(txt)
                    val answer = json.getJSONArray("candidates").getJSONObject(0)
                        .getJSONObject("content").getJSONArray("parts")
                        .getJSONObject(0).getString("text")
                    cb(answer)
                }
            }
        })
    }
}
