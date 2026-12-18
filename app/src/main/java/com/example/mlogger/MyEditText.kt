package com.example.mlogger

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import androidx.appcompat.widget.AppCompatEditText



class MyEditText @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.editTextStyle
) : AppCompatEditText(context, attrs, defStyleAttr) {

    var onEnterPressed: (() -> Unit)? = null

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
        val connection = super.onCreateInputConnection(outAttrs) ?: return null

        return object : InputConnectionWrapper(connection, false) {

            override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
                if (text == "\n") {
                    onEnterPressed?.invoke()
                    return true
                }
                return super.commitText(text, newCursorPosition)
            }

            override fun sendKeyEvent(event: android.view.KeyEvent): Boolean {
                Log.d("TEST", "sendKeyEvent: $event")
                return super.sendKeyEvent(event)
            }
        }
    }
}