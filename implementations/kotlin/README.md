# zambia-national-registration-card-number-with-kotlin

Validate the **National Registration Card (NRC) Number** of **Zambia** in Kotlin.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Kotlin twin of the Rust crate [`zambia-national-registration-card-number`](https://github.com/publicprojects-io/zambia-national-registration-card-number/tree/main/implementations/rust): same rules, same results.

## Introduction

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

**Where to find it:** Printed on the green (citizen), pink or blue National Registration Card, and asked for by banks, mobile operators and the Zambia Revenue Authority.

| | |
|---|---|
| Country | Zambia, ISO 3166 code `ZM` |
| Identifier | National Registration Card (NRC) Number |
| Native name | National Registration Card (NRC) Number |
| Check digit | none published; format rules only |

People mistype identifiers. A check digit, where the scheme has one, catches most single-digit
mistakes and swapped neighbours; format and date rules catch much of the rest. Validating at
the point of entry turns a silent data-quality problem into an immediate, specific message.

Validation is not verification. A valid value is well formed; only the issuing authority can say
whether it was issued, and to whom.

## Installation

Gradle (Kotlin DSL):

```kotlin
implementation("io.publicprojects:zambia-national-registration-card-number-with-kotlin:0.1.0")
```

Maven:

```xml
<dependency>
  <groupId>io.publicprojects</groupId>
  <artifactId>zambia-national-registration-card-number-with-kotlin</artifactId>
  <version>0.1.0</version>
</dependency>
```

The package targets the JVM, Java 17 or later, and its only runtime dependency is the Kotlin standard library. Its Kotlin package is `io.publicprojects.zambia_national_registration_card_number`, so it can be used alongside the other identifier packages of this family. It is usable from Java too: the companion functions are `@JvmStatic`.

## Quick start

```kotlin
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber

// A well-formed value passes.
ZambiaNationalRegistrationCardNumber.validate("123456/78/1") // null
ZambiaNationalRegistrationCardNumber.isValid("123456/78/1") // true

// A malformed value fails with the rule it broke.
ZambiaNationalRegistrationCardNumber.validate("\u00a723456/78/1") // ErrorKind.CHARACTERS
```

## Tutorial

### 1. Validate what the user typed

```kotlin
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber
import io.publicprojects.zambia_national_registration_card_number.ErrorKind
import io.publicprojects.zambia_national_registration_card_number.IdentifierException
import kotlin.test.*

val typed = "123456/78/1"
if (ZambiaNationalRegistrationCardNumber.validate(typed) == null) {
    // Accept the value.
}
assertTrue(ZambiaNationalRegistrationCardNumber.isValid(typed))
```

### 2. Tell the user what is wrong

```kotlin
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber
import io.publicprojects.zambia_national_registration_card_number.ErrorKind
import io.publicprojects.zambia_national_registration_card_number.IdentifierException
import kotlin.test.*

fun message(error: ErrorKind): String = when (error) {
    ErrorKind.CHARACTERS -> "This number contains characters that are not allowed."
    ErrorKind.LENGTH -> "This number has the wrong number of characters."
    ErrorKind.CHECKSUM -> "This number looks mistyped: its check digit does not match."
    ErrorKind.DATE -> "The date of birth in this number is not a real date."
    ErrorKind.STRUCTURE -> "This number does not follow the issuing rules."
}

val error = ZambiaNationalRegistrationCardNumber.validate("\u00a723456/78/1")
assertEquals("This number contains characters that are not allowed.", error?.let { message(it) })
```

### 3. Keep the validated value

```kotlin
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber
import io.publicprojects.zambia_national_registration_card_number.ErrorKind
import io.publicprojects.zambia_national_registration_card_number.IdentifierException
import kotlin.test.*

val id = ZambiaNationalRegistrationCardNumber.parse("123456/78/1")
assertEquals("123456781", id.value)
assertEquals("stored 9 characters", "stored ${id.value.length} characters")
```

### 4. Normalize before storing

```kotlin
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber
import io.publicprojects.zambia_national_registration_card_number.ErrorKind
import io.publicprojects.zambia_national_registration_card_number.IdentifierException
import kotlin.test.*

assertEquals("123456781", ZambiaNationalRegistrationCardNumber.compact("123456/78/1"))
```

### 5. Check many values at once

```kotlin
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber
import io.publicprojects.zambia_national_registration_card_number.ErrorKind
import io.publicprojects.zambia_national_registration_card_number.IdentifierException
import kotlin.test.*

val inputs = listOf("123456/78/1", "\u00a723456/78/1", "")
val accepted = inputs.filter { ZambiaNationalRegistrationCardNumber.isValid(it) }
assertEquals(listOf("123456/78/1"), accepted)

val problems = inputs.mapNotNull { ZambiaNationalRegistrationCardNumber.validate(it) }
assertEquals(2, problems.size)
```

### 6. Catch an invalid value

```kotlin
import io.publicprojects.zambia_national_registration_card_number.ZambiaNationalRegistrationCardNumber
import io.publicprojects.zambia_national_registration_card_number.ErrorKind
import io.publicprojects.zambia_national_registration_card_number.IdentifierException
import kotlin.test.*

val thrown = assertFailsWith<IdentifierException> { ZambiaNationalRegistrationCardNumber.parse("\u00a723456/78/1") }
assertEquals(ErrorKind.CHARACTERS, thrown.kind)
assertNull(ZambiaNationalRegistrationCardNumber.parseOrNull("\u00a723456/78/1"))
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `123456/78/1` | `null` |
| `12345678` | `ErrorKind.LENGTH` |
| `123456/78/4` | `ErrorKind.STRUCTURE` |
| `479974/11/3` | `null` |
| `§23456/78/1` | `ErrorKind.CHARACTERS` |

## Format

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

## Validation rules

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `ErrorKind.CHARACTERS` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§23456/78/1` |
| `ErrorKind.LENGTH` | too few or too many characters once separators are removed | `12345678` |
| `ErrorKind.STRUCTURE` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `123456/78/4` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `ZambiaNationalRegistrationCardNumber.validate(value: String): ErrorKind?` | Check a value; on failure, name the rule it broke (`null` means valid). |
| `ZambiaNationalRegistrationCardNumber.isValid(value: String): Boolean` | Check a value when only yes or no matters. |
| `ZambiaNationalRegistrationCardNumber.compact(value: String): String` | The normalized form that is validated and stored. |
| `ZambiaNationalRegistrationCardNumber` | A validated value: `parse` (throws), `parseOrNull`, `value`, `toString`, `equals`, `hashCode`, `compareTo`. |
| `ErrorKind` | `CHARACTERS`, `LENGTH`, `CHECKSUM`, `DATE`, `STRUCTURE`; `description` gives a fixed description. |
| `IdentifierException` | Thrown by `parse`; `kind` names the rule. Extends `IllegalArgumentException`. |

Parameters are non-null `String`s; a Java caller passing null gets a `NullPointerException`, a programming error rather than invalid data. Full documentation is in the KDoc.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the KDoc and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Compiled with all warnings as errors; `ZambiaNationalRegistrationCardNumber` is a final, immutable class (a plain class rather than a value class, so that Java callers see ordinary, unmangled method names).
- **Same as Rust.** Results match the Rust crate `zambia-national-registration-card-number` for every input.

## Privacy and security

A national identifier is personal data, and in many countries a sensitive one. Validate it where
it is entered; store it only where it is needed; keep it out of logs, URLs, analytics and error
messages. This package never logs, stores or transmits anything, and its errors carry no part
of the input.

## Limitations

- A valid value is well formed, not necessarily issued, current or belonging to the person who
  presents it. Only the issuing authority can confirm that.
- Only published rules are applied. This scheme publishes no check-digit algorithm, so format rules are all that can be checked.
- Rules follow the scheme as documented in the references below; issuing practice can change.

## Development

```sh
mvn verify        # compile with all warnings (and -Wextra checks) as errors, then run the tests
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zambia-national-registration-card-number-input` and `zambia-national-registration-card-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
