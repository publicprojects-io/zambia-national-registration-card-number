// ==== zambia-national-registration-card-number
private static function validateCompact(string $s): ?ErrorKind
{
    // A National Registration Card number is nine digits once the slashes are removed.
    $e = self::checkDigits($s, [9]);
    if ($e !== null) {
        return $e;
    }
    // The last digit is the citizenship category, 1 to 3; anything else is Structure.
    return in_array($s[8], ['1', '2', '3'], true) ? null : ErrorKind::Structure;
}
// TESTS
public function testCoversWorkedCases(): void
{
    $this->expect('12345678', ErrorKind::Length);
    $this->expect('123456/78/4', ErrorKind::Structure);
    $this->expect('479974/11/3', null);
}
