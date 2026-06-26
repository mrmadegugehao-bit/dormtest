# 部屋管理 API

> **模块**：部屋管理
> **基础路径**：/api/rooms

---

## 1. 查询部屋列表

**接口名称：** 查询部屋列表
**功能描述：** 支持关键字搜索、所属寮、定员、房态筛选的分页查询
**接口地址：** /api/rooms
**请求方式：** GET

### 功能说明

分页查询部屋列表，支持按所属寮、定员、房态（空室/使用中/予約済）组合筛选。

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant API as getRooms()
    Client->>API: query {keyword, dormId, capacity, status, page, pageSize}
    API->>API: filter mockRooms
    API-->>Client: {code, data: {list, total, page, pageSize}, message}
```

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| keyword | string | 否 | 关键字（部屋名/寮名/备注） | 101 |
| dormId | string | 否 | 所属寮ID | d001 |
| capacity | int | 否 | 定员筛选 | 2 |
| status | string | 否 | 房态（EMPTY/IN_USE/RESERVED） | EMPTY |
| page | int | 否 | 页码（默认1） | 1 |
| pageSize | int | 否 | 每页数量（默认10） | 10 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "r001",
        "dormId": "d001",
        "dormName": "東京第一寮",
        "name": "101号室",
        "area": 25.5,
        "capacity": 2,
        "occupiedCount": 2,
        "status": "IN_USE",
        "type": "二人部屋",
        "remark": "",
        "createdAt": "2024-01-15",
        "updatedAt": "2026-03-20"
      }
    ],
    "total": 36,
    "page": 1,
    "pageSize": 10
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.list | array | 部屋列表 |
| data.list[].id | string | 部屋ID |
| data.list[].dormId | string | 所属寮ID |
| data.list[].dormName | string | 所属寮名称 |
| data.list[].name | string | 部屋名称 |
| data.list[].area | float | 面积（m²） |
| data.list[].capacity | int | 定员 |
| data.list[].occupiedCount | int | 当前入住人数 |
| data.list[].status | string | 房态（EMPTY/IN_USE/RESERVED） |
| data.list[].type | string | 房型 |
| data.list[].remark | string | 备注 |
| data.list[].createdAt | string | 创建日期 |
| data.list[].updatedAt | string | 更新日期 |
| data.total | int | 总记录数 |
| data.page | int | 当前页码 |
| data.pageSize | int | 每页数量 |
| message | string | 响应消息 |

---

## 2. 查询部屋详情

**接口名称：** 查询部屋详情
**功能描述：** 根据部屋ID查询单个部屋详细信息
**接口地址：** /api/rooms/{id}
**请求方式：** GET

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 部屋ID（路径参数） | r001 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "r001",
    "dormId": "d001",
    "dormName": "東京第一寮",
    "name": "101号室",
    "area": 25.5,
    "capacity": 2,
    "occupiedCount": 2,
    "status": "IN_USE",
    "type": "二人部屋",
    "remark": "",
    "createdAt": "2024-01-15",
    "updatedAt": "2026-03-20"
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data | object | 部屋完整信息 |
| message | string | 响应消息 |

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 404 | 部屋不存在 |

---

## 3. 新增部屋

**接口名称：** 新增部屋
**功能描述：** 创建新的部屋记录，自动关联寮并更新寮的房间数和容量
**接口地址：** /api/rooms
**请求方式：** POST

### 功能说明

创建部屋记录，系统自动：
1. 根据 dormId 查找对应寮并填充 dormName
2. 将对应寮的 roomCount +1、capacity 累加
3. 初始 occupiedCount 为 0，status 默认为 EMPTY

### 请求参数

```json
{
  "dormId": "d001",
  "name": "301号室",
  "area": 25.5,
  "capacity": 2,
  "status": "EMPTY",
  "type": "二人部屋",
  "remark": ""
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| dormId | string | 是 | 所属寮ID |
| name | string | 是 | 部屋名称 |
| area | float | 是 | 面积（m²，≥10） |
| capacity | int | 是 | 定员（1~3） |
| type | string | 否 | 房型 |
| remark | string | 否 | 备注 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "r037",
    "dormId": "d001",
    "dormName": "東京第一寮",
    "name": "301号室",
    "area": 25.5,
    "capacity": 2,
    "occupiedCount": 0,
    "status": "EMPTY",
    "type": "二人部屋",
    "remark": "",
    "createdAt": "2026-06-06",
    "updatedAt": "2026-06-06"
  },
  "message": "部屋を追加しました"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data | object | 新增部屋完整信息 |
| message | string | 响应消息 |

---

## 4. 修改部屋

**接口名称：** 修改部屋
**功能描述：** 更新已有部屋信息，dormId变更时自动同步寮名称
**接口地址：** /api/rooms/{id}
**请求方式：** PUT

### 请求参数

```json
{
  "name": "301号室（改装）",
  "area": 30.0,
  "capacity": 3
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| dormId | string | 否 | 所属寮ID（变更时自动同步寮名称） |
| name | string | 否 | 部屋名称 |
| area | float | 否 | 面积 |
| capacity | int | 否 | 定员 |
| type | string | 否 | 房型 |
| remark | string | 否 | 备注 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "r001",
    "dormId": "d001",
    "dormName": "東京第一寮",
    "name": "301号室（改装）",
    "area": 30.0,
    "capacity": 3,
    "occupiedCount": 2,
    "status": "IN_USE",
    "type": "三人部屋",
    "remark": "",
    "createdAt": "2024-01-15",
    "updatedAt": "2026-06-06"
  },
  "message": "部屋情報を更新しました"
}
```

---

## 5. 删除部屋

**接口名称：** 删除部屋
**功能描述：** 删除部屋记录，自动更新对应寮的房间数和容量
**接口地址：** /api/rooms/{id}
**请求方式：** DELETE

### 功能说明

删除部屋后自动将对应寮的 roomCount -1、capacity 减去该部屋的定员。**前端已加校验**：若部屋状态为 IN_USE，禁止删除。

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 部屋ID（路径参数） | r001 |

### 响应参数

```json
{
  "code": 200,
  "data": null,
  "message": "部屋を削除しました"
}
```

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 404 | 部屋不存在 |
