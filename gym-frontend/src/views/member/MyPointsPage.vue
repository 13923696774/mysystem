<template>
  <div class="my-points-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>我的积分</h2>
    </div>
    
    <div class="content-wrapper">
      <!-- 积分概览 -->
      <el-card shadow="hover" class="points-overview-card">
        <div class="points-overview">
          <div class="points-info">
            <h3 class="points-label">我的总积分</h3>
            <div class="points-number">{{ totalPoints }}</div>
            <p class="points-tip">积分可在积分商城兑换礼品</p>
          </div>
          
          <div class="action-buttons">
            <el-button type="primary" @click="goToGiftShop">
              <el-icon><ShoppingCart /></el-icon>
              去积分商城
            </el-button>
            <el-button @click="goToSignIn">
              <el-icon><Calendar /></el-icon>
              每日签到
            </el-button>
          </div>
        </div>
      </el-card>
      
      <!-- 积分明细 -->
      <el-card shadow="hover" class="points-records-card">
        <template #header>
          <div class="card-header">
            <span>积分明细</span>
            <el-input
              v-model="searchKeyword"
              placeholder="搜索原因或来源"
              clearable
              class="search-input"
              @input="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
        </template>
        
        <div class="points-records">
          <el-table
            v-loading="loading"
            :data="filteredRecords"
            style="width: 100%"
            stripe
            border
          >
            <el-table-column prop="createTime" label="时间" min-width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="reason" label="原因" min-width="120"></el-table-column>
            <el-table-column prop="points" label="积分变化" min-width="100" align="right">
              <template #default="scope">
                <span :class="{
                  'points-increase': scope.row.points > 0,
                  'points-decrease': scope.row.points < 0
                }">
                  {{ scope.row.points > 0 ? '+' : '' }}{{ scope.row.points }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="sourceDesc" label="来源描述" min-width="150"></el-table-column>
          </el-table>
          
          <!-- 分页 -->
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="filteredRecords.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
          
          <!-- 无数据提示 -->
          <div v-if="!loading && filteredRecords.length === 0" class="empty-records">
            <el-empty description="暂无积分记录" />
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, ShoppingCart, Calendar } from '@element-plus/icons-vue'
// import { pointApi } from '../../api/point'

const router = useRouter()

// 加载状态
const loading = ref(false)

// 总积分
const totalPoints = ref(0)

// 积分记录
const pointRecords = ref([])

// 搜索关键词
const searchKeyword = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)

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

// 过滤后的记录
const filteredRecords = computed(() => {
  if (!searchKeyword.value) {
    return pointRecords.value
  }
  
  const keyword = searchKeyword.value.toLowerCase()
  return pointRecords.value.filter(record => {
    return record.reason?.toLowerCase().includes(keyword) ||
           record.sourceDesc?.toLowerCase().includes(keyword)
  })
})

// 分页后的记录（暂时未使用，为后续功能预留）
// const paginatedRecords = computed(() => {
//   const start = (currentPage.value - 1) * pageSize.value
//   const end = start + pageSize.value
//   return filteredRecords.value.slice(start, end)
// })

// 处理搜索
const handleSearch = () => {
  currentPage.value = 1
}

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

// 处理当前页码变化
const handleCurrentChange = (current) => {
  currentPage.value = current
}

// 去积分商城
const goToGiftShop = () => {
  router.push('/member/gifts')
}

// 去每日签到
const goToSignIn = () => {
  router.push('/member/signin')
}

// 加载积分数据
const loadPointsData = async () => {
  loading.value = false
  try {
    // 使用模拟数据
    totalPoints.value = 1250
    pointRecords.value = [
      {
        id: 1,
        memberId: 1,
        points: 10,
        reason: '签到',
        sourceDesc: '每日签到',
        createTime: new Date(new Date().setHours(9, 30, 0))
      },
      {
        id: 2,
        memberId: 1,
        points: 10,
        reason: '签到',
        sourceDesc: '每日签到',
        createTime: new Date(new Date().setDate(new Date().getDate() - 1)).setHours(10, 15, 0)
      },
      {
        id: 3,
        memberId: 1,
        points: -500,
        reason: '兑换礼品',
        sourceDesc: '兑换健身背包',
        createTime: new Date(new Date().setDate(new Date().getDate() - 3)).setHours(14, 20, 0)
      },
      {
        id: 4,
        memberId: 1,
        points: 10,
        reason: '签到',
        sourceDesc: '每日签到',
        createTime: new Date(new Date().setDate(new Date().getDate() - 3)).setHours(8, 45, 0)
      },
      {
        id: 5,
        memberId: 1,
        points: 10,
        reason: '签到',
        sourceDesc: '每日签到',
        createTime: new Date(new Date().setDate(new Date().getDate() - 4)).setHours(9, 10, 0)
      },
      {
        id: 6,
        memberId: 1,
        points: 10,
        reason: '签到',
        sourceDesc: '每日签到',
        createTime: new Date(new Date().setDate(new Date().getDate() - 5)).setHours(10, 0, 0)
      },
      {
        id: 7,
        memberId: 1,
        points: 10,
        reason: '签到',
        sourceDesc: '每日签到',
        createTime: new Date(new Date().setDate(new Date().getDate() - 6)).setHours(9, 30, 0)
      },
      {
        id: 8,
        memberId: 1,
        points: 10,
        reason: '签到',
        sourceDesc: '每日签到',
        createTime: new Date(new Date().setDate(new Date().getDate() - 7)).setHours(8, 50, 0)
      },
      {
        id: 9,
        memberId: 1,
        points: 50,
        reason: '连续签到奖励',
        sourceDesc: '连续签到7天',
        createTime: new Date(new Date().setDate(new Date().getDate() - 7)).setHours(8, 50, 30)
      },
      {
        id: 10,
        memberId: 1,
        points: -200,
        reason: '兑换礼品',
        sourceDesc: '兑换运动毛巾',
        createTime: new Date(new Date().setDate(new Date().getDate() - 10)).setHours(16, 15, 0)
      }
    ]
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '获取积分记录失败')
  } finally {
    loading.value = false
  }
}

// 页面加载时初始化
onMounted(() => {
  loadPointsData()
})
</script>

<style scoped>
.my-points-page {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-header {
  margin-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 10px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.points-overview-card {
  margin-bottom: 20px;
}

.points-overview {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.points-info {
  flex: 1;
  min-width: 300px;
}

.points-label {
  font-size: 16px;
  color: #606266;
  margin: 0 0 10px 0;
}

.points-number {
  font-size: 48px;
  font-weight: bold;
  color: #e6a23c;
  margin: 0 0 10px 0;
  background: linear-gradient(135deg, #e6a23c 0%, #f1c40f 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.points-tip {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-input {
  width: 300px;
}

.points-records {
  margin-top: 20px;
}

.points-increase {
  color: #67c23a;
  font-weight: bold;
}

.points-decrease {
  color: #f56c6c;
  font-weight: bold;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.empty-records {
  padding: 40px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .my-points-page {
    padding: 10px;
  }
  
  .page-header h2 {
    font-size: 18px;
  }
  
  .points-overview {
    flex-direction: column;
    text-align: center;
  }
  
  .points-info {
    min-width: auto;
  }
  
  .points-number {
    font-size: 36px;
  }
  
  .action-buttons {
    justify-content: center;
    width: 100%;
  }
  
  .search-input {
    width: 100%;
    margin-top: 10px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>