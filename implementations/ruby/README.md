# zambia-national-registration-card-number-with-ruby

Validate the **National Registration Card (NRC) Number** of **Zambia** in Ruby.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The Ruby twin of the Rust crate [`zambia-national-registration-card-number`](https://github.com/publicprojects-io/zambia-national-registration-card-number/tree/main/implementations/rust): same rules, same results.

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

```sh
gem install publicprojects-zambia-national-registration-card-number
```

Or in a Gemfile:

```ruby
gem "publicprojects-zambia-national-registration-card-number"
```

The gem needs Ruby 3.0 or later and has no dependencies. Load it with `require "publicprojects/zambia_national_registration_card_number"`; everything lives in the module `PublicProjects::ZambiaNationalRegistrationCardNumber`, so gems of this family can be loaded together.

## Quick start

```ruby
require "publicprojects/zambia_national_registration_card_number"

# A well-formed value passes.
PublicProjects::ZambiaNationalRegistrationCardNumber.validate("123456/78/1") # => nil
PublicProjects::ZambiaNationalRegistrationCardNumber.valid?("123456/78/1") # => true

# A malformed value fails with the rule it broke.
PublicProjects::ZambiaNationalRegistrationCardNumber.validate("§23456/78/1") # => :characters
```

## Tutorial

### 1. Validate what the user typed

```ruby
require "publicprojects/zambia_national_registration_card_number"

typed = "123456/78/1"
PublicProjects::ZambiaNationalRegistrationCardNumber.validate(typed) # => nil
PublicProjects::ZambiaNationalRegistrationCardNumber.valid?(typed) # => true
```

### 2. Tell the user what is wrong

```ruby
require "publicprojects/zambia_national_registration_card_number"

messages = {
  characters: "This number contains characters that are not allowed.",
  length: "This number has the wrong number of characters.",
  checksum: "This number looks mistyped: its check digit does not match.",
  date: "The date of birth in this number is not a real date.",
  structure: "This number does not follow the issuing rules."
}

error = PublicProjects::ZambiaNationalRegistrationCardNumber.validate("§23456/78/1")
error # => :characters
messages.fetch(error) # => "This number contains characters that are not allowed."
```

### 3. Keep the validated value

```ruby
require "publicprojects/zambia_national_registration_card_number"

number = PublicProjects::ZambiaNationalRegistrationCardNumber::Identifier.parse("123456/78/1")
number.value # => "123456781"
number.to_s # => "123456781"
"stored #{number.value.length} characters" # => "stored 9 characters"
```

### 4. Normalize before storing

```ruby
require "publicprojects/zambia_national_registration_card_number"

PublicProjects::ZambiaNationalRegistrationCardNumber.compact("123456/78/1") # => "123456781"
```

### 5. Check many values at once

```ruby
require "publicprojects/zambia_national_registration_card_number"

inputs = ["123456/78/1", "§23456/78/1", ""]
inputs.select { |value| PublicProjects::ZambiaNationalRegistrationCardNumber.valid?(value) } # => ["123456/78/1"]
inputs.count { |value| PublicProjects::ZambiaNationalRegistrationCardNumber.validate(value) } # => 2
```

### 6. Catch an invalid value

```ruby
require "publicprojects/zambia_national_registration_card_number"

error =
  begin
    PublicProjects::ZambiaNationalRegistrationCardNumber::Identifier.parse("§23456/78/1")
  rescue PublicProjects::ZambiaNationalRegistrationCardNumber::Error => e
    e
  end
error.kind # => :characters
error.message # => "characters that cannot appear in this identifier"
PublicProjects::ZambiaNationalRegistrationCardNumber.describe(:characters) # => "characters that cannot appear in this identifier"

PublicProjects::ZambiaNationalRegistrationCardNumber::Identifier.try_parse("§23456/78/1") # => nil
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `123456/78/1` | `nil` |
| `12345678` | `:length` |
| `123456/78/4` | `:structure` |
| `479974/11/3` | `nil` |
| `§23456/78/1` | `:characters` |

## Format

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

## Validation rules

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `:characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§23456/78/1` |
| `:length` | too few or too many characters once separators are removed | `12345678` |
| `:structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `123456/78/4` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `PublicProjects::ZambiaNationalRegistrationCardNumber.validate(value) -> Symbol or nil` | Check a value; on failure, name the rule it broke. |
| `PublicProjects::ZambiaNationalRegistrationCardNumber.valid?(value) -> true or false` | Check a value when only yes or no matters. |
| `PublicProjects::ZambiaNationalRegistrationCardNumber.compact(value) -> String` | The normalized form that is validated and stored. |
| `PublicProjects::ZambiaNationalRegistrationCardNumber.describe(kind) -> String` | A fixed description of an error kind. |
| `PublicProjects::ZambiaNationalRegistrationCardNumber::Identifier` | A validated, frozen value: `.parse(value)` or `.new(value)` (raise `Error`), `.try_parse(value)` (returns `nil`), `#value`, `#to_s`; `==`, `eql?`, `hash` and `<=>` use the compact form. |
| `PublicProjects::ZambiaNationalRegistrationCardNumber::Error` | Raised by `parse`; `#kind` names the rule (`:characters`, `:length`, `:checksum`, `:date`, `:structure`). Subclass of `ArgumentError`. |
| `PublicProjects::ZambiaNationalRegistrationCardNumber::KINDS` | The five error kinds, in order. |

A value that is not a `String` is a programming error, not invalid data: every function raises `TypeError` for it. Input is read as UTF-8: a string in another encoding is converted, and invalid bytes never raise (they are reported as `:characters` like any other character outside the scheme). Full documentation is in the YARD comments (`yard doc`).

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the YARD documentation comments and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Warning-free under `ruby -w`; frozen string literals; ASCII-only character tests (explicit ranges such as `[0-9]`, never `[[:digit:]]`, which accepts other scripts), as the Rust crate's byte tests.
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
rake test               # unit tests, worked examples and the README examples
ruby -wc lib/**/*.rb     # syntax and warnings
gem build *.gemspec
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zambia-national-registration-card-number-input` and `zambia-national-registration-card-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
