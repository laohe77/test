<template>
  <el-container class="shell">
    <el-header class="shell-header" height="56px">
      <div class="brand">CRM 客户管理</div>
      <div class="actions">
        <span class="user">{{ auth.username }}</span>
        <el-button type="danger" link @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-container class="shell-body">
      <el-aside width="220px" class="shell-aside">
        <el-menu :key="activeMenuPath" :default-active="activeMenuPath" router class="shell-menu">
          <el-menu-item v-for="item in appMenuItems" :key="item.path" :index="item.path">
            {{ item.title }}
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="shell-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { appMenuItems } from '@/config/appMenu'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const activeMenuPath = computed(() => {
  const p = route.path
  for (const item of appMenuItems) {
    if (p === item.path || p.startsWith(item.path + '/')) {
      return item.path
    }
  }
  return p
})

function logout() {
  auth.clear()
  router.push({ name: 'login' })
}
</script>

<style scoped>
.shell {
  height: 100vh;
  flex-direction: column;
}

.shell-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
}

.brand {
  font-weight: 600;
  font-size: 1.05rem;
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user {
  color: #6b7280;
  font-size: 14px;
}

.shell-body {
  flex: 1;
  min-height: 0;
}

.shell-aside {
  background: #fff;
  border-right: 1px solid #e5e7eb;
}

.shell-menu {
  border-right: none;
}

.shell-main {
  --shell-main-pad-x: 24px;
  padding: 20px var(--shell-main-pad-x) 32px;
  overflow: auto;
  background: #f9fafb;
}
</style>
