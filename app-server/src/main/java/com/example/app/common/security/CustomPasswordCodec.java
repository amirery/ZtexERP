package com.example.app.common.security;

public final class CustomPasswordCodec {

    private static final String BASE64 = "23456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz~#%&*+-";
    private static final int INVALID = 128;
    private static final int[] UNBASE64_MAP = new int[256];

    static {
        for (int i = 0; i < UNBASE64_MAP.length; i++) {
            UNBASE64_MAP[i] = INVALID;
        }
        int[] netUnbase64 = {
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 58, 128, 59, 60, 128, 128, 128, 61, 62, 128, 63, 128, 128,
                128, 128, 0, 1, 2, 3, 4, 5, 6, 7, 128, 128, 128, 128, 128, 128,
                128, 8, 9, 10, 11, 12, 13, 14, 15, 128, 16, 17, 18, 19, 20, 128,
                21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 128, 128, 128, 128, 128,
                128, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 128, 43, 44, 45,
                46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 128, 128, 128, 57, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
                128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128
        };
        System.arraycopy(netUnbase64, 0, UNBASE64_MAP, 0, netUnbase64.length);
    }

    private CustomPasswordCodec() {
    }

    public static String encode(String source) {
        if (source == null || source.isEmpty()) {
            return ".";
        }

        StringBuilder result = new StringBuilder();
        char[] s4 = new char[4];
        int b = 0;
        int i = 0;
        int j = 1;
        int k = 2;

        while (i < source.length()) {
            int charCode = source.charAt(i);
            b |= ((charCode & 0xC0) >> k);
            k += 2;
            s4[j] = BASE64.charAt(charCode & 0x3F);
            i++;
            j++;

            if (j > 3) {
                s4[0] = BASE64.charAt(b);
                b = 0;
                j = 1;
                k = 2;
                result.append(s4);
            }
        }

        if (j != 1) {
            s4[j] = '.';
            s4[0] = BASE64.charAt(b);
            result.append(s4, 0, j + 1);
        } else {
            result.append('.');
        }

        return result.toString();
    }

    public static String decode(String source) {
        if (source == null || source.isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        int b = 0;
        int i = 0;
        int j = 0;
        int k = 0;

        while (i < source.length() && source.charAt(i) != '.') {
            char current = source.charAt(i);
            int value = current < 256 ? UNBASE64_MAP[current] : INVALID;
            if (value == INVALID) {
                i++;
                continue;
            }

            if (j == 0) {
                b = value;
                k = 2;
            } else {
                int decodedChar = value | ((b << k) & 0xC0);
                result.append((char) decodedChar);
                k += 2;
            }

            j++;
            j &= 3;
            i++;
        }

        return result.toString();
    }

    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null || storedPassword.isEmpty()) {
            return false;
        }
        if (storedPassword.equals(rawPassword)) {
            return true;
        }
        if (storedPassword.equals(encode(rawPassword))) {
            return true;
        }
        return rawPassword.equals(decode(storedPassword));
    }
}
