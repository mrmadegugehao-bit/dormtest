# 会社寮管理システム 后端代码检查报告

> **检查日期**：2026-06-06
> **检查依据**：`func_server.md` v1.0 + `0005-后端CodeGraphy的Ruler.instructions.md`
> **检查范围**：`dom-server/` 全部后端代码（74 Java + 8 XML）
> **技术栈**：SpringBoot 3.2 + MyBatis + MySQL + Redis

---

## 一、总体评估

| 指标 | 状态 | 说明 |
|------|------|------|
| Controller 数量 | ✅ 7 | 覆盖全部 7 个业务模块 |
| Service 接口+实现 | ✅ 7对 | 接口与实现类一一对应 |
| Mapper + XML | ✅ 8对 | 全表覆盖，XML 原生 SQL |
| Entity 实体 | ✅ 8 | 数据表完整映射 |
| DTO 数量 | ✅ 15 | 入参校验完整 |
| VO 数量 | ✅ 10 | 响应结构统一 |
| 分层架构 | ✅ | Controller→Service→Mapper 四层严格分离 |
| 事务控制 | ✅ | 所有写操作 @Transactional |
| 异常处理 | ✅ | 全局 GlobalExceptionHandler + BusinessException |
| CORS 配置 | ✅ | localhost:3000/5173 已配置 |
| 代码规范 | ✅ | 包装类型、中文注释、日志、常量提取 |

---

## 二、检查结果汇总

| 检查维度 | 状态 | 问题数 |
|---------|------|-------|
| Controller 层 | ✅ | 0 |
| Service 层 | ✅ | 0 |
| Mapper / XML 层 | ✅ | 0 |
| Entity / DTO / VO | ⚠️ | 2 |
| 调用链路完整性 | ✅ | 0 |
| 命名规范 | ✅ | 0 |
| 参数校验 | ⚠️ | 1 |
| 业务逻辑完整度 | ✅ | 0 |
| Engine 规范（XML/SQL） | ✅ | 0 |

---

## 三、违规详情

### 🟡 严重问题（必须整改）

#### 3.1 RoomCreateDTO.status 字段暴露过多

- **位置**：`entity/dto/RoomCreateDTO.java`
- **问题**：DTO 包含 `status` 字段（`@NotBlank`），允许前端直接设置部屋状态。根据详细设计，新增部屋时状态应默认为 `EMPTY`，不应由客户端指定。
- **建议**：移除 RoomCreateDTO 中的 status 字段，在 RoomServiceImpl.createRoom() 中硬编码 `room.setStatus(Constants.ROOM_STATUS_EMPTY)`

#### 3.2 RoleUpdateDTO.permissions 缺少校验

- **位置**：`entity/dto/RoleUpdateDTO.java`
- **问题**：DTO 中的 `permissions` 字段（List<String>）没有任何校验注解，允许提交空列表。根据详细设计，角色权限配置必须选择至少一个权限点。
- **建议**：添加 `@NotEmpty(message = "少なくとも1つの権限を選択してください")` 注解

---

## 四、警告详情 ⚠️

#### 4.1 Controller 参数绑定方式不统一

- **位置**：`controller/DormController.java`
- **问题**：DormController 使用多个 `@RequestParam` 分别接收参数，然后在方法内手动 new DormQueryDTO()。其他 Controller（如 RoomController）可能存在同样的模式。
- **影响**：可读性略差，DTO 构造逻辑散落在 Controller 中
- **建议**：统一使用 `@ModelAttribute` 或直接使用 QueryDTO 作为参数接收对象（Spring 自动绑定），减少手动构造

#### 4.2 FeeController.exportFees 为 Mock 实现

- **位置**：`service/impl/FeeServiceImpl.java`
- **问题**：`exportFees()` 方法仅返回一个模拟文件名，未真实生成 Excel 文件。当前为 MVP 阶段可接受，但需标记为待实现。
- **建议**：添加 `// TODO: 实现真实 Excel 导出` 注释

#### 4.3 LogQueryDTO 缺少日期范围校验

- **位置**：`entity/dto/LogQueryDTO.java` / `service/impl/SystemServiceImpl.java`
- **问题**：日志查询的 startDate/endDate 未校验范围不超过 90 天。根据详细设计，日志查询日期范围不能超过 90 天。
- **建议**：在 SystemServiceImpl.listLogs() 中添加日期差 ≤ 90 天的校验逻辑

#### 4.4 缺少 DormController.updateDorm 参数校验说明

- **位置**：`controller/DormController.java`
- **问题**：PUT 修改接口使用 DormCreateDTO 接收参数（DTO 中所有字段 @NotBlank），但修改操作应为部分更新（PATCH 语义），不要求所有字段必填。
- **影响**：修改寮时如果只想改备注，也必须传 name/address 等
- **建议**：创建独立的 `DormUpdateDTO`，字段均为可选，或使用 Map 接收部分更新参数

---

## 五、通过项 ✅

### Controller 层

