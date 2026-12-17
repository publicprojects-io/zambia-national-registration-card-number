---
title: "Test vectors: National Registration Card (NRC) Number (Zambia)"
identifier: zambia-national-registration-card-number
version: 0.1.0
status: accepted
---

# Test vectors: National Registration Card (NRC) Number (Zambia)

Every row is a test that an implementation MUST pass ([REQ-30](requirements.md#req-30),
[REQ-31](requirements.md#req-31)). The same vectors are in
[test-vectors.json](../test-vectors.json). Each comes from the reference implementation's
documentation and tests and is checked against it. Inputs are shown in backticks;
"(empty string)" is the empty string, and `\|` stands for a vertical bar.

## Worked examples

`Expected` is `Ok` (valid) or the error kind `validate(input)` reports. `Compact form` is
`compact(input)`.

| ID | Input | Expected | Compact form |
|---|---|---|---|
| <a id="tv-1"></a>TV-1 | `123456/78/1` | `Ok` | `123456781` |
| <a id="tv-2"></a>TV-2 | `12345678` | `Length` | `12345678` |
| <a id="tv-3"></a>TV-3 | `123456/78/4` | `Structure` | `123456784` |
| <a id="tv-4"></a>TV-4 | `479974/11/3` | `Ok` | `479974113` |
| <a id="tv-5"></a>TV-5 | `§23456/78/1` | `Characters` | `§23456781` |

## Compact examples

| ID | Input | `compact(input)` |
|---|---|---|
| <a id="cv-1"></a>CV-1 | `123456/78/1` | `123456781` |
| <a id="cv-2"></a>CV-2 | `123456/78/4` | `123456784` |
| <a id="cv-3"></a>CV-3 | `479974/11/3` | `479974113` |
