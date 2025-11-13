<template>
  <div class="grade-management">
    <a-card>
      <template #title><h2>成绩管理</h2></template>
      <div class="search-bar">
        <a-form layout="inline" :model="searchForm">
          <a-form-item label="学生ID">
            <a-input-number v-model:value="searchForm.studentId" placeholder="学生ID" allow-clear style="width: 150px" />
          </a-form-item>
          <a-form-item label="课程ID">
            <a-input-number v-model:value="searchForm.courseId" placeholder="课程ID" allow-clear style="width: 150px" />
          </a-form-item>
          <a-form-item>
            <a-button type="primary" @click="handleSearch"><SearchOutlined /> 搜索</a-button>
            <a-button style="margin-left: 8px" @click="handleReset">重置</a-button>
          </a-form-item>
        </a-form>
      </div>
      <div class="action-bar">
        <a-button type="primary" @click="handleAdd"><PlusOutlined /> 添加成绩</a-button>
      </div>
      <a-table :columns="columns" :data-source="gradeList" :loading="loading" :pagination="pagination" row-key="id" @change="handleTableChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-popconfirm title="确定要删除这个成绩吗？" @confirm="handleDelete(record.id)">
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:open="formModalVisible" :title="formTitle" :width="600" :confirm-loading="formSubmitting" @ok="handleSubmit" @cancel="handleCancel">
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="学生ID" name="studentId">
          <a-input-number v-model:value="formData.studentId" :min="1" style="width: 100%" />
        </a-form-item>
        <a-form-item label="课程ID" name="courseId">
          <a-input-number v-model:value="formData.courseId" :min="1" style="width: 100%" />
        </a-form-item>
        <a-form-item label="成绩" name="score">
          <a-input-number v-model:value="formData.score" :min="0" :max="100" :precision="2" style="width: 100%" />
        </a-form-item>
        <a-form-item label="考试类型" name="examType">
          <a-select v-model:value="formData.examType" placeholder="请选择考试类型">
            <a-select-option value="平时">平时</a-select-option>
            <a-select-option value="期中">期中</a-select-option>
            <a-select-option value="期末">期末</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="考试日期" name="examDate">
          <a-date-picker v-model:value="formData.examDate" style="width: 100%" />
        </a-form-item>
        <a-form-item label="备注" name="remark">
          <a-textarea v-model:value="formData.remark" :rows="3" placeholder="请输入备注" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { SearchOutlined, PlusOutlined } from '@ant-design/icons-vue'
import { getGradeList, addGrade, updateGrade, deleteGrade } from '@/api/grade'

export default {
  name: 'GradeManagement',
  components: { SearchOutlined, PlusOutlined },
  setup() {
    const loading = ref(false)
    const formModalVisible = ref(false)
    const formSubmitting = ref(false)
    const formRef = ref(null)
    const isEdit = ref(false)
    const currentId = ref(null)
    const searchForm = reactive({ studentId: null, courseId: null })
    const gradeList = ref([])
    const pagination = reactive({ current: 1, pageSize: 10, total: 0, showTotal: (total) => `共 ${total} 条记录` })
    const formData = reactive({ studentId: null, courseId: null, score: null, examType: '期末', examDate: null, remark: '' })
    const columns = [
      { title: '学生ID', dataIndex: 'studentId', key: 'studentId' },
      { title: '课程ID', dataIndex: 'courseId', key: 'courseId' },
      { title: '成绩', dataIndex: 'score', key: 'score' },
      { title: '考试类型', dataIndex: 'examType', key: 'examType' },
      { title: '考试日期', dataIndex: 'examDate', key: 'examDate' },
      { title: '操作', key: 'action', width: 150, fixed: 'right' }
    ]
    const formTitle = computed(() => isEdit.value ? '编辑成绩' : '添加成绩')
    const formRules = {
      studentId: [{ required: true, message: '请输入学生ID' }],
      courseId: [{ required: true, message: '请输入课程ID' }]
    }
    const fetchData = async () => {
      loading.value = true
      try {
        const params = { pageNum: pagination.current, pageSize: pagination.pageSize }
        if (searchForm.studentId) params.studentId = searchForm.studentId
        if (searchForm.courseId) params.courseId = searchForm.courseId
        const res = await getGradeList(params)
        if (res.code === 200) {
          gradeList.value = res.data.records
          pagination.total = res.data.total
        }
      } catch (error) {
        message.error('获取成绩列表失败')
      } finally {
        loading.value = false
      }
    }
    const handleSearch = () => { pagination.current = 1; fetchData() }
    const handleReset = () => { searchForm.studentId = null; searchForm.courseId = null; handleSearch() }
    const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchData() }
    const handleAdd = () => {
      isEdit.value = false
      currentId.value = null
      Object.assign(formData, { studentId: null, courseId: null, score: null, examType: '期末', examDate: null, remark: '' })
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
        const submitData = { ...formData }
        if (isEdit.value) {
          await updateGrade(currentId.value, submitData)
          message.success('更新成功')
        } else {
          await addGrade(submitData)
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
    const handleCancel = () => { formModalVisible.value = false; formRef.value?.resetFields() }
    const handleDelete = async (id) => {
      try {
        await deleteGrade(id)
        message.success('删除成功')
        fetchData()
      } catch (error) {
        message.error('删除失败')
      }
    }
    onMounted(() => { fetchData() })
    return { loading, formModalVisible, formSubmitting, formRef, isEdit, searchForm, gradeList, pagination, formData, columns, formTitle, formRules, handleSearch, handleReset, handleTableChange, handleAdd, handleEdit, handleSubmit, handleCancel, handleDelete }
  }
}
</script>

<style scoped>
.grade-management { padding: 0; }
.search-bar { margin-bottom: 16px; }
.action-bar { margin-bottom: 16px; }
</style>

