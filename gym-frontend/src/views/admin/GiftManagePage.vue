<template>
  <div class="gift-manage-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>礼品管理</h2>
    </div>
    
    <!-- 操作区域 -->
    <div class="action-bar">
      <el-button type="primary" @click="showAddGiftDialog">
        <el-icon><Plus /></el-icon>
        添加礼品
      </el-button>
    </div>
    
    <!-- 礼品列表 -->
    <el-card shadow="hover" class="gift-list-card">
      <div v-loading="loading" class="gift-table-wrapper">
        <el-table
          :data="gifts"
          style="width: 100%"
          stripe
          border
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" align="center" />
          
          <el-table-column prop="name" label="礼品名称" min-width="150">
            <template #default="scope">
              <div class="gift-name-cell">
                <img 
                  :src="scope.row.imageUrl" 
                  :alt="scope.row.name" 
                  class="gift-thumbnail"
                  @error="handleImageError"
                />
                <span>{{ scope.row.name }}</span>
              </div>
            </template>
          </el-table-column>
          
          <el-table-column prop="description" label="描述" min-width="200">
            <template #default="scope">
              <span :title="scope.row.description">{{ scope.row.description }}</span>
            </template>
          </el-table-column>
          
          <el-table-column prop="pointsRequired" label="所需积分" width="120" align="right">
            <template #default="scope">
              <el-tag type="warning">{{ scope.row.pointsRequired }}</el-tag>
            </template>
          </el-table-column>
          
          <el-table-column prop="stock" label="库存" width="100" align="right" />
          
          <el-table-column prop="isActive" label="状态" width="120" align="center">
            <template #default="scope">
              <el-switch
                v-model="scope.row.isActive"
                @change="handleStatusChange(scope.row)"
                :active-value="true"
                :inactive-value="false"
                active-text="上架"
                inactive-text="下架"
              />
            </template>
          </el-table-column>
          
          <el-table-column prop="createTime" label="创建时间" min-width="180" align="center">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
          
          <el-table-column label="操作" width="200" align="center">
            <template #default="scope">
              <div class="table-actions">
                <el-button 
                  type="primary" 
                  size="small" 
                  @click="showEditGiftDialog(scope.row)"
                  :disabled="editingGiftId === scope.row.id"
                >
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button 
                  type="danger" 
                  size="small" 
                  @click="handleDeleteGift(scope.row)"
                  :disabled="deletingGiftId === scope.row.id"
                >
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 分页 -->
      <div v-if="gifts.length > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="gifts.length"
        />
      </div>
      
      <!-- 无数据提示 -->
      <div v-if="!loading && gifts.length === 0" class="empty-gifts">
        <el-empty description="暂无礼品" />
      </div>
    </el-card>
    
    <!-- 添加/编辑礼品对话框 -->
    <el-dialog
      v-model="giftDialogVisible"
      :title="editingGift ? '编辑礼品' : '添加礼品'"
      width="500px"
    >
      <el-form
        :model="giftForm"
        :rules="formRules"
        ref="giftFormRef"
        label-width="80px"
        class="gift-form"
      >
        <el-form-item label="礼品名称" prop="name">
          <el-input v-model="giftForm.name" placeholder="请输入礼品名称" />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="giftForm.description" 
            placeholder="请输入礼品描述"
            type="textarea"
            :rows="3"
          />
        </el-form-item>
        
        <el-form-item label="所需积分" prop="pointsRequired">
          <el-input-number 
            v-model="giftForm.pointsRequired" 
            :min="1" 
            :step="10"
            placeholder="请输入所需积分"
          />
        </el-form-item>
        
        <el-form-item label="库存" prop="stock">
          <el-input-number 
            v-model="giftForm.stock" 
            :min="0" 
            :step="1"
            placeholder="请输入库存数量"
          />
        </el-form-item>
        
        <el-form-item label="图片">
          <el-upload
            action=""
            list-type="picture-card"
            :show-file-list="false"
            :auto-upload="false"
            :on-change="handleImageChange"
          >
            <img v-if="giftForm.imageUrl" :src="giftForm.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">点击上传礼品图片（建议尺寸：300x200）</div>
        </el-form-item>
        
        <el-form-item label="状态" prop="isActive">
          <el-switch
            v-model="giftForm.isActive"
            :active-value="true"
            :inactive-value="false"
            active-text="上架"
            inactive-text="下架"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeGiftDialog">取消</el-button>
          <el-button
            type="primary"
            @click="handleGiftSubmit"
            :loading="submitting"
          >
            {{ editingGift ? '保存修改' : '添加礼品' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { giftApi } from '../../api/gift'

// 加载状态
const loading = ref(false)
const submitting = ref(false)
const editingGiftId = ref(null)
const deletingGiftId = ref(null)

// 礼品列表
const gifts = ref([])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)

// 选中的礼品
const selectedGifts = ref([])

// 对话框
const giftDialogVisible = ref(false)
const editingGift = ref(false)
const giftFormRef = ref(null)

// 礼品表单
const giftForm = reactive({
  name: '',
  description: '',
  pointsRequired: null,
  stock: null,
  imageUrl: '',
  isActive: true
})

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入礼品名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入礼品描述', trigger: 'blur' },
    { min: 5, max: 200, message: '长度在 5 到 200 个字符', trigger: 'blur' }
  ],
  pointsRequired: [
    { required: true, message: '请输入所需积分', trigger: 'blur' },
    { type: 'number', min: 1, message: '所需积分必须大于0', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { type: 'number', min: 0, message: '库存数量不能小于0', trigger: 'blur' }
  ]
}

