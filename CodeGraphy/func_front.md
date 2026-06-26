# 会社寮管理システム 前端功能索引 (func_front.md)

> **生成日**：2026-05-30
> **项目**：dom-dev (Vue3 + Vite + Element Plus + ECharts + Pinia)
> **用途**：CodeGraphy 前端代码索引，新增代码前必须查阅本文档确认复用可能性

---

## 一、技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | 3.x | Composition API |
| Vite | 5.x | 构建工具 |
| Element Plus | 2.x | UI 组件库 |
| ECharts | 5.x | 数据可视化 |
| Axios | 1.x | HTTP 通信 |
| Pinia | 2.x | 状态管理 |
| Vue Router | 4.x | 路由 |
| TypeScript | - | 类型约束 |

---

## 二、Views（页面视图）

### 2.1 Dashboard.vue — ダッシュボード
- **路由**：`/dashboard`
- **功能**：KPI 卡片（入居者数/空室数/当月寮費合計/承認待ち）+ 柱状图（寮別入居率）+ 折线图（寮費推移）+ 快捷操作按钮 + 待审批列表
- **依赖 API**：`getFeeSummary()` from `api/fees.ts`, `mockCheckins`, `mockCheckouts` from `api/mockData.ts`
- **依赖组件**：无（直接使用 Element Plus + ECharts）
- **调用链路**：
  ```
  Dashboard.vue onMounted() → loadData()
    ↓
  api/fees.ts getFeeSummary() → getDashboardSummary() from mockData.ts
    ↓
  nextTick() → initCharts() → echarts.init()
  ```

### 2.2 Dorms.vue — 寮管理
- **路由**：`/dorms`
- **功能**：寮列表搜索/筛选/分页、新增寮弹窗（BaseForm，含 roomCount/capacity 字段+正整数校验）、编辑寮弹窗、删除确认（校验寮下是否存在部屋/入住记录）、寮详情弹窗（含编辑按钮）
- **依赖 API**：`getDorms()`, `createDorm()`, `updateDorm()`, `deleteDorm()` from `api/dorms.ts`
- **依赖组件**：`SearchForm`, `BaseTable`, `BaseForm`
- **查询参数**：`keyword`, `genderType`, `location`, `page`, `pageSize`
- **表单字段**：`name`, `address`, `genderType`, `dormType`, `roomCount`（必填、≥1整数）, `capacity`（必填、≥1整数）, `remark`
- **校验**：roomCount≥1/capacity≥1 正整数校验、删除前校验 occupiedCount>0 或 roomCount>0 时禁止删除
- **调用链路**：
  ```
  Dorms.vue onMounted() → loadData()
    ↓
  api/dorms.ts getDorms(query)
    ↓
  mockDorms filter → 返回分页数据
  ```

### 2.3 Rooms.vue — 部屋管理
- **路由**：`/rooms`
- **功能**：部屋列表搜索/筛选/分页、新增部屋弹窗、编辑部屋弹窗、删除确认（IN_USE时禁止删除）、部屋详情弹窗（含编辑按钮）
- **依赖 API**：`getRooms()`, `createRoom()`, `updateRoom()`, `deleteRoom()` from `api/rooms.ts`, `getDorms()` for 寮下拉选项
- **依赖组件**：`SearchForm`, `BaseTable`, `BaseForm`
- **查询参数**：`keyword`, `dormId`, `capacity`, `status`, `page`, `pageSize`
- **表单字段**：`dormId`, `name`, `area`, `capacity`, `type`, `remark`
- **校验**：删除前 status=IN_USE 时禁止删除
- **调用链路**：
  ```
  Rooms.vue onMounted() → loadDormOptions() + loadData()
    ↓
  api/dorms.ts getDorms() → dormOptions
  api/rooms.ts getRooms(query) → tableData
  ```

