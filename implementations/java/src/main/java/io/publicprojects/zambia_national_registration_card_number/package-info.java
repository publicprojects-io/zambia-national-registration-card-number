/**
 * Validate the National Registration Card (NRC) Number of Zambia (National Registration Card (NRC) Number).
 *
 * <p>Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship
 * digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The
 * thirteen-digit number of the new biometric card is not covered.
 *
 * <p>Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship
 * digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The
 * thirteen-digit number of the new biometric card is not covered.
 *
 * <p>The rules are tried in order and the first one broken is reported:
 *
 * <ul>
 *   <li>{@link ErrorKind#CHARACTERS}: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.</li>
 *   <li>{@link ErrorKind#LENGTH}: too few or too many characters once separators are removed.</li>
 *   <li>{@link ErrorKind#STRUCTURE}: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.</li>
 * </ul>
 *
 * <p>Nothing is repaired: a value is never trimmed to length, padded, re-cased or guessed. A
 * value that passes is well formed; it does not prove that the identifier was issued.
 *
 * <p>This package is the Java twin of the Rust crate {@code zambia-national-registration-card-number}: same rules, same error
 * kinds, same worked examples. The contract is in {@code spec/index.md}.
 */
package io.publicprojects.zambia_national_registration_card_number;
