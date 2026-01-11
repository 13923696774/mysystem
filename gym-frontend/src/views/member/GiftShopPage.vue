<template>
  <div class="gift-shop-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>积分商城</h2>
    </div>
    
    <!-- 我的积分 -->
    <div class="my-points-bar">
      <el-card shadow="hover" class="points-card">
        <div class="points-content">
          <span class="points-label">我的积分：</span>
          <span class="points-number">{{ myPoints }}</span>
          <el-button size="small" @click="goToMyPoints">
            <el-icon><Document /></el-icon>
            积分明细
          </el-button>
        </div>
      </el-card>
    </div>
    
    <!-- 礼品列表 -->
    <div class="gifts-wrapper">
      <div v-loading="loading" class="gifts-grid">
        <el-card
          v-for="gift in gifts"
          :key="gift.id"
          shadow="hover"
          class="gift-card"
        >
          <div class="gift-image-wrapper">
            <img 
              :src="gift.imageUrl" 
              :alt="gift.name" 
              class="gift-image"
              @error="handleImageError"
            />
          </div>
          
          <div class="gift-info">
            <h3 class="gift-name">{{ gift.name }}</h3>
            <p class="gift-description">{{ gift.description }}</p>
            
            <div class="gift-stats">
              <div class="gift-points">
                <el-icon class="points-icon"><StarFilled /></el-icon>
                <span class="points-value">{{ gift.pointsRequired }}</span>
              </div>
              <div class="gift-stock">
                <el-tag :type="gift.stock > 0 ? 'success' : 'danger'">
                  {{ gift.stock > 0 ? `库存: ${gift.stock}` : '已售罄' }}
                </el-tag>
              </div>
            </div>
            
            <el-button 
              type="primary" 
              class="exchange-btn"
              @click="showExchangeConfirm(gift)"
              :disabled="!canExchange(gift)"
              :loading="exchangingGiftId === gift.id"
            >
              立即兑换
            </el-button>
          </div>
        </el-card>
      </div>
      
      <!-- 无数据提示 -->
      <div v-if="!loading && gifts.length === 0" class="empty-gifts">
        <el-empty description="暂无礼品" />
      </div>
    </div>
    
    <!-- 兑换确认对话框 -->
    <el-dialog
      v-model="exchangeDialogVisible"
      title="确认兑换"
      width="400px"
    >
      <div class="exchange-dialog-content" v-if="selectedGift">
        <div class="dialog-gift-info">
          <img 
            :src="selectedGift.imageUrl" 
            :alt="selectedGift.name" 
            class="dialog-gift-image"
          />
          <div class="dialog-gift-details">
            <h4>{{ selectedGift.name }}</h4>
            <p class="dialog-gift-description">{{ selectedGift.description }}</p>
            <div class="dialog-gift-points">
              <el-icon class="points-icon"><StarFilled /></el-icon>
              <span class="points-value">{{ selectedGift.pointsRequired }}</span>
              <span class="points-label">积分</span>
            </div>
          </div>
        </div>
        
        <div class="exchange-tip">
          <el-alert
            title="兑换提示"
            type="info"
            description="确认使用 {{ selectedGift.pointsRequired }} 积分兑换此礼品？"
            :closable="false"
          />
        </div>
        
        <div class="points-balance-info">
          <p>我的积分：<span class="my-points-value">{{ myPoints }}</span></p>
          <p>兑换后剩余：<span class="remaining-points">{{ myPoints - selectedGift.pointsRequired }}</span></p>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="exchangeDialogVisible = false">取消</el-button>
          <el-button
            type="primary"
            @click="confirmExchange"
            :loading="exchanging"
          >
            确认兑换
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { StarFilled, Document } from '@element-plus/icons-vue'
// import { giftApi } from '../../api/gift'
import { pointApi } from '../../api/point'

const router = useRouter()

// 加载状态
const loading = ref(false)
const exchanging = ref(false)
const exchangingGiftId = ref(null)

// 我的积分
const myPoints = ref(1250)

// 礼品列表
const gifts = ref([])

// 选中的礼品
const selectedGift = ref(null)

// 兑换对话框
const exchangeDialogVisible = ref(false)

// 处理图片加载错误
const handleImageError = (event) => {
  // 使用简单的 Base64 图片作为错误占位图
  event.target.src = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII='
}

// 检查是否可以兑换
const canExchange = (gift) => {
  return gift.isActive && 
         gift.stock > 0 && 
         myPoints.value >= gift.pointsRequired
}

// 显示兑换确认对话框
const showExchangeConfirm = (gift) => {
  selectedGift.value = gift
  exchangeDialogVisible.value = true
}

