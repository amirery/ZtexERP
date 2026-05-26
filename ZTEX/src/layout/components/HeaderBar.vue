<template>
  <div class="header-shell">
    <header class="header-bar">
      <div class="header-bar__left">
        <button class="header-bar__icon-btn" type="button" @click="$emit('toggle-sidebar')">
          <i :class="collapsed ? 'el-icon-s-unfold' : 'el-icon-s-fold'" />
        </button>
        <button class="header-bar__icon-btn" type="button" @click="refreshPage">
          <i class="el-icon-refresh-right" />
        </button>
      </div>
      <div class="header-bar__right">
        <el-dropdown
          class="header-bar__user-dropdown"
          trigger="click"
          placement="bottom-end"
          @command="handleUserCommand"
        >
          <div class="header-bar__user">
            <div class="header-bar__avatar">{{ userInitial }}</div>
            <span class="header-bar__username">{{ displayName }}</span>
            <i class="el-icon-arrow-down header-bar__user-icon" />
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="logout" icon="el-icon-switch-button">Logout</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </header>

    <!-- <section class="page-header">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
        <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
      </el-breadcrumb>
      <h1 class="header-bar__title">{{ pageTitle }}</h1>
    </section> -->
  </div>
</template>

<script>
import { getUserProfile, removeToken, removeUserProfile } from '@/utils/auth'

export default {
  name: 'HeaderBar',
  props: {
    collapsed: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    pageTitle() {
      return this.$route.meta.title || 'ZTEX Console'
    },
    profile() {
      return getUserProfile() || {}
    },
    displayName() {
      return this.profile.userName || this.profile.code || 'Guest'
    },
    userInitial() {
      return String(this.displayName).trim().charAt(0).toUpperCase() || 'G'
    }
  },
  methods: {
    handleUserCommand(command) {
      if (command === 'logout') {
        this.handleLogout()
      }
    },
    handleLogout() {
      removeToken()
      removeUserProfile()
      this.$router.push('/login').catch(() => {})
    },
    refreshPage() {
      const currentPath = this.$route.fullPath
      this.$router.replace('/dashboard').catch(() => {})
      this.$nextTick(() => {
        this.$router.replace(currentPath).catch(() => {})
      })
    }
  }
}
</script>
