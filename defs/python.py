# ==== zambia-national-registration-card-number
def _validate_compact(s: str) -> ErrorKind | None:
    # A National Registration Card number is nine digits once the slashes are removed.
    shape = _check_digits(s, 9)
    if shape is not None:
        return shape
    # The last digit is the citizenship category, 1 to 3; anything else is Structure.
    return None if "1" <= s[8] <= "3" else ErrorKind.STRUCTURE
# TESTS
def test_covers_worked_cases() -> None:
    expect("12345678", ErrorKind.LENGTH)
    expect("123456/78/4", ErrorKind.STRUCTURE)
    expect("479974/11/3", None)
