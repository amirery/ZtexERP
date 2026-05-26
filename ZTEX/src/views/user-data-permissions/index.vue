<template>
  <section class="page-section">
    <div class="panel-card">
      <div class="toolbar toolbar--wrap">
        <el-input
          v-model.trim="query[KEYS.name]"
          clearable
          placeholder="按姓名查询"
          @keyup.enter.native="handleSearch"
        />
        <el-input
          v-model.trim="query[KEYS.masterTableName]"
          clearable
          placeholder="按主表表名查询"
          @keyup.enter.native="handleSearch"
        />
        <el-input
          v-model.trim="query[KEYS.masterTableAlias]"
          clearable
          placeholder="按主表别名查询"
          @keyup.enter.native="handleSearch"
        />
        <el-select
          v-model="query[KEYS.allowApprove]"
          clearable
          placeholder="是否允许审批"
        >
          <el-option :value="true" label="是" />
          <el-option :value="false" label="否" />
        </el-select>
        <el-button type="primary" :loading="loading" @click="handleSearch">查询</el-button>
        <el-button plain @click="handleReset">重置</el-button>
        <el-button type="success" @click="handleCreate">新增权限</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" border stripe>
        <el-table-column :prop="KEYS.name" label="姓名" min-width="120" />
        <el-table-column :prop="KEYS.masterTableName" label="主表表名" min-width="160" show-overflow-tooltip />
        <el-table-column :prop="KEYS.editTargets" label="编辑对象" min-width="220" show-overflow-tooltip />
        <el-table-column :prop="KEYS.viewTargets" label="查看对象" min-width="220" show-overflow-tooltip />
        <el-table-column label="允许审批" width="100">
          <template slot-scope="{ row }">
            <el-tag :type="row[KEYS.allowApprove] ? 'success' : 'info'">
              {{ row[KEYS.allowApprove] ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="220">
          <template slot-scope="{ row }">
            <el-button type="text" @click="handleView(row)">详情</el-button>
            <el-button type="text" @click="handleEdit(row)">编辑</el-button>
            <el-button type="text" style="color: #f56c6c;" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="toolbar toolbar--footer">
        <span class="summary-text">共 {{ total }} 条记录</span>
        <el-pagination
          background
          layout="prev, pager, next"
          :current-page.sync="query.pageNum"
          :page-size="query.pageSize"
          :total="total"
          @current-change="loadData"
        />
      </div>
    </div>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="860px" @closed="resetFormState">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="姓名" :prop="KEYS.name">
              <el-input v-model.trim="form[KEYS.name]" :disabled="viewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主表表名" :prop="KEYS.masterTableName">
              <el-input v-model.trim="form[KEYS.masterTableName]" :disabled="viewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主表别名" :prop="KEYS.masterTableAlias">
              <el-input v-model.trim="form[KEYS.masterTableAlias]" :disabled="viewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="允许审批" :prop="KEYS.allowApprove">
              <el-switch v-model="form[KEYS.allowApprove]" :disabled="viewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="编辑对象">
              <el-select
                v-model="selectedEditUsers"
                multiple
                filterable
                remote
                reserve-keyword
                default-first-option
                placeholder="输入姓名搜索并多选"
                :remote-method="searchUserOptions"
                :loading="userOptionsLoading"
                :disabled="viewMode"
                style="width: 100%;"
                @change="handleEditUsersChange"
              >
                <el-option
                  v-for="item in userOptions"
                  :key="item"
                  :label="item"
                  :value="item"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="查看对象">
              <el-select
                v-model="selectedViewUsers"
                multiple
                filterable
                remote
                reserve-keyword
                default-first-option
                placeholder="输入姓名搜索并多选"
                :remote-method="searchUserOptions"
                :loading="userOptionsLoading"
                :disabled="viewMode"
                style="width: 100%;"
                @change="handleViewUsersChange"
              >
                <el-option
                  v-for="item in userOptions"
                  :key="`view-${item}`"
                  :label="item"
                  :value="item"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">{{ viewMode ? '关闭' : '取消' }}</el-button>
        <el-button v-if="!viewMode" type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script>
import { listUsers } from '@/api/user'
import {
  createUserDataPermission,
  deleteUserDataPermission,
  getUserDataPermission,
  listUserDataPermissions,
  updateUserDataPermission
} from '@/api/userDataPermission'

const ALL_USERS_OPTION = '所有人员'

const KEYS = {
  name: '姓名',
  masterTableName: '主表表名',
  masterTableAlias: '主表别名',
  editTargets: '编辑对象',
  viewTargets: '查看对象',
  allowApprove: '允许审批'
}

function createEmptyForm() {
  return {
    ID: null,
    [KEYS.name]: '',
    [KEYS.masterTableName]: '',
    [KEYS.masterTableAlias]: '',
    [KEYS.editTargets]: '',
    [KEYS.viewTargets]: '',
    [KEYS.allowApprove]: false
  }
}

function parseTargets(value) {
  if (!value) {
    return []
  }
  return value
    .split(/[；;、,，]/)
    .map(item => item.trim())
    .filter(Boolean)
}

function normalizePermissionRecord(record) {
  return {
    ID: record.ID,
    [KEYS.name]: record[KEYS.name] || '',
    [KEYS.masterTableName]: record[KEYS.masterTableName] || '',
    [KEYS.masterTableAlias]: record[KEYS.masterTableAlias] || '',
    [KEYS.editTargets]: record[KEYS.editTargets] || '',
    [KEYS.viewTargets]: record[KEYS.viewTargets] || '',
    [KEYS.allowApprove]: Boolean(record[KEYS.allowApprove])
  }
}

export default {
  name: 'UserDataPermissionsPage',
  data() {
    return {
      KEYS,
      loading: false,
      submitLoading: false,
      userOptionsLoading: false,
      total: 0,
      rows: [],
      userOptions: [ALL_USERS_OPTION],
      dialogVisible: false,
      viewMode: false,
      dialogTitle: '',
      selectedEditUsers: [],
      selectedViewUsers: [],
      query: {
        pageNum: 1,
        pageSize: 10,
        [KEYS.name]: '',
        [KEYS.masterTableName]: '',
        [KEYS.masterTableAlias]: '',
        [KEYS.allowApprove]: null
      },
      form: createEmptyForm(),
      rules: {
        [KEYS.name]: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        [KEYS.masterTableName]: [{ required: true, message: '请输入主表表名', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadData()
    this.loadInitialUserOptions()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const result = await listUserDataPermissions(this.query)
        this.rows = (result.list || []).map(normalizePermissionRecord)
        this.total = result.total || 0
      } finally {
        this.loading = false
      }
    },
    async loadInitialUserOptions() {
      await this.searchUserOptions('')
    },
    async searchUserOptions(keyword) {
      this.userOptionsLoading = true
      try {
        const result = await listUsers({
          pageNum: 1,
          pageSize: 200,
          name: keyword || ''
        })
        const optionNames = (result.list || [])
          .map(user => user['姓名'])
          .filter(Boolean)
        this.userOptions = Array.from(
          new Set([
            ALL_USERS_OPTION,
            ...this.selectedEditUsers,
            ...this.selectedViewUsers,
            ...optionNames
          ])
        )
      } finally {
        this.userOptionsLoading = false
      }
    },
    ensureSelectedUsersInOptions() {
      this.userOptions = Array.from(
        new Set([
          ALL_USERS_OPTION,
          ...this.userOptions,
          ...this.selectedEditUsers,
          ...this.selectedViewUsers
        ])
      )
    },
    formatTargets(users) {
      if (!users || users.length === 0) {
        return ''
      }
      if (users.includes(ALL_USERS_OPTION)) {
        return ALL_USERS_OPTION
      }
      return users.join('；')
    },
    normalizeSelectedUsers(users) {
      if (!Array.isArray(users) || users.length === 0) {
        return []
      }
      if (users.includes(ALL_USERS_OPTION)) {
        return [ALL_USERS_OPTION]
      }
      return Array.from(new Set(users.filter(Boolean)))
    },
    syncTargetFields() {
      this.selectedEditUsers = this.normalizeSelectedUsers(this.selectedEditUsers)
      this.selectedViewUsers = this.normalizeSelectedUsers(this.selectedViewUsers)
      this.form[KEYS.editTargets] = this.formatTargets(this.selectedEditUsers)
      this.form[KEYS.viewTargets] = this.formatTargets(this.selectedViewUsers)
    },
    handleSearch() {
      this.query.pageNum = 1
      this.loadData()
    },
    handleReset() {
      this.query = {
        pageNum: 1,
        pageSize: 10,
        [KEYS.name]: '',
        [KEYS.masterTableName]: '',
        [KEYS.masterTableAlias]: '',
        [KEYS.allowApprove]: null
      }
      this.loadData()
    },
    handleCreate() {
      this.viewMode = false
      this.dialogTitle = '新增用户数据权限'
      this.form = createEmptyForm()
      this.selectedEditUsers = []
      this.selectedViewUsers = []
      this.ensureSelectedUsersInOptions()
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },
    async handleView(row) {
      this.viewMode = true
      this.dialogTitle = '用户数据权限详情'
      this.form = normalizePermissionRecord(await getUserDataPermission(row.ID))
      this.selectedEditUsers = this.normalizeSelectedUsers(parseTargets(this.form[KEYS.editTargets]))
      this.selectedViewUsers = this.normalizeSelectedUsers(parseTargets(this.form[KEYS.viewTargets]))
      this.ensureSelectedUsersInOptions()
      this.dialogVisible = true
    },
    async handleEdit(row) {
      this.viewMode = false
      this.dialogTitle = '编辑用户数据权限'
      this.form = normalizePermissionRecord(await getUserDataPermission(row.ID))
      this.selectedEditUsers = this.normalizeSelectedUsers(parseTargets(this.form[KEYS.editTargets]))
      this.selectedViewUsers = this.normalizeSelectedUsers(parseTargets(this.form[KEYS.viewTargets]))
      this.ensureSelectedUsersInOptions()
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },
    async handleDelete(row) {
      await this.$confirm(`确认删除 ${row[KEYS.name]} / ${row[KEYS.masterTableName]} 吗？`, '提示', { type: 'warning' })
      await deleteUserDataPermission(row.ID)
      this.$message.success('删除成功')
      if (this.rows.length === 1 && this.query.pageNum > 1) {
        this.query.pageNum -= 1
      }
      this.loadData()
    },
    handleSubmit() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.submitLoading = true
        try {
          this.syncTargetFields()
          if (this.form.ID) {
            await updateUserDataPermission(this.form.ID, this.form)
          } else {
            await createUserDataPermission(this.form)
          }
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.loadData()
        } finally {
          this.submitLoading = false
        }
      })
    },
    resetFormState() {
      this.submitLoading = false
      if (!this.dialogVisible) {
        this.form = createEmptyForm()
        this.selectedEditUsers = []
        this.selectedViewUsers = []
      }
    },
    handleEditUsersChange(value) {
      this.selectedEditUsers = this.normalizeSelectedUsers(value)
      this.ensureSelectedUsersInOptions()
    },
    handleViewUsersChange(value) {
      this.selectedViewUsers = this.normalizeSelectedUsers(value)
      this.ensureSelectedUsersInOptions()
    }
  }
}
</script>

<style scoped>
.toolbar--wrap {
  flex-wrap: wrap;
}

.toolbar--footer {
  justify-content: space-between;
  margin-top: 18px;
}

.summary-text {
  color: var(--color-muted);
}
</style>
