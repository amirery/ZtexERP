<template>
  <section class="page-section">
    <div class="panel-card">
      <div class="toolbar toolbar--wrap">
        <el-select
          v-model="query.departmentName"
          :loading="departmentLoading"
          clearable
          filterable
          placeholder="请选择部门"
          style="width: 220px;"
        >
          <el-option
            v-for="(item, index) in departments"
            :key="index"
            :label="item['部门名称']"
            :value="item['部门名称']"
          />
        </el-select>

        <el-select
          v-model="query.country"
          :loading="countryLoading"
          clearable
          filterable
          placeholder="请选择国别"
          style="width: 220px;"
        >
          <el-option
            v-for="(item, index) in countries"
            :key="index"
            :label="item['英文名']"
            :value="item['英文名']"
          />
        </el-select>

        <el-date-picker
          v-model="queryDateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="yyyy-MM-dd"
          style="width: 380px;"
        />

        <el-select
          v-model="query.customerShortName"
          :loading="customerLoading"
          clearable
          filterable
          placeholder="请选择客户"
          style="width: 220px;"
        >
          <el-option
            v-for="(item, index) in customers"
            :key="index"
            :label="item['客户简称']"
            :value="item['客户简称']"
          />
        </el-select>

        <el-input
          v-model.trim="query.productCategory"
          clearable
          placeholder="按产品类别查询"
          style="width: 220px;"
          @keyup.enter.native="handleSearch"
        />

        <el-button type="primary" :loading="loading" @click="handleSearch">查询</el-button>
        <el-button plain @click="handleReset">重置</el-button>
      </div>

      <el-row style="margin-bottom: 20px">
        <el-button type="success" @click="handleCreate">新增报价单</el-button>
        <el-button type="warning" :loading="exportLoading" @click="handleExport">导出</el-button>
      </el-row>

      <div class="list-header">
        <div class="list-header__spacer" />
        <el-popover
          placement="bottom-end"
          width="260"
          trigger="click"
          popper-class="detail-column-popover"
        >
          <div class="detail-column-panel">
            <div class="detail-column-panel__title">列表列显示设置</div>
            <el-checkbox-group
              v-model="listColumnSettingSelection"
              @change="handleListVisibleColumnChange"
            >
              <div
                v-for="column in orderedListColumns"
                :key="column.fldName"
                class="detail-column-panel__item"
              >
                <el-checkbox :label="column.fldName">{{ column.colCaption }}</el-checkbox>
              </div>
            </el-checkbox-group>
          </div>
          <el-button slot="reference" plain size="mini">列表列设置</el-button>
        </el-popover>
      </div>

      <el-table
        ref="listTable"
        :key="listTableRenderKey"
        :data="rows"
        v-loading="loading"
        border
        stripe
        height="calc(100vh - 260px)"
        @header-dragend="handleListColumnResize"
      >
        <el-table-column
          v-for="column in visibleListColumns"
          :key="column.fldName"
          :prop="column.fieldKey"
          :label="column.colCaption"
          :min-width="String(column.colWidth || 80)"
          :width="String(column.colWidth || 80)"
          :column-key="column.fldName"
          :fixed="column.fixed || false"
          :label-class-name="'detail-draggable-header'"
          :show-overflow-tooltip="Number(column.colWidth) >= 140"
        >
          <template slot="header">
            <div
              class="detail-header-cell"
              draggable="true"
              @dragstart="handleListColumnDragStart(column.fldName, $event)"
              @dragover.prevent="handleListColumnDragOver(column.fldName, $event)"
              @drop.prevent="handleListColumnDrop(column.fldName)"
              @dragend="handleListColumnDragEnd"
            >
              {{ column.colCaption }}
            </div>
          </template>
          <template slot-scope="{ row }">
            <template v-if="column.editorType === 'date'">
              {{ formatDate(row[column.fieldKey]) }}
            </template>
            <el-tag
              v-else-if="column.editorType === 'boolean-tag'"
              :type="row[column.fieldKey] ? 'success' : 'info'"
            >
              {{ row[column.fieldKey] ? '是' : '否' }}
            </el-tag>
            <template v-else>
              {{ row[column.fieldKey] }}
            </template>
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="160">
          <template slot-scope="{ row }">
            <el-button type="text" @click="handleEdit(row)">编辑</el-button>
            <el-button type="text" style="color: #f56c6c;" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="toolbar toolbar--footer">
        <el-pagination
          class="quote-pagination"
          background
          layout="total, sizes, prev, pager, next, jumper"
          :current-page.sync="query.pageNum"
          :page-size="query.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          @current-change="loadData"
          @size-change="handlePageSizeChange"
        />
      </div>
    </div>
  </section>
