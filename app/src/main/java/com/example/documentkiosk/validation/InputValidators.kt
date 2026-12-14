package com.example.documentkiosk.validation

data class InputFilterResult(
    val sanitized: String,
    val warningMessage: String? = null
)

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

object InputValidators {

    const val CONTACT_MAX_LENGTH = 11
    const val PIN_MAX_LENGTH = 6

    /**
     * Filters resident name input:
     * Only letters (A-Z, a-z, Unicode letters) and spaces are allowed.
     * Numbers and special characters are strictly blocked.
     */
    fun filterNameInput(raw: String): InputFilterResult {
        var hasDigits = false
        var hasSpecialChars = false
        val builder = StringBuilder(raw.length)
        var lastWasSpace = true // prevent leading spaces

        for (ch in raw) {
            when {
                ch.isLetter() -> {
                    builder.append(ch)
                    lastWasSpace = false
                }
                ch == ' ' -> {
                    if (!lastWasSpace) {
                        builder.append(ch)
                        lastWasSpace = true
                    }
                }
                ch.isDigit() -> hasDigits = true
                else -> hasSpecialChars = true
            }
        }

        val warning = when {
            hasDigits && hasSpecialChars -> "Special characters and numbers are not allowed in Name."
            hasDigits -> "Numbers are not allowed in Name."
            hasSpecialChars -> "Special characters are not allowed in Name."
            else -> null
        }

        return InputFilterResult(
            sanitized = builder.toString(),
            warningMessage = warning
        )
    }

    /**
     * Filters numeric-only fields (Contact Number, Staff PIN):
     * Only digits 0-9 are allowed. Letters and special characters are strictly blocked.
     */
    fun filterNumericInput(
        raw: String,
        fieldName: String,
        maxLength: Int
    ): InputFilterResult {
        var hasLetters = false
        var hasSpecialChars = false
        val digits = StringBuilder(raw.length)

        for (ch in raw) {
            when {
                ch in '0'..'9' -> digits.append(ch)
                ch.isLetter() -> hasLetters = true
                else -> hasSpecialChars = true
            }
        }

        val truncated = if (digits.length > maxLength) {
            digits.substring(0, maxLength)
        } else {
            digits.toString()
        }

        val warning = when {
            hasLetters && hasSpecialChars ->
                "Letters and special characters are not allowed in $fieldName."
            hasLetters ->
                "Letters are not allowed in $fieldName."
            hasSpecialChars ->
                "Special characters are not allowed in $fieldName."
            digits.length > maxLength ->
                "$fieldName cannot exceed $maxLength digits."
            else -> null
        }

        return InputFilterResult(
            sanitized = truncated,
            warningMessage = warning
        )
    }

    fun validateName(name: String): ValidationResult {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult(false, "Full name is required.")
        }
        val hasDisallowed = trimmed.any { !it.isLetter() && it != ' ' }
        if (hasDisallowed) {
            return ValidationResult(false, "Name must contain letters and spaces only (no numbers or special characters).")
        }
        val letterCount = trimmed.count { it.isLetter() }
        if (letterCount < 2) {
            return ValidationResult(false, "Please enter at least 2 letters for the resident's name.")
        }
        return ValidationResult(true)
    }

    fun validateContactNumber(number: String): ValidationResult {
        if (number.isEmpty()) {
            return ValidationResult(false, "Contact number is required.")
        }
        if (number.any { it !in '0'..'9' }) {
            return ValidationResult(false, "Contact number must contain digits only (no letters or special characters).")
        }
        if (number.length !in 10..11 || !number.startsWith("0")) {
            return ValidationResult(false, "Enter a valid 10–11 digit number starting with 0 (e.g., 09171234567).")
        }
        return ValidationResult(true)
    }

    fun validateAddress(address: String): ValidationResult {
        val trimmed = address.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult(false, "House / Street address is required.")
        }
        if (trimmed.length < 5) {
            return ValidationResult(false, "Please enter a complete street or house address.")
        }
        return ValidationResult(true)
    }

    fun validatePurok(purok: String): ValidationResult {
        if (purok.isBlank()) {
            return ValidationResult(false, "Please select a Purok.")
        }
        return ValidationResult(true)
    }

    fun validatePurpose(purpose: String): ValidationResult {
        val trimmed = purpose.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult(false, "Please select or enter the purpose of your request.")
        }
        if (trimmed.length < 3) {
            return ValidationResult(false, "Please provide a clearer purpose (at least 3 characters).")
        }
        return ValidationResult(true)
    }

    fun validateStaffPin(pin: String): ValidationResult {
        if (pin.isEmpty()) {
            return ValidationResult(false, "Enter staff PIN.")
        }
        if (pin.any { it !in '0'..'9' }) {
            return ValidationResult(false, "PIN must contain digits only.")
        }
        if (pin.length < 4) {
            return ValidationResult(false, "PIN must be at least 4 digits.")
        }
        return ValidationResult(true)
    }
}
