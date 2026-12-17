// ==== zambia-national-registration-card-number
/// The longest compact form a valid value can have.
const max_compact_length: usize = 9;

fn validateCompact(s: []const u8) ?ErrorKind {
    // A National Registration Card number is nine digits once the slashes are removed.
    if (checkDigits(s, &.{9})) |e| return e;
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    if (s[8] >= '1' and s[8] <= '3') return null;
    return .structure;
}
// TESTS
test "covers_worked_cases" {
    try expect("12345678", .length);
    try expect("123456/78/4", .structure);
    try expect("479974/11/3", null);
}
