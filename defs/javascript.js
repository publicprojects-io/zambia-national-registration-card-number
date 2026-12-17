// ==== zambia-national-registration-card-number
function validateCompact(s) {
    // A National Registration Card number is nine digits once the slashes are removed.
    const e = checkDigits(s, [9]);
    if (e) return e;
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    return s[8] === "1" || s[8] === "2" || s[8] === "3" ? null : "Structure";
}
// TESTS
test("covers worked cases", () => {
    assert.deepEqual(validate("12345678"), { valid: false, error: "Length" });
    assert.deepEqual(validate("123456/78/4"), { valid: false, error: "Structure" });
    assert.deepEqual(validate("479974/11/3"), { valid: true });
});
