package com.ecommerce.utils;

import com.ecommerce.model.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * JSON响应工具类
 */
public class JsonResponse {
    
    private static final Gson gson = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create();
    
    public static void success(OutputStream out, Object data) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", data);
        writeJson(out, response);
    }
    
    public static void success(OutputStream out, String message) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        writeJson(out, response);
    }
    
    public static void error(OutputStream out, String message) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        writeJson(out, response);
    }
    
    public static void error(OutputStream out, int code, String message) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("code", code);
        response.put("message", message);
        writeJson(out, response);
    }
    
    private static void writeJson(OutputStream out, Object data) throws IOException {
        String json = gson.toJson(data);
        out.write(json.getBytes(StandardCharsets.UTF_8));
    }
    
    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }
    
    public static <T> T fromJson(String json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }
}
