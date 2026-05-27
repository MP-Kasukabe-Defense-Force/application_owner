package com.example.owner_prototype.ui

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

class PhoneTextWatcher(private val editText: EditText) : TextWatcher {
    private var ignore = false

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

    override fun afterTextChanged(s: Editable?) {
        if (ignore || s == null) return
        ignore = true
        val digits = s.toString().filter { it.isDigit() }
        val formatted = format(digits)
        s.replace(0, s.length, formatted)
        ignore = false
    }

    private fun format(d: String): String = when {
        d.startsWith("02") -> when {
            d.length <= 2 -> d
            d.length <= 5 -> "${d.substring(0, 2)}-${d.substring(2)}"
            d.length <= 9 -> "${d.substring(0, 2)}-${d.substring(2, 5)}-${d.substring(5)}"
            else -> "${d.substring(0, 2)}-${d.substring(2, 6)}-${d.substring(6, minOf(10, d.length))}"
        }
        d.length <= 3 -> d
        d.length <= 6 -> "${d.substring(0, 3)}-${d.substring(3)}"
        d.length <= 10 -> "${d.substring(0, 3)}-${d.substring(3, 6)}-${d.substring(6)}"
        else -> "${d.substring(0, 3)}-${d.substring(3, 7)}-${d.substring(7, minOf(11, d.length))}"
    }
}
