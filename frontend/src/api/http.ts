import axios from 'axios'
import { ElMessage } from 'element-plus'

interface ApiErrorBody {
  message?: string
}

const axiosInstance = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 15000,
})

axiosInstance.interceptors.response.use(
  (response) => (response.data as { data?: unknown })?.data as any,
  (error) => {
    const status = error.response?.status as number | undefined
    const body = error.response?.data as ApiErrorBody | undefined
    const message = body?.message || '网络错误，请稍后重试'
    const url = String(error.config?.url ?? '')
    const silent = Boolean((error.config as { silent?: boolean } | undefined)?.silent)
    if (status === 401 && !url.includes('/me')) {
      const current = window.location.pathname + window.location.search
      if (!window.location.pathname.startsWith('/login')) {
        window.location.href = `/login?redirect=${encodeURIComponent(current)}`
      }
    } else if (!silent) {
      ElMessage.error(message)
    }
    return Promise.reject(error)
  },
)

const http = {
  get: <T = any>(url: string, config?: any): Promise<T> => axiosInstance.get(url, config) as unknown as Promise<T>,
  post: <T = any>(url: string, data?: any, config?: any): Promise<T> =>
    axiosInstance.post(url, data, config) as unknown as Promise<T>,
  put: <T = any>(url: string, data?: any, config?: any): Promise<T> =>
    axiosInstance.put(url, data, config) as unknown as Promise<T>,
  patch: <T = any>(url: string, data?: any, config?: any): Promise<T> =>
    axiosInstance.patch(url, data, config) as unknown as Promise<T>,
  delete: <T = any>(url: string, config?: any): Promise<T> => axiosInstance.delete(url, config) as unknown as Promise<T>,
}

export default http
