import { listDepartments } from '@/api/department'
import { regionCountriesList } from '@/api/regioncountry'
import { customerList } from '@/api/customer'
import { listUsers } from '@/api/user'
import { getUserProfile } from '@/utils/auth'
import { listPriceClauses } from '@/api/priceClause'
import { listForeignExchangeRates } from '@/api/foreignExchangeRate'
import { listShippingPorts } from '@/api/shippingPort'
import { listDestinationPorts } from '@/api/destinationPort'
import { listCompanyNames } from '@/api/companyName'
import { listSignReviewRules } from '@/api/signReviewRule'
import { createApprovalTask, getApprovalTaskByDocument, updateApprovalTask } from '@/api/approvalTask'
import { createMessageCenter } from '@/api/messageCenter'
import { getViewFormatColumns, saveViewFormatColumns } from '@/api/viewFormat'
import {
  createQuoteEntry,
  getQuoteEntry,
  listQuoteEntries,
  updateQuoteEntry
} from '@/api/quoteEntry'

const DETAIL_VIEW_NAME = 'TFrmBjd.View1'

const CUSTOMER_FIELD_ALIASES = {
  客户编号: ['客户编号', '客户ID'],
  客户简称: ['客户简称'],
  客户名称: ['客户名称'],
  客户联系人: ['客户联系人'],
  客户地址: ['客户地址'],
  客户电话: ['客户电话'],
  客户传真: ['客户传真'],
  电子邮件: ['电子邮件'],
  国别: ['国别', '客户国家']
}

const DETAIL_COLUMN_DEFINITIONS = [
  { fldName: '序号', fieldKey: '序号', colCaption: '序号', colIndex: 0, colWidth: 80, colVisible: 1, editorType: 'input' },
  { fldName: '客户商品编号', fieldKey: '客户商品编号', colCaption: '客户商品编号', colIndex: 1, colWidth: 120, colVisible: 1, editorType: 'input' },
  { fldName: '产品编号', fieldKey: '产品编号', colCaption: '产品编号', colIndex: 2, colWidth: 120, colVisible: 1, editorType: 'input' },
  { fldName: '产品类别', fieldKey: '产品类别', colCaption: '产品类别', colIndex: 3, colWidth: 180, colVisible: 1, editorType: 'input' },
  { fldName: '产品名称', fieldKey: '产品名称', colCaption: '产品名称', colIndex: 4, colWidth: 150, colVisible: 1, editorType: 'input' },
  { fldName: '产品规格', fieldKey: '产品规格', colCaption: '产品规格', colIndex: 5, colWidth: 140, colVisible: 1, editorType: 'input' },
  { fldName: '参考图片', fieldKey: '参考图片', colCaption: '参考图片', colIndex: 6, colWidth: 120, colVisible: 1, editorType: 'image' },
  { fldName: '花型名称', fieldKey: '花型名称', colCaption: '花型名称', colIndex: 7, colWidth: 140, colVisible: 1, editorType: 'input' },
  { fldName: '花型英文名称', fieldKey: '花型英文名称', colCaption: '花型英文名称', colIndex: 8, colWidth: 160, colVisible: 1, editorType: 'input' },
  { fldName: '颜色', fieldKey: '颜色', colCaption: '颜色', colIndex: 9, colWidth: 100, colVisible: 1, editorType: 'input' },
  { fldName: '面料要求', fieldKey: '面料要求', colCaption: '面料要求', colIndex: 10, colWidth: 160, colVisible: 1, editorType: 'input' },
  { fldName: '做工要求', fieldKey: '做工要求', colCaption: '做工要求', colIndex: 11, colWidth: 160, colVisible: 1, editorType: 'input' },
  { fldName: '包装要求', fieldKey: '包装要求', colCaption: '包装要求', colIndex: 12, colWidth: 160, colVisible: 1, editorType: 'input' },
  { fldName: '产品单价', fieldKey: '产品单价', colCaption: '产品单价', colIndex: 13, colWidth: 100, colVisible: 1, editorType: 'input' },
  { fldName: '含佣', fieldKey: '含佣', colCaption: '含佣', colIndex: 14, colWidth: 90, colVisible: 1, editorType: 'input' },
  { fldName: '报价人', fieldKey: '报价人', colCaption: '报价人', colIndex: 15, colWidth: 100, colVisible: 1, editorType: 'select-user' },
  { fldName: '报价有效期', fieldKey: '报价有效期', colCaption: '报价有效期', colIndex: 16, colWidth: 160, colVisible: 1, editorType: 'date' },
  { fldName: '起订量', fieldKey: '起订量', colCaption: '起订量', colIndex: 17, colWidth: 100, colVisible: 1, editorType: 'input' }
]

