package dev.joshi.inbox;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PrivacyTest {
 @Test void mask(){assertEquals("Call [number] or [email]",Privacy.clean("Call +91 90000 12345 or me@example.org"));}
 @Test void empty(){assertThrows(IllegalArgumentException.class,()->Privacy.clean(" "));}
}
