<template>
  <div class="home">
    <h1>欢迎使用健身会员管理系统</h1>
    <div class="role-selector">
      <el-button type="primary" @click="$router.push('/admin/dashboard')">管理员登录</el-button>
      <el-button type="success" @click="$router.push('/staff/dashboard')">员工登录</el-button>
      <el-button type="info" @click="$router.push('/member/dashboard')">会员登录</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'HomeView'
}
</script>

<style scoped>
.home {
  text-align: center;
  padding: 50px;
}

.role-selector {
  margin-top: 30px;
}

.role-selector button {
  margin: 0 10px;
}
</style>
