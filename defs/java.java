// ==== zambia-national-registration-card-number
private static ErrorKind validateCompact(String s) {
    // A National Registration Card number is nine digits once the slashes are removed.
    ErrorKind shape = checkDigits(s, 9);
    if (shape != null) {
        return shape;
    }
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    char category = s.charAt(8);
    return category >= '1' && category <= '3' ? null : ErrorKind.STRUCTURE;
}
// TESTS
@Test
void coversWorkedCases() {
    expect("12345678", ErrorKind.LENGTH);
    expect("123456/78/4", ErrorKind.STRUCTURE);
    expect("479974/11/3", null);
}
