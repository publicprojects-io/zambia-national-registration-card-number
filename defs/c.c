// ==== zambia-national-registration-card-number
static E validate_compact(const char *s, size_t n) {
    // A National Registration Card number is nine digits once the slashes are removed.
    E r = check_digits(s, n, (const size_t[]){9}, 1);
    if (r != E_OK) {
        return r;
    }
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    if (s[8] >= '1' && s[8] <= '3') {
        return E_OK;
    }
    return E_STRUCTURE;
}
// TESTS
static void test_covers_worked_cases(void) {
    expect("12345678", E_LENGTH);
    expect("123456/78/4", E_STRUCTURE);
    expect("479974/11/3", E_OK);
}
