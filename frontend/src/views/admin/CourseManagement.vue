<template>
  <div class="course-management">
    <a-card>
      <template #title>
        <h2>课程管理</h2>
      </template>

      <div class="search-bar">
        <a-form layout="inline" :model="searchForm">
          <a-form-item label="课程编号">
            <a-input v-model:value="searchForm.courseNo" placeholder="请输入课程编号" allow-clear style="width: 150px" />
          </a-form-item>
          <a-form-item label="课程名称">
            <a-input v-model:value="searchForm.courseName" placeholder="请输入课程名称" allow-clear style="width: 150px" />
          </a-form-item>
          <a-form-item>
            <a-button type="primary" @click="handleSearch">
              <SearchOutlined /> 搜索
            </a-button>
            <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
          </a-form-item>
        </a-form>
      </div>

      <div class="action-bar">
        <a-button type="primary" @click="handleAdd">
          <PlusOutlined /> 添加课程
        </a-button>
      </div>

      <a-table
        :columns="columns"
        :data-source="courseList"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-popconfirm title="确定要删除这个课程吗？" @confirm="handleDelete(record.id)">
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:open="formModalVisible" :title="formTitle" :width="600" :confirm-loading="formSubmitting" @ok="handleSubmit" @cancel="handleCancel">
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="课程编号" name="courseNo" v-if="!isEdit">
          <a-input v-model:value="formData.courseNo" placeholder="请输入课程编号" />
        </a-form-item>
        <a-form-item label="课程名称" name="courseName">
          <a-input v-model:value="formData.courseName" placeholder="请输入课程名称" />
        </a-form-item>
        <a-form-item label="授课教师" name="teacher">
          <a-input v-model:value="formData.teacher" placeholder="请输入授课教师" />
        </a-form-item>
        <a-form-item label="学分" name="credit">
          <a-input-number v-model:value="formData.credit" :min="0.5" :step="0.5" :precision="1" style="width: 100%" />
        </a-form-item>
        <a-form-item label="学时" name="classHours">
          <a-input-number v-model:value="formData.classHours" :min="1" style="width: 100%" />
        </a-form-item>
        <a-form-item label="学期" name="semester">
          <a-input v-model:value="formData.semester" placeholder="如：2024-2025学年第一学期" />
        </a-form-item>
        <a-form-item label="课程描述" name="description">
          <a-textarea v-model:value="formData.description" :rows="4" placeholder="请输入课程描述" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { SearchOutlined, PlusOutlined } from '@ant-design/icons-vue'
import { getCourseList, addCourse, updateCourse, deleteCourse } from '@/api/course'

export default {
  name: 'CourseManagement',
  components: { SearchOutlined, PlusOutlined },
  setup() {
    const loading = ref(false)
    const formModalVisible = ref(false)
    const formSubmitting = ref(false)
    const formRef = ref(null)
    const isEdit = ref(false)
    const currentId = ref(null)

    const searchForm = reactive({ courseNo: '', courseName: '' })
    const courseList = ref([])
    const pagination = reactive({
      current: 1,
      pageSize: 10,
      total: 0,
      showTotal: (total) => `共 ${total} 条记录`
    })

    const formData = reactive({
      courseNo: '',
      courseName: '',
      teacher: '',
      credit: 3.0,
      classHours: 48,
      semester: '',
      description: ''
    })

    const columns = [
      { title: '课程编号', dataIndex: 'courseNo', key: 'courseNo' },
      { title: '课程名称', dataIndex: 'courseName', key: 'courseName' },
      { title: '授课教师', dataIndex: 'teacher', key: 'teacher' },
      { title: '学分', dataIndex: 'credit', key: 'credit' },
      { title: '学时', dataIndex: 'classHours', key: 'classHours' },
      { title: '学期', dataIndex: 'semester', key: 'semester' },
      { title: '操作', key: 'action', width: 150, fixed: 'right' }
    ]

    const formTitle = computed(() => isEdit.value ? '编辑课程' : '添加课程')
    const formRules = {
      courseNo: [{ required: true, message: '请输入课程编号' }],
      courseName: [{ required: true, message: '请输入课程名称' }],
      credit: [{ required: true, message: '请输入学分' }],
      classHours: [{ required: true, message: '请输入学时' }]
    }

    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getCourseList({
          pageNum: pagination.current,
          pageSize: pagination.pageSize,
          ...searchForm
        })
        if (res.code === 200) {
          courseList.value = res.data.records
          pagination.total = res.data.total
        }
      } catch (error) {
        message.error('获取课程列表失败')
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      pagination.current = 1
      fetchData()
    }

    const handleReset = () => {
      searchForm.courseNo = ''
      searchForm.courseName = ''
      handleSearch()
    }

    const handleTableChange = (pag) => {
      pagination.current = pag.current
      pagination.pageSize = pag.pageSize
      fetchData()
    }

    const handleAdd = () => {
      isEdit.value = false
      currentId.value = null
      Object.assign(formData, {
        courseNo: '',
        courseName: '',
        teacher: '',
        credit: 3.0,
        classHours: 48,
        semester: '',
        description: ''
      })
      formModalVisible.value = true
    }

    const handleEdit = (record) => {
      isEdit.value = true
      currentId.value = record.id
      Object.assign(formData, record)
      formModalVisible.value = true
    }

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        formSubmitting.value = true
        if (isEdit.value) {
          await updateCourse(currentId.value, formData)
          message.success('更新成功')
        } else {
          await addCourse(formData)
          message.success('添加成功')
        }
        formModalVisible.value = false
        fetchData()
      } catch (error) {
        if (error.errorFields) return
        message.error(error.message || '操作失败')
      } finally {
        formSubmitting.value = false
      }
    }

    const handleCancel = () => {
      formModalVisible.value = false
      formRef.value?.resetFields()
    }

    const handleDelete = async (id) => {
      try {
        await deleteCourse(id)
        message.success('删除成功')
        fetchData()
      } catch (error) {
        message.error('删除失败')
      }
    }

    onMounted(() => {
      fetchData()
    })

    return {
      loading,
      formModalVisible,
      formSubmitting,
      formRef,
      isEdit,
      searchForm,
      courseList,
      pagination,
      formData,
      columns,
      formTitle,
      formRules,
      handleSearch,
      handleReset,
      handleTableChange,
      handleAdd,
      handleEdit,
      handleSubmit,
      handleCancel,
      handleDelete
    }
  }
}
</script>

<style scoped>
.course-management {
  padding: 0;
}

.search-bar {
  margin-bottom: 16px;
}

.action-bar {
  margin-bottom: 16px;
}
</style>

