# 认证 API

> **模块**：认证
> **基础路径**：/api/auth

---

## 1. 登录

**接口名称：** 用户登录
**功能描述：** 验证用户名密码，返回 token 和用户信息
**接口地址：** /api/auth/login
**请求方式：** POST

### 功能说明

用户通过用户名和密码进行身份认证，成功后返回 JWT token 和用户基本信息。token 需在后续请求的 Header 中携带。

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant Server as 服务端
    Client->>Server: POST /api/auth/login {username, password}
    Server-->>Client: {token, userInfo}
    Note over Client: 存储 token 到 localStorage
```

### 请求参数

```json
{
  "username": "admin",
  "password": "admin123"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| username | string | 是 | 用户名 | admin |
| password | string | 是 | 密码 | admin123 |

### 响应参数

**成功响应：**

```json
{
  "token": "mock_token_abc123",
  "userInfo": {
    "id": "u001",
    "username": "admin",
    "name": "システム管理者",
    "role": "ADMIN",
    "avatar": ""
  }
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| token | string | 认证令牌 |
| userInfo | object | 用户信息 |
| userInfo.id | string | 用户ID |
| userInfo.username | string | 用户名 |
| userInfo.name | string | 显示名称 |
| userInfo.role | string | 角色（ADMIN/MANAGER/FINANCE/USER） |
| userInfo.avatar | string | 头像URL |

### 错误响应

| 错误码 | 说明 | 处理建议 |
|--------|------|---------|
| 401 | 用户名或密码错误 | 检查输入凭据 |

---

## 2. 登出

**接口名称：** 用户登出
**功能描述：** 清除当前用户的登录状态
**接口地址：** /api/auth/logout
**请求方式：** POST

### 功能说明

清除 localStorage 中的 token 和 userInfo，使当前会话失效。

### 请求参数

无

### 响应参数

```json
{}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| - | - | 无返回数据 |

---

## 3. 获取当前用户信息

**接口名称：** 获取当前用户信息
**功能描述：** 从 localStorage 中读取当前登录用户信息
**接口地址：** /api/auth/current-user
**请求方式：** GET

### 功能说明

从 localStorage 读取已存储的用户信息。若未登录则返回错误。

### 请求参数

无

### 响应参数

```json
{
  "id": "u001",
  "username": "admin",
  "name": "システム管理者",
  "role": "ADMIN",
  "avatar": "",
  "token": "mock_token_abc123"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| id | string | 用户ID |
| username | string | 用户名 |
| name | string | 显示名称 |
| role | string | 角色 |
| avatar | string | 头像URL |
| token | string | 认证令牌 |

### 错误响应

| 错误码 | 说明 | 处理建议 |
|--------|------|---------|
| 401 | 未登录 | 跳转到登录页 |
