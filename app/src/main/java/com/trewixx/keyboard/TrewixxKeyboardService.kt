package com.trewixx.keyboard

import android.content.Context
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.inputmethodservice.Keyboard
import android.inputmethodservice.KeyboardView
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo

class TrewixxKeyboardService : InputMethodService(), KeyboardView.OnKeyboardActionListener {
    private lateinit var keyboardView: KeyboardView
    private var russian = true
    private var symbols = false

    override fun onCreateInputView(): View {
        keyboardView = KeyboardView(this, null)
        keyboardView.isPreviewEnabled = true
        keyboardView.setBackgroundColor(Color.parseColor("#111827"))
        keyboardView.setOnKeyboardActionListener(this)
        renderKeyboard()
        return keyboardView
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        if (::keyboardView.isInitialized) renderKeyboard()
    }

    private fun renderKeyboard() {
        val layout = when {
            symbols -> R.xml.keyboard_symbols
            russian -> R.xml.keyboard_ru
            else -> R.xml.keyboard_en
        }
        val keyboard = Keyboard(this, layout)
        keyboardView.keyboard = keyboard
    }

    override fun onPress(primaryCode: Int) {
        keyboardView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    override fun onRelease(primaryCode: Int) {}

    override fun onKey(primaryCode: Int, keyCodes: IntArray?) {
        vibrate()
        val inputConnection = currentInputConnection ?: return
        when (primaryCode) {
            Keyboard.KEYCODE_DELETE -> inputConnection.deleteSurroundingText(1, 0)
            Keyboard.KEYCODE_SHIFT -> {
                if (symbols) {
                    symbols = false
                } else {
                    russian = !russian
                }
                renderKeyboard()
            }
            Keyboard.KEYCODE_MODE_CHANGE -> {
                if (symbols) {
                    symbols = false
                } else {
                    symbols = true
                }
                renderKeyboard()
            }
            10 -> inputConnection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            32 -> inputConnection.commitText(" ", 1)
            else -> {
                val text = primaryCode.toChar().toString()
                inputConnection.commitText(text, 1)
            }
        }
    }

    override fun onText(text: CharSequence?) {}
    override fun swipeLeft() {}
    override fun swipeRight() {}
    override fun swipeDown() {}
    override fun swipeUp() {}

    private fun vibrate() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(18)
        }
    }
}
