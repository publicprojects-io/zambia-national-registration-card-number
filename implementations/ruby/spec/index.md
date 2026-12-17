# Spec: National Registration Card (NRC) Number (Zambia) — Ruby

- **Package**: `publicprojects-zambia-national-registration-card-number`
- **Source**: [`lib/publicprojects/zambia_national_registration_card_number.rb`](../lib/publicprojects/zambia_national_registration_card_number.rb)
- **Status**: implemented
- **Twin**: the Rust crate `zambia-national-registration-card-number`, whose spec has the same rules and worked examples
- **Rules source**: Lily Design System `zambia-national-registration-card-number` components and validator; [National identification number](https://en.wikipedia.org/wiki/National_identification_number)

This file is the contract for the package and the source of truth. Where the code, the
YARD documentation comments, the README or the tests disagree with it, this file wins: fix the other file, or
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

### `PublicProjects::ZambiaNationalRegistrationCardNumber.compact(value) -> String`

- The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
- Total over strings; raises `TypeError` only for a value that is not a `String`.
- Idempotent: `compact(compact(x)) == compact(x)`.

| Input | `compact` |
|---|---|
| `123456/78/1` | `123456781` |
| `123456/78/4` | `123456784` |
| `479974/11/3` | `479974113` |

## Contract

### `PublicProjects::ZambiaNationalRegistrationCardNumber.validate(value) -> Symbol or nil`

- Validates the compact form; therefore validating `x` and validating `compact(x)` agree.
- Rules: Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.
- The rules are tried in this order and the first broken is returned:

1. `:characters`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `:length`: too few or too many characters once separators are removed.
3. `:structure`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.

- Nothing is repaired: no trimming to length, padding, re-casing or guessing.
- `nil` means well formed, not issued.
- For every string, the result is the same as the Rust crate's `validate`
  (`Ok(())` ↔ `nil`, `Err(Error::Checksum)` ↔ `:checksum`, and likewise for each kind).

- `valid?(x)` is true exactly when `validate(x)` is `nil`.
- `Identifier.parse(x)` (and `Identifier.new(x)`) raises `Error` with `#kind == k` exactly when `validate(x)` is `k`; otherwise it holds `compact(x)`.
- `Identifier.try_parse(x)` is `nil` exactly when `parse` would raise.
- `#value` and `#to_s` give the compact form; `==`, `eql?`, `hash` and `<=>` use it. Instances are frozen.
- A value that is not a `String` raises `TypeError` from every function. A `String` in any encoding, valid or not, never raises.

### Error kinds

| Kind | Description | Reachable in this package |
|---|---|---|
| `:characters` | `characters that cannot appear in this identifier` | yes |
| `:length` | `the wrong number of characters` | yes |
| `:checksum` | `the check digit or check letter does not match` | no |
| `:date` | `an embedded date that is not a real calendar date` | no |
| `:structure` | `a structural rule of the scheme is broken` | yes |

No error carries any part of the input.

## Worked examples

Each row is asserted by the package's tests, and by the Rust twin's.

| Input | Result |
|---|---|
| `123456/78/1` | `nil` |
| `12345678` | `:length` |
| `123456/78/4` | `:structure` |
| `479974/11/3` | `nil` |
| `§23456/78/1` | `:characters` |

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
2. the code in `lib/publicprojects/zambia_national_registration_card_number.rb`, and the Rust twin's;
3. the YARD documentation comments and the README;
4. the tests, including the worked examples table above.

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- Lily Design System `zambia-national-registration-card-number-input` and `zambia-national-registration-card-number-view` component documentation.
