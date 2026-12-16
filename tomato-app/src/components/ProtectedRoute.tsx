import { useEffect, useState } from 'react'
import { Navigate, Outlet } from 'react-router-dom'
import { Spin } from 'antd'
import { useAuthStore } from '@/stores/authStore'
import { getProfile } from '@/api/auth'

export default function ProtectedRoute() {
  const isLoggedIn = useAuthStore((s) => s.isLoggedIn)
  const user = useAuthStore((s) => s.user)
  const setUser = useAuthStore((s) => s.setUser)
  const [checking, setChecking] = useState(!user)

  useEffect(() => {
    if (isLoggedIn && !user) {
      getProfile()
        .then((res) => {
          setUser(res.data.data!)
        })
        .catch(() => {
          // 网络错误或 401（axios 拦截器已处理跳转）
        })
        .finally(() => setChecking(false))
    }
  }, [])

  if (!isLoggedIn) {
    return <Navigate to="/login" replace />
  }

  if (checking) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50 dark:bg-gray-900">
        <Spin size="large" />
      </div>
    )
  }

  return <Outlet />
}
