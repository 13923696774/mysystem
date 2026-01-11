<template>
  <div class="schedule-list">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>排班管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加排班
      </el-button>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        style="width: 300px; margin-right: 10px;"
      />
      
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
      
      <el-button @click="handleReset">
        重置
      </el-button>
    </div>
    
    <!-- 排班表格 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="schedules.records"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        
        <el-table-column prop="courseName" label="课程名称" min-width="150" />
        
        <el-table-column prop="coachName" label="教练" min-width="120" />
        
        <el-table-column label="开始时间" width="180" align="center">
          <template #default="scope">
            {{ formatDateTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="结束时间" width="180" align="center">
          <template #default="scope">
            {{ formatDateTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="已预约/最大容量" width="150" align="center">
          <template #default="scope">
            <el-tag type="info">{{ scope.row.bookedCount }}</el-tag>
            <span style="margin: 0 5px;">/</span>
            <el-tag type="primary">{{ scope.row.maxCapacity }}</el-tag>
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
      <el-empty v-if="!loading && schedules.records.length === 0" description="暂无排班数据" />
    </div>
    
    <!-- 分页 -->
    <div class="pagination-container" v-if="!loading && schedules.total > 0">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="schedules.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 添加/编辑排班表单 -->
    <ScheduleForm
      :visible="formVisible"
      :is-edit="isEdit"
      :edit-data="selectedSchedule"
      @close="handleFormClose"
      @success="handleFormSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search } from '@element-plus/icons-vue'
import ScheduleForm from './ScheduleForm.vue'
import { scheduleApi } from '../../api/schedule'

// Loading state
const loading = ref(false)

// Schedules data
const schedules = ref({
  records: [],
  total: 0,
  size: 10,
  current: 1
})

// Date range for search
const dateRange = ref([])

// Search parameters
const searchParams = reactive({
  startDate: '',
  endDate: ''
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

// Selected schedule for edit
const selectedSchedule = ref(null)

// Format date time
const formatDateTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// Load schedules data
const loadSchedules = async () => {
  loading.value = true
  try {
    const params = {
      ...pagination,
      startDate: searchParams.startDate,
      endDate: searchParams.endDate
    }
    
    const response = await scheduleApi.list(params)
    if (response) {
      // 确保响应包含必要的字段
      schedules.value = {
        records: Array.isArray(response.records) ? response.records : [],
        total: response.total || 0,
        size: response.size || 10,
        current: response.current || 1
      }
    } else {
      ElMessage.error('获取排班数据失败')
      // 设置默认空数据
      schedules.value = { records: [], total: 0, size: 10, current: 1 }
    }
  } catch (error) {
    console.error('获取排班数据失败:', error)
    ElMessage.error('获取排班数据失败')
    // 设置默认空数据
    schedules.value = { records: [], total: 0, size: 10, current: 1 }
  } finally {
    loading.value = false
  }
}

// Handle search
const handleSearch = () => {
  // Update search parameters from date range
  if (dateRange.value && dateRange.value.length === 2) {
    searchParams.startDate = dateRange.value[0]
    searchParams.endDate = dateRange.value[1]
  } else {
    searchParams.startDate = ''
    searchParams.endDate = ''
  }
  
  // Reset to first page when searching
  pagination.pageNum = 1
  loadSchedules()
}

// Handle reset
const handleReset = () => {
  dateRange.value = []
  searchParams.startDate = ''
  searchParams.endDate = ''
  pagination.pageNum = 1
  loadSchedules()
}

// Handle size change
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadSchedules()
}

// Handle current change
const handleCurrentChange = (current) => {
  pagination.pageNum = current
  loadSchedules()
}

// Handle add
const handleAdd = () => {
  isEdit.value = false
  selectedSchedule.value = null
  formVisible.value = true
}

// Handle edit
const handleEdit = (schedule) => {
  isEdit.value = true
  selectedSchedule.value = { ...schedule }
  formVisible.value = true
}

// Handle delete
const handleDelete = (schedule) => {
  ElMessageBox.confirm(
    `确定要删除「${schedule.courseName}」的排班吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await scheduleApi.delete(schedule.id)
      if (response) {
        ElMessage.success('排班删除成功')
        loadSchedules() // 重新加载数据
      } else {
        ElMessage.error('排班删除失败')
      }
    } catch (error) {
      console.error('删除排班失败:', error)
      ElMessage.error('排班删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// Handle form close
const handleFormClose = () => {
  formVisible.value = false
  isEdit.value = false
  selectedSchedule.value = null
}

// Handle form success
const handleFormSuccess = () => {
  loadSchedules() // 重新加载数据
  handleFormClose()
}

// Load data on mount
onMounted(() => {
  loadSchedules()
})
</script>

<style scoped>
.schedule-list {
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
  display: flex;
  align-items: center;
  gap: 10px;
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
  .schedule-list {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .search-area {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-area .el-date-picker {
    width: 100% !important;
    margin-right: 0 !important;
  }
  
  .pagination-container {
    justify-content: center;
  }
}
</style>
