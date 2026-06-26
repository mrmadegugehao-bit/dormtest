# 寮管理 API

> **模块**：寮管理
> **基础路径**：/api/dorms

---

## 1. 查询寮列表

**接口名称：** 查询寮列表
**功能描述：** 支持关键字搜索、性别类型和所在地筛选的分页查询
**接口地址：** /api/dorms
**请求方式：** GET

### 功能说明

分页查询寮基本信息列表，支持多条件组合筛选。关键字匹配名称/地址/备注，性别类型精确匹配，所在地模糊匹配地址。

```mermaid
sequenceDiagram
    participant Client as 客户端
    participant API as getDorms()
    Client->>API: query {keyword, genderType, location, page, pageSize}
    API->>API: filter mockDorms
    API-->>Client: {code, data: {list, total, page, pageSize}, message}
```

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| keyword | string | 否 | 关键字（名称/地址/备注） | 東京 |
| genderType | string | 否 | 性别类型 | MALE |
| location | string | 否 | 所在地（地址模糊匹配） | 新宿区 |
| page | int | 否 | 页码（默认1） | 1 |
| pageSize | int | 否 | 每页数量（默认10） | 10 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "d001",
        "name": "東京第一寮",
        "address": "東京都新宿区西新宿2-8-1",
        "genderType": "MALE",
        "dormType": "男性寮",
        "roomCount": 8,
        "capacity": 16,
        "occupiedCount": 14,
        "remark": "本社近くの主要寮",
        "createdAt": "2024-01-15",
        "updatedAt": "2026-03-20"
      }
    ],
    "total": 6,
    "page": 1,
    "pageSize": 10
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.list | array | 寮列表 |
| data.list[].id | string | 寮ID |
| data.list[].name | string | 寮名称 |
| data.list[].address | string | 地址 |
| data.list[].genderType | string | 性别类型（MALE/FEMALE） |
| data.list[].dormType | string | 寮种别 |
| data.list[].roomCount | int | 房间数量 |
| data.list[].capacity | int | 定员人数 |
| data.list[].occupiedCount | int | 已入住人数 |
| data.list[].remark | string | 备注 |
| data.list[].createdAt | string | 创建日期 |
| data.list[].updatedAt | string | 更新日期 |
| data.total | int | 总记录数 |
| data.page | int | 当前页码 |
| data.pageSize | int | 每页数量 |
| message | string | 响应消息 |

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 500 | 服务器内部错误 |

---

## 2. 查询寮详情

**接口名称：** 查询寮详情
**功能描述：** 根据寮ID查询单个寮的详细信息
**接口地址：** /api/dorms/{id}
**请求方式：** GET

### 功能说明

根据寮唯一标识查询寮完整信息，包含基本属性、房间数、入住情况等。

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 寮ID（路径参数） | d001 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "d001",
    "name": "東京第一寮",
    "address": "東京都新宿区西新宿2-8-1",
    "genderType": "MALE",
    "dormType": "男性寮",
    "roomCount": 8,
    "capacity": 16,
    "occupiedCount": 14,
    "remark": "本社近くの主要寮",
    "createdAt": "2024-01-15",
    "updatedAt": "2026-03-20"
  },
  "message": "success"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.id | string | 寮ID |
| data.name | string | 寮名称 |
| data.address | string | 地址 |
| data.genderType | string | 性别类型 |
| data.dormType | string | 寮种别 |
| data.roomCount | int | 房间数量 |
| data.capacity | int | 定员 |
| data.occupiedCount | int | 已入住人数 |
| data.remark | string | 备注 |
| data.createdAt | string | 创建日期 |
| data.updatedAt | string | 更新日期 |
| message | string | 响应消息 |

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 404 | 寮不存在 |

---

## 3. 新增寮

**接口名称：** 新增寮
**功能描述：** 创建新的寮记录，自动生成ID和创建时间
**接口地址：** /api/dorms
**请求方式：** POST

### 功能说明

创建一条新的寮记录。系统自动生成唯一ID、设置创建时间。初始入住人数为0。

### 请求参数

```json
{
  "name": "東京第一寮",
  "address": "東京都新宿区西新宿2-8-1",
  "genderType": "MALE",
  "dormType": "男性寮",
  "roomCount": 8,
  "capacity": 16,
  "remark": "本社近くの主要寮"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| name | string | 是 | 寮名称 |
| address | string | 是 | 地址 |
| genderType | string | 是 | 性别类型（MALE/FEMALE） |
| dormType | string | 是 | 寮种别 |
| roomCount | int | 是 | 房间数量（≥1） |
| capacity | int | 是 | 定员（≥1） |
| remark | string | 否 | 备注 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "d007",
    "name": "東京第一寮",
    "address": "東京都新宿区西新宿2-8-1",
    "genderType": "MALE",
    "dormType": "男性寮",
    "roomCount": 8,
    "capacity": 16,
    "occupiedCount": 0,
    "remark": "本社近くの主要寮",
    "createdAt": "2026-06-06",
    "updatedAt": "2026-06-06"
  },
  "message": "寮を追加しました"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data.id | string | 新增寮ID |
| data.name | string | 寮名称 |
| data.address | string | 地址 |
| data.genderType | string | 性别类型 |
| data.dormType | string | 寮种别 |
| data.roomCount | int | 房间数量 |
| data.capacity | int | 定员 |
| data.occupiedCount | int | 已入住人数（初始为0） |
| data.remark | string | 备注 |
| data.createdAt | string | 创建日期 |
| data.updatedAt | string | 更新日期 |
| message | string | 响应消息 |

---

## 4. 修改寮

**接口名称：** 修改寮
**功能描述：** 更新已有寮的信息
**接口地址：** /api/dorms/{id}
**请求方式：** PUT

### 功能说明

根据寮ID更新寮信息，仅更新传入的字段，自动刷新更新时间。

### 请求参数

```json
{
  "name": "東京第一寮（改修）",
  "capacity": 20,
  "remark": "2026年改修済"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| name | string | 否 | 寮名称 |
| address | string | 否 | 地址 |
| genderType | string | 否 | 性别类型 |
| dormType | string | 否 | 寮种别 |
| roomCount | int | 否 | 房间数量 |
| capacity | int | 否 | 定员 |
| remark | string | 否 | 备注 |

### 响应参数

```json
{
  "code": 200,
  "data": {
    "id": "d001",
    "name": "東京第一寮（改修）",
    "address": "東京都新宿区西新宿2-8-1",
    "genderType": "MALE",
    "dormType": "男性寮",
    "roomCount": 8,
    "capacity": 20,
    "occupiedCount": 14,
    "remark": "2026年改修済",
    "createdAt": "2024-01-15",
    "updatedAt": "2026-06-06"
  },
  "message": "寮情報を更新しました"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data | object | 更新后的完整寮信息 |
| message | string | 响应消息 |

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 404 | 寮不存在 |

---

## 5. 删除寮

**接口名称：** 删除寮
**功能描述：** 根据ID删除寮记录
**接口地址：** /api/dorms/{id}
**请求方式：** DELETE

### 功能说明

删除指定寮记录。**前端已加校验**：若寮下存在部屋（roomCount>0）或入住记录（occupiedCount>0），禁止删除。

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | string | 是 | 寮ID（路径参数） | d001 |

### 响应参数

```json
{
  "code": 200,
  "data": null,
  "message": "寮を削除しました"
}
```

| 参数名 | 类型 | 说明 |
|-------|------|------|
| code | int | 状态码 |
| data | null | 无返回数据 |
| message | string | 响应消息 |

### 错误响应

| 错误码 | 说明 |
|--------|------|
| 404 | 寮不存在 |
