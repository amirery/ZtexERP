<template>
  <div class="login-page">
    <div class="login-page__backdrop">
      <span class="fabric fabric--left"></span>
      <span class="fabric fabric--center"></span>
      <span class="fabric fabric--right"></span>
      <span class="glow glow--top"></span>
      <span class="glow glow--bottom"></span>
    </div>

    <section class="login-showcase">
      <div class="brand-chip">ZTEX Workspace</div>
      <p class="brand-kicker">LVAIN HOME TEXTILE</p>
      <h1 class="brand-title">绿岸家纺</h1>
      <p class="brand-subtitle">Curtain &amp; Fabric Experience</p>
      <p class="brand-description">
        以窗帘、布艺与空间软装为核心，打造更柔和、更有质感的内部业务入口。
        登录流程保持简洁顺手，视觉上更贴近品牌的织物气质与层次感。
      </p>

      <div class="brand-features">
        <div class="feature-card">
          <span class="feature-card__label">面料质感</span>
          <strong>亚麻米白与香槟金</strong>
          <p>弱化传统后台的冰冷感，突出布艺行业的温润与高级。</p>
        </div>
        <div class="feature-card">
          <span class="feature-card__label">空间氛围</span>
          <strong>窗帘褶皱与垂坠层次</strong>
          <p>用插画式形状和渐变结构模拟展厅中的帷幕与织物层叠。</p>
        </div>
      </div>
    </section>

    <section class="login-panel">
      <div class="login-panel__header">
        <div>
          <p class="login-panel__eyebrow">欢迎回来</p>
          <h2>登录绿岸家纺系统</h2>
        </div>
      </div>

      <el-form ref="form" :model="form" :rules="rules" label-position="top" class="login-form">
        <el-form-item label="部门" prop="departmentName">
          <el-select
            v-model="form.departmentName"
            class="login-select"
            popper-class="login-select-dropdown"
            filterable
            clearable
            placeholder="请选择所属部门"
            :loading="departmentLoading"
            @change="handleDepartmentChange"
          >
            <el-option
              v-for="(department,index) in departments"
              :key="index"
              :label="department['部门名称']"
              :value="department['部门名称']"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="用户名" prop="userName">
          <el-select
            v-model="form.userName"
            class="login-select"
            popper-class="login-select-dropdown"
            filterable
            clearable
            placeholder="请先选择部门，再选择用户名"
            :disabled="!form.departmentName"
            :loading="userLoading"
            @change="handleUserChange"
          >
            <el-option
              v-for="user in users"
              :key="user['姓名']"
              :label="formatUserLabel(user)"
              :value="user['姓名']"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="输入密码" prop="password">
          <el-input
            v-model.trim="form.password"
            show-password
            placeholder="请输入登录密码"
            @keyup.enter.native="handleSubmit"
          />
        </el-form-item>

        <div class="login-form__actions">
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            登录系统
          </el-button>
          <el-button plain @click="handleReset">重新填写</el-button>
        </div>
      </el-form>
    </section>
  </div>
</template>

<script>
import { Message } from 'element-ui'
import { login } from '@/api/auth'
import { listDepartments } from '@/api/department'
import { listUsers } from '@/api/user'
import { setToken, setUserProfile } from '@/utils/auth'
import { decodeMenuPermission, expandMenuPermissionKeys } from '@/utils/menu-permission'

const LAST_LOGIN_SELECTION_KEY = 'ZTEX_LAST_LOGIN_SELECTION'

