<template>
  <div class="coach-list">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>教练管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加教练
      </el-button>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-input
        v-model="searchParams.name"
        placeholder="按姓名搜索"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </template>
      </el-input>
    </div>
    
    <!-- 教练表格 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="coaches.records"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        
        <el-table-column prop="name" label="姓名" min-width="120" />
        
        <el-table-column prop="phone" label="手机号" min-width="150" />
        
        <el-table-column prop="specialty" label="专长" min-width="150" />
        
        <el-table-column label="创建时间" width="180" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              @click="handleEdit(scope.row)"
              style="margin-right: 5px"
            >
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            
            <el-button
              type="danger"
              size="small"
              @click="handleDelete(scope.row)"
            >
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 无数据提示 -->
      <el-empty v-if="!loading && coaches.records.length === 0" description="暂无教练数据" />
    </div>
    
    <!-- 分页 -->
    <div class="pagination-container" v-if="!loading && coaches.total > 0">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="coaches.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 添加/编辑教练表单 -->
    <CoachForm
      :visible="formVisible"
      :is-edit="isEdit"
      :edit-data="selectedCoach"
      @close="handleFormClose"
      @success="handleFormSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search } from '@element-plus/icons-vue'
import CoachForm from '../../components/CoachForm.vue'
import { coachApi } from '../../api/coach'

// Loading state
const loading = ref(false)

// Coaches data
const coaches = ref({
  records: [],
  total: 0,
  size: 10,
  current: 1
})

// Search parameters
const searchParams = reactive({
  name: ''
})

// Pagination
const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

// Form visibility
const formVisible = ref(false)

// Edit mode
const isEdit = ref(false)

// Selected coach for edit
const selectedCoach = ref(null)

// Format date
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// Load coaches data
const loadCoaches = async () => {
  loading.value = true
  try {
    const params = {
      ...pagination,
      name: searchParams.name
    }
    
    const response = await coachApi.list(params)
    if (response) {
      coaches.value = response
    } else {
      ElMessage.error('获取教练数据失败')
    }
  } catch (error) {
    console.error('获取教练数据失败:', error)
    ElMessage.error('获取教练数据失败')
  } finally {
    loading.value = false
  }
}

// Handle search
const handleSearch = () => {
  // Reset to first page when searching
  pagination.pageNum = 1
  loadCoaches()
}

// Handle size change
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadCoaches()
}

// Handle current change
const handleCurrentChange = (current) => {
  pagination.pageNum = current
  loadCoaches()
}

// Handle add
const handleAdd = () => {
  isEdit.value = false
  selectedCoach.value = null
  formVisible.value = true
}

// Handle edit
const handleEdit = (coach) => {
  isEdit.value = true
  selectedCoach.value = { ...coach }
  formVisible.value = true
}

// Handle delete
const handleDelete = (coach) => {
  ElMessageBox.confirm(
    `确定要删除教练「${coach.name}」吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await coachApi.delete(coach.id)
      if (response) {
        ElMessage.success('教练删除成功')
        loadCoaches() // 重新加载数据
      } else {
        ElMessage.error('教练删除失败')
      }
    } catch (error) {
      console.error('删除教练失败:', error)
      ElMessage.error('教练删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// Handle form close
const handleFormClose = () => {
  formVisible.value = false
  isEdit.value = false
  selectedCoach.value = null
}

// Handle form success
const handleFormSuccess = () => {
  loadCoaches() // 重新加载数据
  handleFormClose()
}

// Load data on mount
onMounted(() => {
  loadCoaches()
})
</script>

<style scoped>
.coach-list {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.search-area {
  margin-bottom: 20px;
}

.search-area .el-input {
  width: 300px;
}

.table-container {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.table-container :deep(.el-table) {
  border-radius: 8px 8px 0 0;
}

.table-container :deep(.el-table__header-wrapper) {
  border-radius: 8px 8px 0 0;
}

.table-container :deep(.el-table__header-wrapper thead) {
  background-color: #f5f7fa;
}

.table-container :deep(.el-table__header-wrapper th) {
  background-color: #f5f7fa;
  font-weight: bold;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .coach-list {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .search-area .el-input {
    width: 100%;
  }
  
  .pagination-container {
    justify-content: center;
  }
}
</style>