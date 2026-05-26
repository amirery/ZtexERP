package com.example.app.common.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CustomPasswordCodecTest {

    @Test
    void encodeAndDecodeAsciiRoundTrip() {
        String raw = "Hello123";
        String encoded = CustomPasswordCodec.encode(raw);

        assertEquals(raw, CustomPasswordCodec.decode(encoded));
        assertTrue(CustomPasswordCodec.matches(raw, encoded));
    }

    @Test
    void encodeEmptyReturnsDot() {
        assertEquals(".", CustomPasswordCodec.encode(""));
        assertEquals("", CustomPasswordCodec.decode("."));
    }

    @Test
    void matchesSupportsPlainStoredPassword() {
        assertTrue(CustomPasswordCodec.matches("secret", "secret"));
        assertFalse(CustomPasswordCodec.matches("secret", "other"));
    }
}
