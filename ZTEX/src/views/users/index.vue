<template>
  <section class="page-section">
    <div class="panel-card">
      <div class="toolbar toolbar--wrap">
        <el-input
          v-model.trim="query.code"
          clearable
          placeholder="按编号查询"
          @keyup.enter.native="handleSearch"
        />
        <el-input
          v-model.trim="query.name"
          clearable
          placeholder="按姓名查询"
          @keyup.enter.native="handleSearch"
        />
        <el-select
          v-model="query.departmentName"
          clearable
          filterable
          placeholder="选择部门"
        >
          <el-option
            v-for="(item,index) in metadata.departments"
            :key="index"
            :label="item.label"
            :value="item.label"
          />
        </el-select>
        <el-select
          v-model="query.status"
          clearable
          placeholder="选择状态"
        >
          <el-option
            v-for="(item,index) in metadata.statuses"
            :key="index"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <el-button type="primary" :loading="loading" @click="handleSearch">查询</el-button>
        <el-button plain @click="handleReset">重置</el-button>
        <el-button type="success" @click="openCreateDialog">新增用户</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" border stripe>
        <el-table-column prop="编号" label="编号" min-width="90"  fixed/>
        <el-table-column prop="姓名" label="姓名" min-width="110"  fixed/>
        <el-table-column prop="英文名" label="英文名" min-width="130" show-overflow-tooltip />
        <el-table-column label="性别" width="80">
          <template slot-scope="{ row }">
            {{ formatGender(row['性别']) }}
          </template>
        </el-table-column>
        <el-table-column prop="部门名称" label="部门" min-width="130" show-overflow-tooltip />
        <el-table-column prop="所属公司" label="所属公司" min-width="120" show-overflow-tooltip />
        <el-table-column prop="所属工厂" label="所属工厂" min-width="100" />
        <el-table-column prop="职务" label="职务" min-width="100" />
        <el-table-column label="管理员" width="100">
          <template slot-scope="{ row }">
            {{ row['管理员'] ? '管理员' : '非管理员' }}
          </template>
        </el-table-column>
        <el-table-column prop="人员类型" label="人员类型" min-width="140" show-overflow-tooltip />
        <el-table-column prop="上级领导" label="上级领导" min-width="120" show-overflow-tooltip />
        <el-table-column prop="电话" label="电话" min-width="130" show-overflow-tooltip />
        <el-table-column prop="传真" label="传真" min-width="130" show-overflow-tooltip />
        <el-table-column prop="状态" label="状态" min-width="90" />
        <el-table-column label="岗位" min-width="180" show-overflow-tooltip>
          <template slot-scope="{ row }">
            {{ formatPositions(row['岗位']) }}
          </template>
        </el-table-column>
        <el-table-column prop="EMAIL" label="邮件" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" fixed="right" width="240">
          <template slot-scope="{ row }">
            <el-button type="text" @click="openPermissionDialog(row)">菜单权限</el-button>
            <el-button type="text" @click="openEditDialog(row)">编辑</el-button>
            <el-button type="text" style="color: #f56c6c;" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="toolbar toolbar--footer">
        <span class="toolbar__count">共 {{ total }} 条记录</span>
        <el-pagination
          background
          layout="total, prev, pager, next"
          :current-page.sync="query.pageNum"
          :page-size="query.pageSize"
          :total="total"
          @current-change="loadUsers"
        />
      </div>
    </div>

    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="980px"
      @closed="resetUserDialog"
    >
      <el-form ref="userFormRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="18">
          <el-col :span="8">
            <el-form-item label="编号" prop="编号">
              <el-input v-model.trim="form['编号']"  />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="姓名" prop="姓名">
              <el-input v-model.trim="form['姓名']" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="英文名">
              <el-input v-model.trim="form['英文名']" />
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="性别">
              <el-select v-model="form['性别']" clearable placeholder="选择性别">
                <el-option
                  v-for="(item,index) in metadata.genders"
                  :key="index"
                  :label="item.label"
                  :value="item.value === '1'"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="部门" prop="部门编号">
              <el-select
                v-model="form['部门编号']"
                filterable
                clearable
                placeholder="选择部门"
                @change="handleDepartmentSelect"
              >
                <el-option
                  v-for="(item,index) in metadata.departments"
                  :key="index"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="所属公司">
              <el-select v-model="form['所属公司']" filterable clearable placeholder="选择所属公司">
                <el-option
                  v-for="(item,index) in metadata.companies"
                  :key="index"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="所属工厂">
              <el-select v-model="form['所属工厂']" clearable placeholder="选择所属工厂">
                <el-option
                  v-for="(item,index) in metadata.factories"
                  :key="index"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="职务">
              <el-select v-model="form['职务']" clearable placeholder="选择职务">
                <el-option
                  v-for="(item,index) in metadata.duties"
                  :key="index"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="管理员">
              <el-select v-model="form['管理员']" disabled>
                <el-option label="非管理员" :value="false" />
                <el-option label="管理员" :value="true" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="人员类型">
              <el-select v-model="form['人员类型']" clearable filterable placeholder="选择人员类型">
                <el-option
                  v-for="(item,index) in metadata.userTypes"
                  :key="index"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="上级领导">
              <el-select v-model="form['上级领导']" clearable filterable placeholder="选择上级领导">
                <el-option
                  v-for="(item,index) in metadata.leaders"
                  :key="index"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-select v-model="form['状态']" clearable placeholder="选择状态">
                <el-option
                  v-for="(item,index) in metadata.statuses"
                  :key="index"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="岗位">
              <el-select
                v-model="selectedPositions"
                multiple
                clearable
                filterable
                placeholder="选择岗位"
                @change="handlePositionChange"
              >
                <el-option
                  v-for="(item,index) in metadata.positions"
                  :key="index"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="电话">
              <el-input v-model.trim="form['电话']" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="传真">
              <el-input v-model.trim="form['传真']" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="邮件">
              <el-input v-model.trim="form['EMAIL']" />
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="邮箱地址">
              <el-input v-model.trim="form['邮箱地址']" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="密码">
              <el-input v-model.trim="form['密码']" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="审批经理">
              <el-input v-model.trim="form['审批经理']" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="菜单权限设置"
      :visible.sync="permissionDialogVisible"
      width="680px"
      @closed="resetPermissionDialog"
    >
      <div v-if="currentRow" class="dialog-user">
        <strong>{{ currentRow['姓名'] }}</strong>
        <span>编号：{{ currentRow['编号'] || '-' }}</span>
        <span>部门：{{ currentRow['部门名称'] || '-' }}</span>
      </div>

      <el-form v-if="currentRow" label-position="top">
        <el-form-item label="菜单权限">
          <div class="permission-panel">
            <div class="permission-panel__toolbar">
              <span class="permission-panel__label">菜单权限</span>
              <el-checkbox v-model="treeExpanded" @change="handleExpandToggle">展开/折叠</el-checkbox>
              <el-checkbox v-model="treeCheckAll" @change="handleCheckAllToggle">全选/全不选</el-checkbox>
              <el-checkbox v-model="treeCheckStrictly" @change="handleCheckStrictlyChange">父子联动</el-checkbox>
            </div>

            <div class="permission-panel__tree">
              <el-tree
                ref="permissionTree"
                :data="permissionTreeData"
                node-key="key"
                show-checkbox
                default-expand-all
                :check-strictly="!treeCheckStrictly"
                :props="treeProps"
                :expand-on-click-node="false"
                :default-checked-keys="checkedPermissionKeys"
                @check="handleTreeCheck"
              />
            </div>
          </div>
        </el-form-item>
      </el-form>

      <span slot="footer">
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="permissionSaving" @click="submitPermissionUpdate">保存</el-button>
      </span>
    </el-dialog>
  </section>
