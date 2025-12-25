# 系统测试指南

## 启动系统

```bash
cd /home/mio/lxzl/web_assignment/Sigewinne
./run.sh
```

系统将在 http://localhost:8080 启动

## 测试用户账号

### 管理员账号
- 用户名: `admin`
- 密码: `admin123`

### 测试普通用户
可以通过注册功能创建新用户

## 功能测试清单

### 1. 基础功能测试

#### 1.1 用户认证
- [ ] 打开 http://localhost:8080
- [ ] 点击"登录"按钮
- [ ] 验证码应该显示
- [ ] 使用 admin / admin123 登录
- [ ] 登录成功后应显示"欢迎, admin"
- [ ] 应该显示"管理后台"按钮
- [ ] 点击"登出"按钮应该成功登出

#### 1.2 用户注册
- [ ] 点击"登录"按钮
- [ ] 切换到"注册"标签
- [ ] 填写用户名、密码、邮箱
- [ ] 提交注册
- [ ] 应该提示"注册成功"

#### 1.3 商品浏览
- [ ] 主页应显示商品列表
- [ ] 商品卡片应显示：名称、描述、价格、库存
- [ ] 点击分类按钮应该筛选对应商品
- [ ] 分页功能正常工作

#### 1.4 商品搜索
- [ ] 在搜索框输入"手机"
- [ ] 点击搜索
- [ ] 应该显示相关商品

#### 1.5 商品详情
- [ ] 点击任意商品卡片
- [ ] 应该弹出商品详情页
- [ ] 显示完整的商品信息
- [ ] 显示留言列表

#### 1.6 购物车（未登录）
- [ ] 登出状态下点击"加入购物车"
- [ ] 点击"购物车"查看
- [ ] 应该显示已添加的商品
- [ ] 可以修改数量
- [ ] 可以删除商品

#### 1.7 购物车（已登录）
- [ ] 登录后添加商品到购物车
- [ ] 查看购物车
- [ ] 商品应该保存在数据库中
- [ ] 登出再登录，购物车商品仍然存在

#### 1.8 订单创建
- [ ] 登录状态下，购物车有商品
- [ ] 点击"结算"按钮
- [ ] 确认创建订单
- [ ] 应该显示订单号
- [ ] 购物车应该被清空

#### 1.9 订单查看
- [ ] 点击"我的订单"
- [ ] 应该显示已创建的订单
- [ ] 订单信息完整：订单号、时间、商品、金额、状态

#### 1.10 留言功能（注册用户）
- [ ] 登录后打开商品详情
- [ ] 在留言框输入内容
- [ ] 点击"提交留言"
- [ ] 留言应该立即显示
- [ ] 应该显示当前用户名

#### 1.11 留言功能（匿名用户）
- [ ] 登出后打开商品详情
- [ ] 应该显示昵称和验证码输入框
- [ ] 填写昵称、留言内容、验证码
- [ ] 提交留言
- [ ] 留言应该显示，显示昵称

#### 1.12 删除留言
- [ ] 登录后查看自己的留言
- [ ] 应该显示"删除"按钮
- [ ] 点击删除
- [ ] 确认后留言被删除

### 2. 管理员功能测试

#### 2.1 访问管理后台
- [ ] 使用admin账号登录
- [ ] 点击"管理后台"按钮
- [ ] 应该打开管理面板

#### 2.2 用户管理
- [ ] 切换到"用户管理"标签
- [ ] 应该显示所有用户列表
- [ ] 包含：ID、用户名、邮箱、角色、注册时间

#### 2.3 商品管理
- [ ] 切换到"商品管理"标签
- [ ] 应该显示所有商品
- [ ] 包含：ID、名称、价格、库存、状态

#### 2.4 订单管理
- [ ] 切换到"订单管理"标签
- [ ] 应该显示所有订单
- [ ] 包含：订单号、用户、金额、状态、时间

#### 2.5 留言管理
- [ ] 切换到"留言管理"标签
- [ ] 应该显示所有留言
- [ ] 可以删除任何留言

### 3. 安全功能测试

