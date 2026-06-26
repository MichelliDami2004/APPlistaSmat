package com.example.listasmart.ui

import android.widget.ImageView
import coil.load
import com.example.listasmart.R
import com.example.listasmart.network.ApiConfig

fun ImageView.loadProductImage(url: String?) {
    val full = when {
        url.isNullOrBlank() -> null
        url.startsWith("http", ignoreCase = true) -> url
        else -> ApiConfig.BASE_URL.trimEnd('/') + "/" + url.trimStart('/')
    }
    load(full) {
        placeholder(R.drawable.ic_product_placeholder)
        error(R.drawable.ic_product_placeholder)
        fallback(R.drawable.ic_product_placeholder)
        crossfade(true)
    }
}
