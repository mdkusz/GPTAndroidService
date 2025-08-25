package com.example.gptassistantservice.network

import com.example.gptassistantservice.model.ChatRequest
import com.example.gptassistantservice.model.ChatObject
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface OpenAIService {
    @Headers("Content-Type: application/json",
        "OpenAI-Beta: assistants=v2")
    @POST("v1/chat/completions")
    fun getChatCompletion(@Body request: ChatRequest): Call<ChatObject>
}