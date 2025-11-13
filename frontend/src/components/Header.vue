<template>
  <a-layout-header class="header">
    <div class="header-content">
      <div class="header-left">
        <slot name="logo">
          <h1 class="title">学生管理系统</h1>
        </slot>
      </div>
      <div class="header-right">
        <slot name="content">
          <div class="user-info">
            <span class="username">欢迎，{{ username }}</span>
            <a-button type="link" @click="handleLogout" class="logout-btn">
              退出登录
            </a-button>
          </div>
        </slot>
      </div>
    </div>
  </a-layout-header>
</template>

<script>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { message } from 'ant-design-vue'

export default {
  name: 'Header',
  setup() {
    const router = useRouter()
    const store = useStore()
    
    const username = computed(() => store.getters.username || '用户')
    
    const handleLogout = () => {
      store.dispatch('logout')
      message.success('已退出登录')
      router.push('/login')
    }
    
    return {
      username,
      handleLogout
    }
  }
}
</script>

<style scoped>
.header {
  background: #001529;
  padding: 0;
  height: 64px;
  line-height: 64px;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  height: 100%;
}

.header-left {
  display: flex;
  align-items: center;
}

.title {
  color: white;
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.username {
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
}

.logout-btn {
  color: rgba(255, 255, 255, 0.85);
  padding: 0;
}

.logout-btn:hover {
  color: white;
}
</style>

