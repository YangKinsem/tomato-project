import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Form, Input, Button, Typography, App } from 'antd'
import { UserOutlined, LockOutlined, ArrowRightOutlined } from '@ant-design/icons'
import { register, getSettings } from '@/api/auth'
import { useAuthStore } from '@/stores/authStore'
import { useSettingsStore } from '@/stores/settingsStore'
import type { RegisterDTO } from '@/types'

const { Title, Text } = Typography

export default function Register() {
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()
  const setToken = useAuthStore((s) => s.setToken)
  const setUser = useAuthStore((s) => s.setUser)
  const setSettings = useSettingsStore((s) => s.setSettings)
  const { message } = App.useApp()

  const handleRegister = async (values: RegisterDTO) => {
    if (values.password.length < 6) {
      message.warning('密码长度至少6位')
      return
    }
    setLoading(true)
    try {
      const res = await register(values)
      const { data } = res.data
      if (data?.token) {
        setToken(data.token)
        setUser(data)
        // 注册后拉取默认设置，避免残留上一个账号的深色模式
        getSettings()
          .then((sRes) => {
            if (sRes.data.data) setSettings(sRes.data.data)
          })
          .catch(() => {})
        message.success('注册成功')
        navigate('/home', { replace: true })
      }
    } catch (err: any) {
      const msg = err?.response?.data?.message || '注册失败'
      message.error(msg)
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
          创建账号
        </Title>
        <Text className="text-gray-400 dark:text-gray-500 text-base">
          开始你的专注之旅
        </Text>
      </div>

      {/* 表单区 */}
      <div className="px-6 pb-6">
        <Form<RegisterDTO> onFinish={handleRegister} size="large">
          <Form.Item
            name="username"
            rules={[
              { required: true, message: '请输入用户名' },
              { min: 3, message: '用户名至少3个字符' },
            ]}
          >
            <Input
              prefix={<UserOutlined className="text-gray-400" />}
              placeholder="用户名（3-50字符）"
              maxLength={50}
              className="h-12 rounded-xl bg-gray-50 dark:bg-gray-800 border-gray-100 dark:border-gray-700"
            />
          </Form.Item>

          <Form.Item
            name="password"
            rules={[
              { required: true, message: '请输入密码' },
              { min: 6, message: '密码至少6个字符' },
            ]}
          >
            <Input.Password
              prefix={<LockOutlined className="text-gray-400" />}
              placeholder="密码（6-20字符）"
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
              注册
            </Button>
          </Form.Item>
        </Form>

        <div className="text-center pt-2">
          <Text className="text-gray-400 dark:text-gray-500 text-sm">
            已有账号？{' '}
            <Link to="/login" className="text-primary-500 font-medium">
              立即登录
            </Link>
          </Text>
        </div>
      </div>
    </div>
  )
}