### 2.4 Checkins.vue — 入寮管理
- **路由**：`/checkins`
- **功能**：入寮申请列表/搜索/筛选/分页、审批通过弹窗（选部屋）、审批拒绝弹窗、详情弹窗
- **依赖 API**：`getCheckins()`, `approveCheckin()`, `rejectCheckin()` from `api/checkins.ts`, `getRooms()` for 部屋下拉选项
- **依赖组件**：无（内联 el-dialog）
- **查询参数**：`keyword`, `status`, `startDate`, `endDate`, `page`, `pageSize`
- **调用链路**：
  ```
  Checkins.vue handleApprove(row)
    ↓
  approveVisible=true → 选部屋 → doApprove()
    ↓
  api/checkins.ts approveCheckin(id, {assignedRoomId, reviewComment})
  ```

### 2.5 CheckinNew.vue — 入寮申請作成
- **路由**：`/checkins/new` (hidden)
- **功能**：入寮申请表单（申请者姓名/社员种别/性别/希望寮/希望日期/备注）、日期校验（不能早于当天）、性别与寮类型一致性校验
- **依赖 API**：`createCheckin()` from `api/checkins.ts`, `getDorms()` for 寮下拉选项
- **依赖组件**：无
- **表单字段**：`applicantName`, `applicantType`, `gender`, `preferredDormId`, `preferredDate`（≥今日）, `remarks`
- **校验**：preferredDate 不能早于当天、性别与所选寮 genderType 必须一致
- **调用链路**：
  ```
  CheckinNew.vue handleSubmit()
    ↓
  api/checkins.ts createCheckin(form)
    ↓
  router.push('/checkins')
  ```

### 2.6 Checkouts.vue — 退寮管理
- **路由**：`/checkouts`
- **功能**：退寮申请列表/搜索/筛选/分页、审批弹窗（含 reviewComment 必填输入）、退寮完了处理（ElMessageBox确认）、详情弹窗
- **依赖 API**：`getCheckouts()`, `approveCheckout()`, `completeCheckout()` from `api/checkouts.ts`
- **依赖组件**：无（内联 el-dialog）
- **查询参数**：`keyword`, `status`, `startDate`, `endDate`, `page`, `pageSize`
- **校验**：审批时必须填写 reviewComment（不允许为空）
- **调用链路**：
  ```
  Checkouts.vue handleApprove(row)
    ↓
  approveVisible=true → 填写 reviewComment → doApprove()
    ↓
  api/checkouts.ts approveCheckout(id, {reviewComment})
  Checkouts.vue handleComplete(row)
    ↓
  ElMessageBox.confirm → api/checkouts.ts completeCheckout(id)
  ```

### 2.7 CheckoutNew.vue — 退寮申請作成
- **路由**：`/checkouts/new` (hidden)
- **功能**：退寮申请表单（退寮者姓名/所属寮/部屋号/预定日期/退寮理由）
- **依赖 API**：`createCheckout()` from `api/checkouts.ts`, `getDorms()`, `getRooms()` for 数据联动
- **依赖组件**：无
- **データ聯動**：选择寮 → `onDormChange()` → 加载该寮下 IN_USE 状态的部屋
- **调用链路**：
  ```
  CheckoutNew.vue onDormChange(dormId)
    ↓
  api/rooms.ts getRooms({dormId, pageSize:100}) → filter IN_USE → roomOptions
  CheckoutNew.vue handleSubmit()
    ↓
  api/checkouts.ts createCheckout(form)
    ↓
  router.push('/checkouts')
  ```

### 2.8 Fees.vue — 寮費管理
- **路由**：`/fees`
- **功能**：KPI 卡片 + 柱状图/折线图 + 寮費列表搜索/分页 + 再計算 + エクスポート
- **依赖 API**：`getFees()`, `getFeeSummary()`, `calculateFees()`, `exportFees()` from `api/fees.ts`
- **依赖组件**：无（直接使用 Element Plus + ECharts）
- **查询参数**：`keyword`, `feeMonth`, `paymentStatus`, `page`, `pageSize`
- **调用链路**：
  ```
  Fees.vue onMounted() → loadSummary() + loadData()
    ↓
  api/fees.ts getFeeSummary() → KPI + 图表
  api/fees.ts getFees(query) → tableData
  ```

