import { useLayoutEffect, useRef, useState, useEffect, useCallback } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import { Layout as AntLayout } from 'antd'
import { UpOutlined } from '@ant-design/icons'
import BottomNav from './BottomNav'
import ChatFAB from './ChatFAB'

const { Content } = AntLayout

const ANIM_DURATION = 750
const TAB_ORDER = ['/home', '/report', '/todo', '/settings']
const SCROLL_THRESHOLD = 300

function getDirection(from: string, to: string): 'right' | 'left' | 'up' {
  if (from === to) return 'right'
  const fi = TAB_ORDER.indexOf(from)
  const ti = TAB_ORDER.indexOf(to)
  if (fi >= 0 && ti >= 0) return ti > fi ? 'right' : 'left'
  return 'up'
}

const enterCls = { right: 'page-enter-right', left: 'page-enter-left', up: 'page-enter-up' }

export default function Layout() {
  const location = useLocation()
  const prevPathRef = useRef(location.pathname)
  const [phase, setPhase] = useState<'idle' | 'hidden' | 'animate'>('idle')
  const [dir, setDir] = useState<'right' | 'left' | 'up'>('up')
  const rafRef = useRef<number>(0)
  const [showTop, setShowTop] = useState(false)

  // 监听滚动
  useEffect(() => {
    const onScroll = () => setShowTop(window.scrollY > SCROLL_THRESHOLD)
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  // 路由切换时回到顶部
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [location.pathname])

  const scrollToTop = useCallback(() => {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }, [])

  useLayoutEffect(() => {
    const old = prevPathRef.current
    const neo = location.pathname
    prevPathRef.current = neo

    if (old === neo) return

    const d = getDirection(old, neo)
    setDir(d)
    setPhase('hidden')

    cancelAnimationFrame(rafRef.current)
    rafRef.current = requestAnimationFrame(() => {
      rafRef.current = requestAnimationFrame(() => {
        setPhase('animate')
        setTimeout(() => setPhase('idle'), ANIM_DURATION)
      })
    })
  }, [location.pathname])

  const wrapperCls =
    phase === 'idle'
      ? 'w-full h-full'
      : phase === 'hidden'
        ? 'w-full h-full page-hidden'
        : `w-full h-full ${enterCls[dir]}`

  return (
    <AntLayout className="min-h-screen bg-gray-50 dark:bg-gray-900">
      <Content className="pb-16 relative overflow-hidden">
        <div className={wrapperCls}>
          <Outlet />
        </div>
      </Content>
      <BottomNav />

      {/* 回到顶部按钮 */}
      <button
        onClick={scrollToTop}
        className={`fixed right-4 bottom-20 z-50 w-10 h-10 rounded-full bg-white dark:bg-gray-700 shadow-lg border border-gray-200 dark:border-gray-600 flex items-center justify-center text-gray-500 dark:text-gray-300 hover:text-primary-500 hover:border-primary-300 transition-all duration-300 ${
          showTop ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-4 pointer-events-none'
        }`}
      >
        <UpOutlined className="text-sm" />
      </button>

      <ChatFAB />
    </AntLayout>
  )
}
