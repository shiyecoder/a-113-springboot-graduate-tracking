import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

/**
 * 创建axios实例，配置基础URL和超时时间
 */
const request = axios.create({
    baseURL: '',
    timeout: 15000
})

/**
 * 请求拦截器 - 自动添加Token到请求头
 */
request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['Authorization'] = 'Bearer ' + token
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

/**
 * 响应拦截器 - 统一处理错误
 */
request.interceptors.response.use(
    response => {
        const res = response.data
        // 如果返回的不是标准格式（如文件下载），直接返回
        if (response.config.responseType === 'blob') {
            return response
        }
        // 未登录或Token过期
        if (res.code === 401) {
            ElMessage.error('登录已过期，请重新登录')
            localStorage.removeItem('token')
            localStorage.removeItem('user')
            router.push('/login')
            return Promise.reject(new Error(res.message))
        }
        return res
    },
    error => {
        if (error.response && error.response.status === 401) {
            ElMessage.error('登录已过期，请重新登录')
            localStorage.removeItem('token')
            localStorage.removeItem('user')
            router.push('/login')
        } else {
            ElMessage.error(error.message || '请求失败')
        }
        return Promise.reject(error)
    }
)

export default request