### 2.9 Login.vue — ログイン
- **路由**：`/login` (noAuth)
- **功能**：用户名密码登录，渐变背景
- **依赖 API**：`userStore.login()` → `api/auth.ts login()`
- **依赖组件**：无
- **表单字段**：`username`, `password`
- **Demo 账号**：admin/admin123, manager/manager123, finance/finance123, user/user123
- **调用链路**：
  ```
  Login.vue handleLogin()
    ↓
  stores/user.ts login(username, password)
    ↓
  api/auth.ts login({username, password})
    ↓
  localStorage.setItem('token', ...) + router.push('/dashboard')
  ```

### 2.10 Settings.vue — システム設定
- **路由**：`/settings`
- **功能**：Tab 切换（役割権限管理 / Excelデータインポート / 操作ログ）
- **依赖 API**：`getRoles()`, `updateRolePermissions()`, `importExcel()`, `getLogs()` from `api/system.ts`
- **依赖组件**：无
- **角色权限**：ADMIN(全権限)/MANAGER/財務/一般 → 12 个权限 checkbox
- **调用链路**：
  ```
  Settings.vue handleSavePerm(row)
    ↓
  api/system.ts updateRolePermissions(id, permissions)
  Settings.vue handleImport()
    ↓
  api/system.ts importExcel(formData)
  ```

### 2.11 Keys.vue — 鍵管理（🆕 2026-05-30 新增）
- **路由**：`/keys`
- **功能**：鍵一覧搜索/筛选/分页、新規鍵登録弹窗（BaseForm）、編集弹窗、削除確認、鍵貸出弹窗、鍵返却確認
- **依赖 API**：`getKeys()`, `createKey()`, `updateKey()`, `deleteKey()`, `lendKey()`, `returnKey()` from `api/keys.ts`, `getDorms()` for 寮下拉选项, `getRooms()` for 部屋联动
- **依赖组件**：`SearchForm`, `BaseTable`, `BaseForm`
- **查询参数**：`keyword`, `dormId`, `status`, `page`, `pageSize`
- **表单字段**：`keyNumber`, `keyName`, `dormId`, `roomId`, `remark`
- **状态**：IN_STOCK(在庫) / LENT_OUT(貸出中) / LOST(紛失)
- **データ聯動**：选择寮 → `onFormDormChange()` → 加载该寮下部屋列表
- **调用链路**：
  ```
  查询：
  Keys.vue onMounted() → loadDormOptions() + loadData()
    ↓
  api/dorms.ts getDorms() → dormOptions
  api/keys.ts getKeys(query) → tableData

  新增：
  Keys.vue handleAdd() + BaseForm submit → api/keys.ts createKey(form)

  編集：
  Keys.vue handleEdit(row) + BaseForm submit → api/keys.ts updateKey(id, form)

  削除：
  Keys.vue handleDelete(id) → api/keys.ts deleteKey(id)

  貸出（状态变更）：
  Keys.vue handleLend(row) → lendVisible=true → doLend()
    ↓
  api/keys.ts lendKey(id, {holderName, lendDate, remark})

  返却（状态变更）：
  Keys.vue handleReturn(row) → ElMessageBox.confirm
    ↓
  api/keys.ts returnKey(id, {returnDate})
  ```

---

## 三、Components（公共组件）

### 3.1 BaseTable.vue — 通用表格
- **Props**：`data`, `total`, `loading`, `selectable`, `showIndex`, `showPagination`, `page`, `pageSize`, `pageSizes`, `totalLabel`, `unitLabel`, `emptyText`, `opWidth`
- **Slots**：`actions`(工具栏按钮), `columns`(列定义), `operations`(行操作)
- **Events**：`pageChange`, `selectionChange`, `update:page`, `update:pageSize`
- **使用页面**：`Dorms.vue`, `Rooms.vue`