export default {
  name: 'LoginPage',
  data() {
    return {
      departmentLoading: false,
      userLoading: false,
      submitting: false,
      departments: [],
      users: [],
      selectedDepartment: null,
      selectedUser: null,
      form: {
        departmentName: '',
        userName: '',
        password: ''
      },
      rules: {
        departmentName: [
          { required: true, message: '请选择部门', trigger: 'change' }
        ],
        userName: [
          { required: true, message: '请选择用户名', trigger: 'change' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.loadDepartments()
  },
  methods: {
    async loadDepartments() {
      this.departmentLoading = true
      try {
        const result = await listDepartments({
          pageNum: 1,
          pageSize: 200
        })
        this.departments = (result.list || [])
          .filter(item => item['部门编号'] && item['部门名称'])
          .sort((a, b) =>
            String(a['部门编号'] || '').localeCompare(String(b['部门编号'] || ''), 'zh-CN', { numeric: true })
          )
        await this.restoreLastLoginSelection()
      } finally {
        this.departmentLoading = false
      }
    },
    getLastLoginSelection() {
      const raw = window.localStorage.getItem(LAST_LOGIN_SELECTION_KEY)
      if (!raw) {
        return null
      }

      try {
        return JSON.parse(raw)
      } catch (error) {
        window.localStorage.removeItem(LAST_LOGIN_SELECTION_KEY)
        return null
      }
    },
    saveLastLoginSelection(selection) {
      window.localStorage.setItem(LAST_LOGIN_SELECTION_KEY, JSON.stringify(selection))
    },
    async restoreLastLoginSelection() {
      const lastSelection = this.getLastLoginSelection()
      if (!lastSelection || !lastSelection.departmentName) {
        return
      }

      const matchedDepartment = this.departments.find(
        department => department['部门名称'] === lastSelection.departmentName
      )
      if (!matchedDepartment) {
        return
      }

      this.form.departmentName = matchedDepartment['部门名称']
      await this.handleDepartmentChange({
        preferredUserName: lastSelection.userName || ''
      })
    },
    async handleDepartmentChange(options = {}) {
      const preferredUserName = options.preferredUserName || ''
      this.form.userName = ''
      this.form.password = ''
      this.selectedDepartment = this.departments.find(
        department => department['部门名称'] === this.form.departmentName
      ) || null
      this.selectedUser = null
      this.users = []

      if (!this.selectedDepartment) {
        return
      }

      this.userLoading = true
      try {
        const result = await listUsers({
          pageNum: 1,
          pageSize: 200,
          departmentName: this.selectedDepartment['部门名称'],
          status: '在职'
        })
        this.users = (result.list || []).sort((a, b) =>
          String(a['姓名'] || '').localeCompare(String(b['姓名'] || ''), 'zh-CN')
        )
        if (preferredUserName) {
          const matchedUser = this.users.find(user => user['姓名'] === preferredUserName)
          if (matchedUser) {
            this.form.userName = matchedUser['姓名']
            this.selectedUser = matchedUser
          }
        }
      } finally {
        this.userLoading = false
      }
    },
    handleUserChange() {
      this.selectedUser = this.users.find(user => user['姓名'] === this.form.userName) || null
    },
    formatUserLabel(user) {
      const code = user['编号'] ? ` (${user['编号']})` : ''
      return `${user['姓名']}`
    },
    handleReset() {
      this.form.departmentName = ''
      this.form.userName = ''
      this.form.password = ''
      this.users = []
      this.selectedDepartment = null
      this.selectedUser = null
      if (this.$refs.form) {
        this.$refs.form.clearValidate()
      }
    },
    handleSubmit() {
      this.$refs.form.validate(async valid => {
        if (!valid) {
          return
        }

        this.submitting = true
        try {
          const response = await login({
            loginName: this.selectedUser ? this.selectedUser['编号'] || this.form.userName : this.form.userName,
            password: this.form.password
          })

          const user = response.user || {}
          const menuPermission = user['菜单权限'] || ''
          const menuPermissionKeys = decodeMenuPermission(menuPermission)
          const profile = {
            departmentName: user['部门名称'] || this.form.departmentName,
            userName: user['姓名'] || this.form.userName,
            code: user['编号'] || '',
            status: user['状态'] || '',
            menuPermission,
            menuPermissionKeys,
            expandedMenuPermissionKeys: expandMenuPermissionKeys(menuPermissionKeys),
            tokenType: response.tokenType || 'Bearer',
            loginTime: new Date().toISOString()
          }

          setToken(response.token || '')
          setUserProfile(profile)
          this.saveLastLoginSelection({
            departmentName: profile.departmentName || this.form.departmentName,
            userName: profile.userName || this.form.userName
          })
          Message.success(`欢迎你，${profile.userName}`)
          const redirect = typeof this.$route.query.redirect === 'string'
            ? this.$route.query.redirect
            : '/dashboard'
          this.$router.push(redirect)
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(420px, 520px);
  align-items: center;
  gap: 42px;
  padding: 42px 56px;
  background:
    radial-gradient(circle at top left, rgba(229, 215, 193, 0.78), transparent 28%),
    linear-gradient(135deg, #f8f2e8 0%, #f4ecdf 26%, #ebe2d3 54%, #efe8dd 100%);
}

.login-page__backdrop {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.fabric {
  position: absolute;
  top: -8%;
  bottom: -10%;
  width: 28%;
  border-radius: 0 0 36% 36%;
  opacity: 0.92;
  filter: blur(0.2px);
}

.fabric::before,
.fabric::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
}

.fabric::before {
  background:
    repeating-linear-gradient(
      90deg,
      rgba(255, 255, 255, 0.18) 0,
      rgba(255, 255, 255, 0.18) 12px,
      rgba(177, 151, 118, 0.06) 12px,
      rgba(177, 151, 118, 0.06) 24px
    );
  mix-blend-mode: soft-light;
}

.fabric::after {
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.35), rgba(255, 255, 255, 0)),
    linear-gradient(90deg, rgba(108, 83, 56, 0.08), transparent 18%, rgba(108, 83, 56, 0.05) 52%, transparent 82%);
}

.fabric--left {
  left: -4%;
  background: linear-gradient(180deg, #d8c3a5 0%, #c8ae89 38%, #b8956b 100%);
  transform: rotate(-5deg);
  box-shadow: inset -24px 0 28px rgba(88, 65, 43, 0.1);
}

.fabric--center {
  left: 16%;
  width: 22%;
  background: linear-gradient(180deg, #f6efe4 0%, #ebe1d4 45%, #dccbb8 100%);
  transform: rotate(2deg);
  box-shadow: inset -18px 0 30px rgba(128, 99, 72, 0.08);
}

.fabric--right {
  right: 28%;
  width: 18%;
  background: linear-gradient(180deg, #7f9b96 0%, #6b857f 38%, #536964 100%);
  transform: rotate(6deg);
  opacity: 0.32;
}

.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(14px);
}

.glow--top {
  top: 6%;
  left: 24%;
  width: 360px;
  height: 360px;
  background: rgba(255, 244, 225, 0.6);
}

.glow--bottom {
  right: 18%;
  bottom: 4%;
  width: 260px;
  height: 260px;
  background: rgba(87, 113, 106, 0.15);
}

.login-showcase,
.login-panel {
  position: relative;
  z-index: 1;
}

.login-showcase {
  padding: 28px 12px 28px 8px;
  color: #463625;
}

.brand-chip {
  display: inline-flex;
  align-items: center;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 249, 241, 0.65);
  border: 1px solid rgba(152, 120, 84, 0.18);
  box-shadow: 0 12px 24px rgba(124, 95, 68, 0.08);
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #7a6046;
}

.brand-kicker {
  margin: 28px 0 10px;
  font-size: 13px;
  letter-spacing: 0.28em;
  color: #9f7c57;
}

.brand-title {
  margin: 0;
  font-size: 76px;
  line-height: 0.95;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: #3a2a1c;
}

.brand-subtitle {
  margin: 18px 0 0;
  font-size: 24px;
  letter-spacing: 0.08em;
  color: #6f5a43;
}

.brand-description {
  margin: 28px 0 0;
  max-width: 620px;
  font-size: 17px;
  line-height: 1.95;
  color: #5f4d3a;
}

.brand-features {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
  margin-top: 34px;
  max-width: 680px;
}

.feature-card {
  padding: 22px 22px 20px;
  border-radius: 26px;
  background: rgba(255, 250, 244, 0.62);
  border: 1px solid rgba(161, 129, 97, 0.16);
  backdrop-filter: blur(10px);
  box-shadow: 0 18px 36px rgba(110, 86, 61, 0.08);
}

.feature-card__label {
  display: inline-block;
  margin-bottom: 10px;
  font-size: 11px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: #a0805c;
}

.feature-card strong {
  display: block;
  margin-bottom: 10px;
  font-size: 20px;
  line-height: 1.35;
  color: #3d2f20;
}

.feature-card p {
  margin: 0;
  color: #6f5f4d;
  line-height: 1.8;
}

.login-panel {
  padding: 30px 30px 26px;
  border-radius: 34px;
  background:
    linear-gradient(180deg, rgba(255, 252, 248, 0.96), rgba(248, 242, 234, 0.93));
  border: 1px solid rgba(169, 139, 104, 0.2);
  box-shadow:
    0 26px 60px rgba(98, 73, 46, 0.16),
    inset 0 1px 0 rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(20px);
}

.login-panel__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 24px;
}

.login-panel__eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: #ab8352;
}

.login-panel__header h2 {
  margin: 0;
  font-size: 32px;
  line-height: 1.2;
  color: #36271a;
}

.login-form ::v-deep .el-form-item__label {
  padding-bottom: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #503c28;
}

.login-form ::v-deep .el-input__inner,
.login-form ::v-deep .el-select .el-input__inner {
  height: 52px;
  border-radius: 16px;
  border: 1px solid rgba(171, 131, 82, 0.18);
  background: rgba(255, 253, 249, 0.92);
  color: #423221;
  font-size: 15px;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.login-form ::v-deep .el-input__inner:focus,
.login-form ::v-deep .el-select .el-input.is-focus .el-input__inner {
  border-color: #ab8352;
  box-shadow: 0 0 0 4px rgba(171, 131, 82, 0.12);
}

.login-form ::v-deep .el-input__inner::placeholder {
  color: #b19a84;
}

.login-form__actions {
  display: flex;
  gap: 14px;
  margin: 14px 0 10px;
}

.login-form__actions .el-button {
  min-width: 128px;
  height: 48px;
  border-radius: 15px;
  font-size: 15px;
}

.login-form__actions .el-button--primary {
  border-color: #8f6b47;
  background: linear-gradient(135deg, #a37a4c 0%, #8f6b47 100%);
  box-shadow: 0 16px 30px rgba(143, 107, 71, 0.22);
}

.login-form__actions .el-button--default {
  color: #7f6244;
  border-color: rgba(143, 107, 71, 0.24);
  background: rgba(255, 251, 246, 0.88);
}

@media (max-width: 1180px) {
  .login-page {
    grid-template-columns: 1fr;
    gap: 26px;
    padding: 28px 22px;
  }

  .login-showcase {
    padding: 12px 4px 0;
  }

  .brand-title {
    font-size: 54px;
  }

  .brand-features {
    grid-template-columns: 1fr;
    max-width: none;
  }

  .login-panel {
    max-width: 620px;
  }
}

@media (max-width: 720px) {
  .login-page {
    padding: 18px;
    grid-template-columns: 1fr;
  }

  .brand-title {
    font-size: 42px;
  }

  .brand-subtitle {
    font-size: 18px;
  }

  .brand-description {
    font-size: 15px;
    line-height: 1.85;
  }

  .login-panel {
    padding: 24px 18px 20px;
    border-radius: 26px;
  }

  .login-panel__header {
    flex-direction: column;
    align-items: flex-start;
  }

  .login-form__actions {
    flex-direction: column;
  }

  .login-form__actions .el-button {
    width: 100%;
  }
}
</style>