function padQuoteSequence(value) {
  return String(value).padStart(4, '0')
}

function createEmptyForm() {
  return {
    ID: null,
    报价单号: '',
    日期: '',
    国别: '',
    客户编号: '',
    客户简称: '',
    客户名称: '',
    客户联系人: '',
    客户地址: '',
    客户电话: '',
    客户传真: '',
    电子邮件: '',
    外币币别: '',
    折人民币汇率: '',
    录入员: '',
    价格条款: '',
    起运港口: '',
    目的港口: '',
    本公司名称: '',
    部门编号: '',
    部门名称: '',
    业务员编号: '',
    业务员名称: '',
    打印: null,
    提交: null,
    签审状态: '未提交',
    使用人员: '',
    备注: ''
  }
}

function createEmptyDetail() {
  return {
    ID: null,
    序号: '',
    客户商品编号: '',
    产品编号: '',
    类别: '',
    产品类别: '',
    花型名称: '',
    花型英文名称: '',
    产品规格: '',
    面料要求: '',
    做工要求: '',
    包装要求: '',
    价格条件: '',
    产品单价: '',
    含佣: '',
    报价人: '',
    报价有效期: '',
    起订量: '',
    颜色: '',
    产品名称: '',
    参考图片: null,
    __referenceImagePreview: ''
  }
}

function createDefaultDetailColumnConfigs() {
  return DETAIL_COLUMN_DEFINITIONS.map(item => ({
    fldName: item.fldName,
    fieldKey: item.fieldKey,
    colCaption: item.colCaption,
    colIndex: item.colIndex,
    colWidth: item.colWidth,
    colVisible: item.colVisible,
    editorType: item.editorType,
    viewName: DETAIL_VIEW_NAME
  }))
}

function createEmptySubmitApprovalForm() {
  return {
    selectedUsers: [],
    approvalLeader: '',
    subject: '',
    remark: ''
  }
}

function normalizeNullableNumberFields(payload, fields) {
  fields.forEach(field => {
    if (payload[field] === '') {
      payload[field] = null
    }
  })
}

function normalizeSignedDateForStorage(value) {
  if (value === undefined || value === null) {
    return ''
  }
  const text = String(value).trim()
  if (!text) {
    return ''
  }
  const datePart = text.includes(' ') ? text.split(' ')[0] : text
  return `${datePart} 00:00:00`
}

function formatSignedDateForForm(value) {
  if (value === undefined || value === null) {
    return ''
  }
  const text = String(value).trim()
  if (!text) {
    return ''
  }
  return text.slice(0, 10)
}

function sanitizeHeader(header, preserveId = false) {
  const payload = Object.assign({}, header)
  if (!preserveId) {
    delete payload.ID
  }
  payload['日期'] = normalizeSignedDateForStorage(payload['日期'])
  normalizeNullableNumberFields(payload, ['折人民币汇率'])
  return payload
}

function sanitizeDetail(detail) {
  const payload = Object.assign({}, detail)
  delete payload.ID
  delete payload.__referenceImagePreview
  payload['报价有效期'] = normalizeSignedDateForStorage(payload['报价有效期'])
  normalizeNullableNumberFields(payload, ['产品单价', '含佣', '起订量'])
  return payload
}

