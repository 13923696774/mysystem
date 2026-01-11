<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside
      :width="isCollapse ? '80px' : '280px'"
      class="layout-aside"
      :class="{ 'is-collapsed': isCollapse }"
    >
      <div class="logo">
        <el-icon v-if="isCollapse"><Fold /></el-icon>
        <span v-else>健身会员系统</span>
      </div>
      
      <el-menu
        :collapse="isCollapse"
        :default-active="activeMenu"
        router
        class="aside-menu"
      >
        <!-- 管理员菜单 -->
        <template v-if="userStore.role === 'ADMIN'">
          <el-menu-item index="/admin/dashboard">
            <el-icon><Histogram /></el-icon>
            <template #title>数据统计</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/home">
            <el-icon><House /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/members">
            <el-icon><User /></el-icon>
            <template #title>会员管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/staff">
            <el-icon><Avatar /></el-icon>
            <template #title>员工管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/courses">
            <el-icon><Document /></el-icon>
            <template #title>课程管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/card-types">
            <el-icon><CreditCard /></el-icon>
            <template #title>卡类型管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/coaches">
            <el-icon><Avatar /></el-icon>
            <template #title>教练管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/schedules">
            <el-icon><Calendar /></el-icon>
            <template #title>排班管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/finance/stats">
            <el-icon><Money /></el-icon>
            <template #title>财务统计</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/health">
            <el-icon><Histogram /></el-icon>
            <template #title>健康数据录入</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/gifts">
            <el-icon><ShoppingCart /></el-icon>
            <template #title>礼品管理</template>
          </el-menu-item>
          
          <el-menu-item index="/admin/logs/operation">
            <el-icon><Document /></el-icon>
            <template #title>操作日志</template>
          </el-menu-item>

        </template>
        
        <!-- 员工菜单 -->
        <template v-else-if="userStore.role === 'STAFF'">
          <el-menu-item index="/staff/dashboard">
            <el-icon><Histogram /></el-icon>
            <template #title>数据统计</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/home">
            <el-icon><House /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/members">
            <el-icon><User /></el-icon>
            <template #title>会员管理</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/courses">
            <el-icon><Document /></el-icon>
            <template #title>课程管理</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/coaches">
            <el-icon><Avatar /></el-icon>
            <template #title>教练管理</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/card-types">
            <el-icon><CreditCard /></el-icon>
            <template #title>卡类型管理</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/schedules">
            <el-icon><Calendar /></el-icon>
            <template #title>排班管理</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/booking-management">
            <el-icon><Ticket /></el-icon>
            <template #title>预约管理</template>
          </el-menu-item>
          
          
          <el-menu-item index="/staff/attendance">
            <el-icon><Checked /></el-icon>
            <template #title>签到管理</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/finance/stats">
            <el-icon><Money /></el-icon>
            <template #title>财务统计</template>
          </el-menu-item>
          
          <el-menu-item index="/staff/health">
            <el-icon><Histogram /></el-icon>
            <template #title>健康数据录入</template>
          </el-menu-item>
        </template>
        
        <!-- 会员菜单 -->
        <template v-else-if="userStore.role === 'MEMBER'">
          <el-menu-item index="/member/home">
            <el-icon><House /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          
          <el-menu-item index="/member/booking">
            <el-icon><Calendar /></el-icon>
            <template #title>课程预约</template>
          </el-menu-item>
          
          <el-menu-item index="/member/bookings">
            <el-icon><Ticket /></el-icon>
            <template #title>我的预约</template>
          </el-menu-item>
          
          <el-menu-item index="/member/profile">
            <el-icon><User /></el-icon>
            <template #title>个人中心</template>
          </el-menu-item>
          
          <el-menu-item index="/member/history">
            <el-icon><Histogram /></el-icon>
            <template #title>运动记录</template>
          </el-menu-item>
          
          <el-menu-item index="/member/billing">
            <el-icon><Money /></el-icon>
            <template #title>账单管理</template>
          </el-menu-item>
          
          <el-menu-item index="/member/recharge">
            <el-icon><Money /></el-icon>
            <template #title>账户充值</template>
          </el-menu-item>
          
          <el-menu-item index="/member/transactions">
            <el-icon><Document /></el-icon>
            <template #title>交易记录</template>
          </el-menu-item>
          
          <el-menu-item index="/member/health">
            <el-icon><Histogram /></el-icon>
            <template #title>我的健康</template>
          </el-menu-item>
          
          <el-menu-item index="/member/signin">
            <el-icon><Calendar /></el-icon>
            <template #title>每日签到</template>
          </el-menu-item>
          
          <el-menu-item index="/member/points">
            <el-icon><StarFilled /></el-icon>
            <template #title>我的积分</template>
          </el-menu-item>
          
          <el-menu-item index="/member/gifts">
            <el-icon><ShoppingCart /></el-icon>
            <template #title>积分商城</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区域 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-button
            type="text"
            @click="toggleSidebar"
            class="hamburger-btn"
          >
            <el-icon v-if="isCollapse"><Expand /></el-icon>
            <el-icon v-else><Fold /></el-icon>
          </el-button>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userAvatar"></el-avatar>
              <span class="username">{{ userStore.real_name || userStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  设置
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主要内容 -->
      <el-main class="layout-main">
        <router-view></router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import {
  Fold,
  Expand,
  House,
  User,
  Avatar,
  Calendar,
  Ticket,
  Checked,
  Histogram,
  Money,
  ArrowDown,
  Setting,
  SwitchButton,
  CreditCard,
  Document,
  StarFilled,
  ShoppingCart
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)
const userAvatar = ref('')

// 获取当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 切换侧边栏
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

// 处理下拉菜单命令
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      ElMessage.info('个人中心功能开发中')
      break
    case 'settings':
      ElMessage.info('设置功能开发中')
      break
    case 'logout':
      handleLogout()
      break
  }
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  ElMessage.success('退出登录成功')
  router.push('/login')
}

