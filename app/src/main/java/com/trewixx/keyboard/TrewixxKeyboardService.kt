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
    private var shifted = false
    private var symbols = false

    private val ruRows = arrayOf(
        "йцукенгшщзхъ",
        "фывапролджэ",
        "ячсмитьбю"
    )
    private val enRows = arrayOf(
        "qwertyuiop",
        "asdfghjkl",
        "zxcvbnm"
    )
    private val symbolRows = arrayOf(
        "1234567890",
        "@#\$%^&*()-",
        "!?,.;:/\\"
    )

    override fun onCreateInputView(): View {
        keyboardView = KeyboardView(this)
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
        val xml = buildKeyboardXml()
        val temp = java.io.File(cacheDir, "keyboard.xml")
        temp.writeText(xml)
        val keyboard = Keyboard(this, temp.absolutePath)
        keyboardView.keyboard = keyboard
    }

    private fun buildKeyboardXml(): String {
        val rows = if (symbols) symbolRows else if (russian) ruRows else enRows
        val keys = StringBuilder()
        keys.append("""<Keyboard xmlns:android="http://schemas.android.com/apk/res/android" android:keyWidth="10%p" android:keyHeight="52dp" android:horizontalGap="1dp" android:verticalGap="3dp"><Row android:rowEdgeFlags="top">""")
        rows.forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) keys.append("</Row><Row>")
            row.forEach { c ->
                val key = if (shifted && !symbols && c.isLetter()) c.uppercaseChar() else c
                keys.append("<Key android:codes=\"${key.code}\" android:keyLabel=\"$key\"/>")
            }
        }
        keys.append("</Row><Row>")
        keys.append("<Key android:codes=\"-1\" android:keyWidth=\"15%p\" android:keyLabel=\"⇧\" android:isModifier=\"true\"/>")
        val bottomLetters = if (symbols) "123" else "RUS"
        keys.append("<Key android:codes=\"-2\" android:keyWidth=\"15%p\" android:keyLabel=\"$bottomLetters\"/>")
        keys.append("<Key android:codes=\"32\" android:keyWidth=\"40%p\" android:keyLabel=\"Пробел\"/>")
        keys.append("<Key android:codes=\"-5\" android:keyWidth=\"15%p\" android:keyLabel=\"⌫\" android:isRepeatable=\"true\"/>")
        keys.append("<Key android:codes=\"10\" android:keyWidth=\"15%p\" android:keyLabel=\"↵\"/>")
        keys.append("</Row></Keyboard>")
        return keys.toString()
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
                    shifted = !shifted
                }
                renderKeyboard()
            }
            Keyboard.KEYCODE_MODE_CHANGE -> {
                if (symbols) {
                    symbols = false
                } else {
                    russian = !russian
                }
                shifted = false
                renderKeyboard()
            }
            10 -> inputConnection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            32 -> inputConnection.commitText(" ", 1)
            else -> {
                val text = primaryCode.toChar().toString()
                inputConnection.commitText(text, 1)
                if (shifted) {
                    shifted = false
                    renderKeyboard()
                }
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
