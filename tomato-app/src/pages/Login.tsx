import { useState, useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Form, Input, Button, Typography, App } from 'antd'
import { UserOutlined, LockOutlined, ArrowRightOutlined } from '@ant-design/icons'
import { login, getSettings } from '@/api/auth'
import { useAuthStore } from '@/stores/authStore'
import { useSettingsStore } from '@/stores/settingsStore'
import type { LoginDTO } from '@/types'

const { Title, Text } = Typography

export default function Login() {
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()
  const setToken = useAuthStore((s) => s.setToken)
  const setUser = useAuthStore((s) => s.setUser)
  const setSettings = useSettingsStore((s) => s.setSettings)
  const { message } = App.useApp()

  useEffect(() => {
    if (sessionStorage.getItem('token_expired')) {
      sessionStorage.removeItem('token_expired')
      message.warning('登录已过期，请重新登录')
    }
  }, [])

  const handleLogin = async (values: LoginDTO) => {
    setLoading(true)
    try {
      const res = await login(values)
      const { data } = res.data
      if (data?.token) {
        setToken(data.token)
        setUser(data)
        // 登录后立即拉取该账号的设置，避免残留上一个账号的深色模式
        getSettings()
          .then((sRes) => {
            if (sRes.data.data) setSettings(sRes.data.data)
          })
          .catch(() => {})
        message.success('登录成功')
        navigate('/home', { replace: true })
      }
    } catch {
      message.error('用户名或密码错误')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex flex-col bg-white dark:bg-gray-900" style={{ paddingTop: 'env(safe-area-inset-top)' }}>
      {/* 顶部品牌区 */}
      <div className="flex-1 flex flex-col items-center justify-center px-8 pt-16 pb-8">
        <div className="w-20 h-20 rounded-3xl bg-gradient-to-br from-primary-400 to-primary-600 flex items-center justify-center mb-6 shadow-xl shadow-primary-500/25">
          <span className="text-4xl">🍅</span>
        </div>
        <Title level={2} className="!mb-2 !text-gray-900 dark:!text-white !font-bold">
          番茄时钟
        </Title>
        <Text className="text-gray-400 dark:text-gray-500 text-base">
          保持专注，成就高效
        </Text>
      </div>

      {/* 表单区 */}
      <div className="px-6 pb-6">
        <Form<LoginDTO> onFinish={handleLogin} size="large">
          <Form.Item name="username" rules={[{ required: true, message: '请输入用户名' }]}>
            <Input
              prefix={<UserOutlined className="text-gray-400" />}
              placeholder="用户名"
              maxLength={50}
              className="h-12 rounded-xl bg-gray-50 dark:bg-gray-800 border-gray-100 dark:border-gray-700"
            />
          </Form.Item>

          <Form.Item name="password" rules={[{ required: true, message: '请输入密码' }]}>
            <Input.Password
              prefix={<LockOutlined className="text-gray-400" />}
              placeholder="密码"
              maxLength={20}
              className="h-12 rounded-xl bg-gray-50 dark:bg-gray-800 border-gray-100 dark:border-gray-700"
            />
          </Form.Item>

          <Form.Item className="!mb-3">
            <Button
              type="primary"
              htmlType="submit"
              loading={loading}
              block
              className="h-12 text-base rounded-xl !font-medium"
              icon={<ArrowRightOutlined />}
              iconPosition="end"
              style={{
                background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                border: 'none',
                boxShadow: '0 6px 20px rgba(102, 126, 234, 0.35)',
              }}
            >
              登录
            </Button>
          </Form.Item>
        </Form>

        <div className="text-center pt-2">
          <Text className="text-gray-400 dark:text-gray-500 text-sm">
            还没有账号？{' '}
            <Link to="/register" className="text-primary-500 font-medium">
              立即注册
            </Link>
          </Text>
        </div>
      </div>
    </div>
  )
}
