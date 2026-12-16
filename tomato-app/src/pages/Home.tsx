import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button, Card, Typography, Select, App, Modal, Input, Popconfirm } from 'antd'
import {
  PlayCircleOutlined,
  TagOutlined,
  ClockCircleOutlined,
  SettingOutlined,
  PlusOutlined,
  CloseCircleFilled,
  DeleteOutlined,
} from '@ant-design/icons'
import { getDurations } from '@/api/durations'
import { getTags, createTag, deleteTag } from '@/api/tags'
import { useTimerStore } from '@/stores/timerStore'
import { useAuthStore } from '@/stores/authStore'
import dayjs from 'dayjs'
import type { DurationVO, TagVO } from '@/types'

const { Title, Text } = Typography

const COLORS = [
  '#FF9800', '#2196F3', '#4CAF50', '#E91E63',
  '#9C27B0', '#FF5722', '#00BCD4', '#607D8B',
]

const QUICK_KEY = 'tomato_quick_durations'

function loadQuickDurations(): number[] {
  try {
    const raw = localStorage.getItem(QUICK_KEY)
    if (raw) {
      const arr = JSON.parse(raw)
      if (Array.isArray(arr) && arr.length === 2 && arr.every((v) => typeof v === 'number')) {
        return arr
      }
    }
  } catch { /* ignore */ }
  return [15, 25]
}

function saveQuickDurations(values: number[]) {
  localStorage.setItem(QUICK_KEY, JSON.stringify(values))
}

