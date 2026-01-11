<template>
  <div class="recharge-page">
    <h2>账户充值</h2>
    <el-card class="balance-card">
      <div class="balance-info">
        <span class="balance-label">当前余额</span>
        <span class="balance-amount">¥{{ balance.toFixed(2) }}</span>
      </div>
    </el-card>

    <el-card class="recharge-card">
      <h3>充值金额</h3>
      <div class="amount-options">
        <el-radio-group v-model="rechargeForm.amount">
          <el-radio-button label="50">¥50</el-radio-button>
          <el-radio-button label="100">¥100</el-radio-button>
          <el-radio-button label="200">¥200</el-radio-button>
          <el-radio-button label="500">¥500</el-radio-button>
          <el-radio-button label="1000">¥1000</el-radio-button>
          <el-radio-button label="custom">自定义</el-radio-button>
        </el-radio-group>
      </div>

      <div v-if="rechargeForm.amount === 'custom'" class="custom-amount">
        <el-input-number
          v-model="customAmount"
          :min="1"
          :max="10000"
          :step="1"
          class="custom-input"
          placeholder="请输入充值金额"
        />
      </div>

      <h3>支付方式</h3>
      <div class="payment-options">
        <el-radio-group v-model="rechargeForm.paymentMethod">
          <el-radio label="微信支付">
            <span class="payment-icon wechat">微信支付</span>
          </el-radio>
          <el-radio label="支付宝">
            <span class="payment-icon alipay">支付宝</span>
          </el-radio>
          <el-radio label="现金">
            <span class="payment-icon cash">现金</span>
          </el-radio>
        </el-radio-group>
      </div>

      <div class="recharge-btn-container">
        <el-button type="primary" size="large" @click="showConfirmDialog">
          确认充值
        </el-button>
      </div>
    </el-card>

    <!-- 充值确认对话框 -->
    <el-dialog
      v-model="confirmDialogVisible"
      title="确认充值"
      width="400px"
      :close-on-click-modal="false"
    >
      <div class="confirm-info">
        <p><strong>充值金额：</strong>¥{{ actualAmount.toFixed(2) }}</p>
        <p><strong>支付方式：</strong>{{ rechargeForm.paymentMethod }}</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="confirmDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleRecharge" :loading="recharging">
            确认支付
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 充值成功对话框 -->
    <el-dialog
      v-model="successDialogVisible"
      title="充值成功"
      width="400px"
      :close-on-click-modal="false"
    >
      <div class="success-info">
        <el-icon class="success-icon"><CircleCheckFilled /></el-icon>
        <p>充值成功！</p>
        <p v-if="orderNo" class="order-no">订单号：{{ orderNo }}</p>
        <p>新余额：¥{{ balance.toFixed(2) }}</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="successDialogVisible = false">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheckFilled } from '@element-plus/icons-vue'
import { transactionApi } from '@/api/transaction'

// 余额
const balance = ref(0)

// 充值表单
const rechargeForm = ref({
  amount: '100', // 默认选择100元
  paymentMethod: '微信支付' // 默认选择微信支付
})

// 自定义金额
const customAmount = ref(0)

// 对话框状态
const confirmDialogVisible = ref(false)
const successDialogVisible = ref(false)

// 充值状态
const recharging = ref(false)

// 订单号
const orderNo = ref('')

// 实际充值金额
const actualAmount = computed(() => {
  if (rechargeForm.value.amount === 'custom') {
    return customAmount.value
  }
  return Number(rechargeForm.value.amount)
})

// 显示确认对话框
const showConfirmDialog = () => {
  // 验证金额
  if (actualAmount.value <= 0) {
    ElMessage.warning('请输入有效的充值金额')
    return
  }
  confirmDialogVisible.value = true
}

// 处理充值
const handleRecharge = async () => {
  try {
    recharging.value = true
    
    // 调用充值接口
    const result = await transactionApi.recharge(actualAmount.value, rechargeForm.value.paymentMethod)
    
    // 更新订单号
    orderNo.value = result.data?.orderNo || ''
    
    // 更新余额
    balance.value += actualAmount.value
    
    // 关闭确认对话框，打开成功对话框
    confirmDialogVisible.value = false
    successDialogVisible.value = true
    
    // 重置表单
    rechargeForm.value.amount = '100'
    customAmount.value = 0
  } catch (error) {
    console.error('充值失败:', error)
    ElMessage.error('充值失败，请稍后重试')
  } finally {
    recharging.value = false
  }
}

// 获取当前余额（模拟数据，实际应从后端获取）
onMounted(() => {
  // 这里应该调用获取会员信息的接口来获取余额
  // 暂时使用模拟数据
  balance.value = 500.00
})
</script>

<style scoped>
.recharge-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

h3 {
  margin: 20px 0 15px;
  color: #606266;
}

.balance-card {
  margin-bottom: 30px;
  text-align: center;
}

.balance-info {
  font-size: 24px;
  color: #333;
}

.balance-amount {
  color: #409eff;
  font-weight: bold;
  margin-left: 10px;
}

.recharge-card {
  padding: 20px;
}

.amount-options {
  margin-bottom: 20px;
}

.amount-options .el-radio-button {
  margin-right: 10px;
  margin-bottom: 10px;
}

.custom-amount {
  margin: 20px 0;
}

.custom-input {
  width: 200px;
}

.payment-options {
  margin-bottom: 30px;
}

.payment-options .el-radio {
  display: block;
  margin-bottom: 15px;
}

.payment-icon {
  display: inline-block;
  padding: 10px 20px;
  border-radius: 4px;
  width: 120px;
  text-align: center;
}

.payment-icon.wechat {
  background-color: #07c160;
  color: white;
}

.payment-icon.alipay {
  background-color: #1677ff;
  color: white;
}

.payment-icon.cash {
  background-color: #faad14;
  color: white;
}

.recharge-btn-container {
  text-align: center;
}

.recharge-btn-container .el-button {
  width: 200px;
}

.confirm-info {
  font-size: 16px;
  line-height: 2;
}

.success-info {
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  font-size: 60px;
  color: #67c23a;
  margin-bottom: 20px;
}

.order-no {
  margin: 15px 0;
  color: #409eff;
}
</style>