#### 3.1 SQL注入测试
```bash
# 测试用户名SQL注入
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin\" OR \"1\"=\"1","password":"test","captcha":"test"}'

# 应该返回验证码错误或用户名密码错误，不应该导致SQL错误
```

#### 3.2 XSS攻击测试
- [ ] 在留言中输入: `<script>alert('XSS')</script>`
- [ ] 提交后查看页面
- [ ] 脚本应该被转义显示，不应该执行

#### 3.3 密码加密测试
```bash
# 查看数据库中的密码
sqlite3 database/ecommerce.db "SELECT username, password FROM users LIMIT 3;"

# 密码应该是加密的哈希值，不是明文
```

#### 3.4 验证码验证
- [ ] 登录时输入错误验证码
- [ ] 应该提示"验证码错误"
- [ ] 匿名留言时验证码错误
- [ ] 应该无法提交

### 4. 性能测试

#### 4.1 分页测试
```bash
# 测试第1页
curl "http://localhost:8080/api/products?page=1&pageSize=5"

# 测试第2页
curl "http://localhost:8080/api/products?page=2&pageSize=5"

# 应该返回不同的商品
```

#### 4.2 并发测试
```bash
# 同时发送多个请求
for i in {1..10}; do
  curl -s http://localhost:8080/api/products &
done
wait

# 所有请求应该正常返回
```

### 5. API测试命令

#### 获取分类列表
```bash
curl http://localhost:8080/api/categories
```

#### 获取商品列表
```bash
curl "http://localhost:8080/api/products?page=1&pageSize=12"
```

#### 搜索商品
```bash
curl "http://localhost:8080/api/products/search?keyword=手机&page=1&pageSize=12"
```

#### 获取商品详情
```bash
curl http://localhost:8080/api/products/1
```

#### 获取验证码
```bash
curl http://localhost:8080/api/captcha
```

#### 用户注册
```bash
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"test123","email":"test@example.com"}'
```

## 数据库测试

### 查看所有表
```bash
sqlite3 database/ecommerce.db ".tables"
```

### 查看用户表
```bash
sqlite3 database/ecommerce.db "SELECT id, username, role FROM users;"
```

### 查看商品表
```bash
sqlite3 database/ecommerce.db "SELECT id, name, price, stock FROM products LIMIT 5;"
```

### 查看订单表
```bash
sqlite3 database/ecommerce.db "SELECT order_no, total_amount, status FROM orders;"
```

### 查看留言表
```bash
sqlite3 database/ecommerce.db "SELECT id, product_id, nickname, content FROM comments;"
```

## 故障排除

### 端口被占用
```bash
# 查找占用8080端口的进程
lsof -i :8080

# 或
netstat -tlnp | grep 8080

# 停止进程
pkill -f com.ecommerce.Application
```

### 重新初始化数据库
```bash
# 删除现有数据库
rm database/ecommerce.db

# 重新启动系统，会自动创建新数据库
./run.sh
```

### 查看服务器日志
服务器日志直接输出到控制台，包括：
- 数据库初始化信息
- HTTP请求日志
- 错误信息

## 测试结果

### 预期结果
- ✅ 所有基础功能正常工作
- ✅ 用户认证和授权正确
- ✅ 购物车在登录/未登录状态都正常
- ✅ 订单创建和查看正常
- ✅ 留言系统支持注册用户和匿名用户
- ✅ 管理员后台功能完整
- ✅ SQL注入、XSS、CSRF防御有效
- ✅ 密码加密存储
- ✅ 验证码验证正常
- ✅ 分页和搜索功能正常
- ✅ 前后端交互（同步和异步）正常
- ✅ 错误处理友好

## 已知特性

1. 密码使用SHA-256加密
2. Session超时时间为30分钟
3. 验证码为4位字母数字组合
4. 未登录用户的购物车存储在Session中
5. 已登录用户的购物车存储在数据库中
6. 订单号格式: ORD + 时间戳 + 随机数
7. 所有API返回JSON格式
8. 使用PreparedStatement防止SQL注入
9. 用户输入经过XSS过滤
10. 关键操作有CSRF Token验证