export default function Home() {
  const [durations, setDurations] = useState<DurationVO[]>([])
  const [tags, setTags] = useState<TagVO[]>([])
  const [loading, setLoading] = useState(true)
  const [quickDurations, setQuickDurations] = useState<number[]>(loadQuickDurations)
  const [durModalOpen, setDurModalOpen] = useState(false)
  const [tempDurs, setTempDurs] = useState<number[]>([])
  // 标签创建状态
  const [tagModalOpen, setTagModalOpen] = useState(false)
  const [tagName, setTagName] = useState('')
  const [tagColor, setTagColor] = useState('#FF9800')
  const [tagSaving, setTagSaving] = useState(false)
  const [deleteMode, setDeleteMode] = useState(false)

  const navigate = useNavigate()
  const { message, modal } = App.useApp()
  const user = useAuthStore((s) => s.user)
  const timerStore = useTimerStore()

  const fetchTags = async () => {
    try {
      const res = await getTags()
      setTags(res.data.data || [])
    } catch { /* ignore */ }
  }

  useEffect(() => {
    Promise.all([getDurations(), getTags()])
      .then(([durRes, tagRes]) => {
        setDurations(durRes.data.data || [])
        setTags(tagRes.data.data || [])
      })
      .catch(() => message.error('加载数据失败'))
      .finally(() => setLoading(false))
  }, [])

  const allDurationValues = [...new Set(durations.map((d) => d.duration))].sort((a, b) => a - b)
  const effectiveQuick = quickDurations.filter((v) => allDurationValues.includes(v)).slice(0, 2)

  // ── 时长快捷配置 ──
  const openDurModal = () => {
    setTempDurs([...quickDurations])
    setDurModalOpen(true)
  }
  const saveDurSelection = () => {
    const valid = tempDurs.filter((v) => allDurationValues.includes(v))
    const picked = valid.length >= 2 ? valid.slice(0, 2) : allDurationValues.slice(0, 2)
    setQuickDurations(picked)
    saveQuickDurations(picked)
    setDurModalOpen(false)
    message.success('快捷时长已更新')
  }
  const toggleTempDur = (val: number) => {
    if (tempDurs.includes(val)) {
      setTempDurs(tempDurs.filter((v) => v !== val))
    } else if (tempDurs.length < 2) {
      setTempDurs([...tempDurs, val])
    } else {
      message.warning('最多选择 2 个快捷时长')
    }
  }

  // ── 标签 CRUD ──
  const openTagModal = () => {
    if (tags.length >= 20) {
      message.warning('最多创建 20 个标签')
      return
    }
    setTagName('')
    setTagColor('#FF9800')
    setTagModalOpen(true)
  }
  const handleSaveTag = async () => {
    if (!tagName.trim()) { message.warning('请输入标签名称'); return }
    setTagSaving(true)
    try {
      await createTag({ name: tagName.trim(), color: tagColor })
      message.success('标签已创建')
      setTagModalOpen(false)
      fetchTags()
    } catch (err: any) {
      message.error(err?.response?.data?.message || '创建失败')
    } finally {
      setTagSaving(false)
    }
  }
  const handleDeleteTag = async (tag: TagVO) => {
    try {
      await deleteTag(tag.id)
      message.success('标签已删除')
      if (timerStore.tagId === tag.id) {
        timerStore.setTag(null, '')
      }
      fetchTags()
    } catch {
      message.error('删除失败')
    }
  }

  // ── 开始专注 ──
  const handleStart = () => {
    if (!timerStore.tagId) { message.warning('请选择一个专注标签'); return }
    if (!timerStore.duration) { message.warning('请设置专注时长'); return }
    timerStore.start()
    navigate('/focus')
  }

  return (
    <div className="px-4 pt-[calc(env(safe-area-inset-top)+2rem)] pb-6 max-w-lg mx-auto animate-fade-in">
      {/* 问候 */}
      <div className="mb-8">
        <Title level={4} className="!mb-1 !text-gray-500 dark:!text-gray-400 !font-normal">
          {dayjs().format('MM月DD日 dddd')}
        </Title>
        <Title level={3} className="!m-0 !text-gray-800 dark:!text-white">
          {user?.username ? `${user.username}，下午好` : '下午好'}
        </Title>
      </div>

      {/* 时长选择 */}
      <Card className="mb-6 shadow-sm rounded-2xl" loading={loading}>
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            <ClockCircleOutlined className="text-primary-500" />
            <Text strong>专注时长</Text>
          </div>
          <div
            onClick={openDurModal}
            role="button"
            tabIndex={0}
            onKeyDown={(e) => e.key === 'Enter' && openDurModal()}
            className="w-7 h-7 flex items-center justify-center rounded-full hover:text-primary-500 hover:bg-primary-50 dark:hover:bg-primary-900/20 text-gray-400 dark:text-gray-500 transition-colors cursor-pointer"
          >
            <SettingOutlined className="text-xs" />
          </div>
        </div>

        <div className="flex flex-wrap gap-3 mb-4">
          {effectiveQuick.map((val) => (
            <button
              key={val}
              onClick={() => timerStore.setDuration(val)}
              className={`px-5 py-2.5 rounded-xl text-sm font-medium transition-all active:scale-95 ${
                timerStore.duration === val
                  ? 'bg-primary-500 text-white shadow-lg shadow-primary-500/30'
                  : 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 hover:bg-gray-200 dark:hover:bg-gray-600'
              }`}
            >
              {val} 分钟
            </button>
          ))}
        </div>

        <div className="flex items-center gap-2">
          <Text type="secondary" className="text-xs">自定义时长：</Text>
          <Select
            value={timerStore.duration}
            onChange={(val) => timerStore.setDuration(val)}
            className="flex-1"
            placeholder="选择时长"
            options={allDurationValues.map((v) => ({ label: `${v} 分钟`, value: v }))}
          />
        </div>
      </Card>

      {/* 标签选择 */}
      <Card className="mb-8 shadow-sm rounded-2xl" loading={loading}>
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            <TagOutlined className="text-primary-500" />
            <Text strong>专注标签</Text>
          </div>
          <div className="flex items-center gap-1">
            {tags.length < 20 && (
              <div
                onClick={openTagModal}
                role="button"
                tabIndex={0}
                onKeyDown={(e) => e.key === 'Enter' && openTagModal()}
                className="w-7 h-7 flex items-center justify-center rounded-full hover:text-primary-500 hover:bg-primary-50 dark:hover:bg-primary-900/20 text-gray-400 dark:text-gray-500 transition-colors cursor-pointer"
              >
                <PlusOutlined className="text-xs" />
              </div>
            )}
            <div
              onClick={() => setDeleteMode(!deleteMode)}
              role="button"
              tabIndex={0}
              onKeyDown={(e) => e.key === 'Enter' && setDeleteMode(!deleteMode)}
              className={`w-7 h-7 flex items-center justify-center rounded-full transition-colors cursor-pointer ${
                deleteMode
                  ? 'text-red-500 bg-red-50 dark:bg-red-900/20'
                  : 'text-gray-400 dark:text-gray-500 hover:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20'
              }`}
            >
              <DeleteOutlined className="text-xs" />
            </div>
          </div>
        </div>
        <div className="flex flex-wrap gap-2">
          {tags.map((tag) => (
            <div
              key={tag.id}
              onClick={() => {
                if (deleteMode) return
                timerStore.setTag(tag.id, tag.name)
              }}
              className={`inline-flex items-center px-4 py-2 rounded-xl text-sm cursor-pointer transition-all active:scale-95 border-2 ${
                timerStore.tagId === tag.id && !deleteMode
                  ? 'border-transparent text-white shadow-md'
                  : 'border-gray-200 dark:border-gray-600 text-gray-600 dark:text-gray-400 hover:border-primary-300'
              }`}
              style={
                timerStore.tagId === tag.id && !deleteMode
                  ? { backgroundColor: tag.color, boxShadow: `0 4px 12px ${tag.color}40` }
                  : {}
              }
            >
              <span
                className="inline-block w-2.5 h-2.5 rounded-full mr-1.5"
                style={{ backgroundColor: tag.color }}
              />
              {tag.name}
              {/* 删除模式下的 × 按钮（仅自定义标签） */}
              {deleteMode && !tag.isDefault && (
                <Popconfirm
                  title="删除此标签？"
                  onConfirm={(e) => { e?.stopPropagation(); handleDeleteTag(tag) }}
                  onCancel={(e) => e?.stopPropagation()}
                  okText="删除"
                  cancelText="取消"
                  okButtonProps={{ danger: true, size: 'small' }}
                >
                  <span
                    onClick={(e) => e.stopPropagation()}
                    className="ml-1.5 -mr-1 w-4 h-4 inline-flex items-center justify-center rounded-full text-red-400 bg-red-100 dark:bg-red-900/30 text-[10px]"
                  >
                    <CloseCircleFilled />
                  </span>
                </Popconfirm>
              )}
            </div>
          ))}
        </div>
      </Card>

      {/* 开始按钮 */}
      <Button
        type="primary"
        size="large"
        block
        icon={<PlayCircleOutlined />}
        onClick={handleStart}
        className="h-14 text-lg rounded-2xl shadow-lg shadow-primary-500/30 font-medium"
        style={{ background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', border: 'none' }}
      >
        开始专注
      </Button>

      {/* 快捷时长设置弹窗 */}
      <Modal
        title="设置快捷时长"
        open={durModalOpen}
        onOk={saveDurSelection}
        onCancel={() => setDurModalOpen(false)}
        okText="保存"
        cancelText="取消"
        destroyOnHidden
      >
        <div className="py-4">
          <Text type="secondary" className="block mb-4 text-sm">
            选择 2 个常用时长，将显示在首页作为快捷按钮
          </Text>
          <div className="space-y-2">
            {allDurationValues.map((val) => (
              <label
                key={val}
                className="flex items-center gap-3 px-3 py-2.5 rounded-xl border border-gray-200 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-800 cursor-pointer transition-colors"
              >
                <input
                  type="checkbox"
                  checked={tempDurs.includes(val)}
                  onChange={() => toggleTempDur(val)}
                  className="w-4 h-4 accent-primary-500"
                />
                <span>{val} 分钟</span>
              </label>
            ))}
          </div>
        </div>
      </Modal>

      {/* 标签创建/编辑弹窗 */}
      <Modal
        title="新建标签"
        open={tagModalOpen}
        onOk={handleSaveTag}
        onCancel={() => setTagModalOpen(false)}
        confirmLoading={tagSaving}
        okText="保存"
        cancelText="取消"
        destroyOnHidden
      >
        <div className="py-4">
          <div className="mb-4">
            <Text type="secondary" className="block mb-2 text-xs">标签名称</Text>
            <Input
              value={tagName}
              onChange={(e) => setTagName(e.target.value)}
              placeholder="例如：学习、工作、冥想"
              maxLength={20}
            />
          </div>
          <div>
            <Text type="secondary" className="block mb-2 text-xs">选择颜色</Text>
            <div className="flex flex-wrap gap-2">
              {COLORS.map((color) => (
                <button
                  key={color}
                  onClick={() => setTagColor(color)}
                  className={`w-8 h-8 rounded-full border-2 transition-all ${
                    tagColor === color ? 'border-gray-800 dark:border-white scale-110' : 'border-transparent'
                  }`}
                  style={{ backgroundColor: color }}
                />
              ))}
            </div>
          </div>
        </div>
      </Modal>
    </div>
  )
}
