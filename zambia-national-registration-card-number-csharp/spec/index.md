# Spec: National Registration Card (NRC) Number (Zambia) — C#

- **Package**: `PublicProjects.ZambiaNationalRegistrationCardNumber`
- **Source**: [`src/PublicProjects.ZambiaNationalRegistrationCardNumber/ZambiaNationalRegistrationCardNumber.cs`](../src/PublicProjects.ZambiaNationalRegistrationCardNumber/ZambiaNationalRegistrationCardNumber.cs)
- **Status**: implemented
- **Twin**: the Rust crate `zambia-national-registration-card-number`, whose spec has the same rules and worked examples
- **Rules source**: Lily Design System `zambia-national-registration-card-number` components and validator; [National identification number](https://en.wikipedia.org/wiki/National_identification_number)

This file is the contract for the package and the source of truth. Where the code, the
XML documentation, the README or the tests disagree with it, this file wins: fix the other file, or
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

### `ZambiaNationalRegistrationCardNumber.Compact(string value) : string`

- The identifier with its separators (space, dot, dash, slash) removed; nothing else is touched.
- Total over strings; throws `ArgumentNullException` only for null.
- Idempotent: `Compact(Compact(x)) == Compact(x)`.

| Input | `compact` |
|---|---|
| `123456/78/1` | `123456781` |
| `123456/78/4` | `123456784` |
| `479974/11/3` | `479974113` |

## Contract

### `ZambiaNationalRegistrationCardNumber.Validate(string value) : ZambiaNationalRegistrationCardNumberError?`

- Validates the compact form; therefore validating `x` and validating `compact(x)` agree.
- Rules: Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.
- The rules are tried in this order and the first broken is returned:

1. `ZambiaNationalRegistrationCardNumberError.Characters`: a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol.
2. `ZambiaNationalRegistrationCardNumberError.Length`: too few or too many characters once separators are removed.
3. `ZambiaNationalRegistrationCardNumberError.Structure`: a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued.

- Nothing is repaired: no trimming to length, padding, re-casing or guessing.
- `null` means well formed, not issued.
- For every string, the result is the same as the Rust crate's `validate`
  (`Ok(())` ↔ `null`, `Err(Error::K)` ↔ `ZambiaNationalRegistrationCardNumberError.K`).

- `ZambiaNationalRegistrationCardNumber.IsValid(x)` is true exactly when `Validate(x)` is null; it is false for null.
- `ZambiaNationalRegistrationCardNumber.Parse(x)` throws `ZambiaNationalRegistrationCardNumberException` with `Error == e` exactly when `Validate(x) == e`; otherwise it holds `Compact(x)`.
- `ZambiaNationalRegistrationCardNumber.TryParse(x, out id)` returns false exactly when `Parse` would throw.
- `Value` and `ToString()` give the compact form; equality and hashing compare it.
- The constructor is private; `default` holds an empty string and was never validated.

### Error kinds

| Kind | Description | Reachable in this package |
|---|---|---|
| `ZambiaNationalRegistrationCardNumberError.Characters` | `characters that cannot appear in this identifier` | yes |
| `ZambiaNationalRegistrationCardNumberError.Length` | `the wrong number of characters` | yes |
| `ZambiaNationalRegistrationCardNumberError.Checksum` | `the check digit or check letter does not match` | no |
| `ZambiaNationalRegistrationCardNumberError.Date` | `an embedded date that is not a real calendar date` | no |
| `ZambiaNationalRegistrationCardNumberError.Structure` | `a structural rule of the scheme is broken` | yes |

No error carries any part of the input.

## Worked examples

Each row is asserted by the package's tests, and by the Rust twin's.

| Input | Result |
|---|---|
| `123456/78/1` | `null` |
| `12345678` | `ZambiaNationalRegistrationCardNumberError.Length` |
| `123456/78/4` | `ZambiaNationalRegistrationCardNumberError.Structure` |
| `479974/11/3` | `null` |
| `§23456/78/1` | `ZambiaNationalRegistrationCardNumberError.Characters` |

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
2. the code in `src/PublicProjects.ZambiaNationalRegistrationCardNumber/ZambiaNationalRegistrationCardNumber.cs`, and the Rust twin's;
3. the XML documentation and the README;
4. the tests, including the worked examples table above.

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- Lily Design System `zambia-national-registration-card-number-input` and `zambia-national-registration-card-number-view` component documentation.
