package com.freshbasket.service;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted PBKDF2 password hashing. */
@org.springframework.stereotype.Component
public class PasswordHasher {
    public String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return encode(salt) + ":" + encode(derive(password, salt));
    }

    public boolean matches(String password, String stored) {
        String[] p = stored.split(":");
        return MessageDigest.isEqual(Base64.getDecoder().decode(p[1]), derive(password, Base64.getDecoder().decode(p[0])));
    }

    private static String encode(byte[] b) { return Base64.getEncoder().encodeToString(b); }

    private static byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
