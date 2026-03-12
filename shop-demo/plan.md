
# 电商网站项目计划 (Shop Demo)

## 一、项目概述

### 1.1 项目背景
构建一个功能完整的 B2C 电商网站，支持用户浏览商品、加入购物车、下单购买等核心功能。

### 1.2 目标用户
- 普通消费者：浏览商品、下单购买
- 管理员：商品管理、订单管理、用户管理

---

## 二、功能需求

### 2.1 用户端功能

#### 用户模块
- [ ] 用户注册（用户名、密码、邮箱）
- [ ] 用户登录/登出
- [ ] 个人信息管理
- [ ] 密码修改

#### 商品模块
- [ ] 商品列表展示（分页）
- [ ] 商品详情查看
- [ ] 商品搜索（按名称）
- [ ] 商品分类浏览

#### 购物车模块
- [ ] 添加商品到购物车
- [ ] 查看购物车
- [ ] 修改商品数量
- [ ] 删除购物车商品
- [ ] 清空购物车

#### 订单模块
- [ ] 创建订单
- [ ] 订单列表查询
- [ ] 订单详情查看
- [ ] 订单状态跟踪（待支付、已支付、已发货、已完成）

### 2.2 管理端功能

#### 商品管理
- [ ] 商品列表（分页、搜索）
- [ ] 新增商品
- [ ] 编辑商品
- [ ] 删除商品
- [ ] 商品上下架

#### 订单管理
- [ ] 订单列表查询
- [ ] 订单详情查看
- [ ] 订单发货
- [ ] 订单状态修改

#### 用户管理
- [ ] 用户列表查询
- [ ] 用户状态管理

---

## 三、技术方案

### 3.1 技术栈

| 层次 | 技术选型 |
|------|----------|
| **后端框架** | Spring Boot 3.x |
| **持久层** | MyBatis-Plus |
| **数据库** | MySQL 8.0 |

| **连接池** | HikariCP |
| **缓存** | Redis (可选) |
| **模板引擎** | Thymeleaf |
| **构建工具** | Maven |
| **JDK 版本** | JDK 17+ |

### 3.2 项目结构

```
shop-demo/
├── src/main/java/com/xs/shop/
│   ├── ShopApplication.java          # 启动类
│   ├── config/                        # 配置类
│   │   ├── WebConfig.java
│   │   ├── MybatisPlusConfig.java
│   │   └── RedisConfig.java
│   ├── controller/                    # 控制器
│   │   ├── IndexController.java
│   │   ├── UserController.java
│   │   ├── ProductController.java
│   │   ├── CartController.java
│   │   ├── OrderController.java
│   │   └── admin/
│   │       ├── AdminProductController.java
│   │       ├── AdminOrderController.java
│   │       └── AdminUserController.java
│   ├── service/                       # 服务层
│   │   ├── UserService.java
│   │   ├── ProductService.java
│   │   ├── CartService.java
│   │   └── OrderService.java
│   ├── service/impl/                  # 服务实现
│   │   ├── UserServiceImpl.java
│   │   ├── ProductServiceImpl.java
│   │   ├── CartServiceImpl.java
│   │   └── OrderServiceImpl.java
│   ├── mapper/                        # DAO 层
│   │   ├── UserMapper.java
│   │   ├── ProductMapper.java
│   │   ├── CartItemMapper.java
│   │   └── OrderMapper.java
│   ├── entity/                        # 实体类
│   │   ├── User.java
│   │   ├── Product.java
│   │   ├── Category.java
│   │   ├── CartItem.java
│   │   ├── Order.java
│   │   └── OrderItem.java
│   ├── dto/                           # 数据传输对象
│   │   ├── UserDTO.java
│   │   ├── ProductDTO.java
│   │   └── OrderDTO.java
│   ├── vo/                            # 视图对象
│   │   ├── Result.java
│   │   └── PageResult.java
│   ├── interceptor/                   # 拦截器
│   │   └── LoginInterceptor.java
│   └── exception/                     # 异常处理
│       ├── GlobalExceptionHandler.java
│       └── BusinessException.java
├── src/main/resources/
│   ├── application.yml                # 主配置文件
│   ├── application-dev.yml            # 开发环境配置
│   ├── application-prod.yml           # 生产环境配置
│   ├── mapper/                        # MyBatis 映射文件
│   ├── static/                        # 静态资源
│   │   ├── css/
│   │   ├── js/
│   │   └── images/
│   └── templates/                     # Thymeleaf 模板
│       ├── index.html
│       ├── user/
│       ├── product/
│       ├── cart/
│       ├── order/
│       └── admin/
├── src/test/                          # 测试代码
└── pom.xml                            # Maven 配置
```

