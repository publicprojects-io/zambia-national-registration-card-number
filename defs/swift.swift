// ==== zambia-national-registration-card-number
private func validateCompact(_ s: [UInt8]) -> ErrorKind? {
    // A National Registration Card number is nine digits once the slashes are removed.
    if let e = checkDigits(s, 9) {
        return e
    }
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    if s[8] >= UInt8(ascii: "1") && s[8] <= UInt8(ascii: "3") {
        return nil
    }
    return .structure
}
// TESTS
func testCoversWorkedCases() {
    expect("12345678", .length)
    expect("123456/78/4", .structure)
    expect("479974/11/3", nil)
}
