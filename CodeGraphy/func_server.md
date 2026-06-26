# 会社寮管理システム 后端功能索引 (func_server.md)

> **生成日**：2026-06-06
> **项目**：dom-server (SpringBoot 3.2 + MyBatis + MySQL + Redis)
> **包路径**：com.company.housing
> **用途**：CodeGraphy 后端代码索引，新增代码前必须查阅本文档确认复用可能性

---

## 一、技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17 LTS | 开发语言 |
| Spring Boot | 3.2.5 | 应用框架 |
| MyBatis | 3.0.3 | 数据访问 |
| MySQL | 8.x | 关系数据库 |
| Redis | - | 缓存 |
| JWT (jjwt) | 0.12.5 | 认证令牌 |
| Lombok | - | 代码简化 |
| Maven | - | 构建管理 |

---

## 二、Controller（控制层）

### 2.1 AuthController — 认证
- **路由**：`/api/auth`
- **接口**：
  - `POST /api/auth/login` — 登录（Body: LoginDTO）
  - `POST /api/auth/logout` — 登出
  - `GET /api/auth/current-user` — 获取当前用户信息
- **返回**：`Result<LoginVO>` / `Result<UserInfoVO>`
- **调用链路**：
  ```
  AuthController.login(LoginDTO)
    ↓
  AuthServiceImpl.login(username, password)
    ↓
  UserMapper.selectByUsername(username)
    ↓
  JwtUtil.generateToken(userId) → LoginVO
  ```

### 2.2 DormController — 寮管理
- **路由**：`/api/dorms`
- **接口**：
  - `GET /api/dorms` — 分页查询（keyword/genderType/location/page/pageSize）
  - `GET /api/dorms/{id}` — 查询详情
  - `POST /api/dorms` — 新增（Body: DormCreateDTO）
  - `PUT /api/dorms/{id}` — 修改
  - `DELETE /api/dorms/{id}` — 删除
- **调用链路**：
  ```
  DormController.listDorms(query)
    ↓
  DormServiceImpl.listDorms(DormQueryDTO)
    ↓
  DormMapper.selectList(keyword, genderType, location, offset, pageSize) → List<Dorm>
  DormMapper.count(keyword, genderType, location) → Long
    ↓
  toVO() → List<DormVO> → PageResult<DormVO>
  ```

### 2.3 RoomController — 部屋管理
- **路由**：`/api/rooms`
- **接口**：
  - `GET /api/rooms` — 分页查询（keyword/dormId/capacity/status/page/pageSize）
  - `GET /api/rooms/{id}` — 查询详情
  - `POST /api/rooms` — 新增（Body: RoomCreateDTO）
  - `PUT /api/rooms/{id}` — 修改
  - `DELETE /api/rooms/{id}` — 删除
- **调用链路**：
  ```
  RoomController.createRoom(RoomCreateDTO)
    ↓
  RoomServiceImpl.createRoom(dto)
    ↓
  DormMapper.selectById(dormId) → 校验寮存在 + 自动填充 dormName
  RoomMapper.insert(room)
  DormMapper.xxx → 更新寮的 roomCount/capacity
    ↓
  toVO() → RoomVO
  ```

### 2.4 CheckinController — 入寮管理
- **路由**：`/api/checkins`
- **接口**：
  - `GET /api/checkins` — 分页查询（keyword/status/startDate/endDate/page/pageSize）
  - `GET /api/checkins/{id}` — 查询详情
  - `POST /api/checkins` — 提交申请（Body: CheckinCreateDTO）
  - `PUT /api/checkins/{id}/approve` — 审批通过（Body: ApproveDTO）
  - `PUT /api/checkins/{id}/reject` — 审批拒绝（Body: RejectDTO）
- **调用链路**：
  ```
  CheckinController.approveCheckin(id, ApproveDTO)
    ↓
  CheckinServiceImpl.approveCheckin(id, dto)
    ↓
  CheckinApplicationMapper.selectById(id) → 校验状态=PENDING
  RoomMapper.selectById(assignedRoomId) → 校验部屋存在
  RoomMapper.xxx → occupiedCount+1 / status=IN_USE
  DormMapper.xxx → occupiedCount+1
  CheckinApplicationMapper.updateStatus(id, APPROVED)
    ↓
  toVO() → CheckinVO
  ```

### 2.5 CheckoutController — 退寮管理
- **路由**：`/api/checkouts`
- **接口**：
  - `GET /api/checkouts` — 分页查询（keyword/status/startDate/endDate/page/pageSize）
  - `GET /api/checkouts/{id}` — 查询详情
  - `POST /api/checkouts` — 提交申请（Body: CheckoutCreateDTO）
  - `PUT /api/checkouts/{id}/approve` — 审批通过（Body: ApproveCheckoutDTO）
  - `PUT /api/checkouts/{id}/complete` — 完成退寮
