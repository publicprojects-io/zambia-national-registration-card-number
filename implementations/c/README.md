# zambia-national-registration-card-number-with-c

Validate the **National Registration Card (NRC) Number** of **Zambia** in C.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The C twin of the Rust crate [`zambia-national-registration-card-number`](https://github.com/publicprojects-io/zambia-national-registration-card-number/tree/main/implementations/rust): same rules, same results.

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

Copy `include/zambia_national_registration_card_number.h` and `src/zambia_national_registration_card_number.c` into your project, or build the static library:

```sh
make            # build/libzambia_national_registration_card_number.a
make test       # unit tests, worked examples, README examples, and a sanitizer run
```

or with CMake:

```sh
cmake -S . -B build/cmake && cmake --build build/cmake && ctest --test-dir build/cmake
```

The library needs a C11 compiler and nothing else: no allocation in the common case, no global state, no locale. Include it as `#include "zambia_national_registration_card_number.h"`.

## Quick start

```c
#include "zambia_national_registration_card_number.h"

/* A well-formed value passes. */
zambia_national_registration_card_number_validate("123456/78/1"); /* ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK */
zambia_national_registration_card_number_is_valid("123456/78/1"); /* true */

/* A malformed value fails with the rule it broke. */
zambia_national_registration_card_number_validate("§23456/78/1"); /* ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS */
```

## Tutorial

### 1. Validate what the user typed

```c
#include <assert.h>
#include "zambia_national_registration_card_number.h"

void example_validate(void) {
    const char *typed = "123456/78/1";
    if (zambia_national_registration_card_number_validate(typed) == ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK) {
        /* Accept the value. */
    }
    assert(zambia_national_registration_card_number_is_valid(typed));
}
```

### 2. Tell the user what is wrong

```c
#include <assert.h>
#include <string.h>
#include "zambia_national_registration_card_number.h"

static const char *message(zambia_national_registration_card_number_result result) {
    switch (result) {
    case ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK:
        return "";
    case ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS:
        return "This number contains characters that are not allowed.";
    case ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_LENGTH:
        return "This number has the wrong number of characters.";
    case ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHECKSUM:
        return "This number looks mistyped: its check digit does not match.";
    case ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_DATE:
        return "The date of birth in this number is not a real date.";
    case ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_STRUCTURE:
        return "This number does not follow the issuing rules.";
    }
    return "This number is not valid.";
}

void example_message(void) {
    assert(strcmp(message(zambia_national_registration_card_number_validate("§23456/78/1")), "This number contains characters that are not allowed.") == 0);
}
```

### 3. Keep the validated value

```c
#include <assert.h>
#include <string.h>
#include "zambia_national_registration_card_number.h"

void example_parse(void) {
    zambia_national_registration_card_number_value id;
    if (zambia_national_registration_card_number_parse("123456/78/1", &id) == ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK) {
        /* id.compact holds the compact form, ready to store. */
        assert(strcmp(id.compact, "123456781") == 0);
    }
}
```

### 4. Normalize before storing

```c
#include <assert.h>
#include <string.h>
#include "zambia_national_registration_card_number.h"

void example_compact(void) {
    char out[64];
    /* Returns the length the compact form needs, like snprintf. */
    size_t needed = zambia_national_registration_card_number_compact("123456/78/1", out, sizeof out);
    assert(needed < sizeof out);
    assert(strcmp(out, "123456781") == 0);
}
```

### 5. Check many values at once

```c
#include <assert.h>
#include "zambia_national_registration_card_number.h"

void example_many(void) {
    const char *inputs[] = {"123456/78/1", "§23456/78/1", ""};
    size_t accepted = 0;
    size_t problems = 0;
    for (size_t i = 0; i < sizeof inputs / sizeof inputs[0]; i++) {
        if (zambia_national_registration_card_number_is_valid(inputs[i])) {
            accepted++;
        } else {
            problems++;
        }
    }
    assert(accepted == 1 && problems == 2);
}
```

### 6. Describe an invalid value

```c
#include <assert.h>
#include <string.h>
#include "zambia_national_registration_card_number.h"

void example_describe(void) {
    zambia_national_registration_card_number_result result = zambia_national_registration_card_number_validate("§23456/78/1");
    assert(result == ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS);
    /* The description names the rule; it never contains any part of the input. */
    assert(strcmp(zambia_national_registration_card_number_describe(result), "characters that cannot appear in this identifier") == 0);
}
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `123456/78/1` | `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK` |
| `12345678` | `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_LENGTH` |
| `123456/78/4` | `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_STRUCTURE` |
| `479974/11/3` | `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK` |
| `§23456/78/1` | `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS` |

## Format

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

## Validation rules

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§23456/78/1` |
| `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_LENGTH` | too few or too many characters once separators are removed | `12345678` |
| `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_STRUCTURE` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `123456/78/4` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `zambia_national_registration_card_number_result zambia_national_registration_card_number_validate(const char *value)` | Check a value: `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK`, or the kind of the first rule it broke. |
| `bool zambia_national_registration_card_number_is_valid(const char *value)` | Check a value when only yes or no matters. |
| `size_t zambia_national_registration_card_number_compact(const char *value, char *out, size_t out_size)` | Write the normalized form that is validated and stored; returns the length it needs, like `snprintf`. |
| `zambia_national_registration_card_number_validate_n`, `zambia_national_registration_card_number_is_valid_n`, `zambia_national_registration_card_number_compact_n` | The same, for a string given by pointer and length (which may hold NUL bytes). |
| `zambia_national_registration_card_number_result zambia_national_registration_card_number_parse(const char *value, zambia_national_registration_card_number_value *out)` | Validate and keep the compact form in a `zambia_national_registration_card_number_value`. |
| `const char *zambia_national_registration_card_number_describe(zambia_national_registration_card_number_result result)` | A short description of the rule, which never contains any part of the input. |
| `zambia_national_registration_card_number_result` | `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_OK` (0), `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS`, `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_LENGTH`, `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHECKSUM`, `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_DATE`, `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_STRUCTURE`. |

Every function is total over NUL-terminated strings, of any length and any bytes, and never reads or writes out of bounds. A `NULL` value is rejected as `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_CHARACTERS` (and compacts to the empty string). Every public symbol starts with `zambia_national_registration_card_number_` or `ZAMBIA_NATIONAL_REGISTRATION_CARD_NUMBER_`, so this library links together with the other libraries of its family. Full documentation is in the Doxygen comments of `include/zambia_national_registration_card_number.h`.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the Doxygen comments and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Built with `-std=c11 -Wall -Wextra -Wpedantic -Werror -Wconversion -Wsign-conversion`, and tested under AddressSanitizer and UndefinedBehaviorSanitizer; byte-level ASCII tests, as the Rust crate's.
- **No allocation in the common case.** The compact form is built in a 256-byte stack buffer; only a compact form longer than that (far beyond any identifier) is built on the heap, so even a very long string gets exactly the Rust crate's answer.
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
make test    # unit tests, worked examples, README examples, sanitizer run
make clean
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zambia-national-registration-card-number-input` and `zambia-national-registration-card-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
