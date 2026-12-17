// ==== zambia-national-registration-card-number
function validateCompact(s: string): ErrorKind | null {
    // A National Registration Card number is nine digits once the slashes are removed.
    const e = checkDigits(s, [9]);
    if (e) return e;
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    const last = s[8] ?? "";
    return last >= "1" && last <= "3" ? null : "Structure";
}
// TESTS
test("covers worked cases", () => {
    expect(validate("12345678")).toEqual({ valid: false, error: "Length" });
    expect(validate("123456/78/4")).toEqual({ valid: false, error: "Structure" });
    expect(validate("479974/11/3")).toEqual({ valid: true });
});
