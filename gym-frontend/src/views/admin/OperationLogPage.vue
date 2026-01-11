<template>
  <div class="operation-log-container">
    <h1 class="page-title">操作日志查询</h1>
    
    <!-- 搜索条件 -->
    <el-card class="search-card" shadow="hover">
      <el-form :model="searchForm" label-width="80px" size="large">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="操作人员">
              <el-input v-model="searchForm.operatorName" placeholder="请输入操作人员姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="操作类型">
              <el-select v-model="searchForm.operationType" placeholder="请选择操作类型" style="width: 100%">
                <el-option
                  v-for="type in operationTypes"
                  :key="type"
                  :label="type"
                  :value="type"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="searchForm.timeRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="4" style="margin-top: 20px;">
            <el-button type="primary" size="large" @click="handleSearch" style="width: 100%">
              <el-icon><Search /></el-icon> 搜索
            </el-button>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
    
    <!-- 日志表格 -->
    <el-card class="table-card" shadow="hover" style="margin-top: 20px;">
      <el-table
        v-loading="loading"
        :data="logList"
        style="width: 100%"
        border
      >
        <el-table-column prop="operationTime" label="操作时间" width="180" />
        <el-table-column prop="operatorName" label="操作人员" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="120" />
        <el-table-column prop="description" label="操作描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="140" />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <div class="table-actions">
              <el-button type="primary" size="small" @click="handleViewDetail(scope.row)">
                <el-icon><View /></el-icon> 详情
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 日志详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="日志详情"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="操作时间">{{ selectedLog.operationTime }}</el-descriptions-item>
        <el-descriptions-item label="操作人员">{{ selectedLog.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ selectedLog.operationType }}</el-descriptions-item>
        <el-descriptions-item label="操作描述">{{ selectedLog.description }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ selectedLog.ipAddress }}</el-descriptions-item>
        <el-descriptions-item label="用户代理">{{ selectedLog.userAgent }}</el-descriptions-item>
        <el-descriptions-item label="请求URL">{{ selectedLog.requestUrl }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ selectedLog.requestMethod }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { logApi } from '@/api/log'
import { Search, View, Delete } from '@element-plus/icons-vue'

// 加载状态
const loading = ref(false)

// 搜索表单
const searchForm = reactive({
  operatorName: '',
  operationType: '',
  timeRange: []
})

// 操作类型列表
const operationTypes = ref([])

// 日志列表
const logList = ref([])

// 分页信息
const pagination = reactive({
  currentPage: 1,
  pageSize: 20,
  total: 0
})

// 详情对话框
const detailDialogVisible = ref(false)
const selectedLog = ref({})

// 获取操作类型列表
const fetchOperationTypes = async () => {
  try {
    const res = await logApi.getOperationTypes()
    operationTypes.value = res.data
  } catch (error) {
    ElMessage.error('获取操作类型失败')
    console.error('获取操作类型失败:', error)
  }
}

// 获取操作日志列表
const fetchOperationLogs = async () => {
  loading.value = true
  try {
    // 构建查询参数
    const params = {
      page: pagination.currentPage,
      pageSize: pagination.pageSize,
      operatorName: searchForm.operatorName,
      operationType: searchForm.operationType,
      startDate: searchForm.timeRange[0] ? searchForm.timeRange[0].toISOString().split('T')[0] : '',
      endDate: searchForm.timeRange[1] ? searchForm.timeRange[1].toISOString().split('T')[0] : ''
    }
    
    const res = await logApi.getOperationLogs(params)
    logList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('获取操作日志失败')
    console.error('获取操作日志失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  fetchOperationLogs()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchOperationLogs()
}

// 当前页变化
const handleCurrentChange = (currentPage) => {
  pagination.currentPage = currentPage
  fetchOperationLogs()
}

// 查看详情
const handleViewDetail = (row) => {
  selectedLog.value = { ...row }
  detailDialogVisible.value = true
}

// 删除日志
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条日志吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await logApi.deleteLog(id)
    ElMessage.success('删除成功')
    fetchOperationLogs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error('删除日志失败:', error)
    }
  }
}

// 初始化
onMounted(() => {
  fetchOperationTypes()
  fetchOperationLogs()
})
</script>

<style scoped>
.operation-log-container {
  padding: 20px;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.page-title {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>