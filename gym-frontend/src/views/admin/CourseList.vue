<template>
  <div class="course-list">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>课程管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加课程
      </el-button>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-input
        v-model="searchParams.name"
        placeholder="按课程名称搜索"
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
    
    <!-- 课程表格 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="courses.records"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        
        <el-table-column prop="name" label="课程名称" min-width="150" />
        
        <el-table-column prop="teacher" label="教练" min-width="120" />
        
        <el-table-column prop="maxCapacity" label="最大人数" width="100" align="center" />
        
        <el-table-column prop="duration" label="时长(分钟)" width="120" align="center" />
        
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
      <el-empty v-if="!loading && courses.records.length === 0" description="暂无课程数据" />
    </div>
    
    <!-- 分页 -->
    <div class="pagination-container" v-if="!loading && courses.total > 0">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="courses.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 添加/编辑课程表单 -->
    <CourseForm
      :visible="formVisible"
      :is-edit="isEdit"
      :edit-data="selectedCourse"
      @close="handleFormClose"
      @success="handleFormSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search } from '@element-plus/icons-vue'
import CourseForm from '../../components/CourseForm.vue'
import { courseApi } from '../../api/course'

// Loading state
const loading = ref(false)

// Courses data
const courses = ref({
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

// Selected course for edit
const selectedCourse = ref(null)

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

// Load courses data
const loadCourses = async () => {
  loading.value = true
  try {
    const params = {
      ...pagination,
      name: searchParams.name
    }
    
    const response = await courseApi.list(params)
    if (response) {
      courses.value = response
    } else {
      ElMessage.error('获取课程数据失败')
    }
  } catch (error) {
    console.error('获取课程数据失败:', error)
    ElMessage.error('获取课程数据失败')
  } finally {
    loading.value = false
  }
}

// Handle search
const handleSearch = () => {
  // Reset to first page when searching
  pagination.pageNum = 1
  loadCourses()
}

// Handle size change
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadCourses()
}

// Handle current change
const handleCurrentChange = (current) => {
  pagination.pageNum = current
  loadCourses()
}

// Handle add
const handleAdd = () => {
  isEdit.value = false
  selectedCourse.value = null
  formVisible.value = true
}

// Handle edit
const handleEdit = (course) => {
  isEdit.value = true
  selectedCourse.value = { ...course }
  formVisible.value = true
}

// Handle delete
const handleDelete = (course) => {
  ElMessageBox.confirm(
    `确定要删除课程「${course.name}」吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await courseApi.delete(course.id)
      if (response) {
        ElMessage.success('课程删除成功')
        loadCourses() // 重新加载数据
      } else {
        ElMessage.error('课程删除失败')
      }
    } catch (error) {
      console.error('删除课程失败:', error)
      ElMessage.error('课程删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// Handle form close
const handleFormClose = () => {
  formVisible.value = false
  isEdit.value = false
  selectedCourse.value = null
}

// Handle form success
const handleFormSuccess = () => {
  loadCourses() // 重新加载数据
  handleFormClose()
}

// Load data on mount
onMounted(() => {
  loadCourses()
})
</script>

<style scoped>
.course-list {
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
  .course-list {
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