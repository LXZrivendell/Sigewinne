package com.ecommerce.security;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * CSRF防御工具类
 */
public class CSRFUtil {
    
    private static final SecureRandom random = new SecureRandom();
    
    /**
     * 生成CSRF Token
     */
    public static String generateToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    
    /**
     * 验证CSRF Token
     */
    public static boolean validateToken(String sessionToken, String requestToken) {
        if (sessionToken == null || requestToken == null) {
            return false;
        }
        return sessionToken.equals(requestToken);
    }
}
