# National Registration Card (NRC) Number (Zambia)

Validate the **National Registration Card (NRC) Number** of **Zambia** across
15 programming languages, backed by a single language-neutral specification.

## At a glance

| | |
|---|---|
| Country | Zambia, ISO 3166 code `ZM` |
| Identifier | National Registration Card (NRC) Number |
| Native name | National Registration Card (NRC) Number |
| Example | `123456/78/1` (compact form `123456781`) |
| Check digit | none published; format rules only |
| Error kinds reported | `Characters`, `Length`, `Structure` |

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

**Where to find it:** Printed on the green (citizen), pink or blue National Registration Card, and asked for by banks, mobile operators and the Zambia Revenue Authority.

## Format and validation rules

**Format:** Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

**Rules:** Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

Validation is not verification: a valid value is well formed, not proof that the identifier was
issued or belongs to a particular person.

## Specification

- [Language-neutral specification](../specifications/zambia-national-registration-card-number-with-specifications/spec/index.md)
- [Algorithm (pseudocode)](../specifications/zambia-national-registration-card-number-with-specifications/spec/algorithm.md)
- [Test vectors (JSON)](../specifications/zambia-national-registration-card-number-with-specifications/test-vectors.json)
- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)

## Implementations

Every package is standalone, has zero runtime dependencies, and agrees with the Rust reference
crate on every input:

| Language | Package | Documentation | Package spec |
|---|---|---|---|
| C | [`zambia-national-registration-card-number-c`](zambia-national-registration-card-number-c/) | [README](zambia-national-registration-card-number-c/README.md) | [spec](zambia-national-registration-card-number-c/spec/index.md) |
| C++ | [`zambia-national-registration-card-number-cpp`](zambia-national-registration-card-number-cpp/) | [README](zambia-national-registration-card-number-cpp/README.md) | [spec](zambia-national-registration-card-number-cpp/spec/index.md) |
| C# | [`zambia-national-registration-card-number-csharp`](zambia-national-registration-card-number-csharp/) | [README](zambia-national-registration-card-number-csharp/README.md) | [spec](zambia-national-registration-card-number-csharp/spec/index.md) |
| Elixir | [`zambia-national-registration-card-number-elixir`](zambia-national-registration-card-number-elixir/) | [README](zambia-national-registration-card-number-elixir/README.md) | [spec](zambia-national-registration-card-number-elixir/spec/index.md) |
| Go | [`zambia-national-registration-card-number-go`](zambia-national-registration-card-number-go/) | [README](zambia-national-registration-card-number-go/README.md) | [spec](zambia-national-registration-card-number-go/spec/index.md) |
| Java | [`zambia-national-registration-card-number-java`](zambia-national-registration-card-number-java/) | [README](zambia-national-registration-card-number-java/README.md) | [spec](zambia-national-registration-card-number-java/spec/index.md) |
| JavaScript | [`zambia-national-registration-card-number-javascript`](zambia-national-registration-card-number-javascript/) | [README](zambia-national-registration-card-number-javascript/README.md) | [spec](zambia-national-registration-card-number-javascript/spec/index.md) |
| Kotlin | [`zambia-national-registration-card-number-kotlin`](zambia-national-registration-card-number-kotlin/) | [README](zambia-national-registration-card-number-kotlin/README.md) | [spec](zambia-national-registration-card-number-kotlin/spec/index.md) |
| PHP | [`zambia-national-registration-card-number-php`](zambia-national-registration-card-number-php/) | [README](zambia-national-registration-card-number-php/README.md) | [spec](zambia-national-registration-card-number-php/spec/index.md) |
| Python | [`zambia-national-registration-card-number-python`](zambia-national-registration-card-number-python/) | [README](zambia-national-registration-card-number-python/README.md) | [spec](zambia-national-registration-card-number-python/spec/index.md) |
| Ruby | [`zambia-national-registration-card-number-ruby`](zambia-national-registration-card-number-ruby/) | [README](zambia-national-registration-card-number-ruby/README.md) | [spec](zambia-national-registration-card-number-ruby/spec/index.md) |
| Rust | [`zambia-national-registration-card-number-rust`](zambia-national-registration-card-number-rust/) | [README](zambia-national-registration-card-number-rust/README.md) | [spec](zambia-national-registration-card-number-rust/spec/index.md) |
| Swift | [`zambia-national-registration-card-number-swift`](zambia-national-registration-card-number-swift/) | [README](zambia-national-registration-card-number-swift/README.md) | [spec](zambia-national-registration-card-number-swift/spec/index.md) |
| TypeScript | [`zambia-national-registration-card-number-typescript`](zambia-national-registration-card-number-typescript/) | [README](zambia-national-registration-card-number-typescript/README.md) | [spec](zambia-national-registration-card-number-typescript/spec/index.md) |
| Zig | [`zambia-national-registration-card-number-zig`](zambia-national-registration-card-number-zig/) | [README](zambia-national-registration-card-number-zig/README.md) | [spec](zambia-national-registration-card-number-zig/spec/index.md) |

## Privacy and security

A national identifier is personal data. Validate it at the point of entry, store it only where
needed, and keep it out of logs, URLs, analytics, and error messages. None of these packages log,
store, or transmit input, and their errors carry no part of the rejected value.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](../LICENSE.md).