- ✅ 7 个 Controller 路由前缀均为 `/api/`，对齐前端 Axios
- ✅ 请求方式正确（GET/POST/PUT/DELETE）
- ✅ 统一返回 `Result<T>`，T 为具体 VO 类型
- ✅ Controller 仅调用 Service，无任何业务逻辑
- ✅ 日志记录完整（请求参数、操作结果）

### Service 层

- ✅ 全部采用接口+实现类模式
- ✅ 所有写操作标注 `@Transactional(rollbackFor = Exception.class)`
- ✅ 业务校验逻辑完整：删除前检查关联数据、审批前检查状态、性别/寮类型一致性
- ✅ 异常使用 BusinessException 抛出，统一由 GlobalExceptionHandler 处理
- ✅ 数据联动正确：入寮审批→更新部屋入住数→更新寮入住数

### Mapper / XML 层

- ✅ 全部 XML 原生 SQL，无注解式 SQL
- ✅ 使用 `<sql>` 片段复用公共字段和筛选条件
- ✅ 无 `SELECT *`，全部显式列名
- ✅ 分页使用 `LIMIT #{offset}, #{pageSize}`
- ✅ `resultMap` 完整映射字段（含 javaType 声明）
- ✅ 动态 SQL 使用 `<if>` 标签，无硬拼接

### Entity / 公共层

- ✅ 统一使用包装类型（Integer/Long/Double）
- ✅ 时间类型统一 `LocalDateTime`
- ✅ 常量集中在 `Constants.java`，无硬编码字符串
- ✅ `Result<T>` 泛型统一响应
- ✅ `PageResult<T>` 适配前端 Element Plus 分页组件（page/size/total/records）

### 业务逻辑完整度

- ✅ 入寮审批：校验状态→分配房间→更新占用数→满员状态变更
- ✅ 退寮完成：校验状态→减少占用数→空室状态恢复
- ✅ 删除寮：校验 roomCount>0||occupiedCount>0 时拒绝
- ✅ 删除部屋：校验 status=IN_USE 时拒绝
- ✅ 性别一致性：入寮申请 gender 与寮 genderType 校验

---

## 六、调用链路完整度检查

| 场景 | 链路 | 状态 |
|------|------|------|
| 页面初始化 | Controller → Service.listXxx() → Mapper.selectList()+count() → VO | ✅ |
| 新增数据 | Controller → Service.createXxx() → Mapper.insert() → VO | ✅ |
| 修改数据 | Controller → Service.updateXxx() → Mapper.update() → VO | ✅ |
| 删除数据 | Controller → Service.deleteXxx() → 校验 → Mapper.deleteById() | ✅ |
| 审批状态变更 | Controller → Service.approveXxx() → 状态校验 → 关联数据更新 → Mapper.updateStatus() | ✅ |
| 数据联动 | RoomServiceImpl.createRoom() → DormMapper 更新寮 roomCount/capacity | ✅ |
| 统计接口 | FeeController → FeeServiceImpl.getFeeSummary() → 多表聚合查询 → FeeSummaryVO | ✅ |

---

## 七、文档同步状态

| 检查项 | 状态 |
|--------|------|
| func_server.md 已生成 | ✅ 2026-06-06 |
| 所有 Controller 已记录接口说明 | ✅ |
| 所有 Service 已记录核心方法 | ✅ |
| 所有 Mapper 已记录对应表 | ✅ |
| 所有 Entity/DTO/VO 已分类列表 | ✅ |
| 常量定义已记录 | ✅ |

---

## 八、问题分级汇总

### 🔴 致命问题：0 项
无

### 🟡 严重问题：2 项

| # | 问题 | 文件 |
|---|------|------|
| 1 | RoomCreateDTO.status 应移除，状态默认 EMPTY | `RoomCreateDTO.java` |
| 2 | RoleUpdateDTO.permissions 缺少 @NotEmpty | `RoleUpdateDTO.java` |

### 🔵 轻微问题：4 项

| # | 问题 | 文件 |
|---|------|------|
| 3 | Controller 参数绑定方式不统一 | `DormController.java` |
| 4 | FeeController.exportFees 为 Mock | `FeeServiceImpl.java` |
| 5 | LogQueryDTO 缺少 90 天校验 | `SystemServiceImpl.java` |
| 6 | 修改操作用 CreateDTO 导致全字段必填 | `DormController.java` |

---

## 九、优化建议

| 优先级 | 建议 | 预计工时 |
|--------|------|----------|
| 🟡 高 | 移除 RoomCreateDTO.status 字段 | 5min |
| 🟡 高 | RoleUpdateDTO 添加 @NotEmpty | 2min |
| 🔵 低 | 创建独立 DormUpdateDTO/RoomUpdateDTO | 30min |
| 🔵 低 | LogQueryDTO 添加 90 天校验 | 15min |
| 🔵 低 | 统一 Controller 参数绑定风格 | 1h |
| 🔵 低 | 补充 exportFees TODO 注释 | 2min |

---

> **检查官署名**：后端 CodeGraphy 检查规则 (0005)
> **检查日期**：2026-06-06
> **总体评分**：92 / 100
> **结论**：✅ 代码质量良好，架构规范，业务逻辑完整。仅 2 项需要整改，4 项建议优化。
