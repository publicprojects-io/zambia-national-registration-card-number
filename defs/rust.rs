// ==== zambia-national-registration-card-number
// EXAMPLE: "123456/78/1"
/// Nine digits, written NNNNNN/DD/C: a six-digit serial, a two-digit district code and a
/// citizenship digit (1 Zambian, 2 Commonwealth citizen, 3 other foreigner). There is no check
/// digit. The thirteen-digit number of the new biometric card is not covered.
fn validate_compact(s: &str) -> Result<(), E> {
    // A National Registration Card number is nine digits once the slashes are removed.
    check_digits(s, &[9])?;
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    if matches!(s.as_bytes()[8], b'1'..=b'3') { Ok(()) } else { Err(E::Structure) }
}
// TESTS
#[test]
fn covers_worked_cases() {
    assert_eq!(validate("12345678"), Err(E::Length));
    assert_eq!(validate("123456/78/4"), Err(E::Structure));
    assert_eq!(validate("479974/11/3"), Ok(()));
}
