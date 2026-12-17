// The README's code examples, run as tests so that the README cannot drift from the code.
// Generated from the same snippets as the README.
package io.publicprojects.zambia_national_registration_card_number;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ZambiaNationalRegistrationCardNumberReadmeTest {
    /** README: 1. Validate what the user typed */
    @Test
    void tutorial1() {
        String typed = "123456/78/1";
        if (ZambiaNationalRegistrationCardNumber.validate(typed).isEmpty()) {
            // Accept the value.
        }
        assertTrue(ZambiaNationalRegistrationCardNumber.isValid(typed));
    }

    /** README: 2. Tell the user what is wrong */
    @Test
    void tutorial2() {
        java.util.function.Function<ErrorKind, String> message = error -> switch (error) {
                case CHARACTERS -> "This number contains characters that are not allowed.";
                case LENGTH -> "This number has the wrong number of characters.";
                case CHECKSUM -> "This number looks mistyped: its check digit does not match.";
                case DATE -> "The date of birth in this number is not a real date.";
                case STRUCTURE -> "This number does not follow the issuing rules.";
        };

        Optional<ErrorKind> error = ZambiaNationalRegistrationCardNumber.validate("\u00a723456/78/1");
        assertEquals("This number contains characters that are not allowed.", error.map(message).orElse(""));
    }

    /** README: 3. Keep the validated value */
    @Test
    void tutorial3() {
        ZambiaNationalRegistrationCardNumber id = ZambiaNationalRegistrationCardNumber.parse("123456/78/1");
        assertEquals("123456781", id.value());
        assertEquals("stored 9 characters", "stored " + id.value().length() + " characters");
    }

    /** README: 4. Normalize before storing */
    @Test
    void tutorial4() {
        assertEquals("123456781", ZambiaNationalRegistrationCardNumber.compact("123456/78/1"));
    }

    /** README: 5. Check many values at once */
    @Test
    void tutorial5() {
        List<String> inputs = List.of("123456/78/1", "\u00a723456/78/1", "");
        List<String> accepted = inputs.stream().filter(ZambiaNationalRegistrationCardNumber::isValid).toList();
        assertEquals(List.of("123456/78/1"), accepted);

        long problems = inputs.stream().map(ZambiaNationalRegistrationCardNumber::validate).filter(Optional::isPresent).count();
        assertEquals(2, problems);
    }

    /** README: 6. Catch an invalid value */
    @Test
    void tutorial6() {
        IdentifierException thrown = assertThrows(IdentifierException.class, () -> ZambiaNationalRegistrationCardNumber.parse("\u00a723456/78/1"));
        assertEquals(ErrorKind.CHARACTERS, thrown.kind());
        assertTrue(ZambiaNationalRegistrationCardNumber.tryParse("\u00a723456/78/1").isEmpty());
    }
}
