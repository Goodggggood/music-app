<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi } from '@/api/order'
import type { Order } from '@/api/order'
import { showToast } from 'vant'

const router = useRouter()

const orders = ref<Order[]>([])
const loading = ref(false)
const page = ref(0)
const size = 10
const finished = ref(false)

onMounted(() => {
  loadOrders()
})

const loadOrders = async () => {
  if (loading.value) return
  loading.value = true
  
  try {
    const result = await orderApi.getList(page.value, size)
    // 处理空数据情况
    const list = result?.list || []
    
    if (page.value === 0) {
      orders.value = list
    } else {
      orders.value.push(...list)
    }
    
    if (list.length < size) {
      finished.value = true
    }
    page.value++
  } catch (error: any) {
    console.error('订单加载失败:', error)
    console.error('错误详情:', error.response?.data || error.message)
    // 只在真实错误时显示提示，空数据不算错误
    if (error.response?.status !== 200) {
      showToast(error.response?.data?.message || '加载失败')
    }
  } finally {
    loading.value = false
  }
}

const getOrderTypeText = (type: string) => {
  const map: Record<string, string> = {
    'song': '单曲购买',
    'vip': 'VIP会员',
    'recharge': '账户充值'
  }
  return map[type] || type
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    'pending': '待支付',
    'paid': '已支付',
    'failed': '支付失败',
    'refunded': '已退款'
  }
  return map[status] || status
}

const getStatusColor = (status: string) => {
  const map: Record<string, string> = {
    'pending': '#ff976a',
    'paid': '#07c160',
    'failed': '#ee0a24',
    'refunded': '#969799'
  }
  return map[status] || '#666'
}

const formatTime = (dateStr: string) => {
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}
</script>

<template>
  <div class="order-page">
    <van-nav-bar title="我的订单" fixed left-arrow @click-left="router.back" />
    
    <div class="content">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="loadOrders"
      >
        <div
          v-for="order in orders"
          :key="order.id"
          class="order-item"
        >
          <div class="order-header">
            <span class="order-no">订单号: {{ order.orderNo }}</span>
            <span class="order-status" :style="{ color: getStatusColor(order.status) }">
              {{ getStatusText(order.status) }}
            </span>
          </div>
          <div class="order-body">
            <div class="order-type">{{ getOrderTypeText(order.orderType) }}</div>
            <div v-if="order.vipDays" class="order-detail">VIP时长: {{ order.vipDays }}天</div>
          </div>
          <div class="order-footer">
            <span class="order-time">{{ formatTime(order.createdAt) }}</span>
            <span class="order-amount">¥{{ order.amount }}</span>
          </div>
        </div>
      </van-list>
      
      <van-empty v-if="orders.length === 0 && !loading" description="暂无订单" />
    </div>
  </div>
</template>

<style scoped>
.order-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-top: 46px;
}

.content {
  padding: 10px;
}

.order-item {
  background: white;
  margin-bottom: 8px;
  border-radius: 8px;
  padding: 12px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.order-no {
  font-size: 13px;
  color: #999;
}

.order-status {
  font-size: 13px;
  font-weight: 500;
}

.order-body {
  margin-bottom: 8px;
}

.order-type {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 4px;
}

.order-detail {
  font-size: 13px;
  color: #666;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid #f5f5f5;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.order-amount {
  font-size: 16px;
  font-weight: bold;
  color: #ee0a24;
}
</style>
