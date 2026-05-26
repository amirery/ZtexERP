<template>
  <section class="page-section">
    <div class="panel-card">

      <el-row style="margin-bottom: 20px">
        <el-button type="success" @click="handleCreate">新增</el-button>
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
import { getViewFormatColumns, saveViewFormatColumns } from '@/api/viewFormat'
import {
  listPriceApprovalDetails,
  deletePriceApprovalDetail,
  exportPriceApprovalDetails
} from '@/api/priceApprovalDetail'

const LIST_VIEW_NAME = 'jgmxsqb.View'

const LIST_COLUMN_DEFINITIONS = [
  { fldName: '面料', fieldKey: '面料', colCaption: '面料', colIndex: 1, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: '做工', fieldKey: '做工', colCaption: '做工', colIndex: 2, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: '包装', fieldKey: '包装', colCaption: '包装', colIndex: 3, colWidth: 140, colVisible: 1, editorType: 'text' },
  { fldName: '尺寸', fieldKey: '尺寸', colCaption: '尺寸', colIndex: 4, colWidth: 180, colVisible: 1, editorType: 'text' },
  { fldName: '门幅', fieldKey: '门幅', colCaption: '门幅', colIndex: 5, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '胚布', fieldKey: '胚布', colCaption: '胚布', colIndex: 6, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '缩率', fieldKey: '缩率', colCaption: '缩率', colIndex: 7, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '染费', fieldKey: '染费 ', colCaption: '染费  ', colIndex: 8, colWidth: 140, colVisible: 1, editorType: 'text' },
  { fldName: '防水', fieldKey: '防水  ', colCaption: '防水  ', colIndex: 10, colWidth: 90, colVisible: 1, editorType: 'text' },
  { fldName: '覆膜', fieldKey: '覆膜', colCaption: '覆膜', colIndex: 11, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: '面料价格', fieldKey: '面料价格', colCaption: '面料价格', colIndex: 12, colWidth: 140, colVisible: 1, editorType: 'text' },
  { fldName: '用料', fieldKey: '用料', colCaption: '用料', colIndex: 13, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '腰', fieldKey: '腰', colCaption: '腰', colIndex: 14, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '扣', fieldKey: '扣', colCaption: '扣', colIndex: 15, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '铁/铅线/流', fieldKey: '铁/铅线/流', colCaption: '铁/铅线/流', colIndex: 16, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '挂钩', fieldKey: '挂钩', colCaption: '挂钩', colIndex: 17, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '洗标', fieldKey: '洗标', colCaption: '洗标', colIndex: 18, colWidth: 160, colVisible: 1, editorType: 'text' },
  { fldName: '袋子', fieldKey: '袋子', colCaption: '袋子', colIndex: 19, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '彩卡', fieldKey: '彩卡', colCaption: '彩卡', colIndex: 20, colWidth: 90, colVisible: 1, editorType: 'text' },
  { fldName: '纸箱', fieldKey: '纸箱', colCaption: '纸箱', colIndex: 21, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '产品做工', fieldKey: '产品做工', colCaption: '产品做工', colIndex: 22, colWidth: 120, colVisible: 1, editorType: 'text' },
  { fldName: '利润', fieldKey: '利润', colCaption: '利润', colIndex: 23, colWidth: 100, colVisible: 1, editorType: 'text' },
  { fldName: '报价', fieldKey: '报价', colCaption: '报价', colIndex: 24, colWidth: 100, colVisible: 1, editorType: 'text' },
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
  name: 'PriceApprovalDetailPage',
  data() {
    return {
      loading: false,
      exportLoading: false,
      total: 0,
      rows: [],
      query: {
        pageNum: 1,
        pageSize: 10,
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
      this.loadData()
      this.loadListColumnConfigs()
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
      return `价格审批明细${timestamp}.xlsx`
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
      this.exportLoading = true
      try {
        const blob = await exportPriceApprovalDetails()
        this.downloadBlob(blob, this.getExportFileName())
        this.$message.success('导出成功')
      } finally {
        this.exportLoading = false
      }
    },
    async loadData() {
      this.loading = true
      try {
        const result = await listPriceApprovalDetails(this.query)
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
      this.$router.push('/price-approval-detail/create')
    },
    handleEdit(row) {
      this.$router.push(`/price-approval-detail/${row.ID}/edit`)
    },  
    async handleDelete(row) {
      await this.$confirm(`确认删除报价单“${row['报价单号']}”吗？`, '提示', { type: 'warning' })
      await deletePriceApprovalDetail(row.ID)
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
