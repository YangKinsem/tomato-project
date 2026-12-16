import { useEffect, useState, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Card,
  Typography,
  Button,
  List,
  Tag,
  Modal,
  Form,
  Input,
  InputNumber,
  Select,
  DatePicker,
  TimePicker,
  Empty,
  Segmented,
  App,
  Checkbox,
  Space,
} from 'antd'
import {
  PlusOutlined,
  PlayCircleOutlined,
  EditOutlined,
  DeleteOutlined,
  InboxOutlined,
  CheckOutlined,
} from '@ant-design/icons'
import dayjs from 'dayjs'
import { getTasks, createTask, updateTask, deleteTask, archiveTask } from '@/api/tasks'
import { getTags } from '@/api/tags'
import { useTimerStore } from '@/stores/timerStore'
import type { TaskVO, TaskStatus, TaskCreateDTO, TaskUpdateDTO, TagVO } from '@/types'

const { Title, Text, Paragraph } = Typography

const statusLabels: Record<TaskStatus, string> = {
  pending: '待开始',
  in_progress: '进行中',
  completed: '已完成',
  archived: '已归档',
}

const statusColors: Record<TaskStatus, string> = {
  pending: 'default',
  in_progress: 'processing',
  completed: 'success',
  archived: 'warning',
}

const taskStatusFilters = [
  { label: '全部', value: '' },
  { label: '待开始', value: 'pending' },
  { label: '进行中', value: 'in_progress' },
  { label: '已完成', value: 'completed' },
  { label: '已归档', value: 'archived' },
]