// 确认兑换
const confirmExchange = async () => {
  if (!selectedGift.value) return
  
  exchanging.value = true
  exchangingGiftId.value = selectedGift.value.id
  
  try {
    await pointApi.exchangeGift(selectedGift.value.id)
    
    // 更新积分
    myPoints.value -= selectedGift.value.pointsRequired
    
    // 更新礼品库存
    const giftIndex = gifts.value.findIndex(g => g.id === selectedGift.value.id)
    if (giftIndex !== -1) {
      gifts.value[giftIndex].stock--
    }
    
    ElMessage.success(`兑换成功！已使用${selectedGift.value.pointsRequired}积分`)
    exchangeDialogVisible.value = false
    selectedGift.value = null
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '兑换失败')
  } finally {
    exchanging.value = false
    exchangingGiftId.value = null
  }
}

// 跳转到我的积分页面
const goToMyPoints = () => {
  router.push('/member/points')
}

// 加载礼品列表
const loadGifts = async () => {
  loading.value = false
  try {
    // 使用模拟数据
    gifts.value = [
      {
        id: 1,
        name: '健身背包',
        description: '高品质健身背包，容量大，防水设计',
        pointsRequired: 500,
        imageUrl: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=',
        stock: 15,
        isActive: true,
        createTime: new Date()
      },
      {
        id: 2,
        name: '运动毛巾',
        description: '吸水性强，柔软舒适的运动毛巾',
        pointsRequired: 200,
        imageUrl: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=',
        stock: 30,
        isActive: true,
        createTime: new Date()
      },
      {
        id: 3,
        name: '蛋白粉',
        description: '乳清蛋白粉，营养丰富，增肌必备',
        pointsRequired: 1000,
        imageUrl: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=',
        stock: 8,
        isActive: true,
        createTime: new Date()
      },
      {
        id: 4,
        name: '运动水杯',
        description: '大容量运动水杯，带刻度，便于携带',
        pointsRequired: 150,
        imageUrl: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=',
        stock: 50,
        isActive: true,
        createTime: new Date()
      },
      {
        id: 5,
        name: '健身手套',
        description: '防滑耐磨健身手套，保护双手',
        pointsRequired: 300,
        imageUrl: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=',
        stock: 22,
        isActive: true,
        createTime: new Date()
      },
      {
        id: 6,
        name: '瑜伽垫',
        description: '加厚防滑瑜伽垫，舒适耐用',
        pointsRequired: 450,
        imageUrl: 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=',
        stock: 10,
        isActive: true,
        createTime: new Date()
      }
    ]
  } catch (error) {
    ElMessage.error('获取礼品列表失败')
  } finally {
    loading.value = false
  }
}

// 页面加载时初始化
onMounted(() => {
  loadGifts()
})
</script>

<style scoped>
.gift-shop-page {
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

.my-points-bar {
  margin-bottom: 20px;
}

.points-card {
  background: linear-gradient(135deg, #f0f9eb 0%, #e0f2fe 100%);
}

.points-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.points-label {
  font-size: 16px;
  color: #606266;
}

.points-number {
  font-size: 24px;
  font-weight: bold;
  color: #e6a23c;
}

.gifts-wrapper {
  margin-top: 20px;
}

.gifts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.gift-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  transition: transform 0.3s ease;
}

.gift-card:hover {
  transform: translateY(-5px);
}

.gift-image-wrapper {
  height: 200px;
  overflow: hidden;
  border-radius: 8px;
  margin-bottom: 15px;
}

.gift-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.gift-card:hover .gift-image {
  transform: scale(1.05);
}

.gift-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.gift-name {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #333;
}

.gift-description {
  margin: 0 0 15px 0;
  color: #606266;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.gift-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.gift-points {
  display: flex;
  align-items: center;
  gap: 5px;
}

.gift-points .points-icon {
  color: #e6a23c;
  font-size: 18px;
}

.gift-points .points-value {
  font-size: 20px;
  font-weight: bold;
  color: #e6a23c;
}

.exchange-btn {
  margin-top: auto;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
}

.exchange-btn:disabled {
  background: #909399;
  cursor: not-allowed;
}

.empty-gifts {
  padding: 40px 0;
}

/* 兑换确认对话框样式 */
.exchange-dialog-content {
  padding: 10px 0;
}

.dialog-gift-info {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.dialog-gift-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
}

.dialog-gift-details {
  flex: 1;
}

.dialog-gift-details h4 {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #333;
}

.dialog-gift-description {
  margin: 0 0 15px 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.4;
}

.dialog-gift-points {
  display: flex;
  align-items: center;
  gap: 5px;
}

.dialog-gift-points .points-icon {
  color: #e6a23c;
}

.dialog-gift-points .points-value {
  font-size: 24px;
  font-weight: bold;
  color: #e6a23c;
}

.exchange-tip {
  margin-bottom: 20px;
}

.points-balance-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.my-points-value, .remaining-points {
  font-weight: bold;
  color: #e6a23c;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .gift-shop-page {
    padding: 10px;
  }
  
  .page-header h2 {
    font-size: 18px;
  }
  
  .points-content {
    flex-wrap: wrap;
    justify-content: center;
    text-align: center;
  }
  
  .gifts-grid {
    grid-template-columns: 1fr;
  }
  
  .dialog-gift-info {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .points-balance-info {
    flex-direction: column;
    gap: 10px;
    text-align: center;
  }
}
</style>