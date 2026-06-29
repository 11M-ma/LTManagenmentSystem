<template>
  <el-container class="company-layout">
    <el-aside :width="sidebarCollapsed ? '64px' : '220px'" class="company-sidebar">
      <CompanySidebar />
    </el-aside>
    <el-container>
      <el-header class="company-header">
        <CompanyHeader />
      </el-header>
      <el-main class="company-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useAppStore } from '@/store/app'
import CompanySidebar from './CompanySidebar.vue'
import CompanyHeader from './CompanyHeader.vue'

const appStore = useAppStore()
const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
</script>

<style scoped>
.company-layout {
  height: 100%;
}

.company-sidebar {
  background-color: #2c3e50;
  transition: width 0.3s;
  overflow: hidden;
}

.company-header {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.company-main {
  background: #f0f2f5;
  min-height: calc(100vh - 60px);
}
</style>