- **调用链路**：
  ```
  CheckoutController.completeCheckout(id)
    ↓
  CheckoutServiceImpl.completeCheckout(id)
    ↓
  CheckoutApplicationMapper.selectById(id) → 校验状态=APPROVED
  RoomMapper.xxx → occupiedCount-1 / status=EMPTY(if 0)
  DormMapper.xxx → occupiedCount-1
  CheckoutApplicationMapper.updateStatus(id, COMPLETED)
  ```

### 2.6 FeeController — 寮費管理
- **路由**：`/api/fees`
- **接口**：
  - `GET /api/fees` — 分页查询（keyword/feeMonth/dormId/paymentStatus/page/pageSize）
  - `GET /api/fees/summary` — 统计摘要
  - `POST /api/fees/calculate` — 计算费用（Body: CalculateDTO）
  - `GET /api/fees/export` — 导出报表
- **调用链路**：
  ```
  FeeController.getSummary()
    ↓
  FeeServiceImpl.getFeeSummary()
    ↓
  DormMapper.selectAll() → 统计入住人数/空室数
  FeeRecordMapper.sumAmountByMonth() → 当月合计
  FeeRecordMapper.selectMonthlyTrend() → 月度趋势
    ↓
  FeeSummaryVO
  ```

### 2.7 SystemController — 系统设置
- **路由**：`/api/system`
- **接口**：
  - `GET /api/system/roles` — 角色列表
  - `PUT /api/system/roles/{id}` — 更新角色权限（Body: RoleUpdateDTO）
  - `POST /api/system/excel/import` — Excel导入（@RequestParam MultipartFile）
  - `GET /api/system/logs` — 日志查询（operator/action/startDate/endDate/page/pageSize）
- **调用链路**：
  ```
  SystemController.updateRole(id, RoleUpdateDTO)
    ↓
  SystemServiceImpl.updateRolePermissions(id, dto)
    ↓
  RoleMapper.selectById(id) → 校验存在
  RoleMapper.updatePermissions(id, permissionsStr)
  OperationLogMapper.insert(log) → 记录操作日志
    ↓
  RoleVO
  ```

---

## 三、Service（业务层）

| 接口 | 实现类 | 核心方法 |
|------|--------|---------|
| `AuthService` | `AuthServiceImpl` | login, logout, getCurrentUser |
| `DormService` | `DormServiceImpl` | listDorms, getDormById, createDorm, updateDorm, deleteDorm |
| `RoomService` | `RoomServiceImpl` | listRooms, getRoomById, createRoom, updateRoom, deleteRoom |
| `CheckinService` | `CheckinServiceImpl` | listCheckins, getCheckinById, createCheckin, approveCheckin, rejectCheckin |
| `CheckoutService` | `CheckoutServiceImpl` | listCheckouts, getCheckoutById, createCheckout, approveCheckout, completeCheckout |
| `FeeService` | `FeeServiceImpl` | listFees, getFeeSummary, calculateFees, exportFees |
| `SystemService` | `SystemServiceImpl` | listRoles, updateRolePermissions, importExcel, listLogs |

---

## 四、Mapper（持久层）

| Mapper 接口 | XML 文件 | 对应表 |
|------------|---------|--------|
| `UserMapper` | `UserMapper.xml` | `t_user` |
| `DormMapper` | `DormMapper.xml` | `t_dorm` |
| `RoomMapper` | `RoomMapper.xml` | `t_room` |
| `CheckinApplicationMapper` | `CheckinApplicationMapper.xml` | `t_checkin_application` |
| `CheckoutApplicationMapper` | `CheckoutApplicationMapper.xml` | `t_checkout_application` |
| `FeeRecordMapper` | `FeeRecordMapper.xml` | `t_fee_record` |
| `RoleMapper` | `RoleMapper.xml` | `t_role` |
| `OperationLogMapper` | `OperationLogMapper.xml` | `t_operation_log` |

---

## 五、Entity（实体层）

### 数据库实体 (8个)

| Entity | 表名 | 关键字段 |
|--------|------|---------|
| `User` | `t_user` | id, username, password, name, role, avatar, createdAt, updatedAt |
| `Dorm` | `t_dorm` | id, name, address, genderType, dormType, roomCount, capacity, occupiedCount, remark, createdAt, updatedAt |
| `Room` | `t_room` | id, dormId, dormName, name, area, capacity, occupiedCount, status, type, remark, createdAt, updatedAt |
| `CheckinApplication` | `t_checkin_application` | id, applicantName, applicantType, gender, preferredDormId, preferredDormName, preferredDate, status, assignedRoomId, assignedRoomName, remarks, reviewComment, createdAt, updatedAt |
| `CheckoutApplication` | `t_checkout_application` | id, residentName, roomId, roomName, dormId, dormName, plannedDate, reason, status, reviewComment, createdAt, updatedAt |
| `FeeRecord` | `t_fee_record` | id, residentName, dormName, roomName, feeMonth, amount, paymentStatus, billingRule, generatedAt, updatedAt |
| `Role` | `t_role` | id, name, permissions, description, createdAt, updatedAt |
| `OperationLog` | `t_operation_log` | id, operator, action, target, result, timestamp, detail, createdAt |

