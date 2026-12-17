// ==== zambia-national-registration-card-number
private fun validateCompact(s: String): ErrorKind? {
    // A National Registration Card number is nine digits once the slashes are removed.
    checkDigits(s, 9)?.let { return it }
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    return if (s[8] in '1'..'3') null else ErrorKind.STRUCTURE
}
// TESTS
@Test
fun coversWorkedCases() {
    expect("12345678", ErrorKind.LENGTH)
    expect("123456/78/4", ErrorKind.STRUCTURE)
    expect("479974/11/3", null)
}
