// ==== zambia-national-registration-card-number
func validateCompact(s string) ErrorKind {
	// A National Registration Card number is nine digits once the slashes are removed.
	if e := checkDigits(s, 9); e != none {
		return e
	}
	// The last digit is the citizenship category, 1 to 3; anything else is Structure.
	if s[8] >= '1' && s[8] <= '3' {
		return none
	}
	return Structure
}
// TESTS
func TestCoversWorkedCases(t *testing.T) {
	expect(t, "12345678", Length)
	expect(t, "123456/78/4", Structure)
	expect(t, "479974/11/3", none)
}
