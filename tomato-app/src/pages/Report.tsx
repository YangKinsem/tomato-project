import { useEffect, useState } from 'react'
import { Card, Typography, Statistic, Spin, Segmented, Empty, Button } from 'antd'
import {
  ClockCircleOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  BarChartOutlined,
} from '@ant-design/icons'
import dayjs from 'dayjs'
import { getStats, getRecords } from '@/api/records'
import { getTags } from '@/api/tags'
import { getTasks } from '@/api/tasks'
import type { StatsVO, StatsType, RecordVO } from '@/types'

const { Title, Text } = Typography

const TIME_LABELS: Record<StatsType, string> = {
  daily: '今日',
  weekly: '本周',
  monthly: '本月',
}

export default function Report() {
  const [statsType, setStatsType] = useState<StatsType>('daily')
  const [stats, setStats] = useState<StatsVO | null>(null)
  const [records, setRecords] = useState<RecordVO[]>([])
  const [loading, setLoading] = useState(true)
  const [loadingMore, setLoadingMore] = useState(false)
  const [totalElements, setTotalElements] = useState(0)
  const [page, setPage] = useState(1)
  const [tagMap, setTagMap] = useState<Record<number, string>>({})
  const [taskMap, setTaskMap] = useState<Record<number, string>>({})

  const timeLabel = TIME_LABELS[statsType]

  // 根据统计类型计算日期范围
  const getDateRange = (type: StatsType) => {
    const today = dayjs()
    if (type === 'daily') {
      const d = today.format('YYYY-MM-DD')
      return { startDate: d, endDate: d }
    } else if (type === 'weekly') {
      return { startDate: today.subtract(6, 'day').format('YYYY-MM-DD'), endDate: today.format('YYYY-MM-DD') }
    }
    return { startDate: today.subtract(29, 'day').format('YYYY-MM-DD'), endDate: today.format('YYYY-MM-DD') }
  }

  const fetchStats = async (type: StatsType) => {
    setLoading(true)
    try {
      const { startDate, endDate } = getDateRange(type)

      const [statsRes, recordsRes, tagsRes, tasksRes] = await Promise.all([
        getStats({ type, startDate, endDate }),
        getRecords({ startDate, endDate, page: 1, limit: 20 }),
        getTags(undefined, true),
        getTasks(),
      ])

      setStats(statsRes.data.data || null)
      setRecords(recordsRes.data.data?.content || [])
      setTotalElements(recordsRes.data.data?.totalElements || 0)
      setPage(1)

      // 从 getTags 接口获取标签名（含已删除标签）
      const tm: Record<number, string> = {}
      ;(tagsRes.data.data || []).forEach((t) => (tm[t.id] = t.name))
      // 再从 stats.tagDistribution 补充（双重保障，确保已删除标签也能匹配）
      const statsData = statsRes.data.data
      if (statsData?.tagDistribution) {
        statsData.tagDistribution.forEach((d) => {
          if (d.tagId != null && d.tagName && !tm[d.tagId]) {
            tm[d.tagId] = d.tagName
          }
        })
      }
      setTagMap(tm)

      const taskm: Record<number, string> = {}
      ;(tasksRes.data.data?.content || []).forEach((t) => (taskm[t.id] = t.title))
      setTaskMap(taskm)
    } catch {
      // ignore
    } finally {
      setLoading(false)
    }
  }

  // 加载更多记录（仅追加最近记录列表，不重新拉取统计）
  const loadMore = async () => {
    const next = page + 1
    setLoadingMore(true)
    try {
      const { startDate, endDate } = getDateRange(statsType)
      const res = await getRecords({ startDate, endDate, page: next, limit: 20 })
      setRecords((prev) => [...prev, ...(res.data.data?.content || [])])
      setPage(next)
    } catch {
      // ignore
    } finally {
      setLoadingMore(false)
    }
  }

  useEffect(() => {
    fetchStats(statsType)
  }, [statsType])

  return (
    <div className="px-4 py-6 max-w-lg mx-auto pb-20">
      <Title level={4} className="!mb-4 !text-gray-800 dark:!text-white">
        专注统计
      </Title>

      <Segmented
        value={statsType}
        onChange={(val) => {
          setStatsType(val as StatsType)
          setPage(1)
        }}
        block
        className="mb-6"
        options={[
          { label: '今日', value: 'daily' },
          { label: '周度', value: 'weekly' },
          { label: '月度', value: 'monthly' },
        ]}
      />

      {loading ? (
        <div className="text-center py-12">
          <Spin size="large" />
        </div>
      ) : (
        <>
          {/* 概览卡片 */}
          {stats && (
            <div className="grid grid-cols-2 gap-3 mb-6">
              <Card size="small" className="rounded-xl text-center dark:bg-gray-800 dark:border-gray-700">
                <Statistic
                  title={`${timeLabel}时长`}
                  value={stats.totalDuration}
                  suffix="分钟"
                  prefix={<ClockCircleOutlined className="text-primary-500" />}
                />
              </Card>
              <Card size="small" className="rounded-xl text-center dark:bg-gray-800 dark:border-gray-700">
                <Statistic
                  title={`${timeLabel}次数`}
                  value={stats.totalCount}
                  suffix="次"
                  prefix={<BarChartOutlined className="text-green-500" />}
                />
              </Card>
              <Card size="small" className="rounded-xl text-center dark:bg-gray-800 dark:border-gray-700">
                <Statistic
                  title="完成"
                  value={stats.completedCount}
                  prefix={<CheckCircleOutlined className="text-green-500" />}
                />
              </Card>
              <Card size="small" className="rounded-xl text-center dark:bg-gray-800 dark:border-gray-700">
                <Statistic
                  title="中断"
                  value={stats.interruptedCount}
                  prefix={<CloseCircleOutlined className="text-red-400" />}
                />
              </Card>
            </div>
          )}

          {/* 标签分布 */}
          {stats && stats.tagDistribution.length > 0 && (
            <Card title="标签分布" size="small" className="rounded-xl mb-6 dark:bg-gray-800 dark:border-gray-700">
              <div className="space-y-2">
                {stats.tagDistribution.map((item) => (
                  <div key={item.tagId} className="flex items-center justify-between">
                    <Text className="dark:text-gray-200">{item.tagName || '未知'}</Text>
                    <Text type="secondary">
                      {item.duration}分钟 / {item.count}次
                    </Text>
                  </div>
                ))}
              </div>
            </Card>
          )}

          {/* 每日分布 - 仅在周度/月度显示 */}
          {stats && stats.dailyData.length > 0 && statsType !== 'daily' && (
            <Card title="每日分布" size="small" className="rounded-xl mb-6 dark:bg-gray-800 dark:border-gray-700">
              <div className="space-y-2">
                {stats.dailyData.map((item) => (
                  <div key={item.date} className="flex items-center justify-between">
                    <Text className="dark:text-gray-200">{item.date}</Text>
                    <div className="flex items-center gap-3">
                      <div className="flex-1 w-24 h-2 bg-gray-100 dark:bg-gray-700 rounded-full overflow-hidden">
                        <div
                          className="h-full bg-primary-500 rounded-full transition-all"
                          style={{
                            width: `${Math.min(
                              (item.duration / Math.max(...stats.dailyData.map((d) => d.duration), 1)) * 100,
                              100,
                            )}%`,
                          }}
                        />
                      </div>
                      <Text type="secondary" className="w-16 text-right">
                        {item.duration}分钟
                      </Text>
                    </div>
                  </div>
                ))}
              </div>
            </Card>
          )}

          {/* 最近记录 */}
          <Card title="最近记录" size="small" className="rounded-xl dark:bg-gray-800 dark:border-gray-700">
            {records.length === 0 ? (
              <Empty description="暂无记录" />
            ) : (
              <div className="space-y-3">
                {records.map((r) => (
                  <div
                    key={r.id}
                    className="flex items-center justify-between py-2 border-b border-gray-100 dark:border-gray-700 last:border-0"
                  >
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2">
                        <Text className="truncate dark:text-gray-200">
                          {taskMap[r.taskId!] || tagMap[r.tagId] || '未知'}
                        </Text>
                        {r.status === 'completed' ? (
                          <span className="text-xs text-green-500 whitespace-nowrap">完成</span>
                        ) : r.status === 'interrupted' ? (
                          <span className="text-xs text-red-400 whitespace-nowrap">中断</span>
                        ) : (
                          <span className="text-xs text-orange-400 whitespace-nowrap">暂停</span>
                        )}
                      </div>
                      <Text type="secondary" className="text-xs">
                        {dayjs(r.startTime).format('MM-DD HH:mm')} - {dayjs(r.endTime).format('HH:mm')}
                      </Text>
                    </div>
                    <Text strong className="ml-4 whitespace-nowrap">
                      {r.actualDuration} 分钟
                    </Text>
                  </div>
                ))}
              </div>
            )}
            {records.length > 0 && records.length < totalElements && (
              <div className="flex justify-center pt-3">
                <Button size="small" type="link" loading={loadingMore} onClick={loadMore}>
                  加载更多
                </Button>
              </div>
            )}
          </Card>
        </>
      )}
    </div>
  )
}
