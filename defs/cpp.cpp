// ==== zambia-national-registration-card-number
inline std::optional<error_kind> validate_compact(std::string_view s) {
    // A National Registration Card number is nine digits once the slashes are removed.
    if (auto e = check_digits(s, {9})) {
        return e;
    }
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    if (s[8] >= '1' && s[8] <= '3') {
        return std::nullopt;
    }
    return error_kind::structure;
}
// TESTS
void test_covers_worked_cases() {
    expect("12345678", error_kind::length);
    expect("123456/78/4", error_kind::structure);
    expect("479974/11/3", std::nullopt);
}
