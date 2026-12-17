# PublicProjects.ZambiaNationalRegistrationCardNumber

Validate the **National Registration Card (NRC) Number** of **Zambia** in C#.

- No runtime dependencies.
- One function to check a value, one type to carry a checked value.
- Every error names the rule that failed.
- Rules and worked examples are written down in a [specification](spec/index.md).
- The C# twin of the Rust crate [`zambia-national-registration-card-number`](https://github.com/publicprojects-io/zambia-national-registration-card-number/tree/main/implementations/rust): same rules, same results.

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
dotnet add package PublicProjects.ZambiaNationalRegistrationCardNumber
```

The package targets .NET 8 or later. Everything is in the `PublicProjects` namespace, under names unique to this identifier, so it can be used alongside the other identifier packages of this family.

## Quick start

```csharp
using PublicProjects;

// A well-formed value passes.
ZambiaNationalRegistrationCardNumber.Validate("123456/78/1"); // null
ZambiaNationalRegistrationCardNumber.IsValid("123456/78/1"); // true

// A malformed value fails with the rule it broke.
ZambiaNationalRegistrationCardNumber.Validate("\u00a723456/78/1"); // ZambiaNationalRegistrationCardNumberError.Characters
```

## Tutorial

### 1. Validate what the user typed

```csharp
using PublicProjects;
using Xunit;

var typed = "123456/78/1";
if (ZambiaNationalRegistrationCardNumber.Validate(typed) is null)
{
    // Accept the value.
}
Assert.True(ZambiaNationalRegistrationCardNumber.IsValid(typed));
```

### 2. Tell the user what is wrong

```csharp
using PublicProjects;
using Xunit;

static string Message(ZambiaNationalRegistrationCardNumberError error) => error switch
{
        ZambiaNationalRegistrationCardNumberError.Characters => "This number contains characters that are not allowed.",
        ZambiaNationalRegistrationCardNumberError.Length => "This number has the wrong number of characters.",
        ZambiaNationalRegistrationCardNumberError.Checksum => "This number looks mistyped: its check digit does not match.",
        ZambiaNationalRegistrationCardNumberError.Date => "The date of birth in this number is not a real date.",
        ZambiaNationalRegistrationCardNumberError.Structure => "This number does not follow the issuing rules.",
    _ => "This number is not valid.",
};

var error = ZambiaNationalRegistrationCardNumber.Validate("\u00a723456/78/1");
Assert.Equal("This number contains characters that are not allowed.", error is { } e ? Message(e) : "");
```

### 3. Keep the validated value

```csharp
using PublicProjects;
using Xunit;

static string Record(ZambiaNationalRegistrationCardNumber id) => $"stored {id.Value.Length} characters";

var id = ZambiaNationalRegistrationCardNumber.Parse("123456/78/1");
Assert.Equal("123456781", id.Value);
Assert.Equal("stored 9 characters", Record(id));
```

### 4. Normalize before storing

```csharp
using PublicProjects;
using Xunit;

Assert.Equal("123456781", ZambiaNationalRegistrationCardNumber.Compact("123456/78/1"));
```

### 5. Check many values at once

```csharp
using PublicProjects;
using Xunit;

string[] inputs = ["123456/78/1", "\u00a723456/78/1", ""];
var accepted = inputs.Where(ZambiaNationalRegistrationCardNumber.IsValid).ToArray();
Assert.Equal(new[] { "123456/78/1" }, accepted);

var problems = inputs.Select(ZambiaNationalRegistrationCardNumber.Validate).Where(error => error is not null).ToArray();
Assert.Equal(2, problems.Length);
```

### 6. Catch an invalid value

```csharp
using PublicProjects;
using Xunit;

