import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import Layout from '@/components/Layout'
import ProtectedRoute from '@/components/ProtectedRoute'
import Login from '@/pages/Login'
import Register from '@/pages/Register'
import Home from '@/pages/Home'
import Focus from '@/pages/Focus'
import Report from '@/pages/Report'
import Todo from '@/pages/Todo'
import Settings from '@/pages/Settings'

export default function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route element={<ProtectedRoute />}>
          <Route element={<Layout />}>
            <Route path="/" element={<Navigate to="/home" replace />} />
            <Route path="/home" element={<Home />} />
            <Route path="/report" element={<Report />} />
            <Route path="/todo" element={<Todo />} />
            <Route path="/settings" element={<Settings />} />
          </Route>
        </Route>
        <Route path="/focus" element={<Focus />} />
      </Routes>
    </BrowserRouter>
  )
}
