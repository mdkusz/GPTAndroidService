package com.example.gptassistantservice.model

import com.google.gson.annotations.SerializedName

data class ChoiceMessage(
    @SerializedName("content")
    val content: String? = null,

    @SerializedName("role")
    val role: String? = null
)
data class Choice(
    @SerializedName("finish_reason")
    val finishReason: String? = null,

    @SerializedName("index")
    val index: Int? = null,

    @SerializedName("message")
    val message: ChoiceMessage? = null
)
data class ChatObject(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("choices")
    val choices: List<Choice>? = null,

    @SerializedName("created")
    val created: Int? = null,

    @SerializedName("model")
    val model: String? = null,

    @SerializedName("object")
    val obj: String? = "chat.completion"
)
data class Message(
    @SerializedName("content")
    val content: String? = null,

    @SerializedName("role")
    val role: String? = null
)
data class ChatRequest(
    @SerializedName("messages")
    val messages: List<Message>? = null,

    @SerializedName("model")
    val model: String? = null
)