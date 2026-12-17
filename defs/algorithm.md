## Steps

The input `s` is the compact form of the value (see [Normalization](format.md#normalization)).

There is no check digit.

1. **Characters and length.** `check_digits(s, [9])`: every character of `s` must be an ASCII
   digit (an empty `s` fails too), else report `Characters`; `len(s)` must be 9, else report
   `Length`.
2. **Citizenship digit.** The last character `s[8]` must be `1`, `2` or `3`, else report
   `Structure`.
3. Accept.

## Pseudocode

```text
function validate_compact(s):
    check_digits(s, [9])                       # Characters, Length
    if s[8] not in {"1", "2", "3"}:
        report Structure                       # Structure
    accept
```

## Notes

- Non-ASCII input: a non-ASCII character is never a digit, so it fails step 1 and is always
  reported as `Characters`; so is the empty string.
- The written form `NNNNNN/DD/C` compacts to nine digits by removing the slashes. Citizenship:
  1 Zambian, 2 Commonwealth citizen, 3 other foreigner.
- The thirteen-digit number of the new biometric card is `Length`.
