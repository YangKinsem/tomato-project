import { useEffect, useState } from 'react'
import {
  Card,
  Typography,
  Switch,
  Button,
  Modal,
  Form,
  Input,
  App,
  Avatar,
} from 'antd'
import {
  UserOutlined,
  LogoutOutlined,
  BellOutlined,
  SunOutlined,
  MoonOutlined,
  CloudServerOutlined,
  SaveOutlined,
} from '@ant-design/icons'
import { Capacitor } from '@capacitor/core'
import { useNavigate } from 'react-router-dom'
import { useAuthStore } from '@/stores/authStore'
import { useSettingsStore } from '@/stores/settingsStore'
import { updateProfile, getSettings, updateSettings } from '@/api/auth'
import { useTimerStore } from '@/stores/timerStore'
import type { UserUpdateDTO } from '@/types'

const { Title, Text } = Typography

export default function Settings() {
  const navigate = useNavigate()
  const { message, modal } = App.useApp()

  const authStore = useAuthStore()
  const settingsStore = useSettingsStore()
  const timer = useTimerStore()

  const [profileOpen, setProfileOpen] = useState(false)
  const [loading, setLoading] = useState(false)
  const [form] = Form.useForm()
  const [serverUrl, setServerUrl] = useState(
    localStorage.getItem('tomato_server_url') || ''
  )

  const isNative = Capacitor.isNativePlatform()

  const user = authStore.user
  const settings = settingsStore.settings

  // 加载设置
  useEffect(() => {
    const load = async () => {
      try {
        const res = await getSettings()
        if (res.data.data) {
          settingsStore.setSettings(res.data.data)
        }
      } catch {
        // use defaults
      }
    }
    if (authStore.isLoggedIn) load()
  }, [])

  const handleDarkMode = (checked: boolean) => {
    settingsStore.setSettings({ ...settings, darkMode: checked })
    updateSettings({ darkMode: checked }).catch(() => {})
  }

  const handleSound = (checked: boolean) => {
    settingsStore.setSettings({ ...settings, sound: checked })
    updateSettings({ sound: checked }).catch(() => {})
  }

  const openProfile = () => {
    form.setFieldsValue({
      username: user?.username || '',
      avatar: user?.avatar || '',
    })
    setProfileOpen(true)
  }

  const saveProfile = async () => {
    try {
      const values = await form.validateFields()
      setLoading(true)
      const res = await updateProfile(values as UserUpdateDTO)
      authStore.setUser(res.data.data!)
      message.success('个人资料已更新')
      setProfileOpen(false)
    } catch (err: any) {
      if (err?.errorFields) return
      message.error('更新失败')
    } finally {
      setLoading(false)
    }
  }

  const handleLogout = () => {
    modal.confirm({
      title: '退出登录',
      content: '确定要退出登录吗？',
      okText: '退出',
      cancelText: '取消',
      okButtonProps: { danger: true },
      onOk: () => {
        authStore.logout()
        timer.reset()
        navigate('/login', { replace: true })
      },
    })
  }

  const handleSaveServerUrl = () => {
    if (serverUrl) {
      localStorage.setItem('tomato_server_url', serverUrl)
      message.success('服务器地址已保存，请重启应用生效')
    } else {
      localStorage.removeItem('tomato_server_url')
      message.success('已恢复默认地址')
    }
  }

  const cardCls = 'rounded-2xl mb-4 shadow-sm dark:bg-gray-800 dark:border-gray-700 dark:text-white'

  return (
    <div className="px-4 py-6 max-w-lg mx-auto pb-20">
      <Title level={4} className="!mb-6 !text-gray-800 dark:!text-white">
        设置
      </Title>

      {/* 个人资料 */}
      <Card className={`${cardCls} cursor-pointer`} onClick={openProfile}>
        <div className="flex items-center gap-3">
          <Avatar
            size={48}
            src={user?.avatar}
            icon={!user?.avatar && <UserOutlined />}
            className="bg-primary-100 dark:bg-primary-900"
          />
          <div className="flex-1">
            <Text strong className="block dark:text-gray-200">
              {user?.username || '未设置'}
            </Text>
            <Text type="secondary" className="text-xs">
              点击编辑个人资料
            </Text>
          </div>
        </div>
      </Card>

      {/* 外观设置 */}
      <Card title={<span className="dark:text-gray-200">外观</span>} size="small" className={cardCls}>
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              {settings.darkMode ? <MoonOutlined /> : <SunOutlined />}
              <Text className="dark:text-gray-300">深色模式</Text>
            </div>
            <Switch checked={settings.darkMode} onChange={handleDarkMode} />
          </div>
        </div>
      </Card>

      {/* 偏好 */}
      <Card title={<span className="dark:text-gray-200">偏好</span>} size="small" className={cardCls}>
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <BellOutlined />
              <Text className="dark:text-gray-300">提示音</Text>
            </div>
            <Switch checked={settings.sound} onChange={handleSound} />
          </div>
        </div>
      </Card>

      {/* 服务器地址（仅原生 App 显示） */}
      {isNative && (
        <Card title={<><CloudServerOutlined className="mr-2" />后端服务器</>} size="small" className={cardCls}>
          <div className="space-y-3">
            <Text type="secondary" className="text-xs">
              设置后端 API 服务器地址，需确保手机与服务器在同一网络。
            </Text>
            <Input
              value={serverUrl}
              onChange={(e) => setServerUrl(e.target.value)}
              placeholder="http://192.168.1.100:8088/v1"
            />
            <Button
              type="primary"
              size="small"
              icon={<SaveOutlined />}
              onClick={handleSaveServerUrl}
              block
            >
              保存地址
            </Button>
          </div>
        </Card>
      )}

      {/* 退出登录 */}
      <Button
        block
        danger
        icon={<LogoutOutlined />}
        onClick={handleLogout}
        className="h-11 rounded-xl mt-4"
      >
        退出登录
      </Button>

      {/* 编辑资料弹窗 */}
      <Modal
        title="编辑个人资料"
        open={profileOpen}
        onOk={saveProfile}
        onCancel={() => setProfileOpen(false)}
        confirmLoading={loading}
        okText="保存"
        cancelText="取消"
        destroyOnHidden
      >
        <Form form={form} layout="vertical" className="mt-4">
          <Form.Item
            name="username"
            label="用户名"
            rules={[
              { required: true, message: '请输入用户名' },
              { min: 3, message: '至少3个字符' },
            ]}
          >
            <Input placeholder="用户名" maxLength={50} />
          </Form.Item>
          <Form.Item name="avatar" label="头像 URL">
            <Input placeholder="https://example.com/avatar.png" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
