# 会社寮管理システム 前端代码检查报告 (code-check-report.md)

> **检查日期**：2026-05-30
> **检查范围**：`dom-dev/src/` 全部前端代码
> **技术栈**：Vue3 + Vite + Element Plus + ECharts + Pinia + TypeScript

---

## 一、总体评估

| 指标 | 状态 | 说明 |
|------|------|------|
| 页面数量 | ✅ 10 | 覆盖全部业务模块 |
| API 模块 | ✅ 8 | 含 Mock 数据 |
| 公共组件 | ✅ 4 | BaseTable/BaseForm/BaseChart/SearchForm |
| 状态管理 | ✅ 1 | Pinia userStore |
| 路由守卫 | ⚠️ | 仅有登录检查，无权限守卫 |
| TypeScript | ✅ | 全面使用 TS |
| Mock 数据 | ✅ | 完整模拟后端 |

---

## 二、问题列表

### 🔴 严重问题

#### 2.1 路由缺少权限控制
- **位置**：`router/index.ts`
- **问题**：路由守卫只检查 `token` 是否存在，未根据用户角色（ADMIN/MANAGER/FINANCE/USER）做页面级权限过滤。例如 FINANCE 角色不应访问 `/dorms`、`/rooms`，USER 角色不应访问 `/fees`、`/settings`。
- **影响**：任何登录用户都能访问所有页面 URL
- **建议**：在 `router.beforeEach` 或 `meta` 中增加 `roles` 字段，结合 `userStore.userInfo.role` 做判断

#### 2.2 页面级权限未与 UI 联动
- **位置**：`Settings.vue` 的权限配置是独立的 checkbox 管理，但未与路由守卫或菜单显示联动
- **影响**：Settings 中设置的权限仅存储于 mockRoles，未真正影响页面访问和菜单显示
- **建议**：菜单项根据 `userStore.userInfo.role` 动态过滤，路由守卫读取角色权限

---

### 🟡 中等问题

#### 2.3 BaseChart.vue 未被使用
- **位置**：`components/BaseChart.vue`
- **问题**：定义了通用图表组件，但 `Dashboard.vue` 和 `Fees.vue` 都各自内联 ECharts 初始化代码（`echarts.init()`, `setOption()` 等），未复用 `BaseChart.vue`
- **影响**：代码重复，图表初始化逻辑散落在 2 个页面中（约 80+ 行重复代码），且没有利用 BaseChart 的 watch option 自动更新能力
- **建议**：将 Dashboard.vue 和 Fees.vue 的图表改用 `<BaseChart :option="barOption" />` 和 `<BaseChart :option="lineOption" />`

#### 2.4 组件使用不一致
- **位置**：`Checkins.vue`, `Checkouts.vue`, `Fees.vue`
- **问题**：`Dorms.vue` 和 `Rooms.vue` 使用了 `SearchForm` + `BaseTable` 组件，但 `Checkins.vue`、`Checkouts.vue`、`Fees.vue` 直接内联 `el-form` + `el-table` + `el-pagination`，未复用公共组件
- **影响**：搜索栏和表格的样式/交互不统一，维护成本高
- **建议**：统一将 Checkins/Checkouts/Fees 的搜索栏和表格改为使用 `SearchForm` + `BaseTable`

#### 2.5 DashboardSummary 计算逻辑缺失
- **位置**：`api/mockData.ts`
- **问题**：`getDashboardSummary()` 函数在 mockData.ts 中被引用但未在提供的代码中展示完整实现。`Dashboard.vue` 和 `Fees.vue` 都依赖此函数。
- **影响**：潜在的数据不一致风险
- **建议**：确认 `getDashboardSummary()` 的完整实现，确保它返回正确的 `DashboardSummary` 类型

---

### 🔵 轻微问题

#### 2.6 类型导入不一致
- **位置**：多处
- **问题**：有些页面从 `api/mockData.ts` 导入类型（如 `Dorm`, `Room`），有些从对应的 API 模块导入。例如：
  - `Rooms.vue`：`import type { Dorm } from '@/api/mockData'`
  - `Dorms.vue`：`import { type Dorm } from '@/api/dorms'`（实际 re-export 自 mockData）
- **影响**：类型来源不统一，重构时容易遗漏
- **建议**：统一从 API 模块导入类型（因为 API 模块已经 re-export 了类型）

#### 2.7 KPI 卡片代码重复
- **位置**：`Dashboard.vue` 和 `Fees.vue`
- **问题**：两个页面都有相同的 KPI 卡片 HTML 结构和样式（入居者数/空室数/当月寮費合計），代码完全重复
- **建议**：抽取为 `KpiCards.vue` 公共组件

#### 2.8 图表初始化逻辑重复
- **位置**：`Dashboard.vue` 和 `Fees.vue`
- **问题**：两个页面的 `initCharts()` 函数逻辑高度相似，都有柱状图（寮別入居率）和折线图（寮費推移）
- **建议**：统一使用 `BaseChart.vue`，将 option 构建逻辑抽取为 composable（如 `useCharts.ts`）

#### 2.9 无国际化 (i18n) 支持
- **位置**：全部页面
- **问题**：所有 UI 文本（标签、按钮、提示信息）均硬编码为日文，扩展性差
- **影响**：如果未来需要支持多语言，需大量修改
- **建议**：如需求确认仅日文，可暂不处理。如有多语言需求，建议引入 `vue-i18n`

