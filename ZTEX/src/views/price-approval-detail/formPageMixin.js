import {
  addPriceApprovalDetail,
  getPriceApprovalDetail,
  listPriceApprovalDetails,
  updatePriceApprovalDetail
} from '@/api/priceApprovalDetail'
import { listUsers } from '@/api/user'
import { listSignReviewRules } from '@/api/signReviewRule'
import { createApprovalTask, getApprovalTaskByDocument, updateApprovalTask } from '@/api/approvalTask'
import { createMessageCenter } from '@/api/messageCenter'
import { getUserProfile } from '@/utils/auth'
import { generatePriceBatch } from '@/utils/priceApprovalBatch'

const PRICE_APPROVAL_PAGE_SIZE = 200

export const FORM_FIELDS = [
  { key: '面料', label: '面料' },
  { key: '做工', label: '做工' },
  { key: '包装', label: '包装' },
  { key: '尺寸', label: '尺寸' },
  { key: '门幅', label: '门幅' },
  { key: '胚布', label: '胚布' },
  { key: '缩率', label: '缩率' },
  { key: '染费', label: '染费' },
  { key: '防水', label: '防水' },
  { key: '覆膜', label: '覆膜' },
  { key: '面料价格', label: '面料价格' },
  { key: '用料', label: '用料' },
  { key: '腰', label: '腰' },
  { key: '扣', label: '扣' },
  { key: '铁/铅线/流', label: '铁/铅线/流' },
  { key: '挂钩', label: '挂钩' },
  { key: '洗标', label: '洗标' },
  { key: '袋子', label: '袋子' },
  { key: '彩卡', label: '彩卡' },
  { key: '纸箱', label: '纸箱' },
  { key: '产品做工', label: '产品做工' },
  { key: '利润', label: '利润' },
  { key: '报价', label: '报价' }
]

function createEmptyForm() {
  const form = FORM_FIELDS.reduce((result, field) => {
    result[field.key] = ''
    return result
  }, {})
  form.ID = null
  form.uuid = ''
  form.提交 = null
  form.签审状态 = '未提交'
  return form
}

function createEmptySubmitApprovalForm() {
  return {
    selectedUsers: [],
    approvalLeader: '',
    subject: '',
    remark: ''
  }
}

