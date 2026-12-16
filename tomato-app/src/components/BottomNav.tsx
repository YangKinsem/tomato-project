import { useLocation, useNavigate } from 'react-router-dom'
import {
  HomeOutlined,
  BarChartOutlined,
  CheckSquareOutlined,
  SettingOutlined,
} from '@ant-design/icons'

const tabs = [
  { key: '/home', icon: <HomeOutlined />, label: '首页' },
  { key: '/report', icon: <BarChartOutlined />, label: '统计' },
  { key: '/todo', icon: <CheckSquareOutlined />, label: '事项' },
  { key: '/settings', icon: <SettingOutlined />, label: '设置' },
]

export default function BottomNav() {
  const location = useLocation()
  const navigate = useNavigate()

  return (
    <nav className="fixed bottom-0 left-0 right-0 z-50 bg-white dark:bg-gray-800 border-t border-gray-200 dark:border-gray-700 safe-area-bottom">
      <div className="flex items-center justify-around h-14 max-w-lg mx-auto">
        {tabs.map((tab) => {
          const active = location.pathname === tab.key
          return (
            <button
              key={tab.key}
              onClick={() => navigate(tab.key)}
              className={`flex flex-col items-center justify-center flex-1 h-full transition-colors ${
                active
                  ? 'text-primary-600 dark:text-primary-400'
                  : 'text-gray-400 dark:text-gray-500'
              }`}
            >
              <span className="text-xl">{tab.icon}</span>
              <span className="text-xs mt-0.5">{tab.label}</span>
            </button>
          )
        })}
      </div>
    </nav>
  )
}
