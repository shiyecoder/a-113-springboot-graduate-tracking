import { defineStore } from 'pinia'
import request from '../utils/request'

/**
 * 用户状态管理 - 存储当前登录用户信息和菜单
 */
export const useUserStore = defineStore('user', {
    state: () => ({
        /** 当前用户信息 */
        user: JSON.parse(localStorage.getItem('user') || 'null'),
        /** 用户Token */
        token: localStorage.getItem('token') || '',
        /** 动态菜单列表 */
        menus: []
    }),
    actions: {
        /** 设置用户信息 */
        setUser(user) {
            this.user = user
            localStorage.setItem('user', JSON.stringify(user))
        },
        /** 设置Token */
        setToken(token) {
            this.token = token
            localStorage.setItem('token', token)
        },
        /** 获取用户菜单 */
        async fetchMenus() {
            if (!this.user) return
            try {
                const res = await request.get('/api/menu/role/' + this.user.roleId)
                if (res.code === 200) {
                    this.menus = res.data
                }
            } catch (e) {
                console.error('获取菜单失败', e)
            }
        },
        /** 刷新用户信息 */
        async refreshUser() {
            try {
                const res = await request.get('/api/user/info')
                if (res.code === 200) {
                    this.setUser(res.data)
                }
            } catch (e) {
                console.error('刷新用户信息失败', e)
            }
        },
        /** 退出登录 */
        logout() {
            this.user = null
            this.token = ''
            this.menus = []
            localStorage.removeItem('user')
            localStorage.removeItem('token')
        }
    }
})
