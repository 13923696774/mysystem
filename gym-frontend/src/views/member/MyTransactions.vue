<template>
  <div class="transactions-page">
    <h2>交易记录</h2>
    <el-card class="transactions-card">
      <!-- 筛选区域 -->
      <div class="filter-section">
        <!-- 选项卡 -->
        <el-tabs v-model="activeTab" type="card" @tab-change="handleTabChange">
          <el-tab-pane label="全部" name="all">
            <template #label>
              <span>全部</span>
            </template>
          </el-tab-pane>
          <el-tab-pane label="充值" name="recharge">
            <template #label>
              <span>充值</span>
            </template>
          </el-tab-pane>
          <el-tab-pane label="消费" name="consumption">
            <template #label>
              <span>消费</span>
            </template>
          </el-tab-pane>
        </el-tabs>

        <!-- 日期筛选 -->
        <div class="date-filter">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleDateChange"
          />
          <el-button type="primary" @click="queryTransactions">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </div>
      </div>

      <!-- 交易记录表格 -->
      <div class="table-section">
        <el-table
          :data="transactionsData"
          style="width: 100%"
          stripe
          border
          v-loading="loading"
        >
          <el-table-column prop="createdTime" label="交易时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.createdTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="type" label="交易类型" width="120">
            <template #default="scope">
              <div class="transaction-type">
                <!-- 消费类型图标 -->
                <el-icon v-if="scope.row.type === 'CONSUME'" :size="18" style="margin-right: 5px; color: #f56c6c;">
                  <ShoppingCart />
                </el-icon>
                <el-icon v-else-if="scope.row.type === 'RECHARGE'" :size="18" style="margin-right: 5px; color: #67c23a;">
                  <Wallet />
                </el-icon>
                <el-tag
                  :type="scope.row.type === 'RECHARGE' ? 'success' : 'danger'"
                  size="small"
                >
                  {{ scope.row.type === 'RECHARGE' ? '充值' : '消费' }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="scope">
              <span
                :class="scope.row.type === 'RECHARGE' ? 'amount-recharge' : 'amount-consumption'"
              >
                {{ scope.row.type === 'RECHARGE' ? '+' : '-' }}¥{{ scope.row.amount.toFixed(2) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="paymentMethod" label="支付方式" width="120" />
          <el-table-column prop="status" label="交易状态" width="100">
            <template #default="scope">
              <el-tag
                :type="scope.row.status === 'completed' ? 'success' : 'warning'"
                size="small"
              >
                {{ scope.row.status === 'completed' ? '已完成' : '处理中' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" show-overflow-tooltip />
          
          <!-- 业务ID -->
          <el-table-column label="业务ID" width="120">
            <template #default="scope">
              <el-tag size="small" type="info">
                {{ extractBusinessId(scope.row.description) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="orderNo" label="订单号" width="200" show-overflow-tooltip />
        </el-table>

        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ShoppingCart, Wallet } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { transactionApi } from '@/api/transaction'

// 活跃选项卡
const activeTab = ref('all')

// 日期范围
const dateRange = ref([])

// 加载状态
const loading = ref(false)

// 交易记录数据
const transactionsData = ref([])

// 分页信息
const pagination = ref({
  currentPage: 1,
  pageSize: 10
})

// 总记录数
const total = ref(0)

// 格式化日期时间
const formatDateTime = (dateString) => {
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

// 从描述中提取业务ID
const extractBusinessId = (description) => {
  if (!description) return ''
  
  // 匹配卡ID、课程ID等业务ID
  const cardIdMatch = description.match(/卡ID: (\d+)/)
  const courseIdMatch = description.match(/课程ID: (\d+)/)
  const productIdMatch = description.match(/商品ID: (\d+)/)
  
  if (cardIdMatch) {
    return `卡ID: ${cardIdMatch[1]}`
  } else if (courseIdMatch) {
    return `课程ID: ${courseIdMatch[1]}`
  } else if (productIdMatch) {
    return `商品ID: ${productIdMatch[1]}`
  } else {
    return ''
  }
}

// 处理选项卡切换
const handleTabChange = () => {
  queryTransactions()
}

// 处理日期变化
const handleDateChange = () => {
  // 日期变化时自动查询
  queryTransactions()
}

// 查询交易记录
const queryTransactions = async () => {
  try {
    loading.value = true
    
    // 获取类型参数
    let type = ''
    if (activeTab.value === 'recharge') {
      type = 'RECHARGE'
    } else if (activeTab.value === 'consumption') {
      type = 'CONSUME'
    }
    
    // 获取日期参数
    const startDate = dateRange.value[0] || ''
    const endDate = dateRange.value[1] || ''
    
    // 调用接口获取交易记录
    const result = await transactionApi.getMyTransactions(type, startDate, endDate)
    
    // 模拟分页数据（实际项目中应该由后端处理分页）
    transactionsData.value = result.data || []
    total.value = transactionsData.value.length
    
  } catch (error) {
    console.error('获取交易记录失败:', error)
    ElMessage.error('获取交易记录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 重置筛选条件
const resetFilter = () => {
  activeTab.value = 'all'
  dateRange.value = []
  pagination.value.currentPage = 1
  pagination.value.pageSize = 10
  queryTransactions()
}

// 处理页码变化
const handleCurrentChange = (val) => {
  pagination.value.currentPage = val
  queryTransactions()
}

// 处理每页条数变化
const handleSizeChange = (val) => {
  pagination.value.pageSize = val
  pagination.value.currentPage = 1
  queryTransactions()
}

// 页面挂载时查询交易记录
onMounted(() => {
  queryTransactions()
})
</script>

<style scoped>
.transactions-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.transactions-card {
  padding: 20px;
}

.filter-section {
  margin-bottom: 20px;
}

.date-filter {
  margin-top: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.table-section {
  margin-top: 20px;
}

.amount-recharge {
  color: #67c23a;
  font-weight: bold;
}

.amount-consumption {
  color: #f56c6c;
  font-weight: bold;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>