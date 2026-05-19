<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
</script>

<template>
  <div class="wallet-page">
    <van-nav-bar
      title="我的钱包"
      fixed
      left-arrow
      :border="false"
      @click-left="router.back"
    />
    
    <div class="balance-card" v-if="userStore.user">
      <div class="card-title">账户余额</div>
      <div class="balance-amount">
        ¥{{ userStore.user.balance }}
      </div>
      <van-button round type="primary" size="small">
        立即充值
      </van-button>
    </div>
    
    <van-cell-group inset title="积分" class="points-section">
      <van-cell
        :title="'当前积分：' + (userStore.user?.points || 0)"
        icon="points"
      />
      <van-cell title="积分记录" is-link />
      <van-cell title="积分兑换" is-link />
    </van-cell-group>
    
    <van-cell-group inset title="会员" class="vip-section">
      <van-cell
        title="VIP等级"
        :value="'LV.' + (userStore.user?.vipLevel || 0)"
      />
      <van-cell title="续费会员" is-link />
    </van-cell-group>
  </div>
</template>

<style scoped>
.wallet-page {
  min-height: 100vh;
  background: #0f0f1a;
  padding-top: 46px;
}

.balance-card {
  margin: 16px;
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  text-align: center;
}

.card-title {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 12px;
}

.balance-amount {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 20px;
}

.points-section,
.vip-section {
  margin: 16px;
}
</style>
