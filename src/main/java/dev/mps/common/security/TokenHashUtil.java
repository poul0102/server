package dev.mps.common.security;

import java.security.MessageDigest;
import java.util.Base64;

public class TokenHashUtil {

    public static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("토큰 해싱 실패", e);
        }
    }
}
