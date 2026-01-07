<template>
  <div class="admin-layout">
    <header class="admin-header">
      <h2>管理员控制台</h2>
    </header>
    <div class="admin-content">
      <nav class="admin-sidebar">
        <ul>
          <li><router-link to="/admin/dashboard"><el-icon><House /></el-icon>仪表盘</router-link></li>
          <li><router-link to="/admin/members"><el-icon><User /></el-icon>会员管理</router-link></li>
          <li><router-link to="/admin/staff"><el-icon><Avatar /></el-icon>员工管理</router-link></li>
          <li><router-link to="/admin/statistics"><el-icon><DataAnalysis /></el-icon>统计分析</router-link></li>
        </ul>
      </nav>
      <main class="admin-main">
        <router-view></router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { House, User, Avatar, DataAnalysis } from '@element-plus/icons-vue'
</script>

<style scoped>
.admin-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.admin-header {
  background-color: #409eff;
  color: white;
  padding: 0 20px;
  display: flex;
  align-items: center;
  height: 60px;
}

.admin-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.admin-sidebar {
  width: 200px;
  background-color: #f5f7fa;
  border-right: 1px solid #e4e7ed;
  padding: 20px 0;
}

.admin-sidebar ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.admin-sidebar li {
  margin-bottom: 10px;
}

.admin-sidebar a {
  display: flex;
  align-items: center;
  padding: 10px 20px;
  text-decoration: none;
  color: #303133;
}

.admin-sidebar a .el-icon {
  margin-right: 8px;
  font-size: 18px;
}

.admin-sidebar a:hover {
  background-color: #ecf5ff;
  color: #409eff;
}

.admin-sidebar .router-link-active {
  background-color: #ecf5ff;
  color: #409eff;
  border-right: 3px solid #409eff;
}

.admin-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
</style>