export default {
  data() {
    return {
      departmentLoading: false,
      countryLoading: false,
      customerLoading: false,
      userLoading: false,
      priceClauseLoading: false,
      foreignExchangeRateLoading: false,
      shippingPortLoading: false,
      destinationPortLoading: false,
      companyLoading: false,
      signReviewRulesLoading: false,
      loading: false,
      submitLoading: false,
      detailColumnSaving: false,
      rows: [],
      departments: [],
      countries: [],
      customers: [],
      users: [],
      priceClauses: [],
      foreignExchangeRates: [],
      shippingPorts: [],
      destinationPorts: [],
      companyNames: [],
      signReviewRules: [],
      submitApprovalVisible: false,
      dialogTitle: '',
      viewMode: false,
      form: createEmptyForm(),
      submitApprovalForm: createEmptySubmitApprovalForm(),
      details: [],
      detailColumnConfigs: createDefaultDetailColumnConfigs(),
      columnSettingSelection: [],
      detailTableVersion: 0,
      detailColumnSaveTimer: null,
      draggedColumnFldName: '',
      rules: {
        报价单号: [{ required: true, message: '请输入报价单号', trigger: 'blur' }]
      }
    }
  },
  computed: {
    orderedAllDetailColumns() {
      return [...this.detailColumnConfigs].sort((a, b) => a.colIndex - b.colIndex)
    },
    visibleDetailColumns() {
      return this.orderedAllDetailColumns.filter(column => Number(column.colVisible) === 1)
    },
    detailTableRenderKey() {
      const signature = this.orderedAllDetailColumns
        .map(column => `${column.fldName}:${column.colIndex}:${column.colVisible}:${column.colWidth}`)
        .join('|')
      return `${this.detailTableVersion}-${signature}`
    }
  },
  beforeDestroy() {
    if (this.detailColumnSaveTimer) {
      clearTimeout(this.detailColumnSaveTimer)
    }
  },
  methods: {
    async loadInitialData() {
      await Promise.all([
        this.loadDepartments(),
        this.loadCountries(),
        this.loadCustomers(),
        this.loadUsers(),
        this.loadPriceClauses(),
        this.loadForeignExchangeRates(),
        this.loadShippingPorts(),
        this.loadDestinationPorts(),
        this.loadCompanyNames(),
        this.loadSignReviewRules(),
        this.loadDetailColumnConfigs(),
        this.loadData()
      ])
    },
    async loadData() {
      this.loading = true
      try {
        const result = await listQuoteEntries({
          pageNum: 1,
          pageSize: 200
        })
        this.rows = result.list || []
      } finally {
        this.loading = false
      }
    },
    async loadDepartments() {
      this.departmentLoading = true
      try {
        const result = await listDepartments({ pageNum: 1, pageSize: 200 })
        this.departments = result.list || []
      } finally {
        this.departmentLoading = false
      }
    },
    async loadCountries() {
      this.countryLoading = true
      try {
        this.countries = await regionCountriesList()
      } finally {
        this.countryLoading = false
      }
    },
    async loadCustomers() {
      this.customerLoading = true
      try {
        this.customers = await customerList()
      } finally {
        this.customerLoading = false
      }
    },
    async loadUsers() {
      this.userLoading = true
      try {
        const result = await listUsers({ pageNum: 1, pageSize: 500 })
        this.users = result.list || []
      } finally {
        this.userLoading = false
      }
    },
    async loadPriceClauses() {
      this.priceClauseLoading = true
      try {
        this.priceClauses = await listPriceClauses()
      } finally {
        this.priceClauseLoading = false
      }
    },
    async loadForeignExchangeRates() {
      this.foreignExchangeRateLoading = true
      try {
        this.foreignExchangeRates = await listForeignExchangeRates()
      } finally {
        this.foreignExchangeRateLoading = false
      }
    },
    async loadShippingPorts() {
      this.shippingPortLoading = true
      try {
        this.shippingPorts = await listShippingPorts()
      } finally {
        this.shippingPortLoading = false
      }
    },
    async loadDestinationPorts() {
      this.destinationPortLoading = true
      try {
        this.destinationPorts = await listDestinationPorts()
      } finally {
        this.destinationPortLoading = false
      }
    },
    async loadCompanyNames() {
      this.companyLoading = true
      try {
        this.companyNames = await listCompanyNames()
      } finally {
        this.companyLoading = false
      }
    },
    async loadSignReviewRules() {
      this.signReviewRulesLoading = true
      try {
        this.signReviewRules = await listSignReviewRules()
      } finally {
        this.signReviewRulesLoading = false
      }
    },
    async loadDetailColumnConfigs() {
      try {
        const result = await getViewFormatColumns(DETAIL_VIEW_NAME)
        this.detailColumnConfigs = this.mergeDetailColumnConfigs(result || [])
        this.syncColumnSettingSelection()
      } catch (error) {
        this.detailColumnConfigs = createDefaultDetailColumnConfigs()
        this.syncColumnSettingSelection()
      }
    },
    mergeDetailColumnConfigs(configs) {
      const storedMap = {}
      ;(configs || []).forEach(item => {
        if (item && item.fldName) {
          storedMap[item.fldName] = item
        }
      })
      return createDefaultDetailColumnConfigs().map(column => {
        const stored = storedMap[column.fldName] || {}
        return {
          fldName: column.fldName,
          fieldKey: column.fieldKey,
          colCaption: stored.colCaption || column.colCaption,
          colIndex: Number.isFinite(Number(stored.colIndex)) ? Number(stored.colIndex) : column.colIndex,
          colWidth: Number.isFinite(Number(stored.colWidth)) ? Number(stored.colWidth) : column.colWidth,
          colVisible: Number(stored.colVisible) === 0 ? 0 : 1,
          editorType: column.editorType,
          viewName: DETAIL_VIEW_NAME
        }
      }).sort((a, b) => a.colIndex - b.colIndex)
    },
    buildDetailColumnPayload() {
      return this.orderedAllDetailColumns.map((column, index) => ({
        fldName: column.fldName,
        colCaption: column.colCaption,
        colIndex: index,
        colWidth: Number(column.colWidth) || 80,
        colVisible: Number(column.colVisible) === 0 ? 0 : 1
      }))
    },
    scheduleSaveDetailColumns() {
      if (this.detailColumnSaveTimer) {
        clearTimeout(this.detailColumnSaveTimer)
      }
      this.detailColumnSaveTimer = setTimeout(() => {
        this.persistDetailColumns()
      }, 500)
    },
    syncColumnSettingSelection() {
      this.columnSettingSelection = this.orderedAllDetailColumns
        .filter(column => Number(column.colVisible) === 1)
        .map(column => column.fldName)
    },
    refreshDetailTable() {
      this.detailTableVersion += 1
      this.$nextTick(() => {
        if (this.$refs.detailTable) {
          this.$refs.detailTable.doLayout()
        }
      })
    },
    async persistDetailColumns() {
      this.detailColumnSaveTimer = null
      this.detailColumnSaving = true
      try {
        await saveViewFormatColumns(DETAIL_VIEW_NAME, this.buildDetailColumnPayload())
        this.refreshDetailTable()
      } catch (error) {
        this.$message.error('列配置保存失败，已保留当前页面效果')
      } finally {
        this.detailColumnSaving = false
      }
    },
    handleVisibleColumnChange(selectedFldNames) {
      const selectedSet = new Set(selectedFldNames || [])
      this.columnSettingSelection = Array.from(selectedSet)
      this.detailColumnConfigs = this.detailColumnConfigs.map(column => ({
        ...column,
        colVisible: selectedSet.has(column.fldName) ? 1 : 0
      }))
      this.refreshDetailTable()
      this.scheduleSaveDetailColumns()
    },
    handleDetailColumnResize(newWidth, oldWidth, column) {
      const columnKey = column && column.columnKey ? column.columnKey : ''
      if (!columnKey) {
        return
      }
      this.detailColumnConfigs = this.detailColumnConfigs.map(item => (
        item.fldName === columnKey ? { ...item, colWidth: Number(newWidth) || item.colWidth } : item
      ))
      this.scheduleSaveDetailColumns()
    },
    handleColumnDragStart(fldName, event) {
      this.draggedColumnFldName = fldName
      if (event && event.dataTransfer) {
        event.dataTransfer.effectAllowed = 'move'
        event.dataTransfer.setData('text/plain', fldName)
      }
    },
    handleColumnDragOver(fldName, event) {
      if (event && event.dataTransfer) {
        event.dataTransfer.dropEffect = 'move'
      }
    },
    handleColumnDrop(targetFldName) {
      const sourceFldName = this.draggedColumnFldName
      if (!sourceFldName || sourceFldName === targetFldName) {
        return
      }
      const columns = [...this.orderedAllDetailColumns]
      const sourceIndex = columns.findIndex(column => column.fldName === sourceFldName)
      const targetIndex = columns.findIndex(column => column.fldName === targetFldName)
      if (sourceIndex < 0 || targetIndex < 0) {
        return
      }
      const [sourceColumn] = columns.splice(sourceIndex, 1)
      columns.splice(targetIndex, 0, sourceColumn)
      this.detailColumnConfigs = columns.map((column, index) => ({ ...column, colIndex: index }))
      this.draggedColumnFldName = ''
      this.refreshDetailTable()
      this.scheduleSaveDetailColumns()
    },
    handleColumnDragEnd() {
      this.draggedColumnFldName = ''
    },
    getCustomerField(customer, fieldName) {
      const aliases = CUSTOMER_FIELD_ALIASES[fieldName] || [fieldName]
      for (const key of aliases) {
        const value = customer && customer[key]
        if (value !== undefined && value !== null && String(value).trim() !== '') {
          return value
        }
      }
      return ''
    },
    findCustomerByShortName(shortName) {
      if (!shortName) {
        return null
      }
      return this.customers.find(item => this.getCustomerField(item, '客户简称') === shortName) || null
    },
    getCurrentQuoteUserName() {
      const profile = getUserProfile() || {}
      return profile.userName || ''
    },
    getUserDisplayName(user) {
      if (!user) {
        return ''
      }
      return user['姓名'] || user.name || user.userName || ''
    },
    getDocumentName() {
      return '报价单'
    },
    getDefaultSubmitApprovalLeader() {
      const documentName = this.getDocumentName()
      const matchedRule = (this.signReviewRules || []).find(item => item && item['单据名称'] === documentName)
      return matchedRule ? (matchedRule['一级签审'] || '') : ''
    },
    getDefaultSubmitApprovalSubject() {
      const quoteNo = this.form['报价单号'] || ''
      return `${this.getCurrentQuoteUserName()}@${this.getDocumentName()}：${quoteNo}`
    },
    isSubmitted() {
      return this.form['提交'] === 1 || String(this.form['提交']) === '1'
    },
    getSubmitButtonText() {
      return this.isSubmitted() ? '撤销提交' : '提交'
    },
    buildQuoteEntryPayload(isEdit, overrides = {}) {
      return {
        header: Object.assign(sanitizeHeader(this.form, isEdit), overrides),
        details: this.details
          .map(item => sanitizeDetail(item))
          .filter(item => Object.keys(item).some(key => item[key] !== null && item[key] !== ''))
      }
    },
    handleSubmitButtonClick() {
      if (this.isSubmitted()) {
        this.handleCancelSubmit()
        return
      }
      this.handleSubmitApproval()
    },
    buildCancelSubmitRemark() {
      return `${this.$moment().format('YY-MM-DD HH:mm')} ${this.getCurrentQuoteUserName()} 撤销提交.`
    },
    async getApprovalTaskForCurrentQuote() {
      const quoteNo = this.form['报价单号'] || ''
      if (!quoteNo) {
        this.$message.warning('未找到报价单号')
        return null
      }
      const approvalTask = await getApprovalTaskByDocument({
        单据名称: '报价单',
        单据号码: quoteNo
      })
      if (!approvalTask || !approvalTask['任务ID']) {
        return null
      }
      return approvalTask
    },
    buildApprovalTaskUpdatePayload(approvalTask, overrides = {}) {
      return Object.assign({}, approvalTask, {
        单据名称: approvalTask['单据名称'] || '报价单',
        单据号码: approvalTask['单据号码'] || this.form['报价单号']
      }, overrides)
    },
    async handleCancelSubmit() {
      if (!this.form.ID) {
        this.$message.warning('当前报价单未保存，无法撤销提交')
        return
      }

      this.submitLoading = true
      try {
        const currentTime = this.$moment().format('YYYY-MM-DD HH:mm:ss')
        const approvalTask = await this.getApprovalTaskForCurrentQuote()
        if (!approvalTask) {
          this.$message.warning('未找到对应签审任务，无法撤销提交')
          return
        }

        const quotePayload = this.buildQuoteEntryPayload(true, {
          提交: 0,
          签审状态: '未提交'
        })
        await updateQuoteEntry(this.form.ID, quotePayload)

        const approvalTaskPayload = this.buildApprovalTaskUpdatePayload(approvalTask, {
          更新时间: currentTime,
          已删除: 1,
          备注: this.buildCancelSubmitRemark()
        })

        await updateApprovalTask(approvalTask['任务ID'], approvalTaskPayload)

        this.$set(this.form, '提交', 0)
        this.$set(this.form, '签审状态', '未提交')
        this.$message.success('撤销提交成功')
      } finally {
        this.submitLoading = false
      }
    },
    createDetailRow() {
      const detail = createEmptyDetail()
      detail['报价人'] = this.getCurrentQuoteUserName()
      return detail
    },
    fillDetailDefaultUsers(row) {
      if (!row) {
        return
      }
      if (!row['报价人']) {
        this.$set(row, '报价人', this.getCurrentQuoteUserName())
      }
    },
    handleCustomerShortNameChange(value) {
      const customer = this.findCustomerByShortName(value)
      if (!customer) {
        return
      }
      Object.keys(CUSTOMER_FIELD_ALIASES).forEach(fieldName => {
        const fieldValue = this.getCustomerField(customer, fieldName)
        if (fieldValue !== '') {
          this.$set(this.form, fieldName, fieldValue)
        }
      })
    },
    async handleReferenceImageChange(row, file) {
      const rawFile = file && file.raw ? file.raw : null
      if (!row || !rawFile) {
        return
      }
      const dataUrl = await this.readFileAsDataUrl(rawFile)
      row['参考图片'] = dataUrl
      row.__referenceImagePreview = dataUrl
    },
    clearReferenceImage(row) {
      if (!row) {
        return
      }
      row['参考图片'] = null
      row.__referenceImagePreview = ''
    },
    readFileAsDataUrl(file) {
      return new Promise((resolve, reject) => {
        const reader = new FileReader()
        reader.onload = () => resolve(reader.result)
        reader.onerror = () => reject(reader.error || new Error('读取图片失败'))
        reader.readAsDataURL(file)
      })
    },
    normalizeReferenceImageValue(value) {
      if (value === undefined || value === null || value === '') {
        return ''
      }
      if (typeof value === 'string') {
        const text = value.trim()
        if (!text) {
          return ''
        }
        if (text.startsWith('data:image/')) {
          return text
        }
        if (/^https?:\/\//i.test(text)) {
          return text
        }
        if (this.isBase64ImageText(text)) {
          return `data:${this.guessImageMimeTypeFromBase64(text)};base64,${text}`
        }
        return ''
      }
      if (Array.isArray(value)) {
        return this.buildReferenceImageDataUrl(value)
      }
      if (value && Array.isArray(value.data)) {
        return this.buildReferenceImageDataUrl(value.data)
      }
      return ''
    },
    isBase64ImageText(value) {
      return /^[A-Za-z0-9+/=]+$/.test(value) && value.length % 4 === 0
    },
    guessImageMimeTypeFromBase64(base64) {
      if (base64.startsWith('/9j/')) {
        return 'image/jpeg'
      }
      if (base64.startsWith('iVBORw0KGgo')) {
        return 'image/png'
      }
      if (base64.startsWith('R0lGOD')) {
        return 'image/gif'
      }
      if (base64.startsWith('UklGR')) {
        return 'image/webp'
      }
      if (base64.startsWith('Qk')) {
        return 'image/bmp'
      }
      return 'image/jpeg'
    },
    buildReferenceImageDataUrl(bytes) {
      if (!Array.isArray(bytes) || bytes.length === 0) {
        return ''
      }
      const chunkSize = 0x8000
      let binary = ''
      for (let index = 0; index < bytes.length; index += chunkSize) {
        const chunk = bytes.slice(index, index + chunkSize)
        binary += String.fromCharCode.apply(null, chunk)
      }
      const base64 = btoa(binary)
      return `data:${this.guessImageMimeTypeFromBase64(base64)};base64,${base64}`
    },
    findDepartmentByName(departmentName) {
      if (!departmentName) {
        return null
      }
      return this.departments.find(item => item['部门名称'] === departmentName) || null
    },
    applyCurrentUserFields() {
      const profile = getUserProfile() || {}
      const departmentName = profile.departmentName || this.form['部门名称'] || ''
      const department = this.findDepartmentByName(departmentName)
      const departmentCode = department ? (department['部门编号'] || '') : (this.form['部门编号'] || '')
      const userName = profile.userName || this.form['业务员名称'] || ''
      const userCode = profile.code || this.form['业务员编号'] || ''

      this.$set(this.form, '业务员名称', userName)
      this.$set(this.form, '业务员编号', userCode)
      this.$set(this.form, '录入员', userName)
      this.$set(this.form, '部门名称', departmentName)
      this.$set(this.form, '部门编号', departmentCode)
    },
    generateQuoteNo() {
      const now = new Date()
      const year = String(now.getFullYear()).slice(-2)
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const prefix = `UV${year}${month}`
      const maxSequence = (this.rows || []).reduce((max, item) => {
        const quoteNo = item && item['报价单号'] ? String(item['报价单号']).trim() : ''
        if (!quoteNo.startsWith(prefix)) {
          return max
        }
        const suffix = quoteNo.slice(prefix.length)
        if (!/^\d{4}$/.test(suffix)) {
          return max
        }
        return Math.max(max, Number(suffix))
      }, 0)
      return `${prefix}${padQuoteSequence(maxSequence + 1)}`
    },
    handleBackToList() {
      this.$router.push('/quote-entries')
    },
    resetDialog() {
      this.form = createEmptyForm()
      this.details = []
      this.viewMode = false
      if (this.$refs.formRef) {
        this.$refs.formRef.resetFields()
      }
    },
    async openPageForm(id) {
      if (!id) {
        this.$message.warning('未找到报价单ID')
        this.$router.replace('/quote-entries')
        return
      }
      this.resetDialog()
      this.viewMode = false
      this.dialogTitle = '编辑报价单'
      const result = await getQuoteEntry(id)
      this.form = Object.assign(createEmptyForm(), result.header || {})
      this.$set(this.form, '日期', formatSignedDateForForm(this.form['日期']))
      this.applyCurrentUserFields()
      this.details = (result.details || []).map(item => {
        const detail = Object.assign(createEmptyDetail(), item)
        detail['报价有效期'] = formatSignedDateForForm(detail['报价有效期'])
        detail.__referenceImagePreview = this.normalizeReferenceImageValue(detail['参考图片'])
        this.fillDetailDefaultUsers(detail)
        return detail
      })
      if (this.details.length === 0) {
        this.details = [this.createDetailRow()]
      }
      this.refreshDetailTable()
    },
    handleSubmitApproval() {
      const quoteNo = this.form['报价单号'] || ''
      if (!quoteNo) {
        this.$message.warning('请先填写报价单号后再提交')
        return
      }
      const approvalLeader = this.getDefaultSubmitApprovalLeader()
      this.submitApprovalForm = {
        selectedUsers: approvalLeader ? [approvalLeader] : [],
        approvalLeader,
        subject: this.getDefaultSubmitApprovalSubject(),
        remark: ''
      }
      this.submitApprovalVisible = truegetDefaultSubmitApprovalSubject
    },
    async handleSubmitApprovalConfirm() {
      await this.$refs.formRef.validate()
      this.applyCurrentUserFields()
      this.submitLoading = true
      try {
        const currentTime = this.$moment().format('YYYY-MM-DD HH:mm:ss')
        const isEdit = !!this.form.ID
        const payload = this.buildQuoteEntryPayload(isEdit, { 提交: 1, 签审状态: '待审' })
        if (isEdit) {
          await updateQuoteEntry(this.form.ID, payload)
        } else {
          await createQuoteEntry(payload)
          for (const receiver of this.submitApprovalForm.selectedUsers) {
            await createMessageCenter({
              收信人: receiver,
              消息内容: this.submitApprovalForm.subject,
              消息类型: '通知',
              发信人: this.getCurrentQuoteUserName(),
              发送时间: currentTime,
              是否已读: null,
              读取时间: null,
              单据名称: '报价单',
              单据号码: this.form['报价单号'],
              消息备注: this.submitApprovalForm.remark || ''
            })
          }
        }

        await createApprovalTask({
          任务ID: crypto.randomUUID(),
          单据名称: '报价单',
          实体表名: '报价单',
          单据主键: '报价单号',
          单据号码: this.form['报价单号'],
          订单号: null,
          金额: null,
          签审摘要: this.submitApprovalForm.subject,
          签审级别: 1,
          申请日期: currentTime,
          申请人: this.getCurrentQuoteUserName(),
          当前主审人: this.submitApprovalForm.approvalLeader || '',
          是否已审: null,
          签审日期: null,
          签审签名: null,
          签审结论: null,
          签审意见: this.submitApprovalForm.remark || '',
          已删除: null,
          提交: null,
          备注: null,
          完成: null,
          选择: null,
          币别: this.form['外币币别'],
          更新时间: currentTime,
          服务器地区: '中国',
          数量: null,
          客户简称: this.form['客户简称']
        })

        this.$set(this.form, '提交', 1)
        this.submitApprovalVisible = false
        this.$message.success('提交成功')
        this.$router.push('/quote-entries')
      } finally {
        this.submitLoading = false
      }
    },
    handleSubmitApprovalCancel() {
      this.submitApprovalVisible = false
    },
    addDetailRow() {
      this.details.push(this.createDetailRow())
    },
    removeDetailRow(index) {
      this.details.splice(index, 1)
      // if (this.details.length === 0) {
      //   this.details.push(this.createDetailRow())
      // }
    },
    async handleSubmit() {
      if (this.isSubmitted()) {
        this.$message.warning('已提交单据不允许保存')
        return
      }
      await this.$refs.formRef.validate()
      this.applyCurrentUserFields()
      this.submitLoading = true
      try {
        const isEdit = !!this.form.ID
        const payload = this.buildQuoteEntryPayload(isEdit)
        if (isEdit) {
          await updateQuoteEntry(this.form.ID, payload)
        } else {
          await createQuoteEntry(payload)
        }
        this.$message.success('保存成功')
        this.$router.push('/quote-entries')
      } finally {
        this.submitLoading = false
      }
    }
  }
}