### 3.2 BaseForm.vue — 通用表单弹窗
- **Props**：`modelValue`(v-model), `title`, `width`, `labelWidth`, `rules`, `form`, `submitting`, `submitText`, `cancelText`
- **Slots**：`default`(表单内容，暴露 form 对象)
- **Events**：`submit`, `closed`, `update:modelValue`
- **内置**：el-dialog + el-form + 表单验证 + 提交/取消按钮
- **使用页面**：`Dorms.vue`, `Rooms.vue`

### 3.3 BaseChart.vue — 通用图表
- **Props**：`option`(EChartsOption), `height`, `theme`
- **功能**：封装 ECharts 初始化 + 响应式 resize + watch option 自动更新
- **使用页面**：目前未被使用（Dashboard 和 Fees 直接内联 ECharts）

### 3.4 SearchForm.vue — 搜索表单
- **Props**：`model`(搜索条件对象), `searchText`, `resetText`
- **Slots**：`fields`(搜索字段)
- **Events**：`search`, `reset`
- **使用页面**：`Dorms.vue`, `Rooms.vue`

---

## 四、Api（接口模块）

### 4.1 api/auth.ts — 认证
| 函数 | 说明 | 参数 | 返回 |
|------|------|------|------|
| `login(params)` | 登录 | `{username, password}` | `{token, userInfo}` |
| `logout()` | 登出 | - | `void` |
| `getCurrentUser()` | 获取当前用户 | - | `UserInfo` |

### 4.2 api/dorms.ts — 寮管理
| 函数 | 说明 | 参数 | 返回 |
|------|------|------|------|
| `getDorms(query)` | 寮一覧 | `{keyword?, genderType?, location?, page?, pageSize?}` | `{list:Dorm[], total, page, pageSize}` |
| `getDormById(id)` | 寮詳細 | `id: string` | `Dorm` |
| `createDorm(data)` | 新規寮 | `Partial<Dorm>` | `Dorm` |
| `updateDorm(id, data)` | 寮更新 | `id, Partial<Dorm>` | `Dorm` |
| `deleteDorm(id)` | 寮削除 | `id: string` | `null` |

### 4.3 api/rooms.ts — 部屋管理
| 函数 | 说明 | 参数 | 返回 |
|------|------|------|------|
| `getRooms(query)` | 部屋一覧 | `{keyword?, dormId?, capacity?, status?, page?, pageSize?}` | `{list:Room[], total, page, pageSize}` |
| `getRoomById(id)` | 部屋詳細 | `id: string` | `Room` |
| `createRoom(data)` | 新規部屋 | `Partial<Room>` | `Room` |
| `updateRoom(id, data)` | 部屋更新 | `id, Partial<Room>` | `Room` |
| `deleteRoom(id)` | 部屋削除 | `id: string` | `null` |

### 4.4 api/checkins.ts — 入寮管理
| 函数 | 说明 | 参数 | 返回 |
|------|------|------|------|
| `getCheckins(query)` | 入寮申請一覧 | `{keyword?, status?, startDate?, endDate?, page?, pageSize?}` | `{list:CheckinApplication[], total, page, pageSize}` |
| `getCheckinById(id)` | 申請詳細 | `id: string` | `CheckinApplication` |
| `createCheckin(data)` | 申請提出 | `Partial<CheckinApplication>` | `CheckinApplication` |
| `approveCheckin(id, data)` | 申請承認 | `id, {assignedRoomId, reviewComment?}` | `CheckinApplication` |
| `rejectCheckin(id, data)` | 申請却下 | `id, {reviewComment}` | `CheckinApplication` |

### 4.5 api/checkouts.ts — 退寮管理
| 函数 | 说明 | 参数 | 返回 |
|------|------|------|------|
| `getCheckouts(query)` | 退寮申請一覧 | `{keyword?, status?, startDate?, endDate?, page?, pageSize?}` | `{list:CheckoutApplication[], total, page, pageSize}` |
| `getCheckoutById(id)` | 申請詳細 | `id: string` | `CheckoutApplication` |
| `createCheckout(data)` | 申請提出 | `Partial<CheckoutApplication>` | `CheckoutApplication` |
| `approveCheckout(id, data)` | 申請承認 | `id, {reviewComment?}` | `CheckoutApplication` |
| `completeCheckout(id)` | 退寮完了 | `id: string` | `CheckoutApplication` |

