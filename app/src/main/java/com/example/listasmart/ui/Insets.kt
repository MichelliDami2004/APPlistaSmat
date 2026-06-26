package com.example.listasmart.ui

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun applyBarsInsets(root: View, bottomBar: View) {
    val baseTop = root.paddingTop
    val baseBottom = bottomBar.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        root.setPadding(root.paddingLeft, baseTop + bars.top, root.paddingRight, root.paddingBottom)
        bottomBar.setPadding(
            bottomBar.paddingLeft,
            bottomBar.paddingTop,
            bottomBar.paddingRight,
            baseBottom + bars.bottom,
        )
        WindowInsetsCompat.CONSUMED
    }
}
