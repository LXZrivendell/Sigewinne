package com.ecommerce.controller;

import com.ecommerce.dao.*;
import com.ecommerce.model.*;
import com.ecommerce.security.*;
import com.ecommerce.utils.*;
import com.sun.net.httpserver.*;
import java.io.*;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 主控制器 - 处理所有HTTP请求
 */
public class MainController {
    
    private final UserDao userDao = new UserDao();
    private final ProductDao productDao = new ProductDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final CartDao cartDao = new CartDao();
    private final OrderDao orderDao = new OrderDao();
    private final CommentDao commentDao = new CommentDao();
    
    public void handleRequest(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        
        // 设置CORS头
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        
        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }
        
        try {
            // 路由处理
            if (path.equals("/") || path.equals("/index.html")) {
                serveStaticFile(exchange, "index.html");
            } else if (path.startsWith("/static/") || path.startsWith("/css/") || path.startsWith("/js/")) {
                serveStaticFile(exchange, path.substring(1));
            } else if (path.startsWith("/api/")) {
                handleApiRequest(exchange, path, method);
            } else {
                send404(exchange);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, 500, "服务器内部错误: " + e.getMessage());
        }
    }
    
    private void handleApiRequest(HttpExchange exchange, String path, String method) throws IOException {
        String sessionId = getCookie(exchange, "SESSIONID");
        SessionUtil.SessionData session = SessionUtil.getSession(sessionId);
        
        // API路由
        switch (path) {
            // 验证码
            case "/api/captcha":
                if ("GET".equals(method)) generateCaptcha(exchange, sessionId);
                break;
            
            // 用户认证
            case "/api/login":
                if ("POST".equals(method)) login(exchange, sessionId);
                break;
            case "/api/register":
                if ("POST".equals(method)) register(exchange);
                break;
            case "/api/logout":
                if ("POST".equals(method)) logout(exchange, sessionId);
                break;
            case "/api/user/current":
                if ("GET".equals(method)) getCurrentUser(exchange, session);
                break;
            
            // 商品
            case "/api/products":
                if ("GET".equals(method)) getProducts(exchange);
                break;
            case "/api/products/search":
                if ("GET".equals(method)) searchProducts(exchange);
                break;
            
            // 分类
            case "/api/categories":
                if ("GET".equals(method)) getCategories(exchange);
                break;
            
            // 购物车
            case "/api/cart":
                if ("GET".equals(method)) getCart(exchange, session);
                else if ("POST".equals(method)) addToCart(exchange, session);
                break;
            case "/api/cart/update":
                if ("POST".equals(method)) updateCart(exchange, session);
                break;
            case "/api/cart/remove":
                if ("POST".equals(method)) removeFromCart(exchange, session);
                break;
            
            // 订单
            case "/api/orders":
                if ("GET".equals(method)) getOrders(exchange, session);
                else if ("POST".equals(method)) createOrder(exchange, session);
                break;
            
            // 留言
            case "/api/comments":
                if ("GET".equals(method)) getComments(exchange);
                else if ("POST".equals(method)) addComment(exchange, session);
                break;
            case "/api/comments/delete":
                if ("POST".equals(method)) deleteComment(exchange, session);
                break;
            
            // 管理员API
            case "/api/admin/users":
                if ("GET".equals(method)) adminGetUsers(exchange, session);
                break;
            case "/api/admin/products":
                if ("GET".equals(method)) adminGetProducts(exchange, session);
                else if ("POST".equals(method)) adminSaveProduct(exchange, session);
                break;
            case "/api/admin/comments":
                if ("GET".equals(method)) adminGetComments(exchange, session);
                break;
            case "/api/admin/orders":
                if ("GET".equals(method)) adminGetOrders(exchange, session);
                break;
            
            default:
                if (path.matches("/api/products/\\d+")) {
                    int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                    getProductDetail(exchange, id);
                } else {
                    send404(exchange);
                }
        }
    }
    
    // 生成验证码
    private void generateCaptcha(HttpExchange exchange, String sessionId) throws IOException {
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
            setCookie(exchange, "SESSIONID", sessionId);
        }
        
        CaptchaUtil.Captcha captcha = CaptchaUtil.generateCaptcha();
        SessionUtil.SessionData session = SessionUtil.getSession(sessionId);
        if (session == null) {
            session = SessionUtil.createSession(sessionId);
        }
        session.setCaptchaCode(captcha.getCode());
        
        Map<String, String> data = new HashMap<>();
        data.put("image", captcha.getBase64Image());
        
        sendJson(exchange, 200, data);
    }
    
    // 用户登录
    private void login(HttpExchange exchange, String sessionId) throws IOException {
        Map<String, String> params = parsePostParams(exchange);
        String username = XSSUtil.cleanXSS(params.get("username"));
        String password = params.get("password");
        String captcha = params.get("captcha");
        
        // 验证验证码
        SessionUtil.SessionData session = SessionUtil.getSession(sessionId);
        if (session == null || !CaptchaUtil.validateCaptcha(captcha, session.getCaptchaCode())) {
            sendJsonError(exchange, "验证码错误");
            return;
        }
        
        User user = userDao.findByUsername(username);
        if (user == null || !PasswordUtil.verifyPassword(password, user.getPassword())) {
            sendJsonError(exchange, "用户名或密码错误");
            return;
        }
        
        // 登录成功，创建session
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
            setCookie(exchange, "SESSIONID", sessionId);
            session = SessionUtil.createSession(sessionId);
        }
        
        session.setUser(user);
        session.setCsrfToken(CSRFUtil.generateToken());
        
        // 隐藏敏感信息
        user.setPassword(null);
        
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("csrfToken", session.getCsrfToken());
        
        sendJson(exchange, 200, data);
    }
    
    // 用户注册
    private void register(HttpExchange exchange) throws IOException {
        Map<String, String> params = parsePostParams(exchange);
        String username = XSSUtil.cleanXSS(params.get("username"));
        String password = params.get("password");
        String email = XSSUtil.cleanXSS(params.get("email"));
        
        // 验证用户名是否存在
        if (userDao.findByUsername(username) != null) {
            sendJsonError(exchange, "用户名已存在");
            return;
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.hashPassword(password));
        user.setEmail(email);
        user.setRole("USER");
        
        if (userDao.insert(user)) {
            sendJsonSuccess(exchange, "注册成功");
        } else {
            sendJsonError(exchange, "注册失败");
        }
    }
    
    // 用户登出
    private void logout(HttpExchange exchange, String sessionId) throws IOException {
        if (sessionId != null) {
            SessionUtil.removeSession(sessionId);
        }
        setCookie(exchange, "SESSIONID", "");
        sendJsonSuccess(exchange, "登出成功");
    }
    
    // 获取当前用户
    private void getCurrentUser(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (session == null || session.getUser() == null) {
            sendJsonError(exchange, "未登录");
            return;
        }
        
        User user = session.getUser();
        user.setPassword(null);
        sendJson(exchange, 200, user);
    }
    
    // 获取商品列表
    private void getProducts(HttpExchange exchange) throws IOException {
        Map<String, String> params = parseQueryParams(exchange);
        int page = Integer.parseInt(params.getOrDefault("page", "1"));
        int pageSize = Integer.parseInt(params.getOrDefault("pageSize", "12"));
        String categoryId = params.get("categoryId");
        
        int offset = (page - 1) * pageSize;
        List<Product> products;
        int total;
        
        if (categoryId != null && !categoryId.isEmpty()) {
            int cid = Integer.parseInt(categoryId);
            // 支持按照分类及其所有子分类进行过滤
            List<Integer> categoryIds = getCategoryAndDescendantIds(cid);
            products = productDao.findByCategoryIds(categoryIds, pageSize, offset);
            total = productDao.countByCategoryIds(categoryIds);
        } else {
            products = productDao.findAll(pageSize, offset);
            total = productDao.count();
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", products);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        
        sendJson(exchange, 200, data);
    }
    
    // 递归获取某个分类及其所有子分类ID，用于商品筛选
    private List<Integer> getCategoryAndDescendantIds(int categoryId) {
        List<Category> categories = categoryDao.findAll();
        Map<Integer, List<Integer>> childrenMap = new HashMap<>();
        for (Category cat : categories) {
            int parentId = cat.getParentId() != null ? cat.getParentId() : 0;
            childrenMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(cat.getId());
        }
        List<Integer> result = new ArrayList<>();
        collectCategoryIds(categoryId, childrenMap, result);
        return result;
    }
    
    private void collectCategoryIds(int categoryId, Map<Integer, List<Integer>> childrenMap, List<Integer> result) {
        if (!result.contains(categoryId)) {
            result.add(categoryId);
        }
        List<Integer> children = childrenMap.get(categoryId);
        if (children != null) {
            for (Integer childId : children) {
                collectCategoryIds(childId, childrenMap, result);
            }
        }
    }
    
    // 搜索商品
    private void searchProducts(HttpExchange exchange) throws IOException {
        Map<String, String> params = parseQueryParams(exchange);
        String keyword = XSSUtil.cleanXSS(params.get("keyword"));
        int page = Integer.parseInt(params.getOrDefault("page", "1"));
        int pageSize = Integer.parseInt(params.getOrDefault("pageSize", "12"));
        
        int offset = (page - 1) * pageSize;
        List<Product> products = productDao.search(keyword, pageSize, offset);
        int total = productDao.countByKeyword(keyword);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", products);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        
        sendJson(exchange, 200, data);
    }
    
    // 获取商品详情
    private void getProductDetail(HttpExchange exchange, int id) throws IOException {
        Product product = productDao.findById(id);
        if (product == null) {
            send404(exchange);
            return;
        }
        
        sendJson(exchange, 200, product);
    }
    
    // 获取分类列表
    private void getCategories(HttpExchange exchange) throws IOException {
        List<Category> categories = categoryDao.findAll();
        
        // 构建树形结构
        Map<Integer, Category> categoryMap = new HashMap<>();
        List<Category> rootCategories = new ArrayList<>();
        
        for (Category cat : categories) {
            categoryMap.put(cat.getId(), cat);
        }
        
        for (Category cat : categories) {
            if (cat.getParentId() == 0) {
                rootCategories.add(cat);
            } else {
                Category parent = categoryMap.get(cat.getParentId());
                if (parent != null) {
                    parent.addChild(cat);
                }
            }
        }
        
        sendJson(exchange, 200, rootCategories);
    }
    
    // 获取购物车
    private void getCart(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (session == null || session.getUser() == null) {
            // 未登录，返回session中的购物车
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> sessionCart = 
                (List<Map<String, Object>>) (session != null ? session.getAttribute("cart") : null);
            if (sessionCart == null) {
                sessionCart = new ArrayList<>();
            }
            sendJson(exchange, 200, sessionCart);
            return;
        }
        
        List<CartItem> items = cartDao.findByUserId(session.getUser().getId());
        sendJson(exchange, 200, items);
    }
    
    // 添加到购物车
    private void addToCart(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        Map<String, String> params = parsePostParams(exchange);
        int productId = Integer.parseInt(params.get("productId"));
        int quantity = Integer.parseInt(params.getOrDefault("quantity", "1"));
        
        if (session == null || session.getUser() == null) {
            // 未登录，存储到session
            String sessionId = UUID.randomUUID().toString();
            setCookie(exchange, "SESSIONID", sessionId);
            session = SessionUtil.createSession(sessionId);
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> cart = 
                (List<Map<String, Object>>) session.getAttribute("cart");
            if (cart == null) {
                cart = new ArrayList<>();
                session.setAttribute("cart", cart);
            }
            
            // 查找商品
            Product product = productDao.findById(productId);
            if (product == null) {
                sendJsonError(exchange, "商品不存在");
                return;
            }
            
            // 检查是否已在购物车中
            boolean found = false;
            for (Map<String, Object> item : cart) {
                if ((Integer) item.get("productId") == productId) {
                    item.put("quantity", (Integer) item.get("quantity") + quantity);
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                Map<String, Object> item = new HashMap<>();
                item.put("productId", productId);
                item.put("productName", product.getName());
                item.put("price", product.getPrice());
                item.put("quantity", quantity);
                item.put("imageUrl", product.getImageUrl());
                cart.add(item);
            }
            
            sendJsonSuccess(exchange, "已添加到购物车");
            return;
        }
        
        // 已登录，存储到数据库
        CartItem existing = cartDao.findByUserAndProduct(session.getUser().getId(), productId);
        if (existing != null) {
            cartDao.updateQuantity(session.getUser().getId(), productId, existing.getQuantity() + quantity);
        } else {
            CartItem item = new CartItem();
            item.setUserId(session.getUser().getId());
            item.setProductId(productId);
            item.setQuantity(quantity);
            cartDao.insert(item);
        }
        
        sendJsonSuccess(exchange, "已添加到购物车");
    }
    
    // 更新购物车
    private void updateCart(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (session == null || session.getUser() == null) {
            sendJsonError(exchange, "请先登录");
            return;
        }
        
        Map<String, String> params = parsePostParams(exchange);
        int productId = Integer.parseInt(params.get("productId"));
        int quantity = Integer.parseInt(params.get("quantity"));
        
        if (cartDao.updateQuantity(session.getUser().getId(), productId, quantity)) {
            sendJsonSuccess(exchange, "更新成功");
        } else {
            sendJsonError(exchange, "更新失败");
        }
    }
    
    // 从购物车删除
    private void removeFromCart(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (session == null || session.getUser() == null) {
            sendJsonError(exchange, "请先登录");
            return;
        }
        
        Map<String, String> params = parsePostParams(exchange);
        int productId = Integer.parseInt(params.get("productId"));
        
        if (cartDao.delete(session.getUser().getId(), productId)) {
            sendJsonSuccess(exchange, "删除成功");
        } else {
            sendJsonError(exchange, "删除失败");
        }
    }
    
    // 创建订单
    private void createOrder(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (session == null || session.getUser() == null) {
            sendJsonError(exchange, "请先登录");
            return;
        }
        
        List<CartItem> cartItems = cartDao.findByUserId(session.getUser().getId());
        if (cartItems.isEmpty()) {
            sendJsonError(exchange, "购物车为空");
            return;
        }
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(session.getUser().getId());
        order.setStatus("PENDING");
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setPrice(cartItem.getProductPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSubtotal(cartItem.getSubtotal());
            order.addItem(orderItem);
            
            totalAmount = totalAmount.add(cartItem.getSubtotal());
        }
        
        order.setTotalAmount(totalAmount);
        
        if (orderDao.insert(order)) {
            // 清空购物车
            cartDao.clearCart(session.getUser().getId());
            sendJson(exchange, 200, order);
        } else {
            sendJsonError(exchange, "创建订单失败");
        }
    }
    
    // 获取订单列表
    private void getOrders(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (session == null || session.getUser() == null) {
            sendJsonError(exchange, "请先登录");
            return;
        }
        
        List<Order> orders = orderDao.findByUserId(session.getUser().getId());
        sendJson(exchange, 200, orders);
    }
    
    // 获取留言
    private void getComments(HttpExchange exchange) throws IOException {
        Map<String, String> params = parseQueryParams(exchange);
        int productId = Integer.parseInt(params.get("productId"));
        int page = Integer.parseInt(params.getOrDefault("page", "1"));
        int pageSize = Integer.parseInt(params.getOrDefault("pageSize", "10"));
        
        int offset = (page - 1) * pageSize;
        List<Comment> comments = commentDao.findByProductId(productId, pageSize, offset);
        int total = commentDao.countByProductId(productId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", comments);
        data.put("total", total);
        
        sendJson(exchange, 200, data);
    }
    
    // 添加留言
    private void addComment(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        Map<String, String> params = parsePostParams(exchange);
        int productId = Integer.parseInt(params.get("productId"));
        String content = XSSUtil.cleanXSS(params.get("content"));
        String nickname = XSSUtil.cleanXSS(params.get("nickname"));
        String captcha = params.get("captcha");
        
        Comment comment = new Comment();
        comment.setProductId(productId);
        comment.setContent(content);
        
        if (session != null && session.getUser() != null) {
            // 注册用户留言
            comment.setUserId(session.getUser().getId());
            comment.setIsAnonymous(false);
        } else {
            // 匿名留言，需要验证码
            if (session == null || !CaptchaUtil.validateCaptcha(captcha, session.getCaptchaCode())) {
                sendJsonError(exchange, "验证码错误");
                return;
            }
            comment.setNickname(nickname);
            comment.setIsAnonymous(true);
        }
        
        if (commentDao.insert(comment)) {
            sendJsonSuccess(exchange, "留言成功");
        } else {
            sendJsonError(exchange, "留言失败");
        }
    }
    
    // 删除留言
    private void deleteComment(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (session == null || session.getUser() == null) {
            sendJsonError(exchange, "请先登录");
            return;
        }
        
        Map<String, String> params = parsePostParams(exchange);
        int commentId = Integer.parseInt(params.get("commentId"));
        
        Comment comment = commentDao.findById(commentId);
        if (comment == null) {
            sendJsonError(exchange, "留言不存在");
            return;
        }
        
        // 检查权限：只能删除自己的留言或管理员
        User user = session.getUser();
        if (!user.isAdmin() && !comment.getUserId().equals(user.getId())) {
            sendJsonError(exchange, "无权删除");
            return;
        }
        
        if (commentDao.delete(commentId)) {
            sendJsonSuccess(exchange, "删除成功");
        } else {
            sendJsonError(exchange, "删除失败");
        }
    }
    
    // 管理员：获取用户列表
    private void adminGetUsers(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (!checkAdmin(session)) {
            sendJsonError(exchange, "无权访问");
            return;
        }
        
        List<User> users = userDao.findAll();
        users.forEach(u -> u.setPassword(null));
        sendJson(exchange, 200, users);
    }
    
    // 管理员：获取商品列表
    private void adminGetProducts(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (!checkAdmin(session)) {
            sendJsonError(exchange, "无权访问");
            return;
        }
        
        List<Product> products = productDao.findAll(1000, 0);
        sendJson(exchange, 200, products);
    }
    
    // 管理员：保存商品
    private void adminSaveProduct(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (!checkAdmin(session)) {
            sendJsonError(exchange, "无权访问");
            return;
        }
        
        Map<String, String> params = parsePostParams(exchange);
        Product product = new Product();
        
        if (params.containsKey("id") && !params.get("id").isEmpty()) {
            product.setId(Integer.parseInt(params.get("id")));
        }
        
        product.setName(XSSUtil.cleanXSS(params.get("name")));
        product.setDescription(XSSUtil.cleanXSS(params.get("description")));
        product.setPrice(new BigDecimal(params.get("price")));
        product.setStock(Integer.parseInt(params.get("stock")));
        product.setCategoryId(Integer.parseInt(params.get("categoryId")));
        product.setImageUrl(params.get("imageUrl"));
        product.setStatus(params.getOrDefault("status", "ACTIVE"));
        
        boolean success = product.getId() == null ? productDao.insert(product) : productDao.update(product);
        
        if (success) {
            sendJsonSuccess(exchange, "保存成功");
        } else {
            sendJsonError(exchange, "保存失败");
        }
    }
    
    // 管理员：获取留言列表
    private void adminGetComments(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (!checkAdmin(session)) {
            sendJsonError(exchange, "无权访问");
            return;
        }
        
        List<Comment> comments = commentDao.findAll();
        sendJson(exchange, 200, comments);
    }
    
    // 管理员：获取订单列表
    private void adminGetOrders(HttpExchange exchange, SessionUtil.SessionData session) throws IOException {
        if (!checkAdmin(session)) {
            sendJsonError(exchange, "无权访问");
            return;
        }
        
        List<Order> orders = orderDao.findAll();
        sendJson(exchange, 200, orders);
    }
    
    // 工具方法
    private boolean checkAdmin(SessionUtil.SessionData session) {
        return session != null && session.getUser() != null && session.getUser().isAdmin();
    }
    
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
    
    private Map<String, String> parseQueryParams(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = new HashMap<>();
        if (query != null) {
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                if (pair.length == 2) {
                    params.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8), 
                              URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
                }
            }
        }
        return params;
    }
    
    private Map<String, String> parsePostParams(HttpExchange exchange) throws IOException {
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        String body = br.lines().reduce("", (a, b) -> a + b);
        
        Map<String, String> params = new HashMap<>();
        if (body.startsWith("{")) {
            // JSON格式
            @SuppressWarnings("unchecked")
            Map<String, Object> json = JsonResponse.fromJson(body, Map.class);
            json.forEach((k, v) -> {
                if (v != null) {
                    // 处理数字类型，如果是Double则转为整数字符串
                    if (v instanceof Double) {
                        params.put(k, String.valueOf(((Double) v).intValue()));
                    } else {
                        params.put(k, v.toString());
                    }
                } else {
                    params.put(k, null);
                }
            });
        } else {
            // 表单格式
            for (String param : body.split("&")) {
                String[] pair = param.split("=");
                if (pair.length == 2) {
                    params.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                              URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
                }
            }
        }
        return params;
    }
    
    private String getCookie(HttpExchange exchange, String name) {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies != null) {
            for (String cookie : cookies.split(";")) {
                String[] parts = cookie.trim().split("=");
                if (parts.length == 2 && parts[0].equals(name)) {
                    return parts[1];
                }
            }
        }
        return null;
    }
    
    private void setCookie(HttpExchange exchange, String name, String value) {
        exchange.getResponseHeaders().add("Set-Cookie", 
            name + "=" + value + "; Path=/; Max-Age=3600; HttpOnly");
    }
    
    private void serveStaticFile(HttpExchange exchange, String path) throws IOException {
        Path filePath = Paths.get("src/main/resources", path);
        if (!Files.exists(filePath)) {
            send404(exchange);
            return;
        }
        
        String contentType = getContentType(path);
        byte[] content = Files.readAllBytes(filePath);
        
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, content.length);
        exchange.getResponseBody().write(content);
        exchange.getResponseBody().close();
    }
    
    private String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=UTF-8";
        if (path.endsWith(".css")) return "text/css; charset=UTF-8";
        if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (path.endsWith(".json")) return "application/json; charset=UTF-8";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }
    
    private void sendJson(HttpExchange exchange, int code, Object data) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", data);
        
        String json = JsonResponse.toJson(response);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
    
    private void sendJsonSuccess(HttpExchange exchange, String message) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        
        String json = JsonResponse.toJson(response);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
    
    private void sendJsonError(HttpExchange exchange, String message) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        
        String json = JsonResponse.toJson(response);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
    
    private void sendError(HttpExchange exchange, int code, String message) throws IOException {
        byte[] response = message.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, response.length);
        exchange.getResponseBody().write(response);
        exchange.getResponseBody().close();
    }
    
    private void send404(HttpExchange exchange) throws IOException {
        String response = "404 Not Found";
        exchange.sendResponseHeaders(404, response.length());
        exchange.getResponseBody().write(response.getBytes());
        exchange.getResponseBody().close();
    }
}