### 4.6 api/fees.ts — 寮費管理
| 函数 | 说明 | 参数 | 返回 |
|------|------|------|------|
| `getFees(query)` | 寮費一覧 | `{keyword?, feeMonth?, paymentStatus?, page?, pageSize?}` | `{list:FeeRecord[], total, page, pageSize}` |
| `getFeeSummary()` | 統計摘要 | - | `DashboardSummary` |
| `calculateFees(month)` | 再計算 | `month: string` | `{calculatedCount, month}` |
| `exportFees(query)` | エクスポート | `FeeQuery` | `{exportUrl, fileName}` |

### 4.7 api/system.ts — 系统设置
| 函数 | 说明 | 参数 | 返回 |
|------|------|------|------|
| `getRoles()` | 角色一覧 | - | `{list:Role[]}` |
| `updateRolePermissions(id, permissions)` | 権限更新 | `id, permissions[]` | `Role` |
| `importExcel(formData)` | Excel import | `FormData` | `{importedCount, totalRows, failedRows}` |
| `getLogs(query)` | 操作ログ | `{operator?, action?, startDate?, endDate?, page?, pageSize?}` | `{list:OperationLog[], total, page, pageSize}` |

### 4.8 api/mockData.ts — Mock数据存储
- **Dorm**：6 个寮（東京第一/大阪支社/名古屋女子/横浜国際/福岡技術/札幌）
- **Room**：36 个房间（覆盖 6 个寮）
- **CheckinApplication**：6 条入寮申请
- **CheckoutApplication**：4 条退寮申请
- **FeeRecord**：10 条寮費记录
- **Role**：4 个角色（ADMIN/MANAGER/FINANCE/USER）
- **OperationLog**：8 条操作日志
- **DashboardSummary**：`getDashboardSummary()` 计算函数

### 4.9 api/keys.ts — 鍵管理（🆕 2026-05-30 新增）
| 函数 | 说明 | 参数 | 返回 |
|------|------|------|------|
| `getKeys(query)` | 鍵一覧 | `{keyword?, dormId?, status?, page?, pageSize?}` | `{list:KeyRecord[], total, page, pageSize}` |
| `createKey(data)` | 新規鍵登録 | `Partial<KeyRecord>` | `KeyRecord` |
| `updateKey(id, data)` | 鍵情報更新 | `id, Partial<KeyRecord>` | `KeyRecord` |
| `deleteKey(id)` | 鍵削除 | `id: string` | `null` |
| `lendKey(id, data)` | 鍵貸出 | `id, {holderName, lendDate, remark?}` | `KeyRecord` |
| `returnKey(id, data)` | 鍵返却 | `id, {returnDate?}` | `KeyRecord` |

---

## 五、Store（状态管理）

### 5.1 stores/user.ts — 用户状态
- **State**：`token`, `userInfo`
- **Actions**：`login(username, password)`, `logout()`, `refreshUserInfo()`
- **持久化**：token 和 userInfo 存在 localStorage
- **使用页面**：`Login.vue`, `MainLayout.vue`
- **路由守卫**：`router.beforeEach` 检查 token

---

## 六、Utils（工具函数）

### 6.1 utils/index.ts
| 函数 | 说明 |
|------|------|
| `delay(ms)` | 模拟网络延迟 |
| `mockResponse(data, code, message)` | 生成模拟响应 |
| `mockPageResponse(list, page, pageSize, total?)` | 生成分页响应 |
| `generateId()` | 生成唯一ID |
| `formatDate(date, format)` | 格式化日期 |
| `filterByKeyword(list, keyword, fields)` | 关键词过滤 |

### 6.2 utils/request.ts — Axios 封装
- **baseURL**：`/api`
- **timeout**：15000ms
- **请求拦截器**：自动附加 `Authorization: Bearer <token>`
- **响应拦截器**：统一错误处理、401 跳转登录页

---

## 七、Router（路由配置）

| 路径 | 名称 | 组件 | meta |
|------|------|------|------|
| `/login` | Login | Login.vue | `{noAuth:true}` |
| `/dashboard` | Dashboard | Dashboard.vue | `{icon:'Odometer'}` |
| `/dorms` | Dorms | Dorms.vue | `{icon:'OfficeBuilding'}` |
| `/rooms` | Rooms | Rooms.vue | `{icon:'Grid'}` |
| `/checkins` | Checkins | Checkins.vue | `{icon:'UserFilled'}` |
| `/checkins/new` | CheckinNew | CheckinNew.vue | `{hidden:true}` |
| `/checkouts` | Checkouts | Checkouts.vue | `{icon:'SwitchButton'}` |
| `/checkouts/new` | CheckoutNew | CheckoutNew.vue | `{hidden:true}` |
| `/fees` | Fees | Fees.vue | `{icon:'Money'}` |
| `/keys` | Keys | Keys.vue | `{icon:'Key'}` | 🆕
| `/settings` | Settings | Settings.vue | `{icon:'Setting'}` |

- **路由守卫**：未登录 → `/login`，已登录访问 `/login` → `/dashboard`

---

## 八、Layout（布局）

### 8.1 MainLayout.vue — 主布局
- **结构**：左侧菜单(el-menu) + 顶部导航(breadcrumb + 用户下拉) + 主体内容(router-view)
- **功能**：菜单折叠/展开、面包屑导航、用户登出
- **菜单项**：7 个（ダッシュボード/寮管理/部屋管理/入寮管理/退寮管理/寮費管理/システム設定）

---

## 九、数据类型定义

### Dorm
```ts
{ id, name, address, genderType:'MALE'|'FEMALE', dormType, roomCount, capacity, occupiedCount, remark, createdAt, updatedAt }
```

### Room
```ts
{ id, dormId, dormName, name, area, capacity, occupiedCount, status:'EMPTY'|'IN_USE'|'RESERVED', type, remark, createdAt, updatedAt }
```

### CheckinApplication
```ts
{ id, applicantName, applicantType:'JAPANESE'|'CHINA_ASSIGNMENT', gender, preferredDormId, preferredDormName, preferredDate, status:'PENDING'|'APPROVED'|'REJECTED', assignedRoomId, assignedRoomName, remarks, reviewComment, createdAt, updatedAt }
```

### CheckoutApplication
```ts
{ id, residentName, roomId, roomName, dormId, dormName, plannedDate, reason, status:'PENDING'|'APPROVED'|'COMPLETED'|'REJECTED', reviewComment, createdAt, updatedAt }
```

### FeeRecord
```ts
{ id, residentName, dormName, roomName, feeMonth, amount, paymentStatus:'UNPAID'|'PAID'|'PENDING', billingRule, generatedAt, updatedAt }
```

### Role
```ts
{ id, name, permissions:string[], description }
```

### OperationLog
```ts
{ id, operator, action, target, result, timestamp, detail }
```

### DashboardSummary
```ts
{ totalResidents, emptyRooms, monthlyFeeTotal, dormOccupancyRates:[{name,rate}], monthlyFeeTrend:[{month,amount}], pendingCheckins, pendingCheckouts }
```

### KeyRecord（🆕）
```ts
{ id, keyNumber, keyName, dormId, dormName, roomId, roomName, status:'IN_STOCK'|'LENT_OUT'|'LOST', holderName, lendDate, returnDate, remark, createdAt, updatedAt }
```

---

## 十、角色权限定义

| 角色 | 标识 | 权限范围 |
|------|------|----------|
| システム管理者 | ADMIN | `all`（全権限） |
| 寮管理者 | MANAGER | dorms:rw, rooms:rw, checkins:rw, checkouts:rw, fees:r, dashboard:r |
| 財務担当 | FINANCE | fees:rw, dashboard:r |
| 一般社員 | USER | checkins:r, checkouts:rw |

---

> **注意**：本文档在每次新增/修改页面、组件、接口后必须同步更新。
