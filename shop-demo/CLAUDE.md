# Java 电商项目代码规范 (CLAUDE.md)

## 一、项目基本信息

- **项目名称**: shop-demo
- **技术栈**: Spring Boot 3.x + MyBatis-Plus + MySQL + Thymeleaf
- **JDK 版本**: 17+
- **构建工具**: Maven
- **包路径**: com.xs.shop

---

## 二、代码规范

### 2.1 命名规范

#### 类命名
- 实体类：使用名词，如 `User`, `Product`, `Order`
- Controller 类：以 `Controller` 结尾，如 `UserController`, `ProductController`
- Service 接口：以 `Service` 结尾，如 `UserService`, `OrderService`
- Service 实现类：以 `ServiceImpl` 结尾，如 `UserServiceImpl`, `OrderServiceImpl`
- Mapper 接口：以 `Mapper` 结尾，如 `UserMapper`, `ProductMapper`
- 异常类：以 `Exception` 结尾，如 `BusinessException`, `ResourceNotFoundException`
- DTO 类：以 `DTO` 结尾，如 `UserDTO`, `ProductDTO`
- VO 类：以 `VO` 结尾，如 `UserVO`, `ProductVO`
- 配置类：以 `Config` 结尾，如 `WebConfig`, `RedisConfig`

#### 方法命名
-  getter/setter：遵循 JavaBean 规范
-  查询方法：`getById`, `listByPage`, `findByCondition`
-  新增方法：`save`, `create`, `register`
-  更新方法：`update`, `modify`
-  删除方法：`delete`, `remove`
-  布尔方法：以 `is`, `has`, `can` 开头，如 `isExist`, `hasPermission`

#### 变量命名
-  使用驼峰命名法 (camelCase)
-  常量使用大写 + 下划线，如 `DEFAULT_PAGE_SIZE`, `STATUS_ACTIVE`
-  集合变量使用复数形式，如 `users`, `products`, `orderList`

### 2.2 代码结构规范

#### Controller 层规范
```java
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     * @param userDTO 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody @Validated UserDTO userDTO) {
        UserVO userVO = userService.register(userDTO);
        return Result.success(userVO);
    }
}
```

**要求**:
- 使用 `@RestController` 标注 RESTful 接口
- 使用 `@RequestMapping` 定义基础路径
- 使用 `@Autowired` 注入 Service
- 每个方法必须有 JavaDoc 注释
- 参数校验使用 `@Validated`
- 统一返回 `Result<T>` 包装类

#### Service 层规范
```java
public interface UserService {
    /**
     * 用户注册
     * @param userDTO 用户信息
     * @return 用户 VO
     */
    UserVO register(UserDTO userDTO);

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户 VO
     */
    UserVO login(String username, String password);
}
```

```java
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(UserDTO userDTO) {
        // 1. 检查用户名是否存在
        // 2. 密码加密
        // 3. 保存用户
        // 4. 返回 VO
    }
}
```

**要求**:
-  Service 接口定义业务方法
-  Service 实现类使用 `@Service` 标注
-  事务操作使用 `@Transactional`
-  业务逻辑必须编写详细注释

#### Mapper 层规范
```java
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户实体
     */
    User selectByUsername(String username);

    /**
     * 分页查询用户
     * @param page 分页参数
     * @return 用户列表
     */
    List<User> selectByPage(Page<User> page);
}
```

**要求**:
-  使用 `@Mapper` 标注
-  继承 `BaseMapper<T>` 获取基础 CRUD
-  自定义方法必须有 JavaDoc

#### 实体类规范
```java
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_user")
public class User extends BaseEntity {

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 密码 (加密存储)
     */
    @TableField("password")
    private String password;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 状态：0-禁用，1-正常
     */
    @TableField("status")
    private Integer status;
}
```

**要求**:
-  使用 Lombok 的 `@Data` 注解
-  使用 `@TableName` 指定表名
-  使用 `@TableField` 指定字段
-  每个字段必须有注释
-  状态字段必须注释说明含义

### 2.3 响应格式规范

#### 统一响应类
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 消息
     */
    private String message;

    /**
     * 数据
     */
    private T data;

    /**
     * 成功响应
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /**
     * 成功响应 (无数据)
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    /**
     * 失败响应
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败响应 (带状态码)
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
```

#### 分页响应类
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 每页记录数
     */
    private Long size;

    /**
     * 当前页码
     */
    private Long current;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 数据列表
     */
    private List<T> records;

    public static <T> PageResult<T> from(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(page.getTotal());
        result.setSize(page.getSize());
        result.setCurrent(page.getCurrent());
        result.setPages(page.getPages());
        result.setRecords(page.getRecords());
        return result;
    }
}
```

### 2.4 异常处理规范

#### 业务异常类
```java
public class BusinessException extends RuntimeException {

