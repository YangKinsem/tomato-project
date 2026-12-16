import { App as AntApp } from 'antd'
import AppRouter from '@/router'
import InitMobile from '@/components/InitMobile'

export default function App() {
  return (
    <AntApp>
      <InitMobile />
      <AppRouter />
    </AntApp>
  )
}
