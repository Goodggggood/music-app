<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { userApi } from '@/api/user'
import { showToast, showConfirmDialog } from 'vant'

const router = useRouter()
const userStore = useUserStore()

const showEditNickname = ref(false)
const newNickname = ref(userStore.user?.nickname || '')

const onClickLeft = () => {
  router.back()
}

const logout = async () => {
  try {
    await showConfirmDialog({
      title: '确认退出',
      message: '确定要退出登录吗？',
    })
    userStore.logout()
    router.push('/login')
  } catch {
    // 用户取消
  }
}

const updateNickname = async () => {
  if (!newNickname.value.trim()) {
    showToast('昵称不能为空')
    return
  }
  
  try {
    await userApi.updateUserInfo({ nickname: newNickname.value.trim() })
    showToast('修改成功')
    showEditNickname.value = false
    // 刷新用户信息
    const userInfo = await userApi.getUserInfo()
    userStore.setUser(userInfo)
  } catch (error) {
    showToast('修改失败')
  }
}
</script>

<template>
  <div class="settings-page">
    <van-nav-bar title="设置" fixed left-arrow @click-left="onClickLeft" />
    
    <div class="content">
      <!-- 用户信息设置 -->
      <van-cell-group inset title="账户信息">
        <van-cell title="手机号" :value="userStore.user?.phone" />
        <van-cell
          title="昵称"
          :value="userStore.user?.nickname"
          is-link
          @click="showEditNickname = true"
        />
        <van-cell title="头像" is-link>
          <template #value>
            <van-image
              round
              width="30"
              height="30"
              :src="userStore.user?.avatarUrl || 'https://img.yzcdn.cn/vant/cat.jpeg'"
            />
          </template>
        </van-cell>
      </van-cell-group>
      
      <!-- 安全设置 -->
      <van-cell-group inset title="安全">
        <van-cell title="修改密码" is-link />
        <van-cell title="绑定邮箱" value="未绑定" is-link />
      </van-cell-group>
      
      <!-- 通用设置 -->
      <van-cell-group inset title="通用">
        <van-cell title="清除缓存" is-link />
        <van-cell title="关于我们" is-link />
        <van-cell title="隐私政策" is-link />
      </van-cell-group>
      
      <!-- 退出登录 -->
      <div class="logout-section">
        <van-button round block type="danger" @click="logout">
          退出登录
        </van-button>
      </div>
    </div>
    
    <!-- 修改昵称弹窗 -->
    <van-dialog
      v-model:show="showEditNickname"
      title="修改昵称"
      show-cancel-button
      @confirm="updateNickname"
    >
      <van-field
        v-model="newNickname"
        label="新昵称"
        placeholder="请输入新昵称"
        maxlength="20"
      />
    </van-dialog>
  </div>
</template>

<style scoped>
.settings-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-top: 46px;
}

.content {
  padding: 10px;
}

.logout-section {
  padding: 30px 16px;
}
</style>
