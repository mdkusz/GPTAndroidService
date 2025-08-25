package com.example.gptassistantservice.network

import android.util.Log
import com.example.gptassistantservice.model.ChatObject
import com.example.gptassistantservice.model.ChatRequest
import com.example.gptassistantservice.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ApiHelper {
    fun fetchChatCompletion(chatRequest: ChatRequest, onSuccess: (ChatObject) -> Unit, onError: (String) -> Unit) {
        val call = RetrofitClient.instance.getChatCompletion(chatRequest)
        call.enqueue(object : Callback<ChatObject> {
            override fun onResponse(call: Call<ChatObject>, response: Response<ChatObject>) {
                if (response.isSuccessful) {
                    val chatObject = response.body()
                    if (chatObject != null) {
                        onSuccess(chatObject)
                    } else {
                        onError("Response body is null")
                    }
                } else {
                    onError(response.errorBody()?.string() ?: "Unknown Error")
                }
            }

            override fun onFailure(call: Call<ChatObject>, t: Throwable) {
                onError(t.message ?: "Unknown Error")
            }
        })
    }
}