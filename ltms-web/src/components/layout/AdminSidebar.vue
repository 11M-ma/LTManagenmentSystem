<template>
  <div class="sidebar-wrapper">
    <div class="logo">
      <span v-if="!appStore.sidebarCollapsed">物流运输管理</span>
      <span v-else>管理</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="appStore.sidebarCollapsed"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409eff"
      router
    >
      <el-menu-item index="/dashboard">
        <el-icon><Odometer /></el-icon>
        <span>工作台</span>
      </el-menu-item>
      <el-menu-item index="/tasks">
        <el-icon><List /></el-icon>
        <span>运输任务</span>
      </el-menu-item>
      <el-menu-item index="/vehicles">
        <el-icon><Van /></el-icon>
        <span>车辆管理</span>
      </el-menu-item>
      <el-menu-item index="/drivers">
        <el-icon><User /></el-icon>
        <span>司机管理</span>
      </el-menu-item>
      <el-menu-item index="/settlements">
        <el-icon><Money /></el-icon>
        <span>费用结算</span>
      </el-menu-item>
      <el-menu-item index="/reports">
        <el-icon><DataAnalysis /></el-icon>
        <span>报表统计</span>
      </el-menu-item>
      <el-menu-item index="/ai-chat">
        <el-icon><ChatDotRound /></el-icon>
        <span>智能助手</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/store/app'

const route = useRoute()
const appStore = useAppStore()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.sidebar-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  white-space: nowrap;
}

.el-menu {
  border-right: none;
  flex: 1;
}
</style>
