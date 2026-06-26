# 系统设置 API

> **模块**：系统设置
> **基础路径**：/api/system

---

## 1. 查询角色列表

**接口名称：** 查询角色列表
**功能描述：** 获取系统所有角色及其权限配置
**接口地址：** /api/system/roles
**请求方式：** GET

### 功能说明

返回所有预定义角色（ADMIN/MANAGER/FINANCE/USER）及其权限列表，用于角色权限管理页面的展示和编辑。

### 请求参数

无

### 响应参数

```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "role001",
        "name": "ADMIN",
        "permissions": ["all"],
        "description": "システム管理者、全機能利用可能"
      },
      {
        "id": "role002",
        "name": "MANAGER",
        "permissions": ["dorms:read", "dorms:write", "rooms:read", "rooms:write"],
        "description": "寮管理者、寮運営全般を管理"
      }
    ]
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.list | array | 角色列表 |
| data.list[].id | string | 角色ID |
| data.list[].name | string | 角色名称（ADMIN/MANAGER/FINANCE/USER） |
| data.list[].permissions | string[] | 权限点列表 |
| data.list[].description | string | 角色描述 |
| message | string | 响应消息 |

### 权限点定义

| 权限码 | 说明 |
|--------|------|
| all | 全权限 |
| dashboard:read | 仪表盘查看 |
| dorms:read | 寮:查看 |
| dorms:write | 寮:编辑 |
| rooms:read | 部屋:查看 |
| rooms:write | 部屋:编辑 |
| checkins:read | 入寮:查看 |
| checkins:write | 入寮:编辑 |
| checkouts:read | 退寮:查看 |
| checkouts:write | 退寮:编辑 |
| fees:read | 寮費:查看 |
| fees:write | 寮費:编辑 |

---

## 2. 修改角色权限

**接口名称：** 修改角色权限
**功能描述：** 更新指定角色的权限配置
**接口地址：** /api/system/roles/{id}
**请求方式：** PUT

### 功能说明

更新角色的权限列表。**前端校验**：至少选择1个权限点才允许保存。

### 请求参数

```json
{
  "permissions": ["dorms:read", "dorms:write", "rooms:read"]
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| permissions | string[] | 是 | 权限点列表（至少1个） |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "role002",
    "name": "MANAGER",
    "permissions": ["dorms:read", "dorms:write", "rooms:read"],
    "description": "寮管理者、寮運営全般を管理"
  },
  "message": "権限を更新しました"
}
```

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 404 | 角色不存在 |

---

## 3. Excel数据导入

**接口名称：** Excel数据导入
**功能描述：** 上传Excel文件批量导入数据
**接口地址：** /api/system/excel/import
**请求方式：** POST

### 功能说明

通过 FormData 上传 Excel 文件（.xlsx/.xls），系统自动解析并导入数据，返回导入统计结果。

### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| file | File | 是 | Excel文件（仅 .xlsx/.xls，最大10MB） |

### 响应参数

**成功响应：**

```json
{
  "code": 200,
  "data": {
    "importedCount": 25,
    "totalRows": 30,
    "failedRows": 0
  },
  "message": "インポート完了：25件成功、0件失敗"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.importedCount | int | 成功导入数 |
| data.totalRows | int | 总行数 |
| data.failedRows | int | 失败行数 |
| message | string | 响应消息 |

### 错误响应

| 错误码 | 说明 | 处理建议 |
|--------|------|---------|
| 400 | 文件格式错误 | 确认上传 .xlsx/.xls 格式 |
| 413 | 文件过大 | 文件不超过10MB |

---

## 4. 查询操作日志

**接口名称：** 查询操作日志
**功能描述：** 支持操作者、操作内容、日期范围筛选的分页查询
**接口地址：** /api/system/logs
**请求方式：** GET

### 功能说明

查询系统操作日志。**前端校验**：日期查询范围不能超过90天。

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant API as getLogs()
    Client->>API: query {operator, action, startDate, endDate, page, pageSize}
    API->>API: filter mockLogs
    API-->>Client: {code, data: {list, total, page, pageSize}, message}
```

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| keyword | string | 否 | 关键字（操作者/操作/对象/详情） | admin |
| operator | string | 否 | 操作者 | admin |
| action | string | 否 | 操作内容 | 入寮承認 |
| startDate | string | 否 | 开始日期 | 2026-05-01 |
| endDate | string | 否 | 结束日期（与startDate间隔≤90天） | 2026-06-06 |
| page | int | 否 | 页码（默认1） | 1 |
| pageSize | int | 否 | 每页数量（默认10） | 10 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "log001",
        "operator": "admin",
        "action": "ログイン",
        "target": "システム",
        "result": "成功",
        "timestamp": "2026-05-23 08:30:00",
        "detail": "管理者がログインしました"
      }
    ],
    "total": 8,
    "page": 1,
    "pageSize": 10
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.list | array | 日志列表 |
| data.list[].id | string | 日志ID |
| data.list[].operator | string | 操作人 |
| data.list[].action | string | 操作行为 |
| data.list[].target | string | 操作对象 |
| data.list[].result | string | 操作结果（成功/失败） |
| data.list[].timestamp | string | 操作时间 |
| data.list[].detail | string | 详细说明 |
| data.total | int | 总记录数 |
| data.page | int | 当前页码 |
| data.pageSize | int | 每页数量 |
| message | string | 响应消息 |

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 400 | 日期范围超过90天 |