var thrown = Assert.Throws<ZambiaNationalRegistrationCardNumberException>(() => ZambiaNationalRegistrationCardNumber.Parse("\u00a723456/78/1"));
Assert.Equal(ZambiaNationalRegistrationCardNumberError.Characters, thrown.Error);
Assert.False(ZambiaNationalRegistrationCardNumber.TryParse("\u00a723456/78/1", out _));
```

## Examples

Every row below is a test in this package.

| Input | Result |
|---|---|
| `123456/78/1` | `null` |
| `12345678` | `ZambiaNationalRegistrationCardNumberError.Length` |
| `123456/78/4` | `ZambiaNationalRegistrationCardNumberError.Structure` |
| `479974/11/3` | `null` |
| `§23456/78/1` | `ZambiaNationalRegistrationCardNumberError.Characters` |

## Format

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

## Validation rules

Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check digit. The thirteen-digit number of the new biometric card is not covered.

The rules run in order, and the first one broken is reported:

| Kind | Meaning for this identifier | Example input |
|---|---|---|
| `ZambiaNationalRegistrationCardNumberError.Characters` | a character outside the identifier's alphabet, such as a letter where only digits belong, a lower-case letter, or a symbol | `§23456/78/1` |
| `ZambiaNationalRegistrationCardNumberError.Length` | too few or too many characters once separators are removed | `12345678` |
| `ZambiaNationalRegistrationCardNumberError.Structure` | a rule of the scheme is broken, such as an unassigned prefix, a reserved block, a region code that does not exist, or a serial that is never issued | `123456/78/4` |

Nothing is repaired: a value is never trimmed, padded, re-cased or guessed. A value that breaks a
rule is reported, so the person who typed it can correct it.

## API

| Item | Purpose |
|---|---|
| `ZambiaNationalRegistrationCardNumber.Validate(string) : ZambiaNationalRegistrationCardNumberError?` | Check a value; on failure, name the rule it broke. |
| `ZambiaNationalRegistrationCardNumber.IsValid(string?) : bool` | Check a value when only yes or no matters. |
| `ZambiaNationalRegistrationCardNumber.Compact(string) : string` | The normalized form that is validated and stored. |
| `ZambiaNationalRegistrationCardNumber` | A validated value: `Parse` (throws), `TryParse`, `Value`, `ToString`, equality; implements `IParsable`. |
| `ZambiaNationalRegistrationCardNumberError` | `Characters`, `Length`, `Checksum`, `Date`, `Structure`. |
| `ZambiaNationalRegistrationCardNumber.Describe(ZambiaNationalRegistrationCardNumberError) : string` | A fixed description of each error kind. |
| `ZambiaNationalRegistrationCardNumberException` | Thrown by `Parse`; `Error` names the rule. Extends `FormatException`. |

A null string is a programming error, not invalid data: `Validate`, `Compact` and `Parse` throw `ArgumentNullException`, while `IsValid` and `TryParse` return false. Full documentation is in the XML documentation comments.

## Design

- **Specification first.** [spec/index.md](spec/index.md) is the contract. A change to a rule
  changes the spec, the code, the XML documentation and the tests together.
- **Report, never repair.** Invalid input is reported, not corrected.
- **Total.** Validation returns for every string, including empty strings and any Unicode. A
  test feeds it multi-byte characters at every position.
- **Standalone.** No runtime dependencies, and no code shared with the other identifier
  packages in its family: it carries its own copy of every helper it uses.
- **Strict.** Nullable reference types, warnings as errors, and the recommended .NET analyzers; trimming- and AOT-compatible.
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
dotnet test     # unit tests, worked examples and the README examples
dotnet pack -c Release
```

## References

- [National identification number](https://en.wikipedia.org/wiki/National_identification_number)
- [Specification](spec/index.md)
- Lily Design System `zambia-national-registration-card-number-input` and `zambia-national-registration-card-number-view` components, whose documented format
  and validator this package follows.

## License

MIT, Apache-2.0, BSD-3-Clause, GPL-2.0-only, GPL-3.0-only, OGL-UK-3.0, CC-BY-SA-4.0; see [LICENSE.md](LICENSE.md).
