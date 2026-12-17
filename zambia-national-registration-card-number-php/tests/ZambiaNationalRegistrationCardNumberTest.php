<?php

declare(strict_types=1);

namespace PublicProjects\ZambiaNationalRegistrationCardNumber\Tests;

use PHPUnit\Framework\Attributes\DataProvider;
use PHPUnit\Framework\TestCase;
use PublicProjects\ZambiaNationalRegistrationCardNumber\ErrorKind;
use PublicProjects\ZambiaNationalRegistrationCardNumber\IdentifierException;
use PublicProjects\ZambiaNationalRegistrationCardNumber\ZambiaNationalRegistrationCardNumber;

final class ZambiaNationalRegistrationCardNumberTest extends TestCase
{
    /**
     * Every worked example in spec/index.md, with its documented result (null when valid).
     *
     * @return list<array{string, ?ErrorKind}>
     */
    public static function worked(): array
    {
        return [
            ['123456/78/1', null],
            ['12345678', ErrorKind::Length],
            ['123456/78/4', ErrorKind::Structure],
            ['479974/11/3', null],
            ['§23456/78/1', ErrorKind::Characters],
        ];
    }

    /**
     * Asserts the result of validate for one value; a null expected kind means valid.
     */
    private function expect(string $value, ?ErrorKind $expected): void
    {
        self::assertSame($expected, ZambiaNationalRegistrationCardNumber::validate($value), $value);
    }

    public function testExampleIsValidAndEveryConstructorAgrees(): void
    {
        $this->expect('123456/78/1', null);
        self::assertTrue(ZambiaNationalRegistrationCardNumber::isValid('123456/78/1'));
        $id = ZambiaNationalRegistrationCardNumber::parse('123456/78/1');
        self::assertSame(ZambiaNationalRegistrationCardNumber::compact('123456/78/1'), $id->value());
        self::assertSame('123456781', $id->value());
        self::assertSame($id->value(), (string) $id);
        $again = ZambiaNationalRegistrationCardNumber::tryParse('123456/78/1');
        self::assertNotNull($again);
        self::assertTrue($id->equals($again));
        self::assertTrue($id->equals(ZambiaNationalRegistrationCardNumber::parse(ZambiaNationalRegistrationCardNumber::compact('123456/78/1'))));
        self::assertFalse($id->equals($id->value()));
        self::assertSame('"123456781"', json_encode($id, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES));
    }

    #[DataProvider('worked')]
    public function testWorkedExamples(string $value, ?ErrorKind $expected): void
    {
        $this->expect($value, $expected);
        self::assertSame($expected === null, ZambiaNationalRegistrationCardNumber::isValid($value));
        if ($expected === null) {
            self::assertSame(ZambiaNationalRegistrationCardNumber::compact($value), ZambiaNationalRegistrationCardNumber::parse($value)->value());
        } else {
            try {
                ZambiaNationalRegistrationCardNumber::parse($value);
                self::fail('parse accepted an invalid value');
            } catch (IdentifierException $e) {
                self::assertSame($expected, $e->kind());
            }
            self::assertNull(ZambiaNationalRegistrationCardNumber::tryParse($value));
        }
    }

    #[DataProvider('worked')]
    public function testCompactIsIdempotent(string $value, ?ErrorKind $expected): void
    {
        $once = ZambiaNationalRegistrationCardNumber::compact($value);
        self::assertSame($once, ZambiaNationalRegistrationCardNumber::compact($once));
        $this->expect($once, $expected);
    }

    public function testValidationIsTotal(): void
    {
        $chars = preg_split('//u', '123456/78/1', -1, PREG_SPLIT_NO_EMPTY);
        self::assertIsArray($chars);
        $n = count($chars);
        $values = [];
        for ($i = 0; $i < $n; $i++) {
            foreach (['é', '€', '𝟘', "\0", 'a', 'Z', '-', ' '] as $replacement) {
                $copy = $chars;
                $copy[$i] = $replacement;
                $values[] = implode('', $copy);
            }
        }
        for ($i = 0; $i + 1 < $n; $i++) {
            foreach (['é', 'ß', 'Ñ', '𝟘'] as $replacement) {
                $values[] = implode('', array_slice($chars, 0, $i)) . $replacement . implode('', array_slice($chars, $i + 2));
            }
        }
        for ($k = 0; $k < 40; $k++) {
            foreach (['0', '9', 'A', 'é', '€', '§'] as $c) {
                $values[] = str_repeat($c, $k);
            }
        }
        // Invalid UTF-8 is a PHP string too.
        $values[] = "\xff\xfe";
        foreach ($values as $value) {
            $result = ZambiaNationalRegistrationCardNumber::validate($value);
            self::assertSame($result === null, ZambiaNationalRegistrationCardNumber::isValid($value));
            $once = ZambiaNationalRegistrationCardNumber::compact($value);
            self::assertSame($once, ZambiaNationalRegistrationCardNumber::compact($once));
            self::assertSame($result, ZambiaNationalRegistrationCardNumber::validate($once));
        }
    }

    public function testErrorsNameTheRuleAndNeverEchoTheInput(): void
    {
        $this->expect('§23456/78/1', ErrorKind::Characters);
        try {
            ZambiaNationalRegistrationCardNumber::parse('§23456/78/1');
            self::fail('parse accepted an invalid value');
        } catch (IdentifierException $e) {
            self::assertSame(ErrorKind::Characters, $e->kind());
            self::assertSame(ErrorKind::Characters->description(), $e->getMessage());
            self::assertStringNotContainsString('§', $e->getMessage());
        }
        self::assertSame('the check digit or check letter does not match', ErrorKind::Checksum->description());
        self::assertSame(
            [ErrorKind::Characters, ErrorKind::Length, ErrorKind::Checksum, ErrorKind::Date, ErrorKind::Structure],
            ErrorKind::cases(),
        );
        foreach (ErrorKind::cases() as $kind) {
            self::assertSame($kind->name, $kind->value);
        }
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    public function testCoversWorkedCases(): void
    {
        $this->expect('12345678', ErrorKind::Length);
        $this->expect('123456/78/4', ErrorKind::Structure);
        $this->expect('479974/11/3', null);
    }
}
