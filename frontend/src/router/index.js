import { createRouter, createWebHistory } from 'vue-router'

/**
 * 静态路由 - 不需要权限的路由
 */
const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/Login.vue'),
        meta: { title: '登录' }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('../views/Register.vue'),
        meta: { title: '注册' }
    },
    {
        path: '/',
        name: 'Layout',
        component: () => import('../layout/Layout.vue'),
        redirect: '/home',
        children: [
            { path: 'home', name: 'Home', component: () => import('../views/Home.vue'), meta: { title: '首页' } },
            // 用户管理
            { path: 'user/list', name: 'UserList', component: () => import('../views/user/UserList.vue'), meta: { title: '用户列表' } },
            { path: 'user/audit', name: 'UserAudit', component: () => import('../views/user/UserAudit.vue'), meta: { title: '用户审核' } },
            // 信息跟踪
            { path: 'track/graduate', name: 'GraduateList', component: () => import('../views/track/GraduateList.vue'), meta: { title: '毕业生信息' } },
            { path: 'track/employment', name: 'EmploymentList', component: () => import('../views/track/EmploymentList.vue'), meta: { title: '就业信息' } },
            { path: 'track/log', name: 'EmploymentLog', component: () => import('../views/track/EmploymentLog.vue'), meta: { title: '就业日志' } },
            // 综合服务
            { path: 'service/guidance', name: 'GuidanceList', component: () => import('../views/service/GuidanceList.vue'), meta: { title: '就业指导' } },
            { path: 'service/forum', name: 'ForumList', component: () => import('../views/service/ForumList.vue'), meta: { title: '校友交流' } },
            { path: 'service/forum/:id', name: 'ForumDetail', component: () => import('../views/service/ForumDetail.vue'), meta: { title: '话题详情' } },
            { path: 'service/recruitment', name: 'RecruitmentList', component: () => import('../views/service/RecruitmentList.vue'), meta: { title: '招聘信息' } },
            { path: 'service/notice', name: 'NoticeList', component: () => import('../views/service/NoticeList.vue'), meta: { title: '通知公告' } },
            { path: 'service/intention', name: 'IntentionList', component: () => import('../views/service/IntentionList.vue'), meta: { title: '求职意向' } },
            // 数据统计
            { path: 'statistics/report', name: 'Report', component: () => import('../views/statistics/Report.vue'), meta: { title: '数据报表' } },
            // 院系管理
            { path: 'dept/list', name: 'DeptList', component: () => import('../views/dept/DeptList.vue'), meta: { title: '院系列表' } },
            { path: 'dept/major', name: 'MajorList', component: () => import('../views/dept/MajorList.vue'), meta: { title: '专业列表' } },
            // 企业管理
            { path: 'company/list', name: 'CompanyList', component: () => import('../views/company/CompanyList.vue'), meta: { title: '企业列表' } },
            // 系统管理
            { path: 'system/menu', name: 'MenuManage', component: () => import('../views/system/MenuManage.vue'), meta: { title: '菜单管理' } },
            { path: 'system/role', name: 'RoleManage', component: () => import('../views/system/RoleManage.vue'), meta: { title: '角色管理' } },
            // 个人信息
            { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { title: '个人信息' } },
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

/**
 * 路由守卫 - 检查登录状态
 */
router.beforeEach((to, from, next) => {
    // 设置页面标题
    document.title = (to.meta.title || '宁大科院毕业生信息跟踪与服务平台') + ' - 宁大科院毕业生平台'
    // 登录和注册页不需要Token
    if (to.path === '/login' || to.path === '/register') {
        next()
        return
    }
    // 检查是否有Token
    const token = localStorage.getItem('token')
    if (!token) {
        next('/login')
        return
    }
    next()
})

export default router
