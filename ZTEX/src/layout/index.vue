<template>
  <div class="layout-shell">
    <Sidebar :routes="menuRoutes" :collapsed="sidebarCollapsed" />
    <div class="layout-main">
      <HeaderBar :collapsed="sidebarCollapsed" @toggle-sidebar="toggleSidebar" />
      <AppMain />
    </div>
  </div>
</template>

<script>
import Sidebar from './components/Sidebar.vue'
import HeaderBar from './components/HeaderBar.vue'
import AppMain from './components/AppMain.vue'
import { getUserProfile, getUserProfileEventName } from '@/utils/auth'
import { hasMenuPermission } from '@/utils/menu-permission'

function normalizeRoutePath(path) {
  if (!path) {
    return '/'
  }
  return path.startsWith('/') ? path : `/${path}`
}

function createRouteNode(route) {
  return {
    ...route,
    key: route.key || route.path || route.name || (route.meta && (route.meta.groupKey || route.meta.menuKey)),
    path: normalizeRoutePath(route.path)
  }
}

function filterRoutesByPermission(routes, permissions) {
  return (routes || [])
    .filter(route => {
      const meta = route.meta || {}
      if (meta.hidden) {
        return false
      }
      return hasMenuPermission(permissions, meta)
    })
    .map(route => {
      const node = createRouteNode(route)
      if (Array.isArray(route.children) && route.children.length > 0) {
        const children = filterRoutesByPermission(route.children, permissions)
        if (children.length === 1) {
          return children[0]
        }
        return {
          ...node,
          label: (route.meta && route.meta.title) || route.name || '',
          icon: route.meta && route.meta.icon,
          children
        }
      }
      return node
    })
    .filter(route => {
      if (Array.isArray(route.children)) {
        return route.children.length > 0
      }
      return true
    })
}

export default {
  name: 'Layout',
  components: {
    Sidebar,
    HeaderBar,
    AppMain
  },
  data() {
    return {
      sidebarCollapsed: false,
      profileRefreshKey: 0
    }
  },
  created() {
    this.profileEventName = getUserProfileEventName()
    this.handleProfileChange = () => {
      this.profileRefreshKey += 1
    }
    window.addEventListener(this.profileEventName, this.handleProfileChange)
  },
  beforeDestroy() {
    if (this.profileEventName && this.handleProfileChange) {
      window.removeEventListener(this.profileEventName, this.handleProfileChange)
    }
  },
  computed: {
    menuRoutes() {
      void this.profileRefreshKey
      const rootRoute = this.$router.options.routes.find(route => route.path === '/')
      const profile = getUserProfile() || {}
      const permissions = profile.menuPermissionKeys || []
      return rootRoute
        ? filterRoutesByPermission(rootRoute.children, permissions)
        : []
    }
  },
  methods: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    }
  }
}
</script>
