<template>
  <div class="student-management">
    <a-card>
      <template #title>
        <h2>学生管理</h2>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <a-form layout="inline" :model="searchForm">
          <a-form-item label="学号">
            <a-input
              v-model:value="searchForm.studentNo"
              placeholder="请输入学号"
              allow-clear
              style="width: 150px"
              @pressEnter="handleSearch"
            />
          </a-form-item>
          <a-form-item label="姓名">
            <a-input
              v-model:value="searchForm.name"
              placeholder="请输入姓名"
              allow-clear
              style="width: 150px"
              @pressEnter="handleSearch"
            />
          </a-form-item>
          <a-form-item label="班级">
            <a-select
              v-model:value="searchForm.classId"
              placeholder="请选择班级"
              allow-clear
              style="width: 200px"
            >
              <a-select-option
                v-for="classItem in classList"
                :key="classItem.id"
                :value="classItem.id"
              >
                {{ classItem.className }}
              </a-select-option>
            </a-select>
          </a-form-item>
          <a-form-item>
            <a-button type="primary" @click="handleSearch">
              <template #icon>
                <SearchOutlined />
              </template>
              搜索
            </a-button>
            <a-button style="margin-left: 8px" @click="handleReset">
              重置
            </a-button>
          </a-form-item>
        </a-form>
      </div>

      <!-- 操作栏 -->
      <div class="action-bar">
        <a-button type="primary" @click="handleAdd">
          <template #icon>
            <PlusOutlined />
          </template>
          添加学生
        </a-button>
      </div>

      <!-- 表格 -->
      <a-table
        :columns="columns"
        :data-source="studentList"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        :scroll="{ x: 1200 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'gender'">
            <a-tag :color="record.gender === '男' ? 'blue' : 'pink'">
              {{ record.gender || '-' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'success' : 'default'">
              {{ record.status === 1 ? '正常' : '已删除' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">
                编辑
              </a-button>
              <a-popconfirm
                title="确定要删除这个学生吗？"
                ok-text="确定"
                cancel-text="取消"
                @confirm="handleDelete(record.id)"
              >
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
          <template v-else-if="column.key === 'className'">
            {{ getClassNameById(record.classId) || '-' }}
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 学生表单Modal -->
    <a-modal
      v-model:open="formModalVisible"
      :title="formTitle"
      :width="700"
      :confirm-loading="formSubmitting"
      @ok="handleSubmit"
      @cancel="handleCancel"
    >
      <a-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="学号" name="studentNo" v-if="!isEdit">
          <a-input
            v-model:value="formData.studentNo"
            placeholder="请输入学号"
            :disabled="isEdit"
          />
        </a-form-item>
        
        <a-form-item v-if="isEdit" label="学号">
          <a-input :value="formData.studentNo" disabled />
        </a-form-item>

        <a-form-item label="姓名" name="name">
          <a-input v-model:value="formData.name" placeholder="请输入姓名" />
        </a-form-item>

        <a-form-item label="密码" name="password" v-if="!isEdit">
          <a-input-password
            v-model:value="formData.password"
            placeholder="请输入密码（6-20个字符）"
          />
        </a-form-item>

        <a-form-item label="班级" name="classId">
          <a-select
            v-model:value="formData.classId"
            placeholder="请选择班级"
            show-search
            :filter-option="filterClassOption"
          >
            <a-select-option
              v-for="classItem in classList"
              :key="classItem.id"
              :value="classItem.id"
            >
              {{ classItem.className }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="性别" name="gender">
          <a-select v-model:value="formData.gender" placeholder="请选择性别">
            <a-select-option value="男">男</a-select-option>
            <a-select-option value="女">女</a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="年龄" name="age">
          <a-input-number
            v-model:value="formData.age"
            placeholder="请输入年龄"
            :min="1"
            :max="150"
            style="width: 100%"
          />
        </a-form-item>

        <a-form-item label="联系电话" name="phone">
          <a-input
            v-model:value="formData.phone"
            placeholder="请输入联系电话"
          />
        </a-form-item>

        <a-form-item label="电子邮箱" name="email">
          <a-input
            v-model:value="formData.email"
            placeholder="请输入电子邮箱"
          />
        </a-form-item>

        <a-form-item label="家庭住址" name="address">
          <a-textarea
            v-model:value="formData.address"
            placeholder="请输入家庭住址"
            :rows="3"
          />
        </a-form-item>

        <a-form-item label="入学日期" name="enrollmentDate">
          <a-date-picker
            v-model:value="formData.enrollmentDate"
            placeholder="请选择入学日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { SearchOutlined, PlusOutlined } from '@ant-design/icons-vue'
import { getStudentList, addStudent, updateStudent, deleteStudent } from '@/api/student'
import { getAllClasses } from '@/api/class'

export default {
  name: 'StudentManagement',
  components: {
    SearchOutlined,
    PlusOutlined
  },
  setup() {
    const loading = ref(false)
    const formModalVisible = ref(false)
    const formSubmitting = ref(false)
    const formRef = ref(null)
    const isEdit = ref(false)
    const currentStudentId = ref(null)

    // 搜索表单
    const searchForm = reactive({
      studentNo: '',
      name: '',
      classId: undefined
    })

    // 表格数据
    const studentList = ref([])
    const pagination = reactive({
      current: 1,
      pageSize: 10,
      total: 0,
      showTotal: (total) => `共 ${total} 条记录`,
      showSizeChanger: true,
      showQuickJumper: true
    })

    // 班级列表
    const classList = ref([])

    // 表单数据
    const formData = reactive({
      studentNo: '',
      name: '',
      password: '',
      classId: undefined,
      gender: undefined,
      age: undefined,
      phone: '',
      email: '',
      address: '',
      enrollmentDate: undefined
    })

    // 表单标题
    const formTitle = computed(() => {
      return isEdit.value ? '编辑学生' : '添加学生'
    })

    // 表格列定义
    const columns = [
      {
        title: '学号',
        dataIndex: 'studentNo',
        key: 'studentNo',
        width: 120
      },
      {
        title: '姓名',
        dataIndex: 'name',
        key: 'name',
        width: 100
      },
      {
        title: '班级',
        dataIndex: 'className',
        key: 'className',
        width: 200
      },
      {
        title: '性别',
        dataIndex: 'gender',
        key: 'gender',
        width: 80
      },
      {
        title: '年龄',
        dataIndex: 'age',
        key: 'age',
        width: 80
      },
      {
        title: '联系电话',
        dataIndex: 'phone',
        key: 'phone',
        width: 120
      },
      {
        title: '电子邮箱',
        dataIndex: 'email',
        key: 'email',
        width: 200
      },
      {
        title: '入学日期',
        dataIndex: 'enrollmentDate',
        key: 'enrollmentDate',
        width: 120
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 80
      },
      {
        title: '操作',
        key: 'action',
        width: 150,
        fixed: 'right'
      }
    ]

    // 表单验证规则
    const formRules = computed(() => {
      // 验证学号格式（只允许字母、数字、下划线）
      const validateStudentNo = (rule, value) => {
        if (!value) {
          return Promise.resolve()
        }
        if (!/^[A-Za-z0-9_]+$/.test(value)) {
          return Promise.reject('学号只能包含字母、数字和下划线')
        }
        return Promise.resolve()
      }

      // 验证姓名格式（不允许特殊字符，但允许中文、英文、数字、空格）
      const validateName = (rule, value) => {
        if (!value) {
          return Promise.resolve()
        }
        if (!/^[\u4e00-\u9fa5A-Za-z0-9\s]+$/.test(value)) {
          return Promise.reject('姓名只能包含中文、英文、数字和空格')
        }
        return Promise.resolve()
      }

      // 验证年龄（必须是正整数，范围1-150）
      const validateAge = (rule, value) => {
        if (value === undefined || value === null || value === '') {
          return Promise.resolve()
        }
        if (!Number.isInteger(value) || value < 1 || value > 150) {
          return Promise.reject('年龄必须是1-150之间的整数')
        }
        return Promise.resolve()
      }

      const rules = {
        name: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
          { max: 50, message: '姓名长度不能超过50个字符', trigger: 'blur' },
          { validator: validateName, trigger: 'blur' }
        ],
        classId: [
          { required: true, message: '请选择班级', trigger: 'change' }
        ],
        gender: [
          { required: true, message: '请选择性别', trigger: 'change' }
        ],
        age: [
          { validator: validateAge, trigger: 'blur' }
        ],
        phone: [
          {
            pattern: /^1[3-9]\d{9}$/,
            message: '手机号格式不正确（请输入11位手机号）',
            trigger: 'blur'
          }
        ],
        email: [
          {
            pattern: /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/,
            message: '邮箱格式不正确',
            trigger: 'blur'
          }
        ],
        address: [
          { max: 200, message: '地址长度不能超过200个字符', trigger: 'blur' }
        ]
      }

      // 添加时密码必填
      if (!isEdit.value) {
        rules.studentNo = [
          { required: true, message: '请输入学号', trigger: 'blur' },
          { max: 50, message: '学号长度不能超过50个字符', trigger: 'blur' },
          { validator: validateStudentNo, trigger: 'blur' }
        ]
        rules.password = [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '密码长度必须在6-20个字符之间', trigger: 'blur' }
        ]
      }

      return rules
    })

    // 加载班级列表
    const loadClassList = async () => {
      try {
        const response = await getAllClasses()
        if (response.code === 200) {
          classList.value = response.data.records || []
        }
      } catch (error) {
        console.error('加载班级列表失败:', error)
      }
    }

    // 加载学生列表
    const loadStudentList = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.current,
          pageSize: pagination.pageSize,
          studentNo: searchForm.studentNo || undefined,
          name: searchForm.name || undefined,
          classId: searchForm.classId || undefined
        }

        const response = await getStudentList(params)
        if (response.code === 200) {
          studentList.value = response.data.records || []
          pagination.total = response.data.total || 0
        } else {
          message.error(response.message || '查询失败')
        }
      } catch (error) {
        console.error('查询学生列表失败:', error)
      } finally {
        loading.value = false
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.current = 1
      loadStudentList()
    }

    // 重置搜索
    const handleReset = () => {
      searchForm.studentNo = ''
      searchForm.name = ''
      searchForm.classId = undefined
      handleSearch()
    }

    // 表格变化（分页、排序等）
    const handleTableChange = (pag) => {
      pagination.current = pag.current
      pagination.pageSize = pag.pageSize
      loadStudentList()
    }

    // 添加学生
    const handleAdd = () => {
      isEdit.value = false
      currentStudentId.value = null
      resetForm()
      formModalVisible.value = true
    }

    // 编辑学生
    const handleEdit = (record) => {
      isEdit.value = true
      currentStudentId.value = record.id
      
      // 填充表单数据
      formData.studentNo = record.studentNo
      formData.name = record.name
      formData.classId = record.classId
      formData.gender = record.gender
      formData.age = record.age
      formData.phone = record.phone || ''
      formData.email = record.email || ''
      formData.address = record.address || ''
      formData.enrollmentDate = record.enrollmentDate || undefined
      
      formModalVisible.value = true
    }

    // 删除学生
    const handleDelete = async (id) => {
      try {
        const response = await deleteStudent(id)
        if (response.code === 200) {
          message.success('删除成功')
          loadStudentList()
        } else {
          message.error(response.message || '删除失败')
        }
      } catch (error) {
        console.error('删除学生失败:', error)
      }
    }

    // 提交表单
    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        
        formSubmitting.value = true

        const submitData = { ...formData }
        
        // 如果是编辑，不包含studentNo和password
        if (isEdit.value) {
          delete submitData.studentNo
          delete submitData.password
        }

        let response
        if (isEdit.value) {
          response = await updateStudent(currentStudentId.value, submitData)
        } else {
          response = await addStudent(submitData)
        }

        if (response.code === 200) {
          message.success(isEdit.value ? '修改成功' : '添加成功')
          formModalVisible.value = false
          loadStudentList()
        } else {
          message.error(response.message || (isEdit.value ? '修改失败' : '添加失败'))
        }
      } catch (error) {
        if (error.errorFields) {
          // 表单验证失败
          return
        }
        console.error('提交表单失败:', error)
      } finally {
        formSubmitting.value = false
      }
    }

    // 取消表单
    const handleCancel = () => {
      formModalVisible.value = false
      resetForm()
    }

    // 重置表单
    const resetForm = () => {
      formData.studentNo = ''
      formData.name = ''
      formData.password = ''
      formData.classId = undefined
      formData.gender = undefined
      formData.age = undefined
      formData.phone = ''
      formData.email = ''
      formData.address = ''
      formData.enrollmentDate = undefined
      
      // 重置表单验证状态
      if (formRef.value) {
        formRef.value.resetFields()
      }
    }

    // 根据班级ID获取班级名称
    const getClassNameById = (classId) => {
      if (!classId) return ''
      const classItem = classList.value.find(item => item.id === classId)
      return classItem ? classItem.className : ''
    }

    // 班级下拉框搜索过滤
    const filterClassOption = (input, option) => {
      return option.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
    }

    // 初始化
    onMounted(() => {
      loadClassList()
      loadStudentList()
    })

    return {
      loading,
      formModalVisible,
      formSubmitting,
      formRef,
      isEdit,
      searchForm,
      studentList,
      pagination,
      classList,
      formData,
      formTitle,
      columns,
      formRules,
      handleSearch,
      handleReset,
      handleTableChange,
      handleAdd,
      handleEdit,
      handleDelete,
      handleSubmit,
      handleCancel,
      filterClassOption,
      getClassNameById
    }
  }
}
</script>

<style scoped>
.student-management {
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

.search-bar {
  margin-bottom: 16px;
  padding: 16px;
  background: var(--bg-secondary);
  border-radius: var(--border-radius-md);
  transition: var(--transition-base);
}

.search-bar:hover {
  background: var(--bg-hover);
}

.action-bar {
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

:deep(.ant-card-head-title) {
  font-size: 18px;
  font-weight: 600;
}

:deep(.ant-table) {
  border-radius: var(--border-radius-md);
}

:deep(.ant-table-tbody > tr) {
  transition: var(--transition-fast);
}

:deep(.ant-table-tbody > tr:hover) {
  background-color: var(--bg-hover) !important;
}

:deep(.ant-form-item-label > label) {
  font-weight: 500;
}

:deep(.ant-modal-body) {
  padding: 24px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .search-bar {
    padding: 12px;
  }
  
  .action-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .action-bar .ant-btn {
    width: 100%;
  }
  
  :deep(.ant-form-item) {
    margin-bottom: 16px;
  }
}

@media (max-width: 480px) {
  .search-bar {
    padding: 8px;
  }
  
  :deep(.ant-card-body) {
    padding: 12px;
  }
  
  :deep(.ant-table) {
    font-size: 12px;
  }
}
</style>
