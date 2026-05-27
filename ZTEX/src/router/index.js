import Vue from 'vue'
import Router from 'vue-router'
import Layout from '@/layout/index.vue'
import { getToken } from '@/utils/auth'

Vue.use(Router)

const RouteView = {
  name: 'RouteView',
  render(h) {
    return h('router-view')
  }
}

const whiteList = ['/login', '/404']

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { hidden: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'el-icon-house', hidden: true }
      },
      {
        path: 'system-management',
        name: 'SystemManagement',
        component: RouteView,
        redirect: '/users',
        meta: { title: '系统管理', icon: 'el-icon-setting', groupKey: 'SysMnu' },
        children: [
          {
            path: '/users',
            name: 'Users',
            component: () => import('@/views/users/index.vue'),
            meta: { title: '用户与权限', icon: 'el-icon-user-solid', menuKey: 'YhyQxMnu', parentMenuKey: 'SysMnu' }
          },
          {
            path: '/user-data-permissions',
            name: 'UserDataPermissions',
            component: () => import('@/views/user-data-permissions/index.vue'),
            meta: { title: '用户数据权限表', icon: 'el-icon-lock', menuKey: 'YhsjqxbMnu', parentMenuKey: 'SysMnu' }
          }
        ]
      },
      {
        path: 'quote-management',
        name: 'QuoteManagement',
        component: RouteView,
        redirect: '/customer-development-tracks',
        meta: { title: '报价管理', icon: 'el-icon-money', groupKey: 'BjGlMnu' },
        children: [
          {
            path: '/quote-entries',
            name: 'QuoteEntries',
            component: () => import('@/views/quote-entries/index.vue'),
            meta: { title: '报价单录入', icon: 'el-icon-document-copy', menuKey: 'BjdLrMnu', parentMenuKey: 'BjGlMnu' }
          },
          {
            path: '/quote-entries/create',
            name: 'QuoteEntryCreate',
            component: () => import('@/views/quote-entries/add.vue'),
            meta: { title: '新增报价单', hidden: true }
          },
          {
            path: '/quote-entries/:id/edit',
            name: 'QuoteEntryEdit',
            component: () => import('@/views/quote-entries/edit.vue'),
            meta: { title: '编辑报价单', hidden: true }
          },
          {
            path: '/quote-entries/:id/print',
            name: 'QuoteEntryPrint',
            component: () => import('@/views/quote-entries/print.vue'),
            meta: { title: '打印报价单', hidden: true }
          }
        ]
      },
      {
        path: 'contract-management',
        name: 'ContractManagement',
        component: RouteView,
        redirect: '/export-contracts',
        meta: { title: '合同管理', icon: 'el-icon-folder-opened', groupKey: 'HtGlMnu' },
        children: [
          {
            path: '/price-approval-detail',
            name: 'PriceApprovalDetail',
            component: () => import('@/views/price-approval-detail/index.vue'),
            meta: { title: '价格审批申请明细', icon: 'el-icon-document-copy', menuKey: 'mnuPriceSQ', parentMenuKey: 'HtGlMnu' }
          },
          {
            path: '/price-approval-detail/create',
            name: 'PriceApprovalDetailCreate',
            component: () => import('@/views/price-approval-detail/add.vue'),
            meta: { title: '新增明细', hidden: true }
          },
          {
            path: '/price-approval-detail/:id/edit',
            name: 'PriceApprovalDetailEdit',
            component: () => import('@/views/price-approval-detail/edit.vue'),
            meta: { title: '编辑明细', hidden: true }
          }
        ]
      },
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { hidden: true }
  },
  {
    path: '*',
    redirect: '/404',
    meta: { hidden: true }
  }
]

const router = new Router({
  mode: 'hash',
  scrollBehavior: () => ({ y: 0 }),
  routes
})

router.beforeEach((to, from, next) => {
  const hasToken = Boolean(getToken())

  if (hasToken && to.path === '/login') {
    next({ path: to.query.redirect || '/dashboard', replace: true })
    return
  }

  if (hasToken || whiteList.includes(to.path)) {
    next()
    return
  }

  next({
    path: '/login',
    query: {
      redirect: to.fullPath
    },
    replace: true
  })
})

export default router
