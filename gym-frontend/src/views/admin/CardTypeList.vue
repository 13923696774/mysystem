<template>
  <div class="card-type-list">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>卡类型管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加卡类型
      </el-button>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-input
        v-model="searchParams.name"
        placeholder="按名称搜索"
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
    
    <!-- 卡类型表格 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="cardTypes"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        
        <el-table-column prop="name" label="名称" min-width="120" />
        
        <el-table-column prop="price" label="价格" width="100" align="center">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'time' ? 'primary' : 'success'">
              {{ scope.row.type === 'time' ? '时间卡' : '次卡' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="有效期" min-width="150" align="center">
          <template #default="scope">
            <span v-if="scope.row.type === 'time'">
              {{ scope.row.validDays }}天
            </span>
            <span v-else>
              {{ scope.row.totalTimes }}次
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="description" label="描述" min-width="200" />
        
        <el-table-column label="创建时间" width="180" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" align="center" fixed="right">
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
      <el-empty v-if="!loading && cardTypes.length === 0" description="暂无卡类型数据" />
    </div>
    
    <!-- 添加/编辑卡类型表单 -->
    <CardTypeForm
      :visible="formVisible"
      :card-type="selectedCardType"
      @close="handleFormClose"
      @save="handleFormSave"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Search } from '@element-plus/icons-vue'
import CardTypeForm from '../../components/CardTypeForm.vue'
import { cardTypeApi } from '../../api/cardType'

// Loading state
const loading = ref(false)

// Card types data
const cardTypes = ref([])

// Search parameters
const searchParams = reactive({
  name: ''
})

// Form visibility
const formVisible = ref(false)

// Selected card type for edit
const selectedCardType = ref(null)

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

// Load card types data
const loadCardTypes = async () => {
  loading.value = true
  try {
    const response = await cardTypeApi.listAll()
    if (response.code === 200 && response.data) {
      cardTypes.value = response.data
    } else {
      ElMessage.error('获取卡类型数据失败')
    }
  } catch (error) {
    console.error('获取卡类型数据失败:', error)
  } finally {
    loading.value = false
  }
}

// Handle search
const handleSearch = () => {
  // Filter card types by name
  if (searchParams.name) {
    const filtered = cardTypes.value.filter(item => 
      item.name.includes(searchParams.name)
    )
    cardTypes.value = filtered
  } else {
    loadCardTypes()
  }
}

// Handle add
const handleAdd = () => {
  selectedCardType.value = null
  formVisible.value = true
}

// Handle edit
const handleEdit = (cardType) => {
  selectedCardType.value = { ...cardType }
  formVisible.value = true
}

// Handle delete
const handleDelete = (cardType) => {
  ElMessageBox.confirm(
    `确定要删除卡类型「${cardType.name}」吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await cardTypeApi.delete(cardType.id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadCardTypes() // 重新加载数据
      } else {
        ElMessage.error('删除失败')
      }
    } catch (error) {
      console.error('删除卡类型失败:', error)
    }
  }).catch(() => {
    // 取消删除
  })
}

// Handle form close
const handleFormClose = () => {
  formVisible.value = false
  selectedCardType.value = null
}

// Handle form save
const handleFormSave = async (formData) => {
  try {
    let response
    if (selectedCardType.value) {
      // Edit mode
      response = await cardTypeApi.update(selectedCardType.value.id, formData)
    } else {
      // Add mode
      response = await cardTypeApi.add(formData)
    }
    
    if (response.code === 200) {
      ElMessage.success(selectedCardType.value ? '编辑成功' : '添加成功')
      handleFormClose()
      loadCardTypes() // 重新加载数据
    } else {
      ElMessage.error(selectedCardType.value ? '编辑失败' : '添加失败')
    }
  } catch (error) {
    console.error('保存卡类型失败:', error)
  }
}

// Load data on mount
onMounted(() => {
  loadCardTypes()
})
</script>

<style scoped>
.card-type-list {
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

@media (max-width: 768px) {
  .card-type-list {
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
}
</style>