#### 2.10 `el-table` 的 `type="selection"` 未利用
- **位置**：`Checkins.vue`, `Checkouts.vue`
- **问题**：表格有 `type="selection"` 列，但没有任何批量操作按钮
- **影响**：多选功能存在但无实际用途
- **建议**：要么删除 selection 列，要么增加批量审批等批量操作

#### 2.11 内联样式不统一
- **位置**：多处
- **问题**：一些页面使用 `<style scoped lang="scss">`，一些使用内联 `style="..."`。Dashboard.vue 主体样式在何处不明确（代码截断）。
- **建议**：统一使用 scoped SCSS

#### 2.12 `router/index.ts` 未使用的导入
- **位置**：`router/index.ts` 第 3 行
- **问题**：`import { type RouteRecordRaw }` 仅在类型注解中使用，但 TypeScript 中 `type` 导入已是正确的。实际上 `RouteRecordRaw` 在 `routes` 的类型注解中被使用，此条不算问题。

---

## 三、组件使用情况矩阵

| 页面 | SearchForm | BaseTable | BaseForm | BaseChart |
|------|:---:|:---:|:---:|:---:|
| Dashboard.vue | - | - | - | ❌ (内联) |
| Dorms.vue | ✅ | ✅ | ✅ | - |
| Rooms.vue | ✅ | ✅ | ✅ | - |
| Checkins.vue | ❌ (内联) | ❌ (内联) | - | - |
| CheckinNew.vue | - | - | - | - |
| Checkouts.vue | ❌ (内联) | ❌ (内联) | - | - |
| CheckoutNew.vue | - | - | - | - |
| Fees.vue | ❌ (内联) | ❌ (内联) | - | ❌ (内联) |
| Login.vue | - | - | - | - |
| Settings.vue | ❌ (内联) | ❌ (内联) | - | - |

> 公共组件整体复用率偏低，约 40% 的页面（Dorms/Rooms）正确使用了公共组件。

---

## 四、API 调用情况

| 页面 | 调用的 API |
|------|-----------|
| Dashboard | `getFeeSummary()`, mockCheckins, mockCheckouts |
| Dorms | `getDorms()`, `createDorm()`, `updateDorm()`, `deleteDorm()` |
| Rooms | `getRooms()`, `createRoom()`, `updateRoom()`, `deleteRoom()`, `getDorms()` |
| Checkins | `getCheckins()`, `approveCheckin()`, `rejectCheckin()`, `getRooms()` |
| CheckinNew | `createCheckin()`, `getDorms()` |
| Checkouts | `getCheckouts()`, `approveCheckout()`, `completeCheckout()` |
| CheckoutNew | `createCheckout()`, `getDorms()`, `getRooms()` |
| Fees | `getFees()`, `getFeeSummary()`, `calculateFees()`, `exportFees()` |
| Login | `userStore.login()` |
| Settings | `getRoles()`, `updateRolePermissions()`, `importExcel()`, `getLogs()` |

---

## 五、数据流调用链路完整度

### 已验证的完整链路：

1. **页面初始化** ✅
   ```
   Dorms.vue onMounted() → api/dorms.ts getDorms(query) → mockDorms filter → 分页返回
   ```

2. **新增数据** ✅
   ```
   Dorms.vue handleAdd() + BaseForm submit → api/dorms.ts createDorm(form) → mockDorms.unshift()
   ```

3. **修改数据** ✅
   ```
   Dorms.vue handleEdit(row) + BaseForm submit → api/dorms.ts updateDorm(id, form) → mockDorms[index] = {...}
   ```

4. **删除数据** ✅
   ```
   Dorms.vue handleDelete(id) → api/dorms.ts deleteDorm(id) → mockDorms.splice()
   ```

5. **审批状态变更** ✅
   ```
   Checkins.vue doApprove() → api/checkins.ts approveCheckin(id, {assignedRoomId}) → 更新 room.occupiedCount, dorm.occupiedCount
   ```

6. **数据联动** ✅
   ```
   CheckoutNew.vue onDormChange(dormId) → api/rooms.ts getRooms({dormId}) → filter IN_USE → roomOptions
   ```

7. **图表初始化** ✅
   ```
   Dashboard.vue onMounted() → api/fees.ts getFeeSummary() → nextTick() → echarts.init()
   ```

### ⚠️ 链路不完整：
- `Fees.vue` 的 `calculateFees()` 和 `exportFees()` 调用了 API 但未更新表格数据，需要手动刷新
- `Dashboard.vue` 的待审批列表直接读取 mockCheckins/mockCheckouts，未走 API

---

## 六、优化建议总结

| 优先级 | 建议 | 预计工时 |
|--------|------|----------|
| 🔴 高 | 增加路由级角色权限守卫 | 2h |
| 🔴 高 | 菜单项根据角色动态过滤 | 1h |
| 🟡 中 | Dashboard/Fees 改用 BaseChart | 1h |
| 🟡 中 | Checkins/Checkouts/Fees 改用 SearchForm+BaseTable | 2h |
| 🟡 中 | 抽取 KPI 卡片为公共组件 | 0.5h |
| 🔵 低 | 统一类型导入来源 | 0.5h |
| 🔵 低 | 删除未使用的 selection 列或增加批量操作 | 1h |
| 🔵 低 | 统一内联样式为 scoped SCSS | 1h |
| 🔵 低 | 评估是否需要 vue-i18n | 0.5h |

---

> **注意**：本报告基于 2026-05-30 代码快照。修复后请更新本报告状态。
