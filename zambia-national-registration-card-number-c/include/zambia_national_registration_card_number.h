/**
 * @file zambia_national_registration_card_number.h
 * @brief Validate the National Registration Card (NRC) Number of Zambia (National Registration Card
 *     (NRC) Number).
 *
 * Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship
 * digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The
 * thirteen-digit number of the new biometric card is not covered.
 *
 * Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship
 * digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The
 * thirteen-digit number of the new biometric card is not covered.
 *
 * The rules are tried in order and the first one broken is reported:
 *
 * - ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS: a character outside the identifier's
 *   alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
 * - ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_LENGTH: too few or too many characters once separators
 *   are removed.
 * - ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_STRUCTURE: a rule of the scheme is broken, such as an
 *   unassigned prefix, a reserved block, a region code that does not exist, or a serial that is
 *   never issued.
 *
 * Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A value
 * that passes is well formed; it does not prove that the identifier was issued.
 *
 * Strings are NUL-terminated and read as bytes (UTF-8), exactly as the Rust crate reads its
 * &str. Every function is total: it returns for any string of any length and any bytes, never
 * reads or writes out of bounds, and keeps no state, so it is safe to call from any thread.
 *
 * This library is the C twin of the Rust crate zambia-national-registration-card-number: same
 * rules, same error kinds, same worked examples. The contract is in spec/index.md.
 */
#ifndef ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_H
#define ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_H

#include <stdbool.h>
#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

/**
 * The result of validation: ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK, or why the identifier
 * failed (which rule it broke).
 *
 * The error kinds are the same in every identifier library of this family, and match the Rust
 * crates' Error variants. Describe one with zambia_national_registration_card_number_describe();
 * the description never contains any part of the input, so it is safe to log.
 */
typedef enum zambia_national_registration_card_number_result {
    /** Every rule passes: the value is well formed. */
    ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK = 0,
    /**
     * Characters: Characters that cannot appear in this identifier. For this identifier: a
     * character outside the identifier's alphabet, such as a letter where only digits belong, a
     * lower-case letter, or a symbol.
     */
    ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS = 1,
    /**
     * Length: The wrong number of characters. For this identifier: too few or too many characters
     * once separators are removed.
     */
    ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_LENGTH = 2,
    /**
     * Checksum: The check digit or check letter does not match. Never reported by this identifier;
     * it exists so that every identifier package has the same error kinds.
     */
    ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHECKSUM = 3,
    /**
     * Date: An embedded date of birth that is not a real calendar date. Never reported by this
     * identifier; it exists so that every identifier package has the same error kinds.
     */
    ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_DATE = 4,
    /**
     * Structure: Another structural rule of the scheme (an unassigned prefix, a reserved block, an
     * impossible serial). For this identifier: a rule of the scheme is broken, such as an
     * unassigned prefix, a reserved block, a region code that does not exist, or a serial that is
     * never issued.
     */
    ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_STRUCTURE = 5,
} zambia_national_registration_card_number_result;

/**
 * The size of zambia_national_registration_card_number_value::compact: longer than the compact form
 * of any valid value.
 */
#define ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_VALUE_CAPACITY 64

/**
 * A National Registration Card (NRC) Number (Zambia) that has passed
 * zambia_national_registration_card_number_validate(), held in its compact form. Make one with
 * zambia_national_registration_card_number_parse(); two spellings of one identifier give equal
 * compact strings (compare them with strcmp).
 */
typedef struct zambia_national_registration_card_number_value {
    /** The compact form, NUL-terminated. */
    char compact[ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_VALUE_CAPACITY];
} zambia_national_registration_card_number_value;

/**
 * Validates a National Registration Card (NRC) Number (Zambia). The value is first reduced to its
 * compact form (see zambia_national_registration_card_number_compact()); the rules then run in
 * order and the first one broken is returned. A passing value is well formed; it is not proof that
 * the identifier was issued.
 *
 * @param value A NUL-terminated string, read as UTF-8 bytes. NULL is rejected as
 *              ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS.
 * @return ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK when every rule passes, otherwise the kind of
 *     the first rule broken.
 */
zambia_national_registration_card_number_result zambia_national_registration_card_number_validate(const char *value);

/**
 * True when zambia_national_registration_card_number_validate() returns
 * ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK.
 *
 * @param value A NUL-terminated string, or NULL (which is not valid).
 */
bool zambia_national_registration_card_number_is_valid(const char *value);

/**
 * As zambia_national_registration_card_number_validate(), for a string given by its bytes and
 * length rather than NUL-terminated, so
 * it may contain NUL bytes (which no identifier allows).
 *
 * @param value  The bytes of the string; NULL is rejected as
 *               ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS.
 * @param length The number of bytes.
 */
zambia_national_registration_card_number_result zambia_national_registration_card_number_validate_n(const char *value, size_t length);

/**
 * True when zambia_national_registration_card_number_validate_n() returns
 * ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK.
 *
 * @param value  The bytes of the string, or NULL (which is not valid).
 * @param length The number of bytes.
 */
bool zambia_national_registration_card_number_is_valid_n(const char *value, size_t length);

/**
 * Writes the form that is validated and stored. The identifier with its separators (space, dot,
 * dash, slash) removed; nothing else is touched. It never fails: validation, not normalization,
 * decides whether a value is acceptable. Applying it twice gives the same result as applying it
 * once.
 *
 * It behaves like snprintf: it returns the length of the whole compact form (without the NUL)
 * and, when out_size is not zero, writes as much of it as fits in out_size - 1 bytes followed by
 * a NUL. The result was cut short exactly when the return value is out_size or more; a cut may
 * fall inside a multi-byte character. Nothing is written when out_size is zero.
 *
 * @param value    A NUL-terminated string; NULL compacts to the empty string.
 * @param out      The buffer to write to; may be NULL (nothing is written).
 * @param out_size The size of out in bytes.
 * @return The length of the compact form, which may be more than out_size - 1.
 */
size_t zambia_national_registration_card_number_compact(const char *value, char *out, size_t out_size);

/**
 * As zambia_national_registration_card_number_compact(), for a string given by its bytes and length
 * rather than NUL-terminated. A NUL
 * byte in the value is kept in the compact form like any other non-separator byte, so use the
 * returned length rather than strlen on the result.
 *
 * @param value    The bytes of the string; NULL compacts to the empty string.
 * @param length   The number of bytes.
 * @param out      The buffer to write to; may be NULL (nothing is written).
 * @param out_size The size of out in bytes.
 * @return The length of the compact form, which may be more than out_size - 1.
 */
size_t zambia_national_registration_card_number_compact_n(const char *value, size_t length, char *out, size_t out_size);

/**
 * Validates the value as zambia_national_registration_card_number_validate() does and, when it is
 * valid, keeps its compact form.
 *
 * @param value A NUL-terminated string, or NULL (rejected as
 *              ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS).
 * @param out   Receives the compact form when the result is
 *              ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK, and the empty string
 *              otherwise; NULL is rejected as ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS.
 * @return The same result as zambia_national_registration_card_number_validate().
 */
zambia_national_registration_card_number_result zambia_national_registration_card_number_parse(const char *value, zambia_national_registration_card_number_value *out);

/**
 * A short lower-case description of a result, the same text as the Rust crate's Display for
 * the matching Error (and "valid" for ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK). It never
 * contains any part of the input.
 *
 * @param result A zambia_national_registration_card_number_result value.
 * @return A static string; "unknown result" for a value outside the enum.
 */
const char *zambia_national_registration_card_number_describe(zambia_national_registration_card_number_result result);

#ifdef __cplusplus
}
#endif

#endif /* ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_H */
