<template>
  <div class="class-management">
    <a-card>
      <template #title>
        <h2>班级管理</h2>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <a-form layout="inline" :model="searchForm">
          <a-form-item label="班级编号">
            <a-input
              v-model:value="searchForm.classNo"
              placeholder="请输入班级编号"
              allow-clear
              style="width: 150px"
              @pressEnter="handleSearch"
            />
          </a-form-item>
          <a-form-item label="班级名称">
            <a-input
              v-model:value="searchForm.className"
              placeholder="请输入班级名称"
              allow-clear
              style="width: 150px"
              @pressEnter="handleSearch"
            />
          </a-form-item>
          <a-form-item label="年级">
            <a-input
              v-model:value="searchForm.grade"
              placeholder="请输入年级"
              allow-clear
              style="width: 150px"
              @pressEnter="handleSearch"
            />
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
          添加班级
        </a-button>
      </div>

      <!-- 表格 -->
      <a-table
        :columns="columns"
        :data-source="classList"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        :scroll="{ x: 1000 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'success' : 'default'">
              {{ record.status === 1 ? '正常' : '已删除' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'studentCount'">
            {{ record.studentCount || 0 }}
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">
                编辑
              </a-button>
              <a-button type="link" size="small" @click="handleViewStudents(record)">
                查看学生
              </a-button>
              <a-popconfirm
                title="确定要删除这个班级吗？删除后该班级下的学生将无法关联到此班级。"
                ok-text="确定"
                cancel-text="取消"
                @confirm="handleDelete(record.id)"
              >
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 班级表单Modal -->
    <a-modal
      v-model:open="formModalVisible"
      :title="formTitle"
      :width="600"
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
        <a-form-item label="班级编号" name="classNo" v-if="!isEdit">
          <a-input
            v-model:value="formData.classNo"
            placeholder="请输入班级编号"
            :disabled="isEdit"
          />
        </a-form-item>
        
        <a-form-item v-if="isEdit" label="班级编号">
          <a-input :value="formData.classNo" disabled />
        </a-form-item>

        <a-form-item label="班级名称" name="className">
          <a-input v-model:value="formData.className" placeholder="请输入班级名称" />
        </a-form-item>

        <a-form-item label="年级" name="grade">
          <a-input v-model:value="formData.grade" placeholder="请输入年级（如：2024级）" />
        </a-form-item>

        <a-form-item label="专业" name="major">
          <a-input v-model:value="formData.major" placeholder="请输入专业名称" />
        </a-form-item>

        <a-form-item label="班主任" name="teacher">
          <a-input v-model:value="formData.teacher" placeholder="请输入班主任姓名" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 班级学生列表Modal -->
    <a-modal
      v-model:open="studentListModalVisible"
      title="班级学生列表"
      :width="900"
      :footer="null"
    >
      <a-spin :spinning="studentListLoading">
        <a-table
          :columns="studentColumns"
          :data-source="studentList"
          :pagination="false"
          row-key="id"
          size="small"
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
          </template>
        </a-table>
        <div v-if="studentList.length === 0 && !studentListLoading" style="text-align: center; padding: 20px; color: #999;">
          该班级暂无学生
        </div>
      </a-spin>
    </a-modal>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { SearchOutlined, PlusOutlined } from '@ant-design/icons-vue'
import { getClassList, addClass, updateClass, deleteClass, getStudentsByClassId } from '@/api/class'

export default {
  name: 'ClassManagement',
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
    const currentClassId = ref(null)
    const studentListModalVisible = ref(false)
    const studentListLoading = ref(false)

    // 搜索表单
    const searchForm = reactive({
      classNo: '',
      className: '',
      grade: ''
    })

    // 表格数据
    const classList = ref([])
    const pagination = reactive({
      current: 1,
      pageSize: 10,
      total: 0,
      showTotal: (total) => `共 ${total} 条记录`,
      showSizeChanger: true,
      showQuickJumper: true
    })

    // 表单数据
    const formData = reactive({
      classNo: '',
      className: '',
      grade: '',
      major: '',
      teacher: ''
    })

    // 学生列表数据
    const studentList = ref([])
    const currentClassName = ref('')

    // 表单标题
    const formTitle = computed(() => {
      return isEdit.value ? '编辑班级' : '添加班级'
    })

    // 表格列定义
    const columns = [
      {
        title: '班级编号',
        dataIndex: 'classNo',
        key: 'classNo',
        width: 150
      },
      {
        title: '班级名称',
        dataIndex: 'className',
        key: 'className',
        width: 200
      },
      {
        title: '年级',
        dataIndex: 'grade',
        key: 'grade',
        width: 100
      },
      {
        title: '专业',
        dataIndex: 'major',
        key: 'major',
        width: 150
      },
      {
        title: '班主任',
        dataIndex: 'teacher',
        key: 'teacher',
        width: 100
      },
      {
        title: '学生人数',
        dataIndex: 'studentCount',
        key: 'studentCount',
        width: 100,
        align: 'center'
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 80,
        align: 'center'
      },
      {
        title: '操作',
        key: 'action',
        width: 200,
        fixed: 'right'
      }
    ]

    // 学生列表表格列定义
    const studentColumns = [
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
        title: '性别',
        dataIndex: 'gender',
        key: 'gender',
        width: 80,
        align: 'center'
      },
      {
        title: '年龄',
        dataIndex: 'age',
        key: 'age',
        width: 80,
        align: 'center'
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
        width: 180
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 80,
        align: 'center'
      }
    ]

    // 表单验证规则
    const formRules = computed(() => {
      // 验证班级编号格式（只允许字母、数字、下划线、短横线）
      const validateClassNo = (rule, value) => {
        if (!value) {
          return Promise.resolve()
        }
        if (!/^[A-Za-z0-9_-]+$/.test(value)) {
          return Promise.reject('班级编号只能包含字母、数字、下划线和短横线')
        }
        return Promise.resolve()
      }

      // 验证班级名称格式（允许中文、英文、数字、空格、括号）
      const validateClassName = (rule, value) => {
        if (!value) {
          return Promise.resolve()
        }
        if (!/^[\u4e00-\u9fa5A-Za-z0-9\s()（）]+$/.test(value)) {
          return Promise.reject('班级名称只能包含中文、英文、数字、空格和括号')
        }
        return Promise.resolve()
      }

      // 验证班主任姓名格式（允许中文、英文、数字、空格）
      const validateTeacher = (rule, value) => {
        if (!value) {
          return Promise.resolve()
        }
        if (!/^[\u4e00-\u9fa5A-Za-z0-9\s]+$/.test(value)) {
          return Promise.reject('班主任姓名只能包含中文、英文、数字和空格')
        }
        return Promise.resolve()
      }

      const rules = {
        className: [
          { required: true, message: '请输入班级名称', trigger: 'blur' },
          { max: 100, message: '班级名称长度不能超过100个字符', trigger: 'blur' },
          { validator: validateClassName, trigger: 'blur' }
        ],
        grade: [
          { max: 20, message: '年级长度不能超过20个字符', trigger: 'blur' }
        ],
        major: [
          { max: 50, message: '专业长度不能超过50个字符', trigger: 'blur' }
        ],
        teacher: [
          { max: 50, message: '班主任姓名长度不能超过50个字符', trigger: 'blur' },
          { validator: validateTeacher, trigger: 'blur' }
        ]
      }
      
      // 添加时班级编号必填
      if (!isEdit.value) {
        rules.classNo = [
          { required: true, message: '请输入班级编号', trigger: 'blur' },
          { max: 50, message: '班级编号长度不能超过50个字符', trigger: 'blur' },
          { validator: validateClassNo, trigger: 'blur' }
        ]
      }
      
      return rules
    })

    // 加载班级列表
    const loadClassList = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.current,
          pageSize: pagination.pageSize
        }
        
        if (searchForm.classNo) {
          params.classNo = searchForm.classNo
        }
        if (searchForm.className) {
          params.className = searchForm.className
        }
        if (searchForm.grade) {
          params.grade = searchForm.grade
        }

        const response = await getClassList(params)
        console.log('班级列表API响应:', response)
        if (response.code === 200) {
          // MyBatis-Plus返回的IPage对象包含records和total字段
          const data = response.data || {}
          classList.value = data.records || []
          pagination.total = data.total || 0
          console.log('班级列表数据:', classList.value)
          console.log('总记录数:', pagination.total)
        } else {
          message.error(response.message || '查询班级列表失败')
        }
      } catch (error) {
        console.error('查询班级列表失败:', error)
        message.error('查询班级列表失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    // 搜索
    const handleSearch = () => {
      pagination.current = 1
      loadClassList()
    }

    // 重置搜索
    const handleReset = () => {
      searchForm.classNo = ''
      searchForm.className = ''
      searchForm.grade = ''
      pagination.current = 1
      loadClassList()
    }

    // 表格变化
    const handleTableChange = (pag) => {
      pagination.current = pag.current
      pagination.pageSize = pag.pageSize
      loadClassList()
    }

    // 添加班级
    const handleAdd = () => {
      isEdit.value = false
      currentClassId.value = null
      resetForm()
      formModalVisible.value = true
    }

    // 编辑班级
    const handleEdit = (record) => {
      isEdit.value = true
      currentClassId.value = record.id
      formData.classNo = record.classNo
      formData.className = record.className
      formData.grade = record.grade || ''
      formData.major = record.major || ''
      formData.teacher = record.teacher || ''
      formModalVisible.value = true
    }

    // 删除班级
    const handleDelete = async (id) => {
      try {
        const response = await deleteClass(id)
        if (response.code === 200) {
          message.success('删除班级成功')
          loadClassList()
        } else {
          message.error(response.message || '删除班级失败')
        }
      } catch (error) {
        console.error('删除班级失败:', error)
        if (error.response && error.response.data && error.response.data.message) {
          message.error(error.response.data.message)
        } else {
          message.error('删除班级失败，请稍后重试')
        }
      }
    }

    // 查看班级学生
    const handleViewStudents = async (record) => {
      currentClassName.value = record.className
      studentListModalVisible.value = true
      studentList.value = []
      studentListLoading.value = true
      
      try {
        const response = await getStudentsByClassId(record.id)
        if (response.code === 200) {
          studentList.value = response.data || []
        } else {
          message.error(response.message || '查询班级学生失败')
        }
      } catch (error) {
        console.error('查询班级学生失败:', error)
        message.error('查询班级学生失败，请稍后重试')
      } finally {
        studentListLoading.value = false
      }
    }

    // 提交表单
    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        formSubmitting.value = true

        const classData = {
          className: formData.className,
          grade: formData.grade || undefined,
          major: formData.major || undefined,
          teacher: formData.teacher || undefined
        }

        let response
        if (isEdit.value) {
          // 编辑
          response = await updateClass(currentClassId.value, classData)
        } else {
          // 添加
          classData.classNo = formData.classNo
          response = await addClass(classData)
        }

        if (response.code === 200) {
          message.success(isEdit.value ? '编辑班级成功' : '添加班级成功')
          formModalVisible.value = false
          loadClassList()
        } else {
          message.error(response.message || (isEdit.value ? '编辑班级失败' : '添加班级失败'))
        }
      } catch (error) {
        if (error.errorFields) {
          // 表单验证错误
          return
        }
        console.error('提交表单失败:', error)
        if (error.response && error.response.data && error.response.data.message) {
          message.error(error.response.data.message)
        } else {
          message.error(isEdit.value ? '编辑班级失败，请稍后重试' : '添加班级失败，请稍后重试')
        }
      } finally {
        formSubmitting.value = false
      }
    }

    // 取消表单
    const handleCancel = () => {
      formModalVisible.value = false
      if (formRef.value) {
        formRef.value.resetFields()
      }
    }

    // 重置表单
    const resetForm = () => {
      formData.classNo = ''
      formData.className = ''
      formData.grade = ''
      formData.major = ''
      formData.teacher = ''
      if (formRef.value) {
        formRef.value.resetFields()
      }
    }

    // 初始化
    onMounted(() => {
      loadClassList()
    })

    return {
      loading,
      formModalVisible,
      formSubmitting,
      formRef,
      isEdit,
      searchForm,
      classList,
      pagination,
      formData,
      formTitle,
      columns,
      studentListModalVisible,
      studentListLoading,
      studentList,
      studentColumns,
      currentClassName,
      formRules,
      loadClassList,
      handleSearch,
      handleReset,
      handleTableChange,
      handleAdd,
      handleEdit,
      handleDelete,
      handleViewStudents,
      handleSubmit,
      handleCancel
    }
  }
}
</script>

<style scoped>
.class-management {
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
