package com.example.custumerapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BalanceValidatorTest {

    // A positive number is a valid balance
    @Test
    fun validBalance_returnsTrue() {
        assertTrue(BalanceValidator.isValidBalance("100"))
        assertTrue(BalanceValidator.isValidBalance("50.75"))
    }

    // Text that is not a number is rejected
    @Test
    fun textBalance_returnsFalse() {
        assertFalse(BalanceValidator.isValidBalance("abc"))
    }

    // An empty field is rejected
    @Test
    fun emptyBalance_returnsFalse() {
        assertFalse(BalanceValidator.isValidBalance(""))
    }

    // Zero and negative numbers are rejected
    @Test
    fun zeroOrNegativeBalance_returnsFalse() {
        assertFalse(BalanceValidator.isValidBalance("0"))
        assertFalse(BalanceValidator.isValidBalance("-20"))
    }
}