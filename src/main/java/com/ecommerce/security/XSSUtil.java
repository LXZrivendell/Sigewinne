package com.ecommerce.security;

import java.util.regex.Pattern;

/**
 * XSS攻击防御工具类
 */
public class XSSUtil {
    
    private static final Pattern[] SCRIPT_PATTERNS = {
        Pattern.compile("<script>(.*?)</script>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("src[\r\n]*=[\r\n]*\\'(.*?)\\'", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("src[\r\n]*=[\r\n]*\\\"(.*?)\\\"", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("</script>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
        Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
        Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL)
    };
    
    /**
     * 清理XSS攻击字符
     */
    public static String cleanXSS(String value) {
        if (value == null) {
            return null;
        }
        
        // HTML编码特殊字符
        value = value.replace("<", "&lt;").replace(">", "&gt;");
        value = value.replace("\"", "&quot;").replace("'", "&#x27;");
        value = value.replace("/", "&#x2F;");
        
        // 移除可能的脚本模式
        for (Pattern pattern : SCRIPT_PATTERNS) {
            value = pattern.matcher(value).replaceAll("");
        }
        
        return value;
    }
    
    /**
     * 验证输入是否安全
     */
    public static boolean isSafe(String value) {
        if (value == null) {
            return true;
        }
        
        for (Pattern pattern : SCRIPT_PATTERNS) {
            if (pattern.matcher(value).find()) {
                return false;
            }
        }
        
        return true;
    }
}