// 格式化日期时间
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

// 处理图片加载错误
const handleImageError = (event) => {
  // 使用简单的 Base64 图片作为错误占位图
  event.target.src = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII='
}

// 处理图片上传
const handleImageChange = (file) => {
  // 这里应该处理图片上传逻辑，暂时使用本地图片URL
  // 实际项目中应该上传到服务器并获取URL
  const reader = new FileReader()
  reader.onload = (e) => {
    giftForm.imageUrl = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

// 显示添加礼品对话框
const showAddGiftDialog = () => {
  editingGift.value = false
  resetGiftForm()
  giftDialogVisible.value = true
}

// 显示编辑礼品对话框
const showEditGiftDialog = (gift) => {
  editingGift.value = true
  editingGiftId.value = gift.id
  // 复制礼品数据到表单
  Object.assign(giftForm, {
    id: gift.id,
    name: gift.name,
    description: gift.description,
    pointsRequired: gift.pointsRequired,
    stock: gift.stock,
    imageUrl: gift.imageUrl,
    isActive: gift.isActive
  })
  giftDialogVisible.value = true
}

// 关闭礼品对话框
const closeGiftDialog = () => {
  giftDialogVisible.value = false
  editingGift.value = false
  editingGiftId.value = null
  resetGiftForm()
}

// 重置礼品表单
const resetGiftForm = () => {
  if (giftFormRef.value) {
    giftFormRef.value.resetFields()
  }
  Object.assign(giftForm, {
    name: '',
    description: '',
    pointsRequired: null,
    stock: null,
    imageUrl: '',
    isActive: true
  })
}

// 提交礼品表单
const handleGiftSubmit = async () => {
  await giftFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (editingGift.value) {
          // 更新礼品
          await giftApi.updateGift(giftForm.id, {
            name: giftForm.name,
            description: giftForm.description,
            pointsRequired: giftForm.pointsRequired,
            stock: giftForm.stock,
            imageUrl: giftForm.imageUrl,
            isActive: giftForm.isActive
          })
          ElMessage.success('礼品更新成功')
        } else {
          // 添加礼品
          await giftApi.addGift({
            name: giftForm.name,
            description: giftForm.description,
            pointsRequired: giftForm.pointsRequired,
            stock: giftForm.stock,
            imageUrl: giftForm.imageUrl,
            isActive: giftForm.isActive
          })
          ElMessage.success('礼品添加成功')
        }
        
        closeGiftDialog()
        loadGifts() // 重新加载礼品列表
      } catch (error) {
        ElMessage.error(error.response?.data?.message || (editingGift.value ? '更新失败' : '添加失败'))
      } finally {
        submitting.value = false
      }
    } else {
      return false
    }
  })
}

// 处理礼品选择
const handleSelectionChange = (selection) => {
  selectedGifts.value = selection
}

// 处理礼品状态变化
const handleStatusChange = async (gift) => {
  try {
    await giftApi.updateGiftStatus(gift.id, gift.isActive)
    ElMessage.success(`礼品已${gift.isActive ? '上架' : '下架'}`)
    loadGifts() // 重新加载礼品列表
  } catch (error) {
    // 恢复原来的状态
    gift.isActive = !gift.isActive
    ElMessage.error('状态更新失败')
  }
}

// 处理删除礼品
const handleDeleteGift = async (gift) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除礼品 "${gift.name}" 吗？此操作不可撤销。`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    deletingGiftId.value = gift.id
    await giftApi.deleteGift(gift.id)
    ElMessage.success('礼品删除成功')
    loadGifts() // 重新加载礼品列表
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  } finally {
    deletingGiftId.value = null
  }
}

// 加载礼品列表
const loadGifts = async () => {
  loading.value = true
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
        isActive: false,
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
.gift-manage-page {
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

.action-bar {
  margin-bottom: 20px;
}

.gift-table-wrapper {
  margin-top: 20px;
}

.gift-name-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.gift-thumbnail {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.empty-gifts {
  padding: 40px 0;
}

/* 礼品表单样式 */
.gift-form {
  padding: 20px 0;
}

.avatar {
  width: 178px;
  height: 178px;
  display: block;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  line-height: 178px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
}

.upload-tip {
  margin-top: 10px;
  color: #909399;
  font-size: 12px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.table-actions {
  display: flex;
  justify-content: center;
  gap: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .gift-manage-page {
    padding: 10px;
  }
  
  .page-header h2 {
    font-size: 18px;
  }
  
  .action-bar {
    text-align: center;
  }
  
  .pagination-wrapper {
    justify-content: center;
  }
  
  .gift-name-cell {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
}
</style>