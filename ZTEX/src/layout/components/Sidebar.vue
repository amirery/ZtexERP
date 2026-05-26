<template>
  <aside :class="['sidebar', { 'sidebar--collapsed': collapsed }]">
    <div class="sidebar__brand">
      <div class="sidebar__logo">ZT</div>
      <div v-if="!collapsed" class="sidebar__brand-copy">
        <strong>ZTEX</strong>
        <p>Business Console</p>
      </div>
    </div>
    <el-menu
      :default-active="activePath"
      :default-openeds="defaultOpeneds"
      :collapse="collapsed"
      unique-opened
      class="sidebar__menu"
      background-color="transparent"
      text-color="#b7c2d6"
      active-text-color="#ffffff"
      router
    >
      <template v-for="item in visibleRoutes">
        <el-submenu
          v-if="isGroupNode(item)"
          :key="resolveGroupKey(item)"
          :index="resolveGroupKey(item)"
          popper-class="sidebar__menu-popper"
        >
          <template slot="title">
            <i :class="item.icon || 'el-icon-menu'" />
            <span>{{ item.label }}</span>
          </template>
          <el-menu-item
            v-for="child in item.children"
            :key="resolveItemIndex(child)"
            :index="resolveItemIndex(child)"
          >
            <i :class="child.meta.icon || 'el-icon-menu'" />
            <span slot="title">{{ child.meta.title }}</span>
          </el-menu-item>
        </el-submenu>
        <el-menu-item
          v-else
          :key="resolveItemIndex(item)"
          :index="resolveItemIndex(item)"
        >
          <i :class="item.meta.icon || 'el-icon-menu'" />
          <span slot="title">{{ item.meta.title }}</span>
        </el-menu-item>
      </template>
    </el-menu>
  </aside>
</template>

<script>
export default {
  name: 'Sidebar',
  props: {
    routes: {
      type: Array,
      default: () => []
    },
    collapsed: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    visibleRoutes() {
      return this.routes.filter(route => {
        if (this.isGroupNode(route)) {
          return Array.isArray(route.children) && route.children.length > 0
        }
        return !(route.meta && route.meta.hidden)
      })
    },
    activePath() {
      return this.$route.path === '/' ? '/dashboard' : this.$route.path
    },
    defaultOpeneds() {
      const activeGroup = this.visibleRoutes.find(route =>
        this.isGroupNode(route) &&
        route.children.some(child => this.resolveItemIndex(child) === this.activePath)
      )
      return activeGroup ? [this.resolveGroupKey(activeGroup)] : []
    }
  },
  methods: {
    isGroupNode(node) {
      return node && Array.isArray(node.children)
    },
    resolveGroupKey(item) {
      return item.key || item.path || item.name || (item.meta && item.meta.groupKey) || `group-${item.label || 'unknown'}`
    },
    resolveItemIndex(item) {
      return item.path || item.name || (item.meta && item.meta.menuKey) || '/dashboard'
    }
  }
}
</script>
