<template>
  <div class="change-password">
    <a-card>
      <template #title>
        <h2>修改密码</h2>
      </template>
      
      <a-form
        :model="passwordForm"
        :rules="rules"
        @finish="handleSubmit"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 16 }"
        class="password-form"
      >
        <a-form-item label="原密码" name="oldPassword">
          <a-input-password
            v-model:value="passwordForm.oldPassword"
            placeholder="请输入原密码"
            size="large"
            autocomplete="current-password"
          />
        </a-form-item>
        
        <a-form-item label="新密码" name="newPassword">
          <a-input-password
            v-model:value="passwordForm.newPassword"
            placeholder="请输入新密码（至少6位）"
            size="large"
            autocomplete="new-password"
          />
        </a-form-item>
        
        <a-form-item label="确认新密码" name="confirmPassword">
          <a-input-password
            v-model:value="passwordForm.confirmPassword"
            placeholder="请再次输入新密码"
            size="large"
            autocomplete="new-password"
          />
        </a-form-item>
        
        <a-form-item :wrapper-col="{ offset: 6, span: 16 }">
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            :loading="loading"
            style="margin-right: 12px"
          >
            提交
          </a-button>
          <a-button
            size="large"
            @click="handleReset"
          >
            重置
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useStore } from 'vuex'
import { message } from 'ant-design-vue'
import { changePassword } from '@/api/student'

export default {
  name: 'ChangePassword',
  setup() {
    const store = useStore()
    const loading = ref(false)
    
    const passwordForm = reactive({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    // 自定义验证：确认密码必须与新密码一致
    const validateConfirmPassword = (rule, value) => {
      if (!value) {
        return Promise.reject('请输入确认密码')
      }
      if (value !== passwordForm.newPassword) {
        return Promise.reject('两次输入的密码不一致')
      }
      return Promise.resolve()
    }
    
    const rules = {
      oldPassword: [
        { required: true, message: '请输入原密码', trigger: 'blur' }
      ],
      newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' },
        { max: 20, message: '密码长度不能超过20位', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请输入确认密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
      ]
    }
    
    const handleSubmit = async (values) => {
      const userId = store.getters.userId
      if (!userId) {
        message.error('用户ID不存在，请重新登录')
        return
      }
      
      // 验证确认密码
      if (passwordForm.newPassword !== passwordForm.confirmPassword) {
        message.error('两次输入的密码不一致')
        return
      }
      
      loading.value = true
      try {
        const response = await changePassword(userId, {
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        
        if (response.code === 200) {
          message.success('密码修改成功，请重新登录')
          // 清空表单
          handleReset()
          // 延迟跳转到登录页
          setTimeout(() => {
            store.dispatch('logout')
            window.location.href = '/login'
          }, 1500)
        } else {
          message.error(response.message || '密码修改失败')
        }
      } catch (error) {
        console.error('修改密码失败:', error)
        // 错误信息已经在request拦截器中处理了，这里不需要再次显示
      } finally {
        loading.value = false
      }
    }
    
    const handleReset = () => {
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    }
    
    return {
      passwordForm,
      rules,
      loading,
      handleSubmit,
      handleReset
    }
  }
}
</script>

<style scoped>
.change-password {
  padding: 0;
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.password-form {
  max-width: 600px;
  margin: 40px auto 0;
  padding: 20px;
}

.password-form :deep(.ant-form-item-label > label) {
  font-weight: 500;
}

.password-form :deep(.ant-input-affix-wrapper),
.password-form :deep(.ant-input) {
  border-radius: var(--border-radius-sm);
  transition: var(--transition-fast);
}

.password-form :deep(.ant-input-affix-wrapper:hover),
.password-form :deep(.ant-input:hover) {
  border-color: var(--primary-color);
}

.password-form :deep(.ant-input-affix-wrapper-focused),
.password-form :deep(.ant-input:focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.1);
}

.password-form :deep(.ant-btn-primary) {
  border-radius: var(--border-radius-sm);
  transition: var(--transition-fast);
}

.password-form :deep(.ant-btn-primary:hover) {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

/* 响应式布局 */
@media (max-width: 768px) {
  .password-form {
    margin: 20px auto 0;
    padding: 16px;
  }
  
  .password-form :deep(.ant-form-item-label) {
    width: 100%;
    text-align: left;
  }
  
  .password-form :deep(.ant-form-item-label > label) {
    width: 100%;
  }
  
  .password-form :deep(.ant-form-item-control) {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .password-form {
    margin: 12px auto 0;
    padding: 12px;
  }
  
  .password-form :deep(.ant-form-item) {
    margin-bottom: 20px;
  }
  
  .password-form :deep(.ant-btn) {
    width: 100%;
    margin-bottom: 8px;
  }
}
</style>
