import Foundation
import XCTest
import PublicProjectsZambiaNationalRegistrationCardNumber

final class ZambiaNationalRegistrationCardNumberTests: XCTestCase {
    /// Every worked example in spec/index.md, with its documented result (nil when valid).
    let worked: [(String, ErrorKind?)] = [
        ("123456/78/1", nil),
        ("12345678", .length),
        ("123456/78/4", .structure),
        ("479974/11/3", nil),
        ("§23456/78/1", .characters),
    ]

    /// Asserts the result of `validate` for one value; nil means valid.
    func expect(_ value: String, _ want: ErrorKind?, file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertEqual(ZambiaNationalRegistrationCardNumber.validate(value), want, "validate(\(value.debugDescription))", file: file, line: line)
    }

    /// Asserts that two strings have the same UTF-8 bytes (String == would allow canonical
    /// equivalents).
    func sameBytes(_ a: String, _ b: String, file: StaticString = #filePath, line: UInt = #line) {
        XCTAssertEqual(Array(a.utf8), Array(b.utf8), "\(a.debugDescription) != \(b.debugDescription)", file: file, line: line)
    }

    func testExampleIsValidAndEveryConstructorAgrees() throws {
        expect("123456/78/1", nil)
        XCTAssertTrue(ZambiaNationalRegistrationCardNumber.isValid("123456/78/1"))
        let id = try ZambiaNationalRegistrationCardNumber.parse("123456/78/1")
        sameBytes(id.value, ZambiaNationalRegistrationCardNumber.compact("123456/78/1"))
        sameBytes(id.value, "123456781")
        sameBytes(id.description, id.value)
        XCTAssertEqual(ZambiaNationalRegistrationCardNumber("123456/78/1"), id)
        XCTAssertEqual(ZambiaNationalRegistrationCardNumber(id.description), id)
        XCTAssertEqual(try ZambiaNationalRegistrationCardNumber.parse(ZambiaNationalRegistrationCardNumber.compact("123456/78/1")), id, "two spellings of one identifier differ")
        XCTAssertEqual(Set([id, try ZambiaNationalRegistrationCardNumber.parse(ZambiaNationalRegistrationCardNumber.compact("123456/78/1"))]).count, 1)
        XCTAssertFalse(id < id)
        let data = try JSONEncoder().encode([id])
        let encoder = JSONEncoder()
        encoder.outputFormatting = .withoutEscapingSlashes
        XCTAssertEqual(String(decoding: try encoder.encode([id]), as: UTF8.self), "[\"123456781\"]")
        XCTAssertEqual(try JSONDecoder().decode([ZambiaNationalRegistrationCardNumber].self, from: data), [id])
        XCTAssertThrowsError(try JSONDecoder().decode([ZambiaNationalRegistrationCardNumber].self, from: Data("[\"§23456/78/1\"]".utf8)))
    }

    func testWorkedExamples() {
        for (value, want) in worked {
            expect(value, want)
            XCTAssertEqual(ZambiaNationalRegistrationCardNumber.isValid(value), want == nil, "isValid(\(value.debugDescription)) disagrees with validate")
            XCTAssertEqual(ZambiaNationalRegistrationCardNumber(value) == nil, want != nil)
            do {
                let id = try ZambiaNationalRegistrationCardNumber.parse(value)
                XCTAssertNil(want, "parse(\(value.debugDescription)) accepted")
                sameBytes(id.value, ZambiaNationalRegistrationCardNumber.compact(value))
            } catch {
                XCTAssertEqual(error as? ErrorKind, want, "parse(\(value.debugDescription)) threw \(error)")
            }
        }
    }

    func testCompactIsIdempotent() {
        for (value, want) in worked {
            let once = ZambiaNationalRegistrationCardNumber.compact(value)
            sameBytes(ZambiaNationalRegistrationCardNumber.compact(once), once)
            expect(once, want)
        }
    }

    func testValidationIsTotal() {
        let scalars = Array("123456/78/1".unicodeScalars)
        let replacements: [Unicode.Scalar] = ["é", "€", "𝟘", "\u{0}", "a", "Z", "-", " ", "\u{301}"]
        for i in scalars.indices {
            for r in replacements {
                var copied = scalars
                copied[i] = r
                let value = String(String.UnicodeScalarView(copied))
                _ = ZambiaNationalRegistrationCardNumber.validate(value)
                _ = ZambiaNationalRegistrationCardNumber.compact(value)
                _ = ZambiaNationalRegistrationCardNumber(value)
            }
        }
        for i in 0..<max(scalars.count - 1, 0) {
            for r in ["é", "ß", "Ñ", "𝟘", "e\u{301}", "🇬🇧"] {
                let value = String(String.UnicodeScalarView(scalars[..<i])) + r + String(String.UnicodeScalarView(scalars[(i + 2)...]))
                _ = ZambiaNationalRegistrationCardNumber.validate(value)
            }
        }
        for n in 0..<40 {
            for c in ["0", "9", "A", "é", "€", "§"] {
                _ = ZambiaNationalRegistrationCardNumber.validate(String(repeating: c, count: n))
            }
        }
        // Swift strings are always valid Unicode; decoding invalid UTF-8 gives U+FFFD.
        _ = ZambiaNationalRegistrationCardNumber.validate(String(decoding: [0xFF, 0xFE], as: UTF8.self))
    }

    func testErrorsNameTheRuleAndNeverEchoTheInput() {
        let error = ZambiaNationalRegistrationCardNumber.validate("§23456/78/1")
        XCTAssertEqual(error, .characters)
        XCTAssertEqual(error?.description, "characters that cannot appear in this identifier")
        XCTAssertFalse(String(describing: error).contains("§"))
        XCTAssertEqual(ErrorKind.checksum.description, "the check digit or check letter does not match")
        XCTAssertEqual(ErrorKind.allCases.map(\.rawValue), ["Characters", "Length", "Checksum", "Date", "Structure"])
    }

    // Scheme-specific cases, ported from the Rust crate's tests.

    func testCoversWorkedCases() {
        expect("12345678", .length)
        expect("123456/78/4", .structure)
        expect("479974/11/3", nil)
    }
}
