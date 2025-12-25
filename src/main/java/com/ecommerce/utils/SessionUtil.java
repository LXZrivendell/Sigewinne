package com.ecommerce.utils;

import com.ecommerce.model.User;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Session管理工具类
 */
public class SessionUtil {
    
    private static final Map<String, SessionData> sessions = new ConcurrentHashMap<>();
    private static final long SESSION_TIMEOUT = 30 * 60 * 1000; // 30分钟
    
    public static class SessionData {
        private User user;
        private String csrfToken;
        private String captchaCode;
        private Map<String, Object> attributes;
        private long lastAccessTime;
        
        public SessionData() {
            this.attributes = new ConcurrentHashMap<>();
            this.lastAccessTime = System.currentTimeMillis();
        }
        
        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }
        
        public String getCsrfToken() { return csrfToken; }
        public void setCsrfToken(String csrfToken) { this.csrfToken = csrfToken; }
        
        public String getCaptchaCode() { return captchaCode; }
        public void setCaptchaCode(String captchaCode) { this.captchaCode = captchaCode; }
        
        public Object getAttribute(String key) { return attributes.get(key); }
        public void setAttribute(String key, Object value) { attributes.put(key, value); }
        public void removeAttribute(String key) { attributes.remove(key); }
        
        public long getLastAccessTime() { return lastAccessTime; }
        public void updateAccessTime() { this.lastAccessTime = System.currentTimeMillis(); }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - lastAccessTime > SESSION_TIMEOUT;
        }
    }
    
    public static SessionData getSession(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        SessionData session = sessions.get(sessionId);
        if (session != null && session.isExpired()) {
            sessions.remove(sessionId);
            return null;
        }
        if (session != null) {
            session.updateAccessTime();
        }
        return session;
    }
    
    public static SessionData createSession(String sessionId) {
        SessionData session = new SessionData();
        sessions.put(sessionId, session);
        return session;
    }
    
    public static void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }
    
    public static void cleanExpiredSessions() {
        sessions.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
}
