# 电商购物系统

一个完整的前后端交互式电商购物系统，使用Java 21、JDBC直连SQLite数据库开发。

## 系统功能

### 用户功能
- ✅ 用户注册、登录（带验证码）
- ✅ 持久化登录（Cookie + Session）
- ✅ 商品浏览、搜索
- ✅ 商品分类筛选（3级分类）
- ✅ 购物车管理（登录/未登录状态）
- ✅ 订单创建和查看
- ✅ 商品留言（注册用户/匿名）
- ✅ 留言管理（编辑、删除）

### 管理员功能
- ✅ 用户管理
- ✅ 商品管理（增删改查）
- ✅ 订单管理
- ✅ 留言管理

### 安全功能
- ✅ SQL注入防御（PreparedStatement）
- ✅ XSS攻击防御（输入过滤和HTML转义）
- ✅ CSRF防御（Token验证）
- ✅ 密码加密（SHA-256）
- ✅ 验证码验证

## 技术栈

### 后端
- Java 21
- JDBC (SQLite直连)
- HttpServer (JDK内置，不使用Tomcat)
- Gson (JSON处理)

### 前端
- HTML5 + CSS3
- 原生JavaScript (ES6+)
- Ajax异步请求
- 响应式设计

## 项目结构

```
Sigewinne/
├── database/
│   ├── init.sql                 # 数据库初始化脚本
│   └── ecommerce.db             # SQLite数据库文件（自动创建）
├── src/main/java/com/ecommerce/
│   ├── model/                   # 实体类
│   │   ├── User.java
│   │   ├── Product.java
│   │   ├── Category.java
│   │   ├── CartItem.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── Comment.java
│   ├── dao/                     # 数据访问层
│   │   ├── UserDao.java
│   │   ├── ProductDao.java
│   │   ├── CategoryDao.java
│   │   ├── CartDao.java
│   │   ├── OrderDao.java
│   │   └── CommentDao.java
│   ├── security/                # 安全相关
│   │   ├── PasswordUtil.java   # 密码加密
│   │   ├── XSSUtil.java        # XSS防御
│   │   └── CSRFUtil.java       # CSRF防御
│   ├── utils/                   # 工具类
│   │   ├── DatabaseUtil.java   # 数据库连接
│   │   ├── SessionUtil.java    # Session管理
│   │   ├── CaptchaUtil.java    # 验证码生成
│   │   └── JsonResponse.java   # JSON响应
│   ├── controller/              # 控制器
│   │   └── MainController.java # 主控制器
│   └── Application.java         # 主程序入口
├── src/main/resources/
│   ├── index.html              # 主页面
│   └── static/
│       ├── css/
│       │   └── style.css       # 样式文件
│       └── js/
│           └── app.js          # 前端脚本
├── lib/                         # 依赖库（自动下载）
│   ├── sqlite-jdbc-*.jar
│   └── gson-*.jar
├── build.sh                     # 编译脚本
└── run.sh                       # 启动脚本
```

## 快速开始

### 1. 编译项目

```bash
./build.sh
```

该脚本会：
- 自动下载SQLite JDBC驱动和Gson库
- 编译所有Java源代码

### 2. 运行项目

```bash
./run.sh
```

或者直接运行：

```bash
java -cp "build/classes:lib/*" com.ecommerce.Application
```

### 3. 访问系统

浏览器打开：http://localhost:8080

默认管理员账号：
- 用户名: `admin`
- 密码: `admin123`

## 功能说明

### 1. 用户认证
- 登录时需要输入验证码
- 使用Cookie保存SessionID
- Session超时时间：30分钟
- 密码使用SHA-256加密存储

### 2. 商品管理
- 支持3级分类（如：电子产品 > 手机 > 智能手机）
- 支持模糊搜索（搜索商品名称或描述）
- 支持分页显示
- 支持按分类筛选

### 3. 购物车
- 未登录用户：购物车存储在Session中
- 已登录用户：购物车存储在数据库中
- 支持修改商品数量
- 支持删除商品

### 4. 订单系统
- 自动生成唯一订单号
- 记录订单时间、用户信息
- 支持订单状态管理
- 下单后自动清空购物车

### 5. 留言系统
- 注册用户：直接留言
- 匿名用户：需要输入昵称和验证码
- 支持编辑和删除（仅限本人或管理员）
- 按时间倒序显示
- 支持分页

### 6. 管理员后台
- 用户管理：查看所有用户信息
- 商品管理：增删改查商品
- 订单管理：查看所有订单
- 留言管理：查看和删除留言

## 安全特性

### 1. SQL注入防御
- 所有数据库操作使用`PreparedStatement`
- 参数化查询，避免SQL拼接

### 2. XSS防御
- 用户输入经过XSSUtil过滤
- 前端显示时进行HTML转义
- 移除危险的脚本模式

### 3. CSRF防御
- 生成随机CSRF Token
- 关键操作验证Token
- Token存储在Session中

### 4. 密码安全
- 使用SHA-256单向加密
- 密码不可逆，无法还原明文

### 5. 验证码
- 动态生成图形验证码
- 防止暴力破解和恶意提交

## 数据库设计

系统使用SQLite数据库，包含以下表：

1. **users** - 用户表
2. **categories** - 商品分类表
3. **products** - 商品表
4. **cart_items** - 购物车表
5. **orders** - 订单表
6. **order_items** - 订单详情表
7. **comments** - 留言表

详见 `database/init.sql`

## 前后端交互

### 同步交互
- 表单提交（登录、注册）
- 使用`form`标签的`onsubmit`事件

### 异步交互
- AJAX请求（所有API调用）
- 使用`fetch` API
- 数据格式：JSON

### API端点示例

```
POST   /api/login           # 用户登录
POST   /api/register        # 用户注册
GET    /api/products        # 获取商品列表
GET    /api/categories      # 获取分类列表
POST   /api/cart            # 添加到购物车
POST   /api/orders          # 创建订单
POST   /api/comments        # 提交留言
GET    /api/captcha         # 获取验证码
```

## 错误处理

系统实现了友好的错误提示：

1. **HTTP错误码**
   - 200: 成功
   - 404: 资源不found
   - 500: 服务器错误

2. **业务错误**
   - JSON格式返回 `{success: false, message: "错误信息"}`
   - 前端使用`alert`提示用户

3. **异常处理**
   - 后端捕获所有异常
   - 记录日志到控制台
   - 返回友好的错误信息

## 注意事项

1. 首次运行会自动创建数据库和初始化数据
2. 系统已包含测试数据（商品、分类等）
3. 端口号默认为8080，确保端口未被占用
4. 建议使用Java 21或更高版本
5. 浏览器建议使用Chrome、Firefox或Edge

## 扩展建议

1. 添加商品图片上传功能
2. 实现支付接口集成
3. 添加订单物流跟踪
4. 实现商品评分功能
5. 添加用户个人中心
6. 实现站内消息通知
7. 添加数据统计和报表

## 开发者

学号：8208231103

## 许可证

MIT License
