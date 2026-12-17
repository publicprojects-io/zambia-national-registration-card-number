# Spec: National Registration Card (NRC) Number (Zambia) — PHP

- **Package**: `publicprojects/zambia-national-registration-card-number-with-php`
- **Source**: [`src/ZambiaNationalRegistrationCardNumber.php`](../src/ZambiaNationalRegistrationCardNumber.php)
- **Status**: implemented
- **Twin**: the Rust crate `zambia-national-registration-card-number`, whose spec has the same rules and worked examples
- **Rules source**: Lily Design System `zambia-national-registration-card-number` components and validator; [National identification number](https://en.wikipedia.org/wiki/National_identification_number)

This file is the contract for the package and the source of truth. Where the code, the
PHPDoc, the README or the tests disagree with it, this file wins: fix the other file, or
change this spec on purpose and bring the others, and the Rust twin, into line in the same change.

## Identifier

| | |
|---|---|
| Country | Zambia |
| ISO 3166 code | `ZM` |
| Identifier | National Registration Card (NRC) Number |
| Native name | National Registration Card (NRC) Number |
| Check digit | none published |

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

Where a person finds it: Printed on the green (citizen), pink or blue National Registration Card, and asked for by banks, mobile operators and the Zambia Revenue Authority.

## Format

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

## Normalization

### `ZambiaNationalRegistrationCardNumber::compact(string $value): string`

- The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
- Total over strings; never throws.
- Idempotent: `compact(compact($x)) === compact($x)`.

| Input | `compact` |
|---|---|
| `123456/78/1` | `123456781` |
| `123456/78/4` | `123456784` |
| `479974/11/3` | `479974113` |

## Contract

### `ZambiaNationalRegistrationCardNumber::validate(string $value): ?ErrorKind`

- Validates the compact form; therefore validating `x` and validating `compact(x)` agree.
- Rules: Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.
- The rules are tried in this order and the first broken is returned:

1. `ErrorKind::Characters`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `ErrorKind::Length`: too few or too many characters once separators are removed.
3. `ErrorKind::Structure`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.

- Nothing is repaired: no trimming to length, padding, re-casing or guessing.
- `null` means well formed, not issued.
- For every string, the result is the same as the Rust crate's `validate`
  (`Ok(())` ↔ `null`, `Err(Error::K)` ↔ `ErrorKind::K`).

- `ZambiaNationalRegistrationCardNumber::isValid($x)` is true exactly when `validate($x)` is `null`.
- `ZambiaNationalRegistrationCardNumber::parse($x)` throws `IdentifierException` with `kind() === $e` exactly when `validate($x)` is `$e`; otherwise it holds `compact($x)`.
- `ZambiaNationalRegistrationCardNumber::tryParse($x)` is `null` exactly when `parse` would throw.
- `value()`, `__toString()` and `jsonSerialize()` give the compact form; `equals` compares it.
- The constructor is private.

### Error kinds

| Kind | Description | Reachable in this package |
|---|---|---|
| `ErrorKind::Characters` | `characters that cannot appear in this identifier` | yes |
| `ErrorKind::Length` | `the wrong number of characters` | yes |
| `ErrorKind::Checksum` | `the check digit or check letter does not match` | no |
| `ErrorKind::Date` | `an embedded date that is not a real calendar date` | no |
| `ErrorKind::Structure` | `a structural rule of the scheme is broken` | yes |

No error carries any part of the input.

## Worked examples

Each row is asserted by the package's tests, and by the Rust twin's.

| Input | Result |
|---|---|
| `123456/78/1` | `null` |
| `12345678` | `ErrorKind::Length` |
| `123456/78/4` | `ErrorKind::Structure` |
| `479974/11/3` | `null` |
| `§23456/78/1` | `ErrorKind::Characters` |

## Invariants

- Pure: no I/O, no global state, no locale; the same input always gives the same result.
- Total: no string makes validation fail with anything other than an error kind, including empty
  strings, multi-byte characters at any position and strings of any length.
- No runtime dependencies, no code shared with other packages.
- Errors never echo the input.

## Out of scope

- Whether the identifier was issued, is current, or belongs to a particular person.
- Formatting an identifier for display with separators.
- Other identifiers issued by the same authority with a different shape.

## Change workflow

A change to a rule, a signature or an error condition updates, together and in the same change:

1. this file, and the Rust twin's spec;
2. the code in `src/ZambiaNationalRegistrationCardNumber.php`, and the Rust twin's;
3. the PHPDoc and the README;
4. the tests, including the worked examples table above.

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- Lily Design System `zambia-national-registration-card-number-input` and `zambia-national-registration-card-number-view` component documentation.
