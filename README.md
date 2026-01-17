
基于 Spring Boot + Spring Security + JWT 实现的双Token（Access Token + Refresh Token）认证系统。

## 工作流程

### 登录流程

<img src="./img/login_flow.png" alt="用户登录流程" />

### 请求认证流程

<img src="./img/security_flow.png" alt="Spring Security认证流程" />

### Token刷新流程

<img src="./img/refresh_token_flow.png" alt="Token刷新流程" />

### 登出流程

<img src="./img/logout_flow.png" alt="用户登出流程" /> 

## 功能特性

- 🔐 **双Token认证**：使用短时效Access Token和长时效Refresh Token实现安全认证
- 🔄 **自动刷新Token**：Access Token过期时自动使用Refresh Token刷新
- 🛡️ **Token防伪造**：Token存储到Redis并验证一致性，防止伪造
- 🍪 **安全Cookie存储**：使用HttpOnly和Path限定Cookie安全属性
- 🚫 **白名单支持**：配置白名单路径，免认证访问
- 👤 **当前用户注解**：`@CurrentUser` 注解便捷获取当前用户信息
- ⚙️ **权限控制**：基于角色和权限的细粒度访问控制

## 技术栈

- Java 21
- Spring Boot 3.5.9
- Spring Security
- JWT
- Embedded Redis(无需Redis运行)
- H2 Database（无需外部MySQL）

## 快速开始

### whitelist.yaml - 白名单配置
```yaml
security:
  whitelist:
    auth-list:              # 认证白名单,自行配置无需认证的接口
      - /auth/login
      - /auth/refresh
    swagger-list:           # Swagger白名单
      - /swagger-ui/**
      - /v3/api-docs/**
```

### Token过期时间
- Access Token: 30分钟
- Refresh Token: 7天

可在 `JwtUtil.java` 中修改：
```java
private static final long ACCESS_TOKEN_EXP = 30 * 60 * 1000;  // 30分钟
private static final long REFRESH_TOKEN_EXP = 7 * 24 * 60 * 60 * 1000;  // 7天
```

### AuthFilter
核心认证过滤器，处理所有非白名单请求：
1. 从Cookie读取Access Token和Refresh Token
2. 验证Token有效性和Redis一致性
3. 自动刷新过期的Access Token
4. 设置Spring Security认证上下文

### CurrentUserArgumentResolver
自定义参数解析器，支持在Controller方法参数上使用`@CurrentUser`注解：
```java
// 获取用户名
public ApiResp<String> method(@CurrentUser String username) {}

// 获取用户完整信息
public ApiResp<String> method(@CurrentUser UserDTO userInfo) {}
```

## 安全机制

### Token防伪造
- JWT Token通过HS256签名，防止篡改
- Token存储到Redis，请求时验证Token是否与Redis一致，防止Token被伪造或重放攻击

### Cookie安全
- `HttpOnly`: 防止XSS攻击读取Cookie
- `Path=/api`: 限定Cookie有效路径

### Token类型验证
- Access Token携带 `type: "access"` 声明
- Refresh Token携带 `type: "refresh"` 声明
- 验证时检查Token类型，防止Token类型混用

### 权限控制
- 基于Spring Security的URL权限配置
- `@CurrentUser` 注解便捷获取当前用户信息

## 📁 项目结构

```
src/main/java/com/demo/jwt/
├── annotation/
│   └── CurrentUser.java         # 当前用户注解
├── auth/                        # 认证模块
├── common/
│   ├── ApiException.java        # 业务异常类
│   ├── ApiResp.java             # 统一响应格式
│   ├── CookieKeyConstants.java  # Cookie键常量
│   ├── GlobalExceptionHandler.java # 全局异常处理器
│   ├── JwtKeyConstants.java     # JWT常量
│   ├── RedisKeyConstants.java   # Redis键常量
│   └── WhiteListProperties.java # 白名单配置
├── config/
│   ├── EmbeddedRedisConfig.java # 内嵌Redis配置
│   ├── SecurityConfig.java      # Spring Security配置
│   └── WebMvcConfig.java        # Spring MVC配置
├── filter/
│   └── AuthFilter.java          # JWT认证过滤器
├── handle/
│   └── CurrentUserArgumentResolver.java # 用户参数解析器
├── init/
│   └── DataInit.java            # 数据初始化,无需手动填充数据
└── util/
    ├── CookieUtil.java          # Cookie工具
    └── JwtUtil.java             # JWT工具
```