-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    role VARCHAR(20) DEFAULT 'USER', -- USER 或 ADMIN
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 商品分类表（支持3级分类）
CREATE TABLE IF NOT EXISTS categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100) NOT NULL,
    parent_id INTEGER DEFAULT 0, -- 0表示一级分类
    level INTEGER DEFAULT 1, -- 分类级别：1, 2, 3
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 商品表
CREATE TABLE IF NOT EXISTS products (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    stock INTEGER DEFAULT 0,
    category_id INTEGER,
    image_url VARCHAR(255),
    status VARCHAR(20) DEFAULT 'ACTIVE', -- ACTIVE 或 INACTIVE
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- 购物车表（登录用户）
CREATE TABLE IF NOT EXISTS cart_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    quantity INTEGER DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE(user_id, product_id)
);

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_no VARCHAR(50) UNIQUE NOT NULL,
    user_id INTEGER NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, PAID, SHIPPED, COMPLETED, CANCELLED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 订单详情表
CREATE TABLE IF NOT EXISTS order_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    product_name VARCHAR(200),
    price DECIMAL(10, 2) NOT NULL,
    quantity INTEGER NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 留言表
CREATE TABLE IF NOT EXISTS comments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    product_id INTEGER NOT NULL,
    user_id INTEGER, -- NULL表示匿名留言
    nickname VARCHAR(50), -- 匿名用户昵称
    content TEXT NOT NULL,
    is_anonymous BOOLEAN DEFAULT 0, -- 0: 注册用户, 1: 匿名用户
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_products_category ON products(category_id);
CREATE INDEX IF NOT EXISTS idx_products_status ON products(status);
CREATE INDEX IF NOT EXISTS idx_cart_user ON cart_items(user_id);
CREATE INDEX IF NOT EXISTS idx_orders_user ON orders(user_id);
CREATE INDEX IF NOT EXISTS idx_orders_no ON orders(order_no);
CREATE INDEX IF NOT EXISTS idx_comments_product ON comments(product_id);

-- 插入默认管理员账户（密码：admin123，已使用SHA-256加密）
INSERT OR IGNORE INTO users (id, username, password, email, role) 
VALUES (1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin@ecommerce.com', 'ADMIN');

-- 插入测试分类数据
INSERT OR IGNORE INTO categories (id, name, parent_id, level) VALUES 
(1, '电子产品', 0, 1),
(2, '服装', 0, 1),
(3, '图书', 0, 1),
(4, '手机', 1, 2),
(5, '电脑', 1, 2),
(6, '智能手机', 4, 3),
(7, '功能手机', 4, 3),
(8, '笔记本电脑', 5, 3),
(9, '台式电脑', 5, 3),
(10, '男装', 2, 2),
(11, '女装', 2, 2);

-- 插入测试商品数据
INSERT OR IGNORE INTO products (name, description, price, stock, category_id, image_url, status) VALUES 
('iPhone 15 Pro', '最新款苹果手机，A17芯片，钛金属边框', 7999.00, 50, 6, '/images/iphone15.jpg', 'ACTIVE'),
('华为Mate 60', '华为旗舰手机，麒麟芯片，卫星通信', 6999.00, 30, 6, '/images/mate60.jpg', 'ACTIVE'),
('小米14', '小米旗舰手机，骁龙8 Gen3，徕卡影像', 4999.00, 100, 6, '/images/mi14.jpg', 'ACTIVE'),
('MacBook Pro 16', '苹果笔记本电脑，M3 Max芯片，16GB内存', 19999.00, 20, 8, '/images/macbook.jpg', 'ACTIVE'),
('ThinkPad X1', '商务笔记本，Intel i7，16GB内存', 8999.00, 40, 8, '/images/thinkpad.jpg', 'ACTIVE'),
('Dell XPS 15', '戴尔高端笔记本，4K屏幕，32GB内存', 12999.00, 25, 8, '/images/dell.jpg', 'ACTIVE'),
('诺基亚105', '经典功能手机，超长待机', 199.00, 200, 7, '/images/nokia.jpg', 'ACTIVE'),
('男士T恤', '纯棉舒适T恤，多色可选', 99.00, 500, 10, '/images/tshirt.jpg', 'ACTIVE'),
('女士连衣裙', '夏季清新连衣裙，优雅大方', 299.00, 300, 11, '/images/dress.jpg', 'ACTIVE'),
('算法导论', '经典计算机科学教材', 128.00, 100, 3, '/images/book1.jpg', 'ACTIVE');