// 加载用户信息
onMounted(() => {
  if (!userStore.token) {
    router.push('/login')
    return
  }
  
  // 生成随机头像
  userAvatar.value = `https://ui-avatars.com/api/?name=${encodeURIComponent(userStore.real_name || userStore.username)}&background=random`
})

// 监听窗口大小，小屏自动折叠侧边栏
watch(() => window.innerWidth, (newWidth) => {
  if (newWidth < 768) {
    isCollapse.value = true
  } else {
    isCollapse.value = false
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
}

.layout-aside {
  background-color: #001529;
  color: #fff;
  transition: width 0.3s;
}

.layout-aside.is-collapsed {
  width: 80px !important;
}

.logo {
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: bold;
  border-bottom: 1px solid #1f2d3d;
}

.aside-menu {
  border-right: none;
  background-color: #001529;
  height: calc(100vh - 80px);
}

.aside-menu :deep(.el-menu-item),
.aside-menu :deep(.el-sub-menu__title) {
  color: #fff;
  border-bottom: 1px solid #1f2d3d;
  height: 60px;
  line-height: 60px;
  font-size: 16px;
  padding-left: 30px !important;
}

.aside-menu :deep(.el-menu-item:hover),
.aside-menu :deep(.el-sub-menu__title:hover),
.aside-menu :deep(.el-sub-menu__title:hover .el-sub-menu__icon-arrow) {
  background-color: rgba(24, 144, 255, 0.2); /* 使用半透明蓝色，更柔和 */
  color: #1890ff; /* 文字颜色改为蓝色 */
}

.aside-menu :deep(.el-menu-item.is-active) {
  background-color: rgba(24, 144, 255, 0.3);
  color: #1890ff;
}

/* 统一子菜单下拉背景色 */
.aside-menu :deep(.el-sub-menu .el-menu) {
  background-color: #001529 !important;
}

.aside-menu :deep(.el-sub-menu .el-menu-item) {
  background-color: #001529 !important;
  color: #fff !important;
}

.aside-menu :deep(.el-sub-menu .el-menu-item:hover) {
  background-color: rgba(24, 144, 255, 0.2) !important;
  color: #1890ff !important;
}

/* 确保图标显示 */
.aside-menu :deep(.el-menu-item .el-icon) {
  display: inline-block !important;
  margin-right: 12px;
  font-size: 24px;
  width: 24px;
  height: 24px;
}

.aside-menu :deep(.el-sub-menu__title .el-icon) {
  font-size: 24px;
  width: 24px;
  height: 24px;
  margin-right: 12px;
}

.layout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
}

.hamburger-btn {
  font-size: 20px;
  margin-right: 20px;
  color: #666;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.user-info .username {
  margin: 0 10px;
  font-size: 14px;
}

.layout-main {
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .layout-aside {
    position: fixed;
    left: 0;
    top: 0;
    z-index: 1000;
    height: 100vh;
    transition: transform 0.3s;
  }
  
  .layout-aside.is-collapsed {
    transform: translateX(-100%);
    width: 220px !important;
  }
  
  .logo span {
    font-size: 16px;
  }
  
  .user-info .username {
    display: none;
  }
}
</style>