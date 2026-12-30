package software.ulpgc.attendance.authentication.infrastructure.adapters.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class Base64Url {
    private Base64Url() {
    }

    static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String encode(String text) {
        return encode(text.getBytes(StandardCharsets.UTF_8));
    }

    static byte[] decode(String text) {
        return Base64.getUrlDecoder().decode(text);
    }

    static String decodeText(String text) {
        return new String(decode(text), StandardCharsets.UTF_8);
    }
}