### 3.3 数据库设计

#### 用户表 (t_user)
```sql
CREATE TABLE t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### 商品分类表 (t_category)
```sql
CREATE TABLE t_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    level INT DEFAULT 1,
    sort INT DEFAULT 0,
    status TINYINT DEFAULT 1
);
```

#### 商品表 (t_product)
```sql
CREATE TABLE t_product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category_id BIGINT,
    price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    image VARCHAR(500),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### 购物车表 (t_cart_item)
```sql
CREATE TABLE t_cart_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_product (user_id, product_id)
);
```

#### 订单表 (t_order)
```sql
CREATE TABLE t_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    pay_amount DECIMAL(10,2) NOT NULL,
    freight_amount DECIMAL(10,2) DEFAULT 0,
    status TINYINT DEFAULT 0,
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    receiver_address VARCHAR(200),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    payment_time DATETIME,
    delivery_time DATETIME,
    finish_time DATETIME
);
```

#### 订单商品表 (t_order_item)
```sql
CREATE TABLE t_order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(200),
    product_price DECIMAL(10,2),
    quantity INT NOT NULL,
    total_price DECIMAL(10,2)
);
```

---

## 四、开发计划

### 阶段一：项目初始化（Day 1）
- [ ] 创建 Maven 项目结构
- [ ] 配置 pom.xml 依赖
- [ ] 配置 application.yml
- [ ] 创建启动类和基础配置

### 阶段二：基础架构（Day 2）
- [ ] 创建实体类
- [ ] 创建 Mapper 接口
- [ ] 创建通用 Result 响应类
- [ ] 配置 MyBatis-Plus 分页插件
- [ ] 配置全局异常处理

### 阶段三：用户模块（Day 3）
- [ ] 用户注册功能
- [ ] 用户登录功能
- [ ] 用户信息管理
- [ ] 登录拦截器

### 阶段四：商品模块（Day 4）
- [ ] 商品列表展示
- [ ] 商品详情展示
- [ ] 商品搜索功能
- [ ] 商品分类展示

### 阶段五：购物车模块（Day 5）
- [ ] 购物车添加商品
- [ ] 购物车页面展示
- [ ] 购物车商品数量修改
- [ ] 购物车商品删除

### 阶段六：订单模块（Day 6-7）
- [ ] 订单创建
- [ ] 订单列表
- [ ] 订单详情
- [ ] 订单状态流转

### 阶段七：管理后台（Day 8-9）
- [ ] 管理员登录
- [ ] 商品 CRUD
- [ ] 订单管理
- [ ] 用户管理

### 阶段八：测试与优化（Day 10）
- [ ] 功能测试
- [ ] 性能优化
- [ ] 代码审查

---

## 五、API 接口设计

### 用户接口
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/user/register | 用户注册 |
| POST | /api/user/login | 用户登录 |
| POST | /api/user/logout | 用户登出 |
| GET | /api/user/info | 获取用户信息 |
| PUT | /api/user/info | 更新用户信息 |
| PUT | /api/user/password | 修改密码 |

### 商品接口
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/product/list | 商品列表 |
| GET | /api/product/{id} | 商品详情 |
| GET | /api/product/search | 商品搜索 |
| GET | /api/category/list | 分类列表 |

### 购物车接口
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/cart | 购物车列表 |
| POST | /api/cart | 添加商品到购物车 |
| PUT | /api/cart/{id} | 更新购物车商品数量 |
| DELETE | /api/cart/{id} | 删除购物车商品 |

### 订单接口
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/order | 创建订单 |
| GET | /api/order/list | 订单列表 |
| GET | /api/order/{id} | 订单详情 |
| GET | /api/order/{orderNo}/cancel | 取消订单 |

---

## 六、注意事项

1. 密码需使用 BCrypt 加密存储
2. 所有接口需进行参数校验
3. 敏感操作需进行权限验证
4. 数据库操作需考虑事务管理
5. 接口响应需统一格式
6. 代码需编写适当的注释
