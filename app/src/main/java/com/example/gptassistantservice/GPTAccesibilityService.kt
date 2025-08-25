package com.example.gptassistantservice

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import com.example.gptassistantservice.model.ChatRequest
import com.example.gptassistantservice.model.Choice
import com.example.gptassistantservice.model.Message
import com.example.gptassistantservice.network.ApiHelper

class GPTAccessibilityService : AccessibilityService() {

    private var chatRequest: ChatRequest? = null
    private var cachedInputNode: AccessibilityNodeInfo? = null
    private var promptLength: Int = 0
    private var ixStart: Int = -1

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let {
            Log.d("GPTAccessibilityService", "Event received: ${it.eventType}")
            // Intercept here the user input
            if (event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
                val focusNode = rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
                if (focusNode != null) {
                    val inputNode = findEditableNode(focusNode)
                    if (inputNode != null) {
                        cachedInputNode = inputNode
                        val textList = event.text
                        if (textList.isNotEmpty()) {
                            val text = textList[0].toString().trim()
                            Log.d("GPTAccessibilityService", "text: $text")
                            //Process text to found a specific command
                            ixStart = text.indexOf("\uD83D\uDD34")
                            Log.d("GPTAccessibilityService", "ixStart: $ixStart")
                            val ixEnd = text.indexOf("\uD83D\uDFE2")
                            Log.d("GPTAccessibilityService", "ixEnd: $ixEnd")
                            if ((ixStart >= 0) && (ixEnd >= 0) && (ixStart < ixEnd)) {
                                logNodeInfo(inputNode)
                                val promptText = text.substring(ixStart, ixEnd + 2)
                                Log.d("GPTAccessibilityService", "promptText: $promptText")
                                promptLength = promptText.length
                                val prompt = promptText.substring(2, promptText.length - 2)
                                Log.d("GPTAccessibilityService", "Prompt: $prompt")
                                if (prompt == "") {
                                    this.chatRequest = null
                                    writeResponseToInput(prompt)
                                    Log.d("GPTAccessibilityService", "Chat initialized")
                                    return
                                }
                                if (this.chatRequest == null) {
                                    val newMessage = Message(content = prompt, role = "user")
                                    this.chatRequest =
                                        ChatRequest(messages = listOf(newMessage), model = "gpt-4o")
                                } else {
                                    val newMessage = Message(content = prompt, role = "user")
                                    val updatedMessages =
                                        this.chatRequest!!.messages?.plus(newMessage)
                                    this.chatRequest =
                                        this.chatRequest!!.copy(messages = updatedMessages)
                                }
                                val api = ApiHelper()
                                api.fetchChatCompletion(
                                    chatRequest = this.chatRequest!!,
                                    onSuccess = { chatObject ->
                                        // Handle the ChatObject object here
                                        Log.d(
                                            "GPTAccessibilityService",
                                            "Received ChatObject: $chatObject"
                                        )
                                        val firstChoice: Choice? =
                                            chatObject.choices!!.firstOrNull()
                                        if (firstChoice != null) {
                                            val response = Message(
                                                content = firstChoice.message?.content,
                                                role = "assistant"
                                            )
                                            Log.d(
                                                "GPTAccessibilityService",
                                                "Choice: $response.content"
                                            )
                                            // Add the new message to chatRequest.messages
                                            val newList = chatRequest!!.messages?.plus(response)
                                            chatRequest = chatRequest!!.copy(messages = newList)

                                            // Simulate keyboard entry with the message content
                                            response.content?.let { writeResponseToInput(it) }
                                        }
                                    },
                                    onError = { error ->
                                        // Handle error here
                                        Log.e("GPTAccessibilityService", "Error: $error")
                                    }
                                )
                            }
                        }
                        else {
                            Log.w("GPTAccessibilityService", "Empty TextList")
                        }
                    }
                    else {
                        Log.e("GPTAccessibilityService", "Failed to find input node")
                    }
                }
                else {
                    Log.e("GPTAccessibilityService", "Failed to find focused node")
                }
            }
        }
    }
    private fun writeResponseToInput(response: String) {
        cachedInputNode?.let { node ->
            // Verify if the node is editable and enabled before write
            if (node.isEditable && node.isEnabled) {
                if (!node.isFocused) {
                    val focusSuccess = node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
                    if (!focusSuccess) {
                        Log.e("GPTAccessibilityService", "Failed to focus the node")
                        return
                    }
                }
                if (node.actionList.contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_TEXT)) {
                    // Get previous node text
                    var previousText = ""
                    if (ixStart > 0) {
                        previousText = node.text?.substring(0, ixStart) ?: ""
                        Log.d("GPTAccessibilityService", "previousText: $previousText")
                    }
                    // Create a new bundle to pass the text
                    val arguments = Bundle()
                    arguments.putCharSequence(
                        AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                        previousText + response
                    )


                    //Try set the node text
                    val success =
                        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)

                    if (success) {
                        Log.d(
                            "GPTAccessibilityService",
                            "Text set successfully in the cached input node"
                        )
                    } else {
                        Log.e(
                            "GPTAccessibilityService",
                            "Failed to set text in the cached input node"
                        )
                    }
                } else {
                    Log.w(
                        "GPTAccessibilityService",
                        "The node does not support ACTION_SET_TEXT"
                    )
                    val textLength = node.text?.length ?: 0
                    val selectionArgs = Bundle()
                    selectionArgs.putInt(
                        AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT,
                        textLength - promptLength
                    )
                    selectionArgs.putInt(
                        AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT,
                        textLength
                    )
                    val selectionSuccess = node.performAction(
                        AccessibilityNodeInfo.ACTION_SET_SELECTION,
                        selectionArgs
                    )
                    if (selectionSuccess) {
                        Log.d(
                            "GPTAccessibilityService",
                            "Text selected successfully in the cached input node"
                        )
                    } else {
                        Log.w(
                            "GPTAccessibilityService",
                            "Failed to select text in the cached input node"
                        )
                    }
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText("label", response)
                    clipboard.setPrimaryClip(clip)
                    val pasteSuccess = node.performAction(AccessibilityNodeInfo.ACTION_PASTE)
                    if (pasteSuccess) {
                        Log.d(
                            "GPTAccessibilityService",
                            "Text pasted successfully in the cached input node"
                        )
                    } else {
                        Log.e(
                            "GPTAccessibilityService",
                            "Failed to paste text in the cached input node"
                        )
                    }
                }
            } else {
                Log.e("GPTAccessibilityService", "Cached input node is not editable or enabled")
            }
        } ?: run {
            Log.e("GPTAccessibilityService", "Cached input node is null")
        }
    }
    private fun findEditableNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isEditable) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findEditableNode(child)
            if (result != null) {
                return result
            }
        }
        return null
    }
    private fun logNodeInfo(node: AccessibilityNodeInfo) {
        val className = node.className ?: "No class name"
        val text = node.text ?: "No text"
        val contentDescription = node.contentDescription ?: "No content description"
        val viewIdResourceName = node.viewIdResourceName ?: "No view ID"
        val editable = node.isEditable
        val enabled = node.isEnabled
        val focused = node.isFocused
        val focusable = node.isFocusable

        Log.d("NodeInfo", "Class name: $className")
        Log.d("NodeInfo", "Text: $text")
        Log.d("NodeInfo", "Content description: $contentDescription")
        Log.d("NodeInfo", "View ID resource name: $viewIdResourceName")
        Log.d("NodeInfo", "Is editable: $editable")
        Log.d("NodeInfo", "Is enabled: $enabled")
        Log.d("NodeInfo", "Is focused: $focused")
        Log.d("NodeInfo", "Is focusable: $focusable")
    }
    override fun onInterrupt() {
        // Interruptions handle
    }
}
