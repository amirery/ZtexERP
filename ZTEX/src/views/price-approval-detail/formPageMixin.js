import {
  addPriceApprovalDetail,
  getPriceApprovalDetail,
  listPriceApprovalDetails,
  updatePriceApprovalDetail
} from '@/api/priceApprovalDetail'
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
  return FORM_FIELDS.reduce((result, field) => {
    result[field.key] = ''
    return result
  }, {})
}

export default {
  data() {
    return {
      dialogTitle: '',
      loading: false,
      submitLoading: false,
      formRenderKey: 0,
      formFields: FORM_FIELDS,
      form: createEmptyForm(),
      rules: {}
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
    handleBackToList() {
      this.$router.push('/price-approval-detail')
    },
    refreshFormRenderKey() {
      this.formRenderKey += 1
    },
    resetForm() {
      this.form = createEmptyForm()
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
    async submitForm() {
      await this.$refs.formRef.validate()
      this.submitLoading = true
      try {
        const entityId = this.getEntityId(this.form)
        const lastLoginSelection = JSON.parse(window.localStorage.getItem("ZTEX_LAST_LOGIN_SELECTION"))
        this.form['制单人'] = lastLoginSelection.userName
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