</template>

<script>
import { Message } from 'element-ui'
import { createUser, deleteUser, getUser, getUserMetadata, listUsers, updateUser } from '@/api/user'
import { getUserProfile, updateUserProfile } from '@/utils/auth'
import {
  MENU_PERMISSION_GROUPS,
  collectMenuPermissionKeys,
  decodeMenuPermission,
  encodeMenuPermission,
  expandMenuPermissionKeys
} from '@/utils/menu-permission'

const EMPTY_METADATA = {
  departments: [],
  companies: [],
  factories: [],
  genders: [],
  duties: [],
  adminOptions: [],
  userTypes: [],
  leaders: [],
  statuses: [],
  positions: []
}

const POSITION_LABELS = {
  A: '总经理',
  B: '部门经理',
  C: '业务员',
  D: '单证员',
  E: '管理人员',
  F: '财务人员',
  G: '采购员',
  H: '跟单员',
  I: '仓库人员',
  J: '财务主管'
}

const KEYS = {
  id: 'ID',
  code: '编号',
  name: '姓名',
  englishName: '英文名',
  gender: '性别',
  departmentCode: '部门编号',
  departmentName: '部门名称',
  departmentEnglishName: '部门英文名',
  emailAddress: '邮箱地址',
  userType: '人员类型',
  customerList: '客户列表',
  position: '岗位',
  duty: '职务',
  admin: '管理员',
  approvalManager: '审批经理',
  menuPermission: '菜单权限',
  buttonPermission: '按钮权限',
  productPermission: '产品属性权限',
  password: '密码',
  passwordDate: '密码日期',
  phone: '电话',
  fax: '传真',
  email: 'EMAIL',
  useUsers: '使用人员',
  sortNo: '序号',
  editTargets: '编辑对象',
  company: '所属公司',
  viewTargets: '查看对象',
  leader: '上级领导',
  status: '状态',
  factory: '所属工厂'
}

