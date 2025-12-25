package com.ecommerce;

import com.ecommerce.controller.MainController;
import com.ecommerce.utils.SessionUtil;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 主应用程序 - HTTP服务器
 */
public class Application {
    
    private static final int PORT = 8080;
    
    public static void main(String[] args) {
        try {
            // 创建HTTP服务器
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            
            // 创建主控制器
            MainController controller = new MainController();
            
            // 设置请求处理器
            server.createContext("/", controller::handleRequest);
            
            // 设置线程池
            server.setExecutor(Executors.newFixedThreadPool(10));
            
            // 启动定时清理过期Session
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(
                SessionUtil::cleanExpiredSessions,
                1, 5, TimeUnit.MINUTES
            );
            
            // 启动服务器
            server.start();
            
            System.out.println("========================================");
            System.out.println("电商购物系统已启动！");
            System.out.println("访问地址: http://localhost:" + PORT);
            System.out.println("管理员账号: admin / admin123");
            System.out.println("========================================");
            
            // 添加关闭钩子
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\n正在关闭服务器...");
                server.stop(0);
                scheduler.shutdown();
                System.out.println("服务器已关闭");
            }));
            
        } catch (IOException e) {
            System.err.println("启动服务器失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
