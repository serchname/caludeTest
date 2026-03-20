# 支付宝支付集成说明

## 快速开始

### 第一步：安装支付宝 SDK

由于支付宝 SDK 不在公共 Maven 仓库中，需要先下载并安装。

**方法 A：使用安装脚本（推荐）**

1. 从支付宝开放平台下载 SDK：
   - 访问：https://opendocs.alipay.com/open/02ub5q
   - 下载最新版 alipay-sdk-java JAR 文件

2. 将 JAR 文件放到项目 `lib/` 目录下，重命名为 `alipay-sdk-java-4.39.0.ALL.jar`

3. 运行安装脚本：
   ```bash
   # Windows
   install-alipay-sdk.bat

   # Linux/Mac
   mvn install:install-file -Dfile=lib/alipay-sdk-java-4.39.0.ALL.jar -DgroupId=com.alipay.sdk -DartifactId=alipay-sdk-java -Dversion=4.39.0.ALL -Dpackaging=jar
   ```

**方法 B：直接安装到 Maven 仓库**

下载 SDK 后直接执行：
```bash
mvn install:install-file \
    -Dfile=/path/to/alipay-sdk-java.jar \
    -DgroupId=com.alipay.sdk \
    -DartifactId=alipay-sdk-java \
    -Dversion=4.39.0.ALL \
    -Dpackaging=jar
```

### 第二步：配置支付宝参数

编辑 `src/main/resources/application.yml`：

```yaml
alipay:
  # 应用 ID（沙箱环境从沙箱配置页面获取）
  app-id: "2024000000000000"

  # 网关地址
  # 沙箱环境：https://openapi-sandbox.dl.alipaydev.com/gateway.do
  # 正式环境：https://openapi.alipay.com/gateway.do
  gateway-url: "https://openapi-sandbox.dl.alipaydev.com/gateway.do"

  # 应用私钥（RSA2 私钥，自己生成）
  private-key: "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC7R4k3Lj8m5N2K..."

  # 支付宝公钥（设置应用公钥后自动生成）
  alipay-public-key: "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAuUeR0k..."

  # 签名类型（固定为 RSA2）
  sign-type: "RSA2"

  # 同步回调地址
  return-url: "http://localhost:8080/api/alipay/return"

  # 异步回调地址
  notify-url: "http://localhost:8080/api/alipay/notify"
```

### 第三步：更新数据库

执行 SQL 添加支付字段：

```sql
USE shop_demo;

ALTER TABLE t_order ADD COLUMN trade_no VARCHAR(100) DEFAULT NULL COMMENT '支付宝交易号';
ALTER TABLE t_order ADD COLUMN pay_type TINYINT DEFAULT NULL COMMENT '支付方式：1-支付宝，2-微信';
```

### 第四步：启动测试

```bash
mvn spring-boot:run
```

访问 http://localhost:8080，创建订单后点击"立即支付"测试。

---

## 沙箱环境申请

1. 访问：https://open.alipay.com/develop/sandbox/app
2. 登录支付宝账号
3. 进入沙箱应用，获取配置信息

### 生成 RSA2 密钥

**Windows 用户使用工具：**
- 下载：https://opendocs.alipay.com/common/02kipk
- 运行密钥生成工具
- 选择 RSA2(SHA256)
- 将生成的"应用公钥"上传到沙箱配置
- 保存"应用私钥"到配置文件

**使用 OpenSSL：**
```bash
# 生成私钥
openssl genrsa -out app_private_key.pem 2048

# 生成公钥
openssl rsa -in app_private_key.pem -pubout -out app_public_key.pem
```

---

## 异步通知配置

### 本地调试（内网穿透）

沙箱异步回调需要公网地址，使用内网穿透工具：

**ngrok:**
```bash
ngrok http 8080
# 配置 notify-url 为：http://xxx.ngrok.io/api/alipay/notify
```

**Cloudflare Tunnel:**
```bash
cloudflared tunnel --url http://localhost:8080
```

---

## API 接口说明

### 创建支付
```
GET /api/alipay/trade/{orderNo}
```
返回支付宝 H5 支付表单 HTML，前端自动提交跳转。

### 同步回调
```
GET /api/alipay/return
```
支付成功后跳转到结果页面。

### 异步回调
```
POST /api/alipay/notify
```
支付宝服务器发送支付结果通知，返回 "success" 或 "failure"。

---

## 已实现文件

| 文件 | 说明 |
|------|------|
| `config/AlipayConfig.java` | 支付宝配置类 |
| `service/AlipayService.java` | 支付服务接口 |
| `service/impl/AlipayServiceImpl.java` | 支付服务实现 |
| `controller/AlipayController.java` | 支付控制器 |
| `entity/Order.java` | 订单实体（新增支付字段） |
| `templates/order/detail.html` | 订单详情页（支付按钮） |
| `templates/order/result.html` | 支付结果页 |
| `PageController.java` | 路由配置 |
| `WebConfig.java` | 拦截器配置 |

---

## 常见问题

**Q: 签名验证失败？**
- 检查私钥和公钥是否正确
- 确认使用 RSA2 签名
- 去除密钥首尾空格和换行

**Q: 异步回调收不到？**
- 检查 notify-url 是否可公网访问
- 查看应用日志确认是否收到请求
- 确认订单状态是否为"待支付"

**Q: 编译报错找不到 alipay 包？**
- 确认 SDK 已安装到本地 Maven 仓库
- 执行 `mvn install:install-file` 重新安装
