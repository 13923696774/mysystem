import axios from 'axios'
import { useUserStore } from '../stores/user'
import router from '../router'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    if (error.response) {
      const data = error.response.data
      
      // 优先使用后端返回的错误消息
      if (data && data.msg) {
        ElMessage.error(data.msg)
      } else {
        // 根据状态码处理
        switch (error.response.status) {
          case 401: {
            const userStore = useUserStore()
            userStore.logout()
            router.push('/login')
            break
          }
          case 403:
            ElMessage.error('您没有权限访问该资源')
            break
          case 404:
            ElMessage.error('请求的资源不存在')
            break
          case 500:
            ElMessage.error('服务器内部错误')
            break
          default:
            ElMessage.error(`请求错误: ${error.response.status}`)
        }
      }
    } else if (error.request) {
      ElMessage.error('网络错误，请检查您的网络连接')
    } else {
      ElMessage.error(`请求失败: ${error.message}`)
    }
    return Promise.reject(error)
  }
)

export default request