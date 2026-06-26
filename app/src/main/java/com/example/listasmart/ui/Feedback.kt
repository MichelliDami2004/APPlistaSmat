package com.example.listasmart.ui

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.example.listasmart.R
import com.google.android.material.snackbar.Snackbar

fun Activity.showError(@StringRes messageRes: Int) =
    rootView().showError(messageRes)

fun Activity.showError(message: CharSequence) =
    rootView().showError(message)

fun Activity.showSuccess(@StringRes messageRes: Int) =
    rootView().showSuccess(messageRes)

fun Activity.showSuccess(message: CharSequence) =
    rootView().showSuccess(message)

fun View.showError(@StringRes messageRes: Int) =
    styledSnackbar(context.getString(messageRes), R.color.semantic_error, R.drawable.ic_info, Snackbar.LENGTH_LONG)

fun View.showError(message: CharSequence) =
    styledSnackbar(message, R.color.semantic_error, R.drawable.ic_info, Snackbar.LENGTH_LONG)

fun View.showSuccess(@StringRes messageRes: Int) =
    styledSnackbar(context.getString(messageRes), R.color.semantic_success, R.drawable.ic_result_check, Snackbar.LENGTH_SHORT)

fun View.showSuccess(message: CharSequence) =
    styledSnackbar(message, R.color.semantic_success, R.drawable.ic_result_check, Snackbar.LENGTH_SHORT)

private fun Activity.rootView(): View =
    findViewById(android.R.id.content)

private fun View.styledSnackbar(
    message: CharSequence,
    @ColorRes backgroundColor: Int,
    @DrawableRes iconRes: Int,
    duration: Int,
) {
    val snackbar = Snackbar.make(this, message, duration)
    val view = snackbar.view
    val density = resources.displayMetrics.density
    fun dp(value: Int) = (value * density).toInt()

    view.background = GradientDrawable().apply {
        cornerRadius = dp(14).toFloat()
        setColor(ContextCompat.getColor(context, backgroundColor))
    }

    (view.layoutParams as? FrameLayout.LayoutParams)?.let { params ->
        params.gravity = Gravity.BOTTOM
        val margin = dp(16)
        params.setMargins(margin, margin, margin, margin)
        view.layoutParams = params
    }

    val textView = view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
    textView.setTextColor(Color.WHITE)
    textView.textSize = 14f
    textView.maxLines = 3
    textView.setCompoundDrawablesRelativeWithIntrinsicBounds(iconRes, 0, 0, 0)
    textView.compoundDrawablePadding = dp(12)
    textView.compoundDrawables.forEach { it?.setTint(Color.WHITE) }

    snackbar.show()
}
