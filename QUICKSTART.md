# 快速开始指南

## 系统概述

这是一个完整的电商购物系统，实现了以下功能：
- ✅ 用户注册、登录（带验证码）
- ✅ 商品浏览、搜索、分类筛选
- ✅ 购物车管理
- ✅ 订单创建和管理
- ✅ 商品留言系统
- ✅ 管理员后台
- ✅ SQL注入、XSS、CSRF防御

## 启动步骤

### 1. 编译项目

```bash
cd /home/mio/lxzl/web_assignment/Sigewinne
./build.sh
```

这将自动下载所需的依赖库并编译项目。

### 2. 启动服务器

```bash
./run.sh
```

或者直接运行：

```bash
java -cp "build/classes:lib/*" com.ecommerce.Application
```

### 3. 访问系统

打开浏览器，访问：http://localhost:8080

## 默认账号

**管理员账号：**
- 用户名: `admin`
- 密码: `admin123`

**测试数据：**
系统已预置以下测试数据：
- 3个一级分类
- 11个分类（包含子分类）
- 10个测试商品

## 主要功能演示

### 1. 浏览商品
- 打开首页即可看到商品列表
- 点击顶部分类按钮筛选商品
- 使用搜索框搜索商品

### 2. 用户注册和登录
- 点击右上角"登录"按钮
- 切换到"注册"标签进行注册
- 或使用管理员账号 admin/admin123 登录

### 3. 添加购物车
- 点击商品卡片上的"加入购物车"按钮
- 或点击商品查看详情后再添加

### 4. 查看购物车
- 点击导航栏的"购物车"链接
- 可以修改商品数量或删除商品

### 5. 创建订单
- 登录后，购物车有商品时
- 点击"结算"按钮创建订单

### 6. 查看订单
- 点击"我的订单"查看所有订单
- 显示订单号、时间、商品明细、金额等

### 7. 商品留言
- 点击商品卡片打开详情页
- 滚动到留言区域
- 登录用户直接留言
- 未登录用户需填写昵称和验证码

### 8. 管理员后台
- 使用admin账号登录
- 点击"管理后台"按钮
- 可管理用户、商品、订单、留言

## 技术特点

### 后端技术
- **语言**: Java 21
- **数据库**: SQLite (JDBC直连)
- **HTTP服务器**: JDK内置HttpServer (不使用Tomcat)
- **JSON处理**: Gson
- **安全**: SHA-256密码加密、PreparedStatement防SQL注入、XSS过滤、CSRF Token

### 前端技术
- **HTML5 + CSS3**: 响应式布局
- **JavaScript**: 原生ES6+，无框架
- **交互方式**: 
  - 同步: 表单提交
  - 异步: Fetch API + JSON

### 安全措施
1. **SQL注入防御**: 所有数据库操作使用PreparedStatement
2. **XSS防御**: 用户输入过滤和HTML转义
3. **CSRF防御**: Token验证
4. **密码安全**: SHA-256不可逆加密
5. **验证码**: 防止暴力破解

## 项目结构

```
Sigewinne/
├── database/           # 数据库目录
│   ├── init.sql       # 初始化脚本
│   └── ecommerce.db   # SQLite数据库
├── src/               # 源代码
│   └── main/
│       ├── java/      # Java代码
│       └── resources/ # 前端资源
├── lib/               # 依赖库
├── build/             # 编译输出
├── build.sh           # 编译脚本
├── run.sh             # 启动脚本
└── README.md          # 说明文档
```

## API接口

所有API返回JSON格式，统一格式：

```json
{
  "success": true/false,
  "data": {},
  "message": "提示信息"
}
```

### 主要接口

- `GET  /api/captcha` - 获取验证码
- `POST /api/login` - 用户登录
- `POST /api/register` - 用户注册
- `POST /api/logout` - 用户登出
- `GET  /api/products` - 获取商品列表
- `GET  /api/products/{id}` - 获取商品详情
- `GET  /api/products/search` - 搜索商品
- `GET  /api/categories` - 获取分类
- `GET  /api/cart` - 获取购物车
- `POST /api/cart` - 添加到购物车
- `POST /api/cart/update` - 更新购物车
- `POST /api/cart/remove` - 删除购物车商品
- `POST /api/orders` - 创建订单
- `GET  /api/orders` - 获取订单列表
- `GET  /api/comments` - 获取留言
- `POST /api/comments` - 添加留言
- `POST /api/comments/delete` - 删除留言

### 管理员接口

- `GET  /api/admin/users` - 用户管理
- `GET  /api/admin/products` - 商品管理
- `GET  /api/admin/orders` - 订单管理
- `GET  /api/admin/comments` - 留言管理

## 测试命令

### 测试API
```bash
# 获取商品列表
curl http://localhost:8080/api/products

# 搜索商品
curl "http://localhost:8080/api/products/search?keyword=手机"

# 获取分类
curl http://localhost:8080/api/categories
```

### 查看数据库
```bash
# 查看所有表
sqlite3 database/ecommerce.db ".tables"

# 查看用户
sqlite3 database/ecommerce.db "SELECT * FROM users;"

# 查看商品
sqlite3 database/ecommerce.db "SELECT * FROM products;"
```

## 停止服务器

在运行服务器的终端按 `Ctrl+C` 或：

```bash
pkill -f com.ecommerce.Application
```

## 重置系统

如需重置数据库：

```bash
rm database/ecommerce.db
./run.sh
```

系统会自动创建新数据库并初始化测试数据。

## 常见问题

**Q: 端口8080被占用怎么办？**

A: 修改 `src/main/java/com/ecommerce/Application.java` 中的 `PORT` 变量。

**Q: 如何添加新的测试数据？**

A: 编辑 `database/init.sql` 文件，添加INSERT语句。

**Q: 如何修改Session超时时间？**

A: 修改 `src/main/java/com/ecommerce/utils/SessionUtil.java` 中的 `SESSION_TIMEOUT` 常量。

**Q: 如何查看服务器日志？**

A: 日志直接输出到启动服务器的控制台。

## 开发者信息

- 学号: 8208231103
- 开发时间: 2024年12月
- 技术栈: Java 21 + SQLite + HTML5/CSS3/JavaScript
- 许可证: MIT

## 更多信息

- 详细文档: [README.md](README.md)
- 测试指南: [TESTING.md](TESTING.md)
- 数据库设计: [database/init.sql](database/init.sql)

---

**享受购物体验！** 🛒
