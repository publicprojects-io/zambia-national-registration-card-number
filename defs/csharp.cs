// ==== zambia-national-registration-card-number
private static E? ValidateCompact(string s)
{
    // A National Registration Card number is nine digits once the slashes are removed.
    if (CheckDigits(s, 9) is { } shape)
    {
        return shape;
    }
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    return s[8] is >= '1' and <= '3' ? null : E.Structure;
}
// TESTS
/// <summary>Covers worked cases.</summary>
[Fact]
public void CoversWorkedCases()
{
    Assert.Equal(E.Length, Id.Validate("12345678"));
    Assert.Equal(E.Structure, Id.Validate("123456/78/4"));
    Assert.Null(Id.Validate("479974/11/3"));
}
