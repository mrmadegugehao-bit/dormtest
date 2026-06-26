<template>
  <el-container class="main-container">
    <!-- 左侧菜单 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo-section">
        <img src="/vite.svg" alt="logo" class="logo-img" />
        <span v-show="!isCollapse" class="logo-title">会社寮管理</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>ダッシュボード</span>
        </el-menu-item>
        <el-menu-item index="/dorms">
          <el-icon><OfficeBuilding /></el-icon>
          <span>寮管理</span>
        </el-menu-item>
        <el-menu-item index="/rooms">
          <el-icon><Grid /></el-icon>
          <span>部屋管理</span>
        </el-menu-item>
        <el-menu-item index="/checkins">
          <el-icon><UserFilled /></el-icon>
          <span>入寮管理</span>
        </el-menu-item>
        <el-menu-item index="/checkouts">
          <el-icon><SwitchButton /></el-icon>
          <span>退寮管理</span>
        </el-menu-item>
        <el-menu-item index="/fees">
          <el-icon><Money /></el-icon>
          <span>寮費管理</span>
        </el-menu-item>
        <el-menu-item index="/keys">
          <el-icon><Key /></el-icon>
          <span>鍵管理</span>
        </el-menu-item>
        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <span>システム設定</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧主体 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="navbar">
        <div class="navbar-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">ホーム</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="navbar-right">
          <el-dropdown trigger="click">
            <div class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="user-name">{{ userStore.userInfo?.name || 'ユーザー' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  <span>役割：{{ userStore.userInfo?.role || '-' }}</span>
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>ログアウト
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主体内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const isCollapse = ref(false)

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title as string || '')

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('ログアウトしてもよろしいですか？', '確認', {
      type: 'warning'
    })
    await userStore.logout()
  } catch {
    // 取消
  }
}
</script>

<style scoped lang="scss">
.main-container {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  overflow: hidden;
  transition: width 0.3s;
  .logo-section {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    .logo-img {
      width: 28px;
      height: 28px;
    }
    .logo-title {
      color: #fff;
      font-size: 16px;
      font-weight: 700;
      white-space: nowrap;
    }
  }
  .el-menu {
    border-right: none;
  }
}

.navbar {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  padding: 0 20px;
  .navbar-left {
    display: flex;
    align-items: center;
    gap: 16px;
    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      color: #606266;
      &:hover { color: #409eff; }
    }
  }
  .navbar-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      .user-name {
        font-size: 14px;
        color: #303133;
      }
    }
  }
}

.main-content {
  background: #f5f7fa;
  height: calc(100vh - 60px);
  overflow-y: auto;
  padding: 20px;
}
</style>
