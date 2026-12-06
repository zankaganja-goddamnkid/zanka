package com.kanha.autotyperfb

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlin.random.Random

class AutoTypeService : AccessibilityService() {
    companion object {
        @Volatile var instance: AutoTypeService? = null
        var isBotEnabled = false
        var replyMessage = "Auto-reply: I am away."
        var triggerWord = "hi"
    }

    override fun onServiceConnected() { instance = this }
    override fun onDestroy() { instance = null; super.onDestroy() }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isBotEnabled) return
        if (event?.packageName != "com.facebook.orca" && event?.packageName != "com.facebook.katana") return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) return

        val root = rootInActiveWindow ?: return
        
        if (hasTextNode(root, triggerWord)) {
            Thread {
                Thread.sleep(Random.nextLong(2000, 4000))
                
                val inputField = findEditableNode(rootInActiveWindow)
                if (inputField != null) {
                    inputField.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
                    inputField.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    
                    Thread.sleep(500)
                    visualType(inputField, replyMessage)
                    
                    Thread.sleep(1000)
                    val sendBtn = findSendButton(rootInActiveWindow)
                    sendBtn?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                }
            }.start()
        }
    }

    private fun visualType(field: AccessibilityNodeInfo, text: String) {
        val currentText = StringBuilder()
        for (char in text) {
            currentText.append(char)
            val args = Bundle()
            args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, currentText.toString())
            field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            Thread.sleep(Random.nextLong(50, 150))
        }
    }

    private fun hasTextNode(node: AccessibilityNodeInfo?, trigger: String): Boolean {
        if (node == null) return false
        val text = node.text?.toString() ?: ""
        if (text.contains(trigger, ignoreCase = true) && !node.isEditable) return true
        for (i in 0 until node.childCount) {
            if (hasTextNode(node.getChild(i), trigger)) return true
        }
        return false
    }

    private fun findEditableNode(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.isEditable) return node
        for (i in 0 until node.childCount) {
            val hit = findEditableNode(node.getChild(i))
            if (hit != null) return hit
        }
        return null
    }

    private fun findSendButton(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (node == null) return null
        val desc = node.contentDescription?.toString()?.lowercase() ?: ""
        val txt = node.text?.toString()?.lowercase() ?: ""
        if (node.isClickable && (desc.contains("send") || txt.contains("send"))) return node
        for (i in 0 until node.childCount) {
            val hit = findSendButton(node.getChild(i))
            if (hit != null) return hit
        }
        return null
    }
    override fun onInterrupt() {}
}
