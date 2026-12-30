package software.ulpgc.attendance.authentication.infrastructure.adapters.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;

class HmacSigner {
    private static final String ALGORITHM = "HmacSHA256";
    private static final int MIN_SECRET_BYTES = 32;

    private final SecretKeySpec key;

    HmacSigner(String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES)
            throw new IllegalArgumentException("TOKEN_SECRET must have at least " + MIN_SECRET_BYTES + " bytes.");
        this.key = new SecretKeySpec(bytes, ALGORITHM);
    }

    byte[] sign(String text) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            return mac.doFinal(text.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new UnsupportedOperationException("HMAC-SHA256 is not available in this JVM.", e);
        }
    }

    boolean verifies(String text, byte[] signature) {
        return MessageDigest.isEqual(sign(text), signature);
    }
}