    private Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
```

#### 全局异常处理器
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常处理
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验异常处理
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidException(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        String message = bindingResult.getFieldError().getDefaultMessage();
        return Result.error(400, message);
    }

    /**
     * 系统异常处理
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        e.printStackTrace();
        return Result.error("系统异常：" + e.getMessage());
    }
}
```

### 2.5 注释规范

#### 类注释
```java
/**
 * 用户控制器
 * 处理用户相关的 HTTP 请求
 * @author xs
 * @version 1.0
 * @since 2026-03-04
 */
```

#### 方法注释
```java
/**
 * 用户注册
 * <p>处理新用户注册请求，包含用户名唯一性校验和密码加密</p>
 * @param userDTO 用户注册信息
 * @return 注册成功的用户信息
 * @throws BusinessException 用户名已存在时抛出
 */
```

#### 字段注释
```java
/**
 * 用户状态：0-禁用，1-正常，2-锁定
 */
@TableField("status")
private Integer status;
```

---

## 三、安全规范

### 3.1 密码安全
- 密码必须使用 BCrypt 加密
- 密码长度不少于 6 位
- 密码不在日志中输出

```java
// 密码加密
String encodedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

// 密码校验
boolean matches = BCrypt.checkpw(rawPassword, encodedPassword);
```

### 3.2 登录验证
- 使用拦截器验证登录状态
- Token 或 Session 有效期不超过 2 小时
- 敏感操作需二次验证

### 3.3 SQL 注入防护
- 使用 MyBatis 参数化查询
- 禁止字符串拼接 SQL
- 使用 `#{}` 而非 `${}`

### 3.4 XSS 防护
- 用户输入进行 HTML 转义
- 输出到页面时进行编码

---

## 四、数据库规范

### 4.1 表命名
- 表名使用 `t_模块名` 格式，如 `t_user`, `t_product`
- 关联表使用 `t_模块 A_模块 B` 格式，如 `t_user_role`

### 4.2 字段命名
- 使用小写 + 下划线，如 `user_name`, `create_time`
- 主键统一使用 `id`
- 时间字段使用 `create_time`, `update_time`
- 状态字段使用 `status`

### 4.3 通用字段
每张表必须包含以下字段:
```sql
id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常'
```

### 4.4 索引规范
- 主键必须有索引
- 唯一字段必须有唯一索引
- 查询条件字段建议添加索引
- 外键字段建议添加索引

---

## 五、事务规范

### 5.1 事务注解
```java
@Transactional(rollbackFor = Exception.class)
public void createOrder(OrderDTO orderDTO) {
    // 1. 创建订单
    // 2. 创建订单商品
    // 3. 扣减库存
    // 任意步骤失败都会回滚
}
```

### 5.2 事务原则
-  Service 层开启事务
-  写操作必须开启事务
-  多表操作必须开启事务
-  使用 `rollbackFor = Exception.class` 确保所有异常都回滚

---

## 六、日志规范

### 6.1 日志级别使用
- `ERROR`: 系统错误、异常
- `WARN`: 警告信息、参数校验失败
- `INFO`: 重要业务流程 (登录、下单、支付)
- `DEBUG`: 调试信息、详细参数

### 6.2 日志格式
```java
private static final Logger log = LoggerFactory.getLogger(UserService.class);

// 正确示例
log.info("用户登录成功：username={}", username);
log.error("用户登录失败：username={}, error={}", username, e.getMessage());

// 错误示例 - 字符串拼接
log.info("用户登录成功：" + username);
```

---

## 七、接口设计规范

### 7.1 RESTful 风格
-  GET: 查询操作
-  POST: 新增操作
-  PUT: 更新操作
-  DELETE: 删除操作

### 7.2 路径规范
-  资源使用复数名词，如 `/api/users`, `/api/products`
-  嵌套资源使用 `/`, 如 `/api/users/{id}/orders`
-  操作使用动词，如 `/api/orders/{id}/cancel`

### 7.3 参数规范
-  路径参数使用 `{id}` 格式
-  查询参数使用 `?key=value` 格式
-  请求体使用 JSON 格式

---

## 八、开发流程

### 8.1 开发顺序
1. 设计数据库表结构
2. 创建实体类 (Entity)
3. 创建 Mapper 接口
4. 创建 Service 接口和实现
5. 创建 Controller
6. 编写测试用例
7. 联调测试

### 8.2 代码审查要点
- [ ] 注释是否完整
- [ ] 参数校验是否完善
- [ ] 异常处理是否合理
- [ ] 事务是否开启
- [ ] 是否有 SQL 注入风险
- [ ] 日志是否规范

---

## 九、常用依赖

```xml
<!-- Spring Boot Start -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- MyBatis-Plus -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
    <version>3.5.5</version>
</dependency>

<!-- MySQL Driver -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>

<!-- BCrypt 密码加密 -->
<dependency>
    <groupId>org.mindrot</groupId>
    <artifactId>jbcrypt</artifactId>
    <version>0.4</version>
</dependency>

<!-- Validation -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<!-- Thymeleaf -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

---

## 十、配置示例

### application.yml
```yaml
server:
  port: 8080

spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/shop_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root

  thymeleaf:
    prefix: classpath:/templates/
    suffix: .html
    cache: false
    mode: HTML

mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.xs.shop.entity
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

logging:
  level:
    com.xs.shop: debug
```
