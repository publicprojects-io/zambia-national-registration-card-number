package io.publicprojects.zambia_national_registration_card_number

/**
 * A National Registration Card (NRC) Number (Zambia) that has passed validate, held in its compact
 * form; its companion object holds the functions that validate one.
 *
 * Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship
 * digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The
 * thirteen-digit number of the new biometric card is not covered.
 *
 * Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship
 * digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The
 * thirteen-digit number of the new biometric card is not covered.
 *
 * Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A value
 * that passes is well formed; it does not prove that the identifier was issued.
 *
 * The constructor is private: the only ways to make a value are [parse] and [parseOrNull], and
 * both validate first, so holding one proves the value is well formed. Equality uses the compact
 * form, so two spellings of the same identifier are equal. This is a plain class rather than a
 * value class so that Java callers see ordinary method names.
 *
 * This package is the Kotlin twin of the Rust crate `zambia-national-registration-card-number`:
 * same rules, same error kinds, same worked examples. The contract is in `spec/index.md`.
 *
 * ```kotlin
 * ZambiaNationalRegistrationCardNumber.validate("123456/78/1") // null
 * ZambiaNationalRegistrationCardNumber.parse("123456/78/1").value // "123456781"
 * ```
 *
 * @property value The identifier in its [compact] form.
 */
class ZambiaNationalRegistrationCardNumber private constructor(val value: String) : Comparable<ZambiaNationalRegistrationCardNumber> {
    /** True when both hold the same compact form. */
    override fun equals(other: Any?): Boolean = other is ZambiaNationalRegistrationCardNumber && value == other.value

    override fun hashCode(): Int = value.hashCode()

    /** Orders by the compact form. */
    override fun compareTo(other: ZambiaNationalRegistrationCardNumber): Int = value.compareTo(other.value)

    /** The [compact] form, without separators. */
    override fun toString(): String = value

    companion object {
        /**
         * Validates a National Registration Card (NRC) Number (Zambia). The value is first
         * reduced to its [compact] form; the rules then run in order and the first one broken is
         * returned. The errors this identifier can report, in that order:
         *
         * - [ErrorKind.CHARACTERS]: a character outside the identifier's alphabet, such as a letter
         *   where only digits belong, a lower-case letter, or a symbol.
         * - [ErrorKind.LENGTH]: too few or too many characters once separators are removed.
         * - [ErrorKind.STRUCTURE]: a rule of the scheme is broken, such as an unassigned prefix, a
         *   reserved block, a region code that does not exist, or a serial that is never issued.
         *
         * @param value the identifier as typed or stored, with or without separators
         * @return null when every rule passes, otherwise the first rule broken. A passing value is
         *     well formed; it is not proof that the identifier was issued.
         */
        @JvmStatic
        fun validate(value: String): ErrorKind? =
            // Separators are removed first, then the identifier's own rules run on what remains.
            validateCompact(compactUnchecked(value))

        /**
         * True when [validate] accepts the identifier.
         *
         * @param value the identifier as typed or stored
         */
        @JvmStatic
        fun isValid(value: String): Boolean = validate(value) == null

        /**
         * The identifier with its separators (space, dot, dash, slash) removed; nothing else is
         * touched.
         *
         * [validate] calls this first, and [ZambiaNationalRegistrationCardNumber] stores its
         * result. It never fails on a string: validation, not normalization, decides whether a
         * value is acceptable. Applying it twice gives the same result as applying it once.
         *
         * @param value the identifier as typed or stored
         * @return the compact form
         */
        @JvmStatic
        fun compact(value: String): String = compactUnchecked(value)

        /**
         * Validates the identifier and keeps its [compact] form.
         *
         * @param value the identifier as typed or stored
         * @return the validated identifier
         * @throws IdentifierException naming the first rule broken
         */
        @JvmStatic
        fun parse(value: String): ZambiaNationalRegistrationCardNumber {
            validate(value)?.let { throw IdentifierException(it) }
            return ZambiaNationalRegistrationCardNumber(compactUnchecked(value))
        }

        /**
         * Like [parse], but returns null instead of throwing for an invalid value.
         *
         * @param value the identifier as typed or stored
         * @return the validated identifier, or null
         */
        @JvmStatic
        fun parseOrNull(value: String): ZambiaNationalRegistrationCardNumber? = if (isValid(value)) ZambiaNationalRegistrationCardNumber(compactUnchecked(value)) else null

        // -------------------------------------------------------------------------------------
        // The validator. It receives the compact form and applies the scheme's rules in order,
        // returning the first rule broken, or null when every rule passes. It returns exactly
        // what the Rust crate's validator returns for the same input.

        private fun validateCompact(s: String): ErrorKind? {
            // A National Registration Card number is nine digits once the slashes are removed.
            checkDigits(s, 9)?.let { return it }
            // The last digit is the citizenship category, 1 to 3; anything else is Structure.
            return if (s[8] in '1'..'3') null else ErrorKind.STRUCTURE
        }

        /** Separators removed; see [compact]. */
        private fun compactUnchecked(value: String): String = stripSeparators(value)
    }
}

// ---------------------------------------------------------------------------------------------
// Private helpers. Each identifier package carries its own copy of the helpers it uses, so the
// packages share no code and have no dependencies beyond the Kotlin standard library.

/** The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched. */
private fun stripSeparators(value: String): String =
    value.filter { it != ' ' && it != '.' && it != '-' && it != '/' }

/** True when [s] is non-empty and every character is an ASCII digit. */
private fun isDigits(s: String): Boolean = s.isNotEmpty() && s.all { it in '0'..'9' }

/**
 * Every character a digit (else [ErrorKind.CHARACTERS]), and one of the allowed [lengths] (else
 * [ErrorKind.LENGTH]); null when both hold.
 */
private fun checkDigits(s: String, vararg lengths: Int): ErrorKind? = when {
    !isDigits(s) -> ErrorKind.CHARACTERS
    s.length in lengths -> null
    else -> ErrorKind.LENGTH
}