### DTO (15个)

| DTO | 用途 | 校验 |
|-----|------|------|
| `LoginDTO` | 登录参数 | @NotBlank |
| `DormQueryDTO` | 寮查询 | - |
| `DormCreateDTO` | 寮新增/修改 | @NotBlank name/address/genderType/dormType, @NotNull @Min roomCount/capacity |
| `RoomQueryDTO` | 部屋查询 | - |
| `RoomCreateDTO` | 部屋新增/修改 | @NotBlank name/dormId, @NotNull area/capacity |
| `CheckinQueryDTO` | 入寮查询 | - |
| `CheckinCreateDTO` | 入寮申请 | @NotBlank applicantName/gender/preferredDormId/preferredDate |
| `CheckoutQueryDTO` | 退寮查询 | - |
| `CheckoutCreateDTO` | 退寮申请 | @NotBlank residentName/roomId/plannedDate/reason |
| `FeeQueryDTO` | 寮費查询 | - |
| `CalculateDTO` | 费用计算 | @NotBlank yearMonth |
| `ApproveDTO` | 入寮审批 | @NotBlank assignedRoomId |
| `ApproveCheckoutDTO` | 退寮审批 | - |
| `RejectDTO` | 拒绝审批 | @NotBlank reviewComment |
| `LogQueryDTO` | 日志查询 | - |
| `RoleUpdateDTO` | 角色权限更新 | - |

### VO (10个)

| VO | 返回数据 |
|----|---------|
| `LoginVO` | token, userInfo |
| `UserInfoVO` | id, username, name, role, avatar |
| `DormVO` | 寮完整信息 |
| `RoomVO` | 部屋完整信息 |
| `CheckinVO` | 入寮申请完整信息 |
| `CheckoutVO` | 退寮申请完整信息 |
| `FeeVO` | 寮費记录完整信息 |
| `FeeSummaryVO` | 统计摘要 (totalResidents, vacantRooms, monthlyFees, occupancyRate, monthlyTrend, pendingApprovals) |
| `RoleVO` | 角色与权限 |
| `LogVO` | 操作日志 |

---

## 六、Config / Util / Exception / Constant

### Config (3个)

| 类 | 用途 |
|----|------|
| `CorsConfig` | CORS 跨域配置 (localhost:3000/5173) |
| `WebMvcConfig` | Web MVC 配置 |
| `RedisConfig` | Redis 序列化配置 |

### Util (2个)

| 类 | 方法 |
|----|------|
| `JwtUtil` | generateToken, validateToken, getUserIdFromToken |
| `RedisUtil` | set/get/delete/hasKey (Key: dorm:module:business) |

### Exception (2个)

| 类 | 用途 |
|----|------|
| `BusinessException` | 自定义业务异常 (code, message) |
| `GlobalExceptionHandler` | 全局异常处理 (@RestControllerAdvice) |

### Constant (1个)

| 常量 | 值 |
|------|-----|
| `STATUS_PENDING` | "PENDING" |
| `STATUS_APPROVED` | "APPROVED" |
| `STATUS_REJECTED` | "REJECTED" |
| `STATUS_COMPLETED` | "COMPLETED" |
| `GENDER_MALE` | "MALE" |
| `GENDER_FEMALE` | "FEMALE" |
| `ROOM_STATUS_EMPTY` | "EMPTY" |
| `ROOM_STATUS_IN_USE` | "IN_USE" |
| `PAYMENT_UNPAID` | "UNPAID" |
| `PAYMENT_PAID` | "PAID" |
| `PAYMENT_PENDING` | "PENDING" |
| `DEFAULT_PAGE` | 1 |
| `DEFAULT_PAGE_SIZE` | 10 |

---

## 七、数据库表清单

| 表名 | 说明 | 模块 |
|------|------|------|
| `t_user` | 用户表 | 认证 |
| `t_dorm` | 寮信息表 | 寮管理 |
| `t_room` | 部屋信息表 | 部屋管理 |
| `t_checkin_application` | 入寮申请表 | 入寮管理 |
| `t_checkout_application` | 退寮申请表 | 退寮管理 |
| `t_fee_record` | 寮費记录表 | 寮費管理 |
| `t_role` | 角色权限表 | 系统设置 |
| `t_operation_log` | 操作日志表 | 系统设置 |

---

> **最后更新**：2026-06-06
> **维护规则**：每次新增 Controller/Service/Mapper/Entity 必须同步更新本文档
