import { CapacitorConfig } from '@capacitor/cli'

const config: CapacitorConfig = {
  appId: 'com.tomato.clock',
  appName: '番茄时钟',
  webDir: 'dist',
  // 开发调试时取消下面注释，用于连接 Vite dev server 进行热更新
  // server: {
  //   url: 'http://8.140.200.186:5173',
  //   cleartext: true,
  // },
  android: {
    allowMixedContent: true,
  },
}

export default config