function createEmptyForm() {
  return {
    编号: '',
    姓名: '',
    英文名: '',
    性别: null,
    部门编号: '',
    部门名称: '',
    部门英文名: '',
    邮箱地址: '',
    人员类型: '',
    客户列表: '',
    岗位: '',
    职务: '',
    管理员: false,
    审批经理: '',
    菜单权限: '',
    按钮权限: '',
    产品属性权限: '',
    密码: '',
    密码日期: null,
    电话: '',
    传真: '',
    EMAIL: '',
    使用人员: '',
    序号: null,
    编辑对象: '',
    所属公司: '',
    查看对象: '',
    上级领导: '',
    状态: '--',
    所属工厂: ''
  }
}

export default {
  name: 'UsersPage',
  data() {
    return {
      loading: false,
      submitLoading: false,
      total: 0,
      rows: [],
      metadata: { ...EMPTY_METADATA },
      query: {
        pageNum: 1,
        pageSize: 10,
        code: '',
        name: '',
        departmentName: '',
        status: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      isEditMode: false,
      form: createEmptyForm(),
      selectedPositions: [],
      rules: {
        编号: [{ required: true, message: '请输入编号', trigger: 'blur' }],
        姓名: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        部门编号: [{ required: true, message: '请选择部门', trigger: 'change' }]
      },
      permissionDialogVisible: false,
      permissionSaving: false,
      currentRow: null,
      checkedPermissionKeys: [],
      permissionGroups: MENU_PERMISSION_GROUPS,
      permissionLabelMap: {},
      treeExpanded: true,
      treeCheckAll: false,
      treeCheckStrictly: true,
      treeProps: {
        label: 'label',
        children: 'children'
      }
    }
  },
  computed: {
    permissionTreeData() {
      return this.permissionGroups.map(group => ({
        key: group.key,
        label: group.label,
        children: (group.children || []).map(child => ({
          key: child.key,
          label: child.label
        }))
      }))
    }
  },
  created() {
    this.permissionLabelMap = this.buildPermissionLabelMap()
    this.initPage()
  },
  methods: {
    async initPage() {
      await Promise.all([this.loadMetadata(), this.loadUsers()])
    },
    async loadMetadata() {
      this.metadata = await getUserMetadata()
    },
    async loadUsers() {
      this.loading = true
      try {
        const result = await listUsers(this.query)
        this.rows = result.list || []
        this.total = result.total || 0
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.query.pageNum = 1
      this.loadUsers()
    },
    handleReset() {
      this.query = {
        pageNum: 1,
        pageSize: 10,
        code: '',
        name: '',
        departmentName: '',
        status: ''
      }
      this.loadUsers()
    },
    openCreateDialog() {
      this.dialogTitle = '新增用户'
      this.isEditMode = false
      this.form = createEmptyForm()
      this.selectedPositions = []
      this.dialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.userFormRef) {
          this.$refs.userFormRef.clearValidate()
        }
      })
    },
    async openEditDialog(row) {
      this.dialogTitle = '编辑用户'
      this.isEditMode = true
      const data = await getUser(row[KEYS.name])
      this.form = this.normalizeForm(data)
      this.selectedPositions = this.parsePositions(this.form[KEYS.position])
      this.dialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.userFormRef) {
          this.$refs.userFormRef.clearValidate()
        }
      })
    },
    normalizeForm(data) {
      return {
        ...createEmptyForm(),
        ...data,
        管理员: Boolean(data[KEYS.admin])
      }
    },
    handleDepartmentSelect(code) {
      const department = this.metadata.departments.find(item => item.value === code)
      this.form[KEYS.departmentName] = department ? department.label : ''
      this.form[KEYS.departmentEnglishName] = ''
    },
    handlePositionChange(values) {
      this.selectedPositions = values || []
      this.form[KEYS.position] = this.selectedPositions.join(',')
    },
    parsePositions(value) {
      if (!value) {
        return []
      }
      return String(value)
        .split(',')
        .map(item => item.trim())
        .filter(Boolean)
    },
    formatPositions(value) {
      const items = this.parsePositions(value)
      if (items.length === 0) {
        return ''
      }
      return items.map(item => POSITION_LABELS[item] || item).join('，')
    },
    formatGender(value) {
      if (value === true) {
        return '男'
      }
      if (value === false) {
        return '女'
      }
      return ''
    },
    buildSubmitPayload() {
      return {
        ...this.form,
        管理员: false,
        岗位: this.selectedPositions.join(',')
      }
    },
    handleSubmit() {
      this.$refs.userFormRef.validate(async valid => {
        if (!valid) {
          return
        }

        this.submitLoading = true
        try {
          const payload = this.buildSubmitPayload()
          if (this.isEditMode) {
            await updateUser(this.form[KEYS.name], payload)
          } else {
            await createUser(payload)
          }
          Message.success('保存成功')
          this.dialogVisible = false
          this.loadUsers()
          this.loadMetadata()
        } finally {
          this.submitLoading = false
        }
      })
    },
    async handleDelete(row) {
      await this.$confirm(`确认删除用户 ${row[KEYS.name]} 吗？`, '提示', { type: 'warning' })
      await deleteUser(row[KEYS.name])
      Message.success('删除成功')
      if (this.rows.length === 1 && this.query.pageNum > 1) {
        this.query.pageNum -= 1
      }
      this.loadUsers()
      this.loadMetadata()
    },
    resetUserDialog() {
      this.submitLoading = false
      this.form = createEmptyForm()
      this.selectedPositions = []
    },
    buildPermissionLabelMap() {
      const map = {}
      MENU_PERMISSION_GROUPS.forEach(group => {
        map[group.key] = group.label
        group.children.forEach(child => {
          map[child.key] = child.label
        })
      })
      return map
    },
    isGroupKey(key) {
      return this.permissionGroups.some(group => group.key === key)
    },
    decorateRow(row) {
      const permissionKeys = decodeMenuPermission(row[KEYS.menuPermission])
      const expandedKeys = expandMenuPermissionKeys(permissionKeys)
      return {
        ...row,
        __permissionKeys: permissionKeys,
        __expandedPermissionKeys: expandedKeys,
        __permissionLabels: expandedKeys
          .filter(key => this.permissionLabelMap[key] && !this.isGroupKey(key))
          .map(key => this.permissionLabelMap[key])
      }
    },
    async openPermissionDialog(row) {
      const latest = await getUser(row[KEYS.name])
      this.currentRow = this.decorateRow(latest)
      this.treeExpanded = true
      this.treeCheckStrictly = true
      this.checkedPermissionKeys = this.currentRow.__permissionKeys || []
      this.permissionDialogVisible = true
      this.$nextTick(() => {
        const tree = this.$refs.permissionTree
        if (!tree) {
          return
        }
        tree.setCheckedKeys(this.checkedPermissionKeys)
        this.syncTreeCheckAll()
      })
    },
    resetPermissionDialog() {
      this.currentRow = null
      this.checkedPermissionKeys = []
      this.permissionSaving = false
      this.treeExpanded = true
      this.treeCheckAll = false
      this.treeCheckStrictly = true
    },
    getAllPermissionKeys() {
      return this.permissionGroups.flatMap(group => {
        const childKeys = (group.children || []).map(child => child.key)
        return [group.key].concat(childKeys)
      })
    },
    getTreeRef() {
      return this.$refs.permissionTree
    },
    handleExpandToggle(expanded) {
      const tree = this.getTreeRef()
      if (!tree || !tree.store || !tree.store.nodesMap) {
        return
      }
      Object.keys(tree.store.nodesMap).forEach(key => {
        const node = tree.store.nodesMap[key]
        if (node && node.level > 0) {
          node.expanded = expanded
        }
      })
    },
    handleCheckAllToggle(checked) {
      const tree = this.getTreeRef()
      if (!tree) {
        return
      }
      if (checked) {
        tree.setCheckedKeys(this.getAllPermissionKeys())
      } else {
        tree.setCheckedKeys([])
      }
      this.syncCheckedPermissionKeys()
    },
    handleCheckStrictlyChange() {
      const tree = this.getTreeRef()
      const currentKeys = tree ? tree.getCheckedKeys() : [...this.checkedPermissionKeys]
      this.$nextTick(() => {
        const nextTree = this.getTreeRef()
        if (!nextTree) {
          return
        }
        nextTree.setCheckedKeys(currentKeys)
        this.checkedPermissionKeys = currentKeys
        this.syncTreeCheckAll()
      })
    },
    handleTreeCheck() {
      this.syncCheckedPermissionKeys()
    },
    syncCheckedPermissionKeys() {
      const tree = this.getTreeRef()
      if (!tree) {
        return
      }
      const checked = tree.getCheckedKeys()
      this.checkedPermissionKeys = Array.from(new Set(checked))
      this.syncTreeCheckAll()
    },
    syncTreeCheckAll() {
      const allKeys = this.getAllPermissionKeys()
      this.treeCheckAll = allKeys.length > 0 && allKeys.every(key => this.checkedPermissionKeys.includes(key))
    },
    buildPermissionPayload(row, encodedMenuPermission) {
      return {
        ...row,
        [KEYS.menuPermission]: encodedMenuPermission,
        [KEYS.admin]: Boolean(row[KEYS.admin])
      }
    },
    async submitPermissionUpdate() {
      if (!this.currentRow) {
        return
      }

      this.permissionSaving = true
      try {
        const tree = this.getTreeRef()
        const treeKeys = tree ? tree.getCheckedKeys() : this.checkedPermissionKeys
        const selectedKeys = collectMenuPermissionKeys(treeKeys)
        const encodedMenuPermission = encodeMenuPermission(selectedKeys)
        const payload = this.buildPermissionPayload(this.currentRow, encodedMenuPermission)
        const updated = await updateUser(this.currentRow[KEYS.name], payload)
        const decorated = this.decorateRow(updated)

        this.rows = this.rows.map(item =>
          item[KEYS.id] === decorated[KEYS.id] ? decorated : item
        )

        const profile = getUserProfile()
        if (profile && profile.code === decorated[KEYS.code]) {
          const menuPermissionKeys = decodeMenuPermission(encodedMenuPermission)
          updateUserProfile({
            menuPermission: encodedMenuPermission,
            menuPermissionKeys,
            expandedMenuPermissionKeys: expandMenuPermissionKeys(menuPermissionKeys)
          })
        }

        this.permissionDialogVisible = false
        Message.success('菜单权限已更新')
      } finally {
        this.permissionSaving = false
      }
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

.toolbar__count {
  color: var(--color-muted);
}

.dialog-user {
  display: flex;
  gap: 18px;
  margin-bottom: 18px;
  color: var(--color-text-secondary);
}

.permission-panel {
  border: 1px solid var(--color-border);
  border-radius: 8px;
  padding: 12px 14px;
  background: #fff;
}

.permission-panel__toolbar {
  display: flex;
  align-items: center;
  gap: 18px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.permission-panel__label {
  font-weight: 600;
  color: var(--color-text-primary);
}

.permission-panel__tree {
  max-height: 420px;
  overflow: auto;
  padding: 8px 6px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
}

.permission-panel__tree ::v-deep .el-tree-node__content {
  height: 32px;
}

.permission-panel__tree ::v-deep .el-tree-node__expand-icon {
  color: #909399;
}

.permission-panel__tree ::v-deep .el-tree-node__expand-icon.is-leaf {
  color: transparent;
}

.permission-panel__tree ::v-deep .el-tree-node.is-current > .el-tree-node__content {
  background: transparent;
}

.permission-panel__tree ::v-deep .el-tree-node__children .el-tree-node__content {
  padding-left: 26px !important;
}
</style>
