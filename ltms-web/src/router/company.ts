import { createRouter, createWebHistory } from 'vue-router'
import { getToken, isCompany, removeToken, removeUser } from '@/utils/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/LoginView.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/',
      component: () => import('@/components/layout/CompanyLayout.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/dashboard/DashboardView.vue'),
          meta: { title: '工作台', icon: 'Odometer' }
        },
        {
          path: 'tasks',
          name: 'TaskList',
          component: () => import('@/views/task/TaskList.vue'),
          meta: { title: '运输任务', icon: 'List' }
        },
        {
          path: 'tasks/:id',
          name: 'TaskDetail',
          component: () => import('@/views/task/TaskDetail.vue'),
          meta: { title: '任务详情', hidden: true }
        },
        {
          path: 'settlements',
          name: 'Settlements',
          component: () => import('@/views/settlement/SettlementList.vue'),
          meta: { title: '费用结算', icon: 'Money' }
        },
        {
          path: 'reports',
          name: 'Reports',
          component: () => import('@/views/report/ReportView.vue'),
          meta: { title: '报表统计', icon: 'DataAnalysis' }
        },
        {
          path: 'ai-chat',
          name: 'AiChat',
          component: () => import('@/views/aichat/AiChatView.vue'),
          meta: { title: '智能助手', icon: 'ChatDotRound' }
        }
      ]
    }
  ]
})

router.beforeEach((to, _from, next) => {
  const token = getToken()

  if (to.path === '/login') {
    if (token && isCompany()) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }

  if (!token) {
    next('/login')
    return
  }

  // 非运输公司角色踢回登录页
  if (!isCompany()) {
    removeToken()
    removeUser()
    next('/login')
    return
  }

  next()
})

export default router
