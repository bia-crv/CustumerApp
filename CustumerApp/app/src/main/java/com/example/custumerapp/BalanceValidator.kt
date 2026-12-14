package com.example.custumerapp

object BalanceValidator {

    fun isValidBalance(text: String): Boolean {
        val value = text.toDoubleOrNull()
        if (value == null) {
            return false
        }
        return value > 0
    }
}