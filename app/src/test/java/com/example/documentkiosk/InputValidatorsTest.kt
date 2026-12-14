package com.example.documentkiosk

import com.example.documentkiosk.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorsTest {

    @Test
    fun nameFilter_blocksNumbersAndSpecialCharacters() {
        val result = InputValidators.filterNameInput("Juan123!@# Dela_Cruz-Jr.")
        assertEquals("Juan DelaCruzJr", result.sanitized)
        assertNotNull(result.warningMessage)
    }

    @Test
    fun nameFilter_blocksNumbersOnly() {
        val result = InputValidators.filterNameInput("Maria99")
        assertEquals("Maria", result.sanitized)
        assertEquals("Numbers are not allowed in Name.", result.warningMessage)
    }

    @Test
    fun nameFilter_blocksSpecialCharactersOnly() {
        val result = InputValidators.filterNameInput("Pedro@Santos!")
        assertEquals("PedroSantos", result.sanitized)
        assertEquals("Special characters are not allowed in Name.", result.warningMessage)
    }

    @Test
    fun nameFilter_allowsLettersAndSpaces() {
        val result = InputValidators.filterNameInput("Maria Clara Santos")
        assertEquals("Maria Clara Santos", result.sanitized)
        assertNull(result.warningMessage)
    }

    @Test
    fun validateName_rejectsNumbersOrSpecialChars() {
        assertFalse(InputValidators.validateName("Juan2").isValid)
        assertFalse(InputValidators.validateName("Juan@Cruz").isValid)
        assertFalse(InputValidators.validateName("A").isValid)
        assertTrue(InputValidators.validateName("Juan Carlo Dela Cruz").isValid)
    }

    @Test
    fun numericFilter_blocksLettersAndSpecialCharacters() {
        val result = InputValidators.filterNumericInput(
            raw = "+63-917abc!@#4567",
            fieldName = "Contact Number",
            maxLength = InputValidators.CONTACT_MAX_LENGTH
        )
        assertEquals("639174567", result.sanitized)
        assertEquals(
            "Letters and special characters are not allowed in Contact Number.",
            result.warningMessage
        )
    }

    @Test
    fun numericFilter_blocksLettersOnly() {
        val result = InputValidators.filterNumericInput(
            raw = "0917abc",
            fieldName = "Contact Number",
            maxLength = InputValidators.CONTACT_MAX_LENGTH
        )
        assertEquals("0917", result.sanitized)
        assertEquals("Letters are not allowed in Contact Number.", result.warningMessage)
    }

    @Test
    fun numericFilter_blocksSpecialCharactersOnly() {
        val result = InputValidators.filterNumericInput(
            raw = "0917-123-4567",
            fieldName = "Contact Number",
            maxLength = InputValidators.CONTACT_MAX_LENGTH
        )
        assertEquals("09171234567", result.sanitized)
        assertEquals(
            "Special characters are not allowed in Contact Number.",
            result.warningMessage
        )
    }

    @Test
    fun validateContactNumber_acceptsValidDigitsAndRejectsInvalid() {
        assertTrue(InputValidators.validateContactNumber("09171234567").isValid)
        assertFalse(InputValidators.validateContactNumber("0917123").isValid)
        assertFalse(InputValidators.validateContactNumber("0917123456a").isValid)
        assertFalse(InputValidators.validateContactNumber("0917-123456").isValid)
    }

    @Test
    fun validatePin_digitsOnly() {
        assertTrue(InputValidators.validateStaffPin("1234").isValid)
        assertFalse(InputValidators.validateStaffPin("12a4").isValid)
        assertFalse(InputValidators.validateStaffPin("12#4").isValid)
        assertFalse(InputValidators.validateStaffPin("123").isValid)
    }
}
