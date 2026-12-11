package com.aracservis.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Şifreler SHA-256 ile özetlenir.
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() { }

    public static String hash(String sifre) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + digest(salt, sifre);
    }

    public static boolean dogrula(String sifre, String saklanan) {
        if (sifre == null || saklanan == null || !saklanan.contains(":")) {
            return false;
        }
        String[] parcalar = saklanan.split(":", 2);
        byte[] salt = Base64.getDecoder().decode(parcalar[0]);
        return MessageDigest.isEqual(
                digest(salt, sifre).getBytes(StandardCharsets.UTF_8),
                parcalar[1].getBytes(StandardCharsets.UTF_8));
    }

    private static String digest(byte[] salt, String sifre) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return Base64.getEncoder().encodeToString(md.digest(sifre.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