</template>

<script>
import { listDepartments } from '@/api/department'
import { regionCountriesList } from '@/api/regioncountry'
import { customerList } from '@/api/customer'
import { getViewFormatColumns, saveViewFormatColumns } from '@/api/viewFormat'
import {
  deleteQuoteEntry,
  exportQuoteEntries,
  listQuoteEntries
} from '@/api/quoteEntry'

const LIST_VIEW_NAME = 'TFrmBjdMng.ViewMx'

const LIST_COLUMN_DEFINITIONS = [
  { fldName: '报价单号', fieldKey: '报价单号', colCaption: '报价单号', colIndex: 0, colWidth: 140, colVisible: 1, editorType: 'text', fixed: 'left' },
  { fldName: '日期', fieldKey: '日期', colCaption: '日期', colIndex: 1, colWidth: 120, colVisible: 1, editorType: 'date' },
  { fldName: '国别', fieldKey: '国别', colCaption: '国别', colIndex: 2, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: '客户简称', fieldKey: '客户简称', colCaption: '客户简称', colIndex: 3, colWidth: 140, colVisible: 1, editorType: 'text' },
  { fldName: '客户名称', fieldKey: '客户名称', colCaption: '客户名称', colIndex: 4, colWidth: 180, colVisible: 1, editorType: 'text' },
  { fldName: '外币币别', fieldKey: '外币币别', colCaption: '外币币别', colIndex: 5, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '汇率', fieldKey: '折人民币汇率', colCaption: '汇率', colIndex: 6, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '录入员', fieldKey: '录入员', colCaption: '录入员', colIndex: 7, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '客户商品编号', fieldKey: '客户商品编号', colCaption: '客户商品编号', colIndex: 8, colWidth: 140, colVisible: 1, editorType: 'text' },
  { fldName: '类别', fieldKey: '类别', colCaption: '类别', colIndex: 10, colWidth: 90, colVisible: 1, editorType: 'text' },
  { fldName: '产品类别', fieldKey: '产品类别', colCaption: '产品类别', colIndex: 11, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: '花型名称', fieldKey: '花型名称', colCaption: '花型名称', colIndex: 12, colWidth: 140, colVisible: 1, editorType: 'text' },
  { fldName: '花型英文名称', fieldKey: '花型英文名称', colCaption: '花型英文名称', colIndex: 13, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '产品规格', fieldKey: '产品规格', colCaption: '产品规格', colIndex: 14, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '面料要求', fieldKey: '面料要求', colCaption: '面料要求', colIndex: 15, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '做工要求', fieldKey: '做工要求', colCaption: '做工要求', colIndex: 16, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '包装要求', fieldKey: '包装要求', colCaption: '包装要求', colIndex: 17, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '价格条件', fieldKey: '价格条件', colCaption: '价格条件', colIndex: 18, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '产品单价', fieldKey: '产品单价', colCaption: '产品单价', colIndex: 19, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '含佣', fieldKey: '含佣', colCaption: '含佣', colIndex: 20, colWidth: 90, colVisible: 1, editorType: 'text' },
  { fldName: '报价人', fieldKey: '报价人', colCaption: '报价人', colIndex: 21, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '报价部门', fieldKey: '报价部门', colCaption: '报价部门', colIndex: 22, colWidth: 120, colVisible: 1, editorType: 'date' },
  { fldName: '起订量', fieldKey: '起订量', colCaption: '起订量', colIndex: 23, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '颜色', fieldKey: '颜色', colCaption: '颜色', colIndex: 24, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '产品名称', fieldKey: '产品名称', colCaption: '产品名称', colIndex: 25, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '业务员名称', fieldKey: '业务员名称', colCaption: '业务员名称', colIndex: 26, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: '部门名称', fieldKey: '部门名称', colCaption: '部门名称', colIndex: 27, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: '打印', fieldKey: '打印', colCaption: '打印', colIndex: 28, colWidth: 80, colVisible: 1, editorType: 'boolean-tag' },
  { fldName: '提交', fieldKey: '提交', colCaption: '提交', colIndex: 29, colWidth: 80, colVisible: 1, editorType: 'boolean-tag' },
  { fldName: '签审状态', fieldKey: '签审状态', colCaption: '签审状态', colIndex: 30, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: 'BjdID', fieldKey: 'BjdID', colCaption: 'BjdID', colIndex: 30, colWidth: 120, colVisible: 1, editorType: 'text' }
]