export default function Todo() {
  const navigate = useNavigate()
  const { message, modal } = App.useApp()

  const [tasks, setTasks] = useState<TaskVO[]>([])
  const [tags, setTags] = useState<TagVO[]>([])
  const [loading, setLoading] = useState(true)
  const [statusFilter, setStatusFilter] = useState<string>('')
  const [modalOpen, setModalOpen] = useState(false)
  const [editingTask, setEditingTask] = useState<TaskVO | null>(null)
  const [saving, setSaving] = useState(false)
  const [form] = Form.useForm()

  const timer = useTimerStore()

  const fetchTasks = useCallback(async () => {
    setLoading(true)
    try {
      const params: Record<string, unknown> = { page: 1, limit: 50 }
      if (statusFilter) params.status = statusFilter
      const res = await getTasks(params as any)
      setTasks(res.data.data?.content || [])
    } catch {
      message.error('加载事项失败')
    } finally {
      setLoading(false)
    }
  }, [statusFilter])

  const fetchTags = async () => {
    try {
      const res = await getTags()
      setTags(res.data.data || [])
    } catch {
      // ignore
    }
  }

  useEffect(() => {
    fetchTasks()
    fetchTags()
  }, [fetchTasks])

  // AI 助手完成写操作后自动刷新列表
  useEffect(() => {
    const handler = () => fetchTasks()
    window.addEventListener('tomato:data-changed', handler)
    return () => window.removeEventListener('tomato:data-changed', handler)
  }, [fetchTasks])

  const openCreate = () => {
    setEditingTask(null)
    form.resetFields()
    form.setFieldsValue({ targetDuration: 25 })
    setModalOpen(true)
  }

  const openEdit = (task: TaskVO) => {
    setEditingTask(task)
    form.setFieldsValue({
      title: task.title,
      description: task.description,
      tagId: task.tagId,
      targetDuration: task.targetDuration,
      completedDuration: task.completedDuration,
      dueDate: task.dueDate ? dayjs(task.dueDate) : null,
      reminderDate: task.reminderTime ? dayjs(task.reminderTime) : null,
      reminderTime: task.reminderTime ? dayjs(task.reminderTime) : null,
      status: task.status,
    })
    setModalOpen(true)
  }

  const handleSave = async () => {
    try {
      const values = await form.validateFields()
      setSaving(true)

      const payload: any = { ...values }
      if (payload.dueDate) payload.dueDate = payload.dueDate.format('YYYY-MM-DD')

      const reminderDate = payload.reminderDate
      const reminderTime = payload.reminderTime
      if (reminderDate && reminderTime) {
        payload.reminderTime = reminderDate
          .hour(reminderTime.hour())
          .minute(reminderTime.minute())
          .second(0)
          .toISOString()
      } else {
        payload.reminderTime = null
      }
      delete payload.reminderDate

      if (editingTask) {
        await updateTask(editingTask.id, payload)
        message.success('更新成功')
      } else {
        await createTask(payload as TaskCreateDTO)
        message.success('创建成功')
      }

      setModalOpen(false)
      fetchTasks()
    } catch (err: any) {
      if (err?.errorFields) return // 表单验证错误
      message.error(editingTask ? '更新失败' : '创建失败')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = (task: TaskVO) => {
    modal.confirm({
      title: '删除事项',
      content: `确定要删除"${task.title}"吗？`,
      okText: '删除',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await deleteTask(task.id)
          message.success('已删除')
          fetchTasks()
        } catch {
          message.error('删除失败')
        }
      },
    })
  }

  const handleArchive = (task: TaskVO) => {
    modal.confirm({
      title: '归档事项',
      content: `确定要归档"${task.title}"吗？`,
      okText: '归档',
      cancelText: '取消',
      onOk: async () => {
        try {
          await archiveTask(task.id)
          message.success('已归档')
          fetchTasks()
        } catch {
          message.error('归档失败')
        }
      },
    })
  }

  const handleComplete = async (task: TaskVO) => {
    try {
      await updateTask(task.id, { status: 'completed' })
      message.success('已完成')
      fetchTasks()
    } catch {
      message.error('操作失败')
    }
  }

  const handleStartFocus = (task: TaskVO) => {
    timer.setDuration(task.targetDuration)
    timer.setTag(task.tagId, task.tagName)
    timer.setTaskId(task.id)
    timer.start()
    navigate('/focus')
  }

  const getTagColor = (tagId: number) => {
    return tags.find((t) => t.id === tagId)?.color || '#4c6ef5'
  }

  const getTagName = (tagId: number) => {
    return tags.find((t) => t.id === tagId)?.name || '未分类'
  }

  return (
    <div className="px-4 py-6 max-w-lg mx-auto pb-20">
      <div className="flex items-center justify-between mb-4">
        <Title level={4} className="!m-0 !text-gray-800 dark:!text-white">
          专注事项
        </Title>
        <Button
          type="primary"
          shape="circle"
          icon={<PlusOutlined />}
          onClick={openCreate}
          className="shadow-lg shadow-primary-500/30"
        />
      </div>

      <div className="overflow-x-auto mb-4 -mx-1 px-1 hide-scrollbar">
        <Segmented
          value={statusFilter}
          onChange={(val) => setStatusFilter(val as string)}
          options={taskStatusFilters}
        />
      </div>

      {loading ? (
        <div className="text-center py-12 text-gray-400">加载中...</div>
      ) : tasks.length === 0 ? (
        <Empty description="暂无事项，点击右上角 + 创建一个" />
      ) : (
        <div className="space-y-3">
          {tasks.map((task) => (
            <Card
              key={task.id}
              size="small"
              className={`rounded-xl shadow-sm transition-all ${
                task.status === 'completed' ? 'opacity-60' : ''
              }`}
              styles={{ body: { padding: '12px 16px' } }}
            >
              <div className="flex items-start justify-between gap-3">
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    <Tag
                      color={getTagColor(task.tagId)}
                      className="!m-0 text-xs"
                    >
                      {task.tagName || getTagName(task.tagId)}
                    </Tag>
                    <Tag
                      color={statusColors[task.status]}
                      className="!m-0 text-xs"
                    >
                      {statusLabels[task.status]}
                    </Tag>
                  </div>
                  <Text
                    strong
                    className={`block truncate ${
                      task.status === 'completed' ? 'line-through text-gray-400' : ''
                    }`}
                  >
                    {task.title}
                  </Text>
                  {task.description && (
                    <Paragraph
                      type="secondary"
                      className="!mb-0 text-xs mt-1"
                      ellipsis={{ rows: 1 }}
                    >
                      {task.description}
                    </Paragraph>
                  )}
                  <div className="flex items-center gap-2 mt-1.5">
                    <Text type="secondary" className="text-xs whitespace-nowrap">
                      {task.completedDuration}/{task.targetDuration} 分钟
                    </Text>
                    {task.dueDate && (
                      <Text type="secondary" className="text-xs whitespace-nowrap">
                        截止 {task.dueDate}
                      </Text>
                    )}
                  </div>
                </div>

                {/* 操作按钮 */}
                <div className="flex items-center gap-1 shrink-0">
                  {task.status !== 'completed' && task.status !== 'archived' && (
                    <>
                      <Button
                        type="text"
                        size="small"
                        icon={<CheckOutlined />}
                        onClick={() => handleComplete(task)}
                        className="text-green-500 !p-0 !w-7 !h-7 !min-w-0"
                      />
                      <Button
                        type="text"
                        size="small"
                        icon={<PlayCircleOutlined />}
                        onClick={() => handleStartFocus(task)}
                        className="text-primary-500 !p-0 !w-7 !h-7 !min-w-0"
                      />
                    </>
                  )}
                  {task.status !== 'archived' && (
                    <>
                      <Button
                        type="text"
                        size="small"
                        icon={<EditOutlined />}
                        onClick={() => openEdit(task)}
                        className="text-gray-400 !p-0 !w-7 !h-7 !min-w-0"
                      />
                      {task.status !== 'completed' && (
                        <Button
                          type="text"
                          size="small"
                          icon={<InboxOutlined />}
                          onClick={() => handleArchive(task)}
                          className="text-gray-400 !p-0 !w-7 !h-7 !min-w-0"
                        />
                      )}
                      <Button
                        type="text"
                        size="small"
                        icon={<DeleteOutlined />}
                        onClick={() => handleDelete(task)}
                        className="text-red-400 !p-0 !w-7 !h-7 !min-w-0"
                      />
                    </>
                  )}
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      {/* 添加/编辑弹窗 */}
      <Modal
        title={editingTask ? '编辑事项' : '新建事项'}
        open={modalOpen}
        onOk={handleSave}
        onCancel={() => setModalOpen(false)}
        confirmLoading={saving}
        okText="保存"
        cancelText="取消"
        destroyOnHidden
      >
        <Form form={form} layout="vertical" className="mt-4">
          <Form.Item
            name="title"
            label="标题"
            rules={[{ required: true, message: '请输入事项标题' }]}
          >
            <Input placeholder="例如：完成项目报告" maxLength={100} />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <Input.TextArea placeholder="简要描述（可选）" rows={2} maxLength={500} />
          </Form.Item>
          <Form.Item
            name="tagId"
            label="标签"
            rules={[{ required: true, message: '请选择标签' }]}
          >
            <Select
              placeholder="选择标签"
              options={tags.map((t) => ({
                label: t.name,
                value: t.id,
              }))}
            />
          </Form.Item>
          <Form.Item
            name="targetDuration"
            label="目标时长（分钟）"
            rules={[{ required: true, message: '请设置目标时长' }]}
          >
            <InputNumber min={5} max={480} className="w-full" />
          </Form.Item>
          {editingTask && (
            <Form.Item name="completedDuration" label="已完成时长（分钟）">
              <InputNumber min={0} className="w-full" />
            </Form.Item>
          )}
          <Form.Item name="dueDate" label="截止日期">
            <DatePicker className="w-full" />
          </Form.Item>
          <Form.Item label="提醒时间">
            <div className="flex gap-2">
              <Form.Item
                name="reminderDate"
                noStyle
                rules={[
                  {
                    validator: () => {
                      const d = form.getFieldValue('reminderDate')
                      const t = form.getFieldValue('reminderTime')
                      if ((d && !t) || (!d && t)) {
                        return Promise.reject(new Error('请同时选择日期和时间'))
                      }
                      return Promise.resolve()
                    },
                  },
                ]}
              >
                <DatePicker placeholder="日期" className="flex-1" />
              </Form.Item>
              <Form.Item name="reminderTime" noStyle>
                <TimePicker placeholder="时间" format="HH:mm" className="w-28" />
              </Form.Item>
            </div>
          </Form.Item>
          {editingTask && (
            <Form.Item name="status" label="状态">
              <Select
                options={[
                  { label: '待开始', value: 'pending' },
                  { label: '进行中', value: 'in_progress' },
                  { label: '已完成', value: 'completed' },
                ]}
              />
            </Form.Item>
          )}
        </Form>
      </Modal>
    </div>
  )
}
