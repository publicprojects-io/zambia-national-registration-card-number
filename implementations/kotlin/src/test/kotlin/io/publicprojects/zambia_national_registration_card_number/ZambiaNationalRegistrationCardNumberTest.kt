package io.publicprojects.zambia_national_registration_card_number

import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber.Companion.compact
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber.Companion.isValid
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber.Companion.parse
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber.Companion.parseOrNull
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber.Companion.validate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ZambiaNationalRegistrationCardNumberTest {
    /** Every worked example in spec/index.md, with its documented result (null when valid). */
    private val worked: List<Pair<String, ErrorKind?>> = listOf(
            "123456/78/1" to null,
            "12345678" to ErrorKind.LENGTH,
            "123456/78/4" to ErrorKind.STRUCTURE,
            "479974/11/3" to null,
            "\u00a723456/78/1" to ErrorKind.CHARACTERS,
    )

    /** Asserts the result of validate for one value; a null expected kind means valid. */
    private fun expect(value: String, expected: ErrorKind?) {
        assertEquals(expected, validate(value), value)
    }

    @Test
    fun exampleIsValidAndEveryConstructorAgrees() {
        expect("123456/78/1", null)
        assertTrue(isValid("123456/78/1"))
        val id = parse("123456/78/1")
        assertEquals(compact("123456/78/1"), id.value)
        assertEquals("123456781", id.value)
        assertEquals(id.value, id.toString())
        assertEquals(id, parseOrNull("123456/78/1"))
        assertEquals(id.hashCode(), assertNotNull(parseOrNull("123456/78/1")).hashCode())
        assertEquals(0, id.compareTo(parse("123456/78/1")))
    }

    @Test
    fun workedExamples() {
        for ((value, expected) in worked) {
            expect(value, expected)
            assertEquals(expected == null, isValid(value), value)
            if (expected == null) {
                assertEquals(compact(value), parse(value).value, value)
            } else {
                val thrown = assertFailsWith<IdentifierException>(value) { parse(value) }
                assertEquals(expected, thrown.kind, value)
                assertNull(parseOrNull(value), value)
            }
        }
    }

    @Test
    fun compactIsIdempotent() {
        for ((value, expected) in worked) {
            val once = compact(value)
            assertEquals(once, compact(once), value)
            expect(once, expected)
        }
    }

    @Test
    fun validationIsTotal() {
        val chars = "123456/78/1".codePoints().toArray().map { String(Character.toChars(it)) }
        for (i in chars.indices) {
            for (replacement in listOf("\u00e9", "\u20ac", "\ud835\udfd8", "\u0000", "a", "Z", "-", " ")) {
                val value = chars.toMutableList().also { it[i] = replacement }.joinToString("")
                validate(value)
                compact(value)
            }
        }
        for (i in 0 until chars.size - 1) {
            for (replacement in listOf("\u00e9", "\u00df", "\u00d1", "\ud835\udfd8")) {
                val value = chars.subList(0, i).joinToString("") + replacement +
                    chars.subList(i + 2, chars.size).joinToString("")
                validate(value)
            }
        }
        for (n in 0 until 40) {
            for (c in listOf("0", "9", "A", "\u00e9", "\u20ac", "\u00a7")) {
                validate(c.repeat(n))
            }
        }
    }

    @Test
    fun errorsNameTheRuleAndNeverEchoTheInput() {
        expect("\u00a723456/78/1", ErrorKind.CHARACTERS)
        val thrown = assertFailsWith<IdentifierException> { parse("\u00a723456/78/1") }
        assertEquals(ErrorKind.CHARACTERS, thrown.kind)
        assertEquals(ErrorKind.CHARACTERS.description, thrown.message)
        assertFalse(assertNotNull(thrown.message).contains("\u00a7"))
        assertEquals("the check digit or check letter does not match", ErrorKind.CHECKSUM.description)
        assertEquals(
            listOf(ErrorKind.CHARACTERS, ErrorKind.LENGTH, ErrorKind.CHECKSUM, ErrorKind.DATE, ErrorKind.STRUCTURE),
            ErrorKind.entries.toList(),
        )
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    @Test
    fun coversWorkedCases() {
        expect("12345678", ErrorKind.LENGTH)
        expect("123456/78/4", ErrorKind.STRUCTURE)
        expect("479974/11/3", null)
    }
}