function createDefaultListColumnConfigs() {
  return LIST_COLUMN_DEFINITIONS.map(item => ({
    fldName: item.fldName,
    fieldKey: item.fieldKey,
    colCaption: item.colCaption,
    colIndex: item.colIndex,
    colWidth: item.colWidth,
    colVisible: item.colVisible,
    editorType: item.editorType,
    fixed: item.fixed || '',
    viewName: LIST_VIEW_NAME
  }))
}

export default {
  name: 'QuoteEntriesPage',
  data() {
    return {
      departmentLoading: false,
      countryLoading: false,
      customerLoading: false,
      loading: false,
      exportLoading: false,
      total: 0,
      rows: [],
      departments: [],
      countries: [],
      customers: [],
      queryDateRange: [],
      query: {
        pageNum: 1,
        pageSize: 10,
        departmentName: '',
        country: '',
        dateStart: '',
        dateEnd: '',
        customerShortName: '',
        productCategory: '',
        productName: ''
      },
      listColumnConfigs: createDefaultListColumnConfigs(),
      listColumnSettingSelection: [],
      listTableVersion: 0,
      listColumnSaveTimer: null,
      draggedListColumnFldName: ''
    }
  },
  computed: {
    orderedListColumns() {
      return [...this.listColumnConfigs].sort((a, b) => a.colIndex - b.colIndex)
    },
    visibleListColumns() {
      return this.orderedListColumns.filter(column => Number(column.colVisible) === 1)
    },
    listTableRenderKey() {
      const signature = this.orderedListColumns
        .map(column => `${column.fldName}:${column.colIndex}:${column.colVisible}:${column.colWidth}`)
        .join('|')
      return `${this.listTableVersion}-${signature}`
    }
  },
  created() {
    this.loadInitialData()
  },
  beforeDestroy() {
    if (this.listColumnSaveTimer) {
      clearTimeout(this.listColumnSaveTimer)
    }
  },
  methods: {
    async loadInitialData() {
      await Promise.all([
        this.loadDepartments(),
        this.loadCountries(),
        this.loadCustomers(),
        this.loadListColumnConfigs()
      ])
      this.loadData()
    },
    async loadDepartments() {
      this.departmentLoading = true
      try {
        const result = await listDepartments({ pageNum: 1, pageSize: 200 })
          this.departments = (result.list || [])
          .filter(item => item['部门编号'] && item['部门名称'])
          .sort((a, b) =>
            String(a['部门编号'] || '').localeCompare(String(b['部门编号'] || ''), 'zh-CN', { numeric: true })
          )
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
    async loadListColumnConfigs() {
      try {
        const result = await getViewFormatColumns(LIST_VIEW_NAME)
        this.listColumnConfigs = this.mergeListColumnConfigs(result || [])
        this.syncListColumnSettingSelection()
      } catch (error) {
        this.listColumnConfigs = createDefaultListColumnConfigs()
        this.syncListColumnSettingSelection()
      }
    },
    mergeListColumnConfigs(configs) {
      const storedMap = {}
      ;(configs || []).forEach(item => {
        if (item && item.fldName) {
          storedMap[item.fldName] = item
        }
      })
      return createDefaultListColumnConfigs().map(column => {
        const stored = storedMap[column.fldName] || {}
        return {
          fldName: column.fldName,
          fieldKey: column.fieldKey,
          colCaption: stored.colCaption || column.colCaption,
          colIndex: Number.isFinite(Number(stored.colIndex)) ? Number(stored.colIndex) : column.colIndex,
          colWidth: Number.isFinite(Number(stored.colWidth)) ? Number(stored.colWidth) : column.colWidth,
          colVisible: Number(stored.colVisible) === 0 ? 0 : 1,
          editorType: column.editorType,
          fixed: column.fixed || '',
          viewName: LIST_VIEW_NAME
        }
      }).sort((a, b) => a.colIndex - b.colIndex)
    },
    buildListColumnPayload() {
      return this.orderedListColumns.map((column, index) => ({
        fldName: column.fldName,
        colCaption: column.colCaption,
        colIndex: index,
        colWidth: Number(column.colWidth) || 80,
        colVisible: Number(column.colVisible) === 0 ? 0 : 1
      }))
    },
    scheduleSaveListColumns() {
      if (this.listColumnSaveTimer) {
        clearTimeout(this.listColumnSaveTimer)
      }
      this.listColumnSaveTimer = setTimeout(() => {
        this.persistListColumns()
      }, 500)
    },
    syncListColumnSettingSelection() {
      this.listColumnSettingSelection = this.orderedListColumns
        .filter(column => Number(column.colVisible) === 1)
        .map(column => column.fldName)
    },
    refreshListTable() {
      this.listTableVersion += 1
      this.$nextTick(() => {
        if (this.$refs.listTable) {
          this.$refs.listTable.doLayout()
        }
      })
    },
    async persistListColumns() {
      this.listColumnSaveTimer = null
      try {
        await saveViewFormatColumns(LIST_VIEW_NAME, this.buildListColumnPayload())
        this.refreshListTable()
      } catch (error) {
        this.$message.error('列表列配置保存失败，已保留当前页面效果')
      }
    },
    handleListVisibleColumnChange(selectedFldNames) {
      const selectedSet = new Set(selectedFldNames || [])
      this.listColumnSettingSelection = Array.from(selectedSet)
      this.listColumnConfigs = this.listColumnConfigs.map(column => ({
        ...column,
        colVisible: selectedSet.has(column.fldName) ? 1 : 0
      }))
      this.refreshListTable()
      this.scheduleSaveListColumns()
    },
    handleListColumnResize(newWidth, oldWidth, column) {
      const columnKey = column && column.columnKey ? column.columnKey : ''
      if (!columnKey) {
        return
      }
      this.listColumnConfigs = this.listColumnConfigs.map(item => (
        item.fldName === columnKey ? { ...item, colWidth: Number(newWidth) || item.colWidth } : item
      ))
      this.scheduleSaveListColumns()
    },
    handleListColumnDragStart(fldName, event) {
      this.draggedListColumnFldName = fldName
      if (event && event.dataTransfer) {
        event.dataTransfer.effectAllowed = 'move'
        event.dataTransfer.setData('text/plain', fldName)
      }
    },
    handleListColumnDragOver(fldName, event) {
      if (event && event.dataTransfer) {
        event.dataTransfer.dropEffect = 'move'
      }
    },
    handleListColumnDrop(targetFldName) {
      const sourceFldName = this.draggedListColumnFldName
      if (!sourceFldName || sourceFldName === targetFldName) {
        return
      }
      const columns = [...this.orderedListColumns]
      const sourceIndex = columns.findIndex(column => column.fldName === sourceFldName)
      const targetIndex = columns.findIndex(column => column.fldName === targetFldName)
      if (sourceIndex < 0 || targetIndex < 0) {
        return
      }
      const [sourceColumn] = columns.splice(sourceIndex, 1)
      columns.splice(targetIndex, 0, sourceColumn)
      this.listColumnConfigs = columns.map((column, index) => ({ ...column, colIndex: index }))
      this.draggedListColumnFldName = ''
      this.refreshListTable()
      this.scheduleSaveListColumns()
    },
    handleListColumnDragEnd() {
      this.draggedListColumnFldName = ''
    },
    syncDateRange() {
      this.query.dateStart = this.queryDateRange && this.queryDateRange[0] ? this.queryDateRange[0] : ''
      this.query.dateEnd = this.queryDateRange && this.queryDateRange[1] ? this.queryDateRange[1] : ''
    },
    formatDate(value) {
      if (!value) {
        return ''
      }
      return this.$moment(value).format('YYYY-MM-DD')
    },
    getExportFileName() {
      const now = new Date()
      const pad = value => String(value).padStart(2, '0')
      const timestamp = [
        now.getFullYear(),
        pad(now.getMonth() + 1),
        pad(now.getDate()),
        pad(now.getHours()),
        pad(now.getMinutes()),
        pad(now.getSeconds())
      ].join('')
      return `报价单明细${timestamp}.xlsx`
    },
    downloadBlob(blob, fileName) {
      const objectUrl = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = objectUrl
      link.download = fileName
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(objectUrl)
    },
    async handleExport() {
      this.syncDateRange()
      this.exportLoading = true
      try {
        const params = Object.assign({}, this.query)
        delete params.pageNum
        delete params.pageSize
        const blob = await exportQuoteEntries(params)
        this.downloadBlob(blob, this.getExportFileName())
        this.$message.success('导出成功')
      } finally {
        this.exportLoading = false
      }
    },
    async loadData() {
      this.syncDateRange()
      this.loading = true
      try {
        const result = await listQuoteEntries(this.query)
        this.rows = result.list || []
        this.total = result.total || 0
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.query.pageNum = 1
      this.loadData()
    },
    handlePageSizeChange(pageSize) {
      this.query.pageSize = pageSize
      this.query.pageNum = 1
      this.loadData()
    },
    handleReset() {
      this.queryDateRange = []
      this.query = {
        pageNum: 1,
        pageSize: 10,
        departmentName: '',
        country: '',
        dateStart: '',
        dateEnd: '',
        customerShortName: '',
        productCategory: '',
        productName: ''
      }
      this.loadData()
    },
    handleCreate() {
      this.$router.push('/quote-entries/create')
    },
    handleEdit(row) {
      this.$router.push(`/quote-entries/${row.BjdID || row.ID}/edit`)
    },
    async handleDelete(row) {
      await this.$confirm(`确认删除报价单“${row['报价单号']}”吗？`, '提示', { type: 'warning' })
      await deleteQuoteEntry(row.BjdID || row.ID)
      this.$message.success('删除成功')
      this.loadData()
    }
  }
}
</script>

<style scoped>
.detail-header-cell {
  cursor: move;
  user-select: none;
}

.detail-column-panel__title {
  margin-bottom: 10px;
  font-weight: 600;
  color: #303133;
}

.detail-column-panel__item + .detail-column-panel__item {
  margin-top: 8px;
}

.list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.list-header__spacer {
  flex: 1;
}

.toolbar--footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 0;
  flex-wrap: nowrap;
  padding: 14px 0 2px;
}

.toolbar--footer ::v-deep .quote-pagination {
  display: inline-flex;
  align-items: center;
  justify-content: flex-end;
  color: #606266;
  font-weight: 400;
}

.toolbar--footer ::v-deep .quote-pagination .el-pagination__total {
  margin-right: 8px;
  color: #303133;
  font-weight: 500;
}

.toolbar--footer ::v-deep .quote-pagination .el-pagination__sizes {
  margin-right: 15px !important;
}

.toolbar--footer ::v-deep .quote-pagination .el-pagination__sizes .el-select,
.toolbar--footer ::v-deep .quote-pagination .el-pagination__sizes .el-input {
  width: 100px;
}

.toolbar--footer ::v-deep .quote-pagination .el-pagination__sizes + .btn-prev {
  margin-left: 0 !important;
}

.toolbar--footer ::v-deep .quote-pagination .btn-prev {
  margin-left: 0 !important;
}

.toolbar--footer ::v-deep .quote-pagination .el-pager li,
.toolbar--footer ::v-deep .quote-pagination .btn-prev,
.toolbar--footer ::v-deep .quote-pagination .btn-next {
  min-width: 30px;
  height: 30px;
  line-height: 30px;
  border-radius: 6px;
}

.toolbar--footer ::v-deep .quote-pagination .el-pager li:not(.active),
.toolbar--footer ::v-deep .quote-pagination .btn-prev,
.toolbar--footer ::v-deep .quote-pagination .btn-next {
  background: #f5f7fa;
  color: #606266;
}

.toolbar--footer ::v-deep .quote-pagination .el-pager {
  margin: 0 3px !important;
}

.toolbar--footer ::v-deep .quote-pagination .el-pager li {
  margin: 0 2px;
}

.toolbar--footer ::v-deep .quote-pagination .el-pagination__jump {
  margin-left: 8px;
  color: #606266;
}

.toolbar--footer ::v-deep .quote-pagination .el-pagination__editor.el-input {
  width: 64px;
  margin: 0 6px;
}
</style>
