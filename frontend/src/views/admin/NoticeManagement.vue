<template>
  <div class="notice-management">
    <a-card>
      <template #title><h2>通知公告管理</h2></template>
      <div class="action-bar">
        <a-button type="primary" @click="handleAdd"><PlusOutlined /> 发布通知</a-button>
      </div>
      <a-table :columns="columns" :data-source="noticeList" :loading="loading" :pagination="pagination" row-key="id" @change="handleTableChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'type'">
            <a-tag :color="record.type === '紧急' ? 'red' : record.type === '重要' ? 'orange' : 'blue'">{{ record.type }}</a-tag>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'success' : 'default'">{{ record.status === 1 ? '已发布' : '草稿' }}</a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-button v-if="record.status !== 1" type="link" size="small" @click="handlePublish(record.id)">发布</a-button>
              <a-popconfirm title="确定要删除这个通知吗？" @confirm="handleDelete(record.id)">
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:open="formModalVisible" :title="formTitle" :width="700" :confirm-loading="formSubmitting" @ok="handleSubmit" @cancel="handleCancel">
      <a-form ref="formRef" :model="formData" :rules="formRules" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="通知标题" name="title">
          <a-input v-model:value="formData.title" placeholder="请输入通知标题" />
        </a-form-item>
        <a-form-item label="通知内容" name="content">
          <a-textarea v-model:value="formData.content" :rows="6" placeholder="请输入通知内容" />
        </a-form-item>
        <a-form-item label="通知类型" name="type">
          <a-select v-model:value="formData.type">
            <a-select-option value="普通">普通</a-select-option>
            <a-select-option value="重要">重要</a-select-option>
            <a-select-option value="紧急">紧急</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="目标类型" name="targetType">
          <a-select v-model:value="formData.targetType">
            <a-select-option value="全部">全部</a-select-option>
            <a-select-option value="学生">学生</a-select-option>
            <a-select-option value="管理员">管理员</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { getNoticeList, addNotice, updateNotice, deleteNotice, publishNotice } from '@/api/notice'

export default {
  name: 'NoticeManagement',
  components: { PlusOutlined },
  setup() {
    const loading = ref(false)
    const formModalVisible = ref(false)
    const formSubmitting = ref(false)
    const formRef = ref(null)
    const isEdit = ref(false)
    const currentId = ref(null)
    const noticeList = ref([])
    const pagination = reactive({ current: 1, pageSize: 10, total: 0, showTotal: (total) => `共 ${total} 条记录` })
    const formData = reactive({ title: '', content: '', type: '普通', targetType: '全部', publisher: 'admin' })
    const columns = [
      { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
      { title: '类型', dataIndex: 'type', key: 'type', width: 100 },
      { title: '目标', dataIndex: 'targetType', key: 'targetType', width: 100 },
      { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
      { title: '发布时间', dataIndex: 'publishTime', key: 'publishTime', width: 180 },
      { title: '操作', key: 'action', width: 200, fixed: 'right' }
    ]
    const formTitle = computed(() => isEdit.value ? '编辑通知' : '发布通知')
    const formRules = {
      title: [{ required: true, message: '请输入通知标题' }],
      content: [{ required: true, message: '请输入通知内容' }]
    }
    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getNoticeList({ pageNum: pagination.current, pageSize: pagination.pageSize })
        if (res.code === 200) {
          noticeList.value = res.data.records
          pagination.total = res.data.total
        }
      } catch (error) {
        message.error('获取通知列表失败')
      } finally {
        loading.value = false
      }
    }
    const handleTableChange = (pag) => { pagination.current = pag.current; pagination.pageSize = pag.pageSize; fetchData() }
    const handleAdd = () => {
      isEdit.value = false
      currentId.value = null
      Object.assign(formData, { title: '', content: '', type: '普通', targetType: '全部', publisher: 'admin' })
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
          await updateNotice(currentId.value, formData)
          message.success('更新成功')
        } else {
          await addNotice(formData)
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
        await deleteNotice(id)
        message.success('删除成功')
        fetchData()
      } catch (error) {
        message.error('删除失败')
      }
    }
    const handlePublish = async (id) => {
      try {
        await publishNotice(id)
        message.success('发布成功')
        fetchData()
      } catch (error) {
        message.error('发布失败')
      }
    }
    onMounted(() => { fetchData() })
    return { loading, formModalVisible, formSubmitting, formRef, isEdit, noticeList, pagination, formData, columns, formTitle, formRules, handleTableChange, handleAdd, handleEdit, handleSubmit, handleCancel, handleDelete, handlePublish }
  }
}
</script>

<style scoped>
.notice-management { padding: 0; }
.action-bar { margin-bottom: 16px; }
</style>