export default {
  data() {
    return {
      dialogTitle: '',
      loading: false,
      submitLoading: false,
      userLoading: false,
      signReviewRulesLoading: false,
      formRenderKey: 0,
      formFields: FORM_FIELDS,
      form: createEmptyForm(),
      rules: {},
      users: [],
      signReviewRules: [],
      submitApprovalVisible: false,
      submitApprovalForm: createEmptySubmitApprovalForm()
    }
  },
  computed: {
    extraActions() {
      return this.getExtraActions()
    }
  },
  methods: {
    getExtraActions() {
      return []
    },
    getEntityId(entity) {
      if (!entity) {
        return null
      }
      return entity.id || entity.ID || null
    },
    getDocumentName() {
      return '价格审批表明细'
    },
    getEntityTableName() {
      return '价格审批表明细'
    },
    getDocumentPrimaryKey() {
      return 'uuid'
    },
    getDocumentCode() {
      return this.form.uuid || ''
    },
    getCurrentUserName() {
      const profile = getUserProfile() || {}
      return profile.userName || ''
    },
    getUserDisplayName(user) {
      if (!user) {
        return ''
      }
      return user['姓名'] || user.name || user.userName || ''
    },
    getDefaultSubmitApprovalLeader() {
      const matchedRule = (this.signReviewRules || []).find(item => item && item['单据名称'] === this.getDocumentName())
      return matchedRule ? (matchedRule['一级签审'] || '') : ''
    },
    getDefaultSubmitApprovalSubject() {
      return `${this.getCurrentUserName()}@${this.getDocumentName()}：${this.getDocumentCode()}`
    },
    isSubmitted() {
      return this.form['提交'] === 1 || String(this.form['提交']) === '1'
    },
    getSubmitButtonText() {
      return this.isSubmitted() ? '撤销提交' : '提交'
    },
    handleBackToList() {
      this.$router.push('/price-approval-detail')
    },
    async loadApprovalBaseData() {
      await Promise.all([
        this.loadUsers(),
        this.loadSignReviewRules()
      ])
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
    async loadSignReviewRules() {
      this.signReviewRulesLoading = true
      try {
        this.signReviewRules = await listSignReviewRules()
      } finally {
        this.signReviewRulesLoading = false
      }
    },
    refreshFormRenderKey() {
      this.formRenderKey += 1
    },
    resetForm() {
      this.form = createEmptyForm()
      this.submitApprovalVisible = false
      this.submitApprovalForm = createEmptySubmitApprovalForm()
      this.refreshFormRenderKey()
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate()
        }
      })
    },
    normalizeDetail(source) {
      return Object.assign(createEmptyForm(), source || {})
    },
    async initializeCreatePage() {
      await this.loadApprovalBaseData()
      this.resetForm()
      this.dialogTitle = '新增明细'
    },
    async initializeEditPage() {
      const id = this.$route.params.id
      if (!id) {
        this.$message.warning('未找到明细ID')
        this.handleBackToList()
        return
      }

      this.dialogTitle = '编辑明细'
      this.loading = true
      try {
        await this.loadApprovalBaseData()
        const result = await getPriceApprovalDetail(id)
        if (!result) {
          this.$message.warning('未找到对应明细')
          this.handleBackToList()
          return
        }
        this.form = this.normalizeDetail(result)
        this.refreshFormRenderKey()
      } catch (error) {
        this.$message.error('加载明细失败')
        this.handleBackToList()
      } finally {
        this.loading = false
      }
    },
    handleSubmitButtonClick() {
      if (this.isSubmitted()) {
        this.handleCancelSubmit()
        return
      }
      this.handleSubmitApproval()
    },
    handleSubmitApproval() {
      const documentCode = this.getDocumentCode()
      if (!documentCode) {
        this.$message.warning('请先保存生成uuid后再提交')
        return
      }
      const approvalLeader = this.getDefaultSubmitApprovalLeader()
      this.submitApprovalForm = {
        selectedUsers: approvalLeader ? [approvalLeader] : [],
        approvalLeader,
        subject: this.getDefaultSubmitApprovalSubject(),
        remark: ''
      }
      this.submitApprovalVisible = true
    },
    handleSubmitApprovalCancel() {
      this.submitApprovalVisible = false
    },
    buildCancelSubmitRemark() {
      return `${this.$moment().format('YY-MM-DD HH:mm')} ${this.getCurrentUserName()} 撤销提交.`
    },
    async getApprovalTaskForCurrentDocument() {
      const documentCode = this.getDocumentCode()
      if (!documentCode) {
        this.$message.warning('未找到当前单据标识')
        return null
      }
      const approvalTask = await getApprovalTaskByDocument({
        单据名称: this.getDocumentName(),
        单据号码: documentCode
      })
      if (!approvalTask || !approvalTask['任务ID']) {
        return null
      }
      return approvalTask
    },
    buildApprovalTaskUpdatePayload(approvalTask, overrides = {}) {
      return Object.assign({}, approvalTask, {
        单据名称: approvalTask['单据名称'] || this.getDocumentName(),
        单据号码: approvalTask['单据号码'] || this.getDocumentCode()
      }, overrides)
    },
    async handleCancelSubmit() {
      const entityId = this.getEntityId(this.form)
      if (!entityId) {
        this.$message.warning('当前明细未保存，无法撤销提交')
        return
      }

      this.submitLoading = true
      try {
        const currentTime = this.$moment().format('YYYY-MM-DD HH:mm:ss')
        const approvalTask = await this.getApprovalTaskForCurrentDocument()
        if (!approvalTask) {
          this.$message.warning('未找到对应签审任务，无法撤销提交')
          return
        }

        const payload = Object.assign({}, this.form, {
          提交: 0,
          签审状态: '未提交'
        })
        await updatePriceApprovalDetail(entityId, payload)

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
    async handleSubmitApprovalConfirm() {
      await this.$refs.formRef.validate()
      const entityId = this.getEntityId(this.form)
      if (!entityId) {
        this.$message.warning('请先保存再执行提交')
        return
      }

      this.submitLoading = true
      try {
        const currentTime = this.$moment().format('YYYY-MM-DD HH:mm:ss')
        await updatePriceApprovalDetail(entityId, Object.assign({}, this.form, {
          提交: 1,
          签审状态: '待审'
        }))

        for (const receiver of this.submitApprovalForm.selectedUsers) {
          await createMessageCenter({
            收信人: receiver,
            消息内容: this.submitApprovalForm.subject,
            消息类型: '通知',
            发信人: this.getCurrentUserName(),
            发送时间: currentTime,
            是否已读: null,
            读取时间: null,
            单据名称: this.getDocumentName(),
            单据号码: this.getDocumentCode(),
            消息备注: this.submitApprovalForm.remark || ''
          })
        }

        await createApprovalTask({
          任务ID: crypto.randomUUID(),
          单据名称: this.getDocumentName(),
          实体表名: this.getEntityTableName(),
          单据主键: this.getDocumentPrimaryKey(),
          单据号码: this.getDocumentCode(),
          订单号: null,
          金额: null,
          签审摘要: this.submitApprovalForm.subject,
          签审级别: 1,
          申请日期: currentTime,
          申请人: this.getCurrentUserName(),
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
          币别: null,
          更新时间: currentTime,
          服务器地区: '中国',
          数量: null,
          客户简称: null
        })

        this.$set(this.form, '提交', 1)
        this.$set(this.form, '签审状态', '待审')
        this.submitApprovalVisible = false
        this.$message.success('提交成功')
        this.handleBackToList()
      } finally {
        this.submitLoading = false
      }
    },
    async submitForm() {
      if (this.isSubmitted()) {
        this.$message.warning('已提交单据不允许保存')
        return
      }
      await this.$refs.formRef.validate()
      this.submitLoading = true
      try {
        const entityId = this.getEntityId(this.form)
        const lastLoginSelection = JSON.parse(window.localStorage.getItem('ZTEX_LAST_LOGIN_SELECTION') || '{}')
        this.form['制单人'] = lastLoginSelection.userName || this.getCurrentUserName()
        if (entityId) {
          await updatePriceApprovalDetail(entityId, this.form)
        } else {
          const result = await listPriceApprovalDetails({
            pageNum: 1,
            pageSize: PRICE_APPROVAL_PAGE_SIZE
          })
          this.form['价格批次'] = generatePriceBatch(result.list || [])
          await addPriceApprovalDetail(this.form)
        }
        this.$message.success('保存成功')
        this.handleBackToList()
      } catch (error) {
        this.$message.error('保存失败')
      } finally {
        this.submitLoading = false
      }
    }
  }
}
