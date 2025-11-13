<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>学生管理系统</h1>
        <p>Student Management System</p>
      </div>
      
      <a-form
        :model="loginForm"
        :rules="rules"
        @finish="handleLogin"
        class="login-form"
      >
        <a-form-item name="role">
          <a-radio-group v-model:value="loginForm.role" button-style="solid" size="large">
            <a-radio-button value="admin">管理员</a-radio-button>
            <a-radio-button value="student">学生</a-radio-button>
          </a-radio-group>
        </a-form-item>

        <a-form-item name="username">
          <a-input
            v-model:value="loginForm.username"
            size="large"
            :placeholder="loginForm.role === 'admin' ? '请输入用户名' : '请输入学号'"
            :prefix-hoverable="false"
            autocomplete="username"
            @pressEnter="handleLogin"
          >
            <template #prefix>
              <UserOutlined />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item name="password">
          <a-input-password
            v-model:value="loginForm.password"
            size="large"
            placeholder="请输入密码"
            :prefix-hoverable="false"
            autocomplete="current-password"
            @pressEnter="handleLogin"
          >
            <template #prefix>
              <LockOutlined />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            :loading="loading"
            block
          >
            登录
          </a-button>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue'
import { useStore } from 'vuex'
import { useRouter, useRoute } from 'vue-router'
import { login } from '@/api/auth'

export default {
  name: 'Login',
  components: {
    UserOutlined,
    LockOutlined
  },
  setup() {
    const store = useStore()
    const router = useRouter()
    const route = useRoute()
    const loading = ref(false)

    // 从localStorage读取记住的用户名
    const getRememberedUsername = () => {
      return localStorage.getItem('rememberedUsername') || ''
    }

    // 保存用户名到localStorage
    const rememberUsername = (username) => {
      if (username) {
        localStorage.setItem('rememberedUsername', username)
      } else {
        localStorage.removeItem('rememberedUsername')
      }
    }

    const loginForm = reactive({
      role: 'admin',
      username: getRememberedUsername(),
      password: ''
    })

    const rules = {
      username: [
        { required: true, message: '请输入用户名/学号', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ]
    }

    const handleLogin = async (values) => {
      // 表单验证
      if (!loginForm.username.trim()) {
        message.warning('请输入用户名/学号')
        return
      }
      if (!loginForm.password) {
        message.warning('请输入密码')
        return
      }
      if (loginForm.password.length < 6) {
        message.warning('密码长度不能少于6位')
        return
      }

      loading.value = true
      try {
        const response = await login({
          role: loginForm.role,
          username: loginForm.username.trim(),
          password: loginForm.password
        })

        if (response.code === 200) {
          const { token, username, role, id } = response.data
          
          // 保存登录信息到 Vuex 和 localStorage
          store.dispatch('login', { token, username, role, id })
          
          // 记住用户名
          rememberUsername(loginForm.username.trim())
          
          message.success('登录成功')
          
          // 处理redirect参数（从路由守卫传递过来的）
          const redirect = route.query.redirect
          if (redirect) {
            router.push(redirect)
          } else {
            // 根据角色跳转到不同页面
            if (role === 'admin') {
              router.push('/admin/students')
            } else if (role === 'student') {
              router.push('/student/profile')
            }
          }
        } else {
          message.error(response.message || '登录失败')
        }
      } catch (error) {
        console.error('登录错误:', error)
        // 错误信息已经在request拦截器中处理了，这里不需要再次显示
        // 但如果需要特殊处理，可以在这里添加
      } finally {
        loading.value = false
      }
    }

    // 组件挂载时，如果已登录则跳转
    onMounted(() => {
      if (store.getters.isAuthenticated) {
        const role = store.getters.role
        if (role === 'admin') {
          router.push('/admin/students')
        } else if (role === 'student') {
          router.push('/student/profile')
        }
      }
    })

    return {
      loginForm,
      rules,
      loading,
      handleLogin
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.login-container::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: moveBackground 20s linear infinite;
}

@keyframes moveBackground {
  0% {
    transform: translate(0, 0);
  }
  100% {
    transform: translate(50px, 50px);
  }
}

.login-box {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  padding: 48px 40px;
  position: relative;
  z-index: 1;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.login-box:hover {
  transform: translateY(-2px);
  box-shadow: 0 25px 70px rgba(0, 0, 0, 0.2);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h1 {
  font-size: 32px;
  color: #333;
  margin-bottom: 10px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.login-header p {
  color: #999;
  font-size: 15px;
  margin: 0;
  letter-spacing: 1px;
}

.login-form {
  margin-top: 20px;
}

.login-form :deep(.ant-form-item) {
  margin-bottom: 20px;
}

.login-form :deep(.ant-radio-group) {
  width: 100%;
  display: flex;
}

.login-form :deep(.ant-radio-button-wrapper) {
  flex: 1;
  text-align: center;
}

.login-form :deep(.ant-input-affix-wrapper) {
  border-radius: 4px;
}

.login-form :deep(.ant-btn-primary) {
  border-radius: 6px;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.login-form :deep(.ant-btn-primary:hover) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.login-form :deep(.ant-input-affix-wrapper:hover) {
  border-color: #667eea;
}

.login-form :deep(.ant-input-affix-wrapper-focused) {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

.login-form :deep(.ant-radio-button-wrapper-checked) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-box {
    padding: 32px 24px;
    border-radius: 8px;
  }
  
  .login-header h1 {
    font-size: 24px;
  }
  
  .login-header p {
    font-size: 13px;
  }
}
</style>

