<template>
  <div class="health-record-page">
    <div class="page-header">
      <h1>健康数据录入</h1>
      <p>为会员录入体重和体脂率数据</p>
    </div>
    
    <el-row :gutter="20">
      <!-- 数据录入表单 -->
      <el-col :span="12">
        <el-card shadow="hover" class="form-card">
          <template #header>
            <div class="card-header">
              <span>录入数据</span>
            </div>
          </template>
          
          <el-form :model="healthForm" label-width="100px" :rules="formRules" ref="formRef">
            <el-form-item label="选择会员" prop="memberId">
              <el-select 
                v-model="healthForm.memberId" 
                placeholder="请选择会员" 
                filterable 
                remote 
                :remote-method="remoteSearchMembers"
                :loading="memberLoading"
                style="width: 100%"
              >
                <el-option
                  v-for="member in members"
                  :key="member.id"
                  :label="`${member.realName} (${member.username})`"
                  :value="member.id"
                >
                  <div style="display: flex; justify-content: space-between;">
                    <span>{{ member.realName }}</span>
                    <span style="color: #8492a6; font-size: 13px;">{{ member.username }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="体重 (kg)" prop="weight">
              <el-input-number 
                v-model="healthForm.weight" 
                :min="0.1" 
                :max="300" 
                :step="0.1" 
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="体脂率 (%)" prop="bodyFat">
              <el-input-number 
                v-model="healthForm.bodyFat" 
                :min="0.1" 
                :max="100" 
                :step="0.1" 
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="记录日期" prop="recordDate">
              <el-date-picker
                v-model="healthForm.recordDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="submitForm" :loading="submitting">
                提交
              </el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <!-- 最近记录 -->
      <el-col :span="12">
        <el-card shadow="hover" class="records-card">
          <template #header>
            <div class="card-header">
              <span>最近录入记录</span>
            </div>
          </template>
          
          <el-table :data="recentRecords" border style="width: 100%" stripe>
            <el-table-column prop="memberName" label="会员" min-width="120"></el-table-column>
            <el-table-column prop="recordDate" label="记录日期" min-width="100">
              <template #default="scope">
                {{ scope.row.recordDate }}
              </template>
            </el-table-column>
            <el-table-column prop="weight" label="体重 (kg)" min-width="80" align="right"></el-table-column>
            <el-table-column prop="bodyFat" label="体脂率 (%)" min-width="80" align="right"></el-table-column>
            <el-table-column prop="operatorName" label="录入人" min-width="100"></el-table-column>
          </el-table>
          
          <div v-if="recentRecords.length === 0" class="empty-records">
            <el-empty description="暂无记录" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ElMessage } from 'element-plus'
import { healthApi } from '../../api/health'

export default {
  name: 'HealthRecordPage',
  data() {
    return {
      healthForm: {
        memberId: null,
        weight: null,
        bodyFat: null,
        recordDate: new Date()
      },
      formRef: null,
      members: [],
      memberLoading: false,
      submitting: false,
      recentRecords: [],
      formRules: {
        memberId: [
          { required: true, message: '请选择会员', trigger: 'change' }
        ],
        weight: [
          { required: true, message: '请输入体重', trigger: 'blur' },
          { type: 'number', min: 0.1, max: 300, message: '体重范围应在0.1-300kg之间', trigger: 'blur' }
        ],
        bodyFat: [
          { required: true, message: '请输入体脂率', trigger: 'blur' },
          { type: 'number', min: 0.1, max: 100, message: '体脂率范围应在0.1-100%之间', trigger: 'blur' }
        ],
        recordDate: [
          { required: true, message: '请选择记录日期', trigger: 'change' }
        ]
      }
    }
  },
  mounted() {
    this.loadRecentRecords()
  },
  methods: {
    // 远程搜索会员
    async remoteSearchMembers(query) {
      if (query.length < 1) {
        this.members = []
        return
      }
      
      this.memberLoading = true
      try {
        // 假设这里有一个获取会员列表的API
        const response = await this.$axios.get('/api/members', {
          params: { keyword: query }
        })
        this.members = response.data
      } catch (error) {
        ElMessage.error('获取会员列表失败')
        this.members = []
      } finally {
        this.memberLoading = false
      }
    },
    
    // 提交表单
    async submitForm() {
      await this.$refs.formRef.validate(async (valid) => {
        if (valid) {
          this.submitting = true
          try {
            // 转换日期格式
            const formattedDate = this.formatDate(this.healthForm.recordDate)
            
            await healthApi.addRecord(
              this.healthForm.memberId,
              this.healthForm.weight,
              this.healthForm.bodyFat,
              formattedDate
            )
            
            ElMessage.success('健康数据录入成功')
            this.resetForm()
            this.loadRecentRecords() // 重新加载最近记录
          } catch (error) {
            ElMessage.error(error.response?.data?.message || '录入失败')
          } finally {
            this.submitting = false
          }
        } else {
          return false
        }
      })
    },
    
    // 重置表单
    resetForm() {
      this.$refs.formRef.resetFields()
      this.healthForm.recordDate = new Date()
    },
    
    // 加载最近记录
    async loadRecentRecords() {
      try {
        // 这里应该调用获取最近记录的API，暂时使用模拟数据
        // const response = await healthApi.getRecentRecords()
        // this.recentRecords = response.data
        
        // 模拟数据
        this.recentRecords = [
          {
            memberName: '张三',
            recordDate: '2026-01-08',
            weight: 75.5,
            bodyFat: 22.5,
            operatorName: '管理员'
          },
          {
            memberName: '李四',
            recordDate: '2026-01-08',
            weight: 68.2,
            bodyFat: 18.8,
            operatorName: '管理员'
          },
          {
            memberName: '王五',
            recordDate: '2026-01-07',
            weight: 82.3,
            bodyFat: 25.2,
            operatorName: '管理员'
          }
        ]
      } catch (error) {
        ElMessage.error('加载最近记录失败')
      }
    },
    
    // 格式化日期
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      const year = d.getFullYear()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
  }
}
</script>

<style scoped>
.health-record-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.page-header p {
  font-size: 16px;
  color: #606266;
  margin: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-card,
.records-card {
  height: 100%;
}

.empty-records {
  padding: 40px 0;
}
</style>