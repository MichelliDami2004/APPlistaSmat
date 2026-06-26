package com.example.listasmart.ui

object MoneyInput {

    fun parseCentsOrNull(raw: String): Long? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val value = trimmed.replace(',', '.').toDoubleOrNull() ?: return null
        if (value < 0) return null
        return Math.round(value * 100)
    }
}
