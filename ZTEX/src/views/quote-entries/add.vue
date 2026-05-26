<template>
  <section class="page-section">
    <div class="panel-card quote-entry-form-page">
      <div class="quote-entry-form-page__header">
        <div class="quote-entry-form-page__title">{{ dialogTitle || '新增报价单' }}</div>
        <div class="quote-entry-form-page__actions">
          <el-button @click="handleBackToList">返回列表</el-button>
          <el-button @click="handlePrint">打印</el-button>
          <el-button type="primary" :loading="submitLoading" :disabled="isSubmitted()" @click="handleSubmit">保存</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmitButtonClick">
            {{ getSubmitButtonText() }}
          </el-button>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="报价单号" prop="报价单号">
              <el-input v-model.trim="form['报价单号']" :disabled="viewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="签订日期">
              <el-date-picker
                v-model="form['日期']"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="选择日期"
                style="width: 100%;"
                :disabled="viewMode"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="客户国别">
              <el-select v-model="form['国别']" filterable placeholder="请选择" :disabled="viewMode">
                <el-option
                  v-for="(item, index) in countries"
                  :key="index"
                  :label="item['英文名']"
                  :value="item['英文名']"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="客户简称">
              <el-select
                v-model="form['客户简称']"
                filterable
                placeholder="请选择"
                :disabled="viewMode"
                @change="handleCustomerShortNameChange"
              >
                <el-option
                  v-for="(item, index) in customers"
                  :key="index"
                  :label="item['客户简称']"
                  :value="item['客户简称']"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="价格条款">
              <el-select v-model="form['价格条款']" filterable placeholder="请选择" :disabled="viewMode">
                <el-option
                  v-for="(item, index) in priceClauses"
                  :key="index"
                  :label="item['价格条款']"
                  :value="item['价格条款']"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="外币币别">
              <el-select v-model="form['外币币别']" filterable placeholder="请选择" :disabled="viewMode">
                <el-option
                  v-for="(item, index) in foreignExchangeRates"
                  :key="index"
                  :label="item['英文名']"
                  :value="item['英文名']"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="起运港口">
              <el-select v-model="form['起运港口']" filterable placeholder="请选择" :disabled="viewMode">
                <el-option
                  v-for="(item, index) in shippingPorts"
                  :key="index"
                  :label="item['港口']"
                  :value="item['港口']"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="目的港口">
              <el-select v-model="form['目的港口']" filterable placeholder="请选择" :disabled="viewMode">
                <el-option
                  v-for="(item, index) in destinationPorts"
                  :key="index"
                  :label="item['港口']"
                  :value="item['港口']"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="本公司名">
              <el-select v-model="form['本公司名称']" filterable placeholder="请选择" :disabled="viewMode">
                <el-option
                  v-for="(item, index) in companyNames"
                  :key="index"
                  :label="item['简称']"
                  :value="item['简称']"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model.trim="form['备注']" type="textarea" :rows="3" :disabled="viewMode" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div class="detail-header">
        <div class="detail-title">报价单明细</div>
        <div class="detail-header__actions">
          <el-popover placement="bottom-end" width="260" trigger="click" popper-class="detail-column-popover">
            <div class="detail-column-panel">
              <div class="detail-column-panel__title">列显示设置</div>
              <el-checkbox-group v-model="columnSettingSelection" @change="handleVisibleColumnChange">
                <div
                  v-for="column in orderedAllDetailColumns"
                  :key="column.fldName"
                  class="detail-column-panel__item"
                >
                  <el-checkbox :label="column.fldName">{{ column.colCaption }}</el-checkbox>
                </div>
              </el-checkbox-group>
            </div>
            <el-button slot="reference" plain size="mini">列设置</el-button>
          </el-popover>
          <el-button type="primary" plain size="mini" @click="addDetailRow">新增明细</el-button>
        </div>
      </div>

      <el-alert
        type="info"
        :closable="false"
        class="detail-tip"
        title="拖拽表头可调整列顺序，拖动列边框可调整列宽，勾选列设置可控制显隐，以上操作会自动保存。"
      />

      <el-table
        ref="detailTable"
        :key="detailTableRenderKey"
        :data="details"
        border
        stripe
        class="detail-table"
        @header-dragend="handleDetailColumnResize"
      >
        <el-table-column
          v-for="column in visibleDetailColumns"
          :key="column.fldName"
          :label="column.colCaption"
          :min-width="String(column.colWidth || 80)"
          :width="String(column.colWidth || 80)"
          :column-key="column.fldName"
          :label-class-name="'detail-draggable-header'"
        >
          <template slot="header">
            <div
              class="detail-header-cell"
              draggable="true"
              @dragstart="handleColumnDragStart(column.fldName, $event)"
              @dragover.prevent="handleColumnDragOver(column.fldName, $event)"
              @drop.prevent="handleColumnDrop(column.fldName, $event)"
              @dragend="handleColumnDragEnd"
            >
              {{ column.colCaption }}
            </div>
          </template>
          <template slot-scope="{ row }">
            <el-input
              v-if="column.editorType === 'input'"
              v-model.trim="row[column.fieldKey]"
              size="mini"
              :disabled="viewMode"
            />

            <div v-else-if="column.editorType === 'image'" class="image-cell">
              <el-image
                v-if="row.__referenceImagePreview"
                class="image-cell__preview"
                :src="row.__referenceImagePreview"
                :preview-src-list="[row.__referenceImagePreview]"
                fit="cover"
              />
              <div class="image-cell__content">
                <div class="image-cell__actions">
                  <el-upload
                    action="#"
                    :auto-upload="false"
                    :show-file-list="false"
                    accept="image/*"
                    :on-change="file => handleReferenceImageChange(row, file)"
                  >
                    <el-button size="mini" type="text">选择图片</el-button>
                  </el-upload>
                  <el-button
                    v-if="row['参考图片']"
                    size="mini"
                    type="text"
                    class="image-cell__clear"
                    @click="clearReferenceImage(row)"
                  >
                    清空
                  </el-button>
                </div>
              </div>
            </div>

            <el-select
              v-else-if="column.editorType === 'select-user'"
              v-model="row[column.fieldKey]"
              size="mini"
              filterable
              clearable
              :loading="userLoading"
              placeholder="请选择报价人"
            >
              <el-option
                v-for="(item, index) in users"
                :key="index"
                :label="item['姓名']"
                :value="item['姓名']"
              />
            </el-select>

            <el-date-picker
              v-else-if="column.editorType === 'date'"
              v-model="row[column.fieldKey]"
              type="date"
              value-format="yyyy-MM-dd"
              size="mini"
              style="width: 100%;"
            />
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="80">
          <template slot-scope="{ $index }">
            <el-button type="text" style="color: #f56c6c;" @click="removeDetailRow($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      title="单据提交"
      :visible.sync="submitApprovalVisible"
      width="760px"
      top="8vh"
      @close="handleSubmitApprovalCancel"
    >
      <div class="submit-approval">
        <div class="submit-approval__users">
          <div class="submit-approval__label">提交对象</div>
          <div class="submit-approval__user-panel" v-loading="userLoading">
            <el-checkbox-group v-model="submitApprovalForm.selectedUsers">
              <div
                v-for="(item, index) in users"
                :key="index"
                class="submit-approval__user-item"
              >
                <el-checkbox :label="getUserDisplayName(item)">{{ getUserDisplayName(item) }}</el-checkbox>
              </div>
            </el-checkbox-group>
          </div>
        </div>

        <div class="submit-approval__content">
          <el-form :model="submitApprovalForm" label-width="72px">
            <el-form-item label="审批领导">
              <el-input v-model.trim="submitApprovalForm.approvalLeader" disabled />
            </el-form-item>
            <el-form-item label="主题">
              <el-input v-model.trim="submitApprovalForm.subject" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model.trim="submitApprovalForm.remark" type="textarea" :rows="6" />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <div slot="footer">
        <el-button @click="handleSubmitApprovalCancel">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitApprovalConfirm">确认提交</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script>
import quoteEntryFormPageMixin from './formPageMixin'

const PRINT_STORAGE_KEY = 'quote-entry-print-payload'

export default {
  name: 'QuoteEntryAddPage',
  mixins: [quoteEntryFormPageMixin],
  async created() {
    await this.loadInitialData()
    this.initializeCreatePage()
  },
  methods: {
    initializeCreatePage() {
      this.resetDialog()
      this.dialogTitle = '新增报价单'
      this.viewMode = false
      this.applyCurrentUserFields()
      this.$set(this.form, '报价单号', this.generateQuoteNo())
      this.details = [this.createDetailRow()]
      this.refreshDetailTable()
    },
    handlePrint() {
      this.$router.push({ name: 'QuoteEntryPrint' })
    },
  }
}
</script>

<style scoped>
.quote-entry-form-page {
  padding: 20px 24px 24px;
}

.quote-entry-form-page__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.quote-entry-form-page__title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.quote-entry-form-page__actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 8px 0 12px;
}

.detail-header__actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.detail-tip {
  margin-bottom: 12px;
}

.detail-table {
  margin-top: 4px;
}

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

.image-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 52px;
}

.image-cell__preview {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  background: #f5f7fa;
  overflow: hidden;
  flex-shrink: 0;
}

.image-cell__content {
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.image-cell__actions {
  display: flex;
  align-items: center;
  gap: 10px;
  line-height: 1;
}

.image-cell__clear {
  color: #f56c6c;
}

.submit-approval {
  display: flex;
  gap: 16px;
  min-height: 420px;
}

.submit-approval__users {
  width: 220px;
  flex-shrink: 0;
}

.submit-approval__content {
  flex: 1;
  min-width: 0;
}

.submit-approval__label {
  margin-bottom: 8px;
  color: #606266;
  font-size: 14px;
  line-height: 22px;
}

.submit-approval__user-panel {
  height: 380px;
  overflow-y: auto;
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #fff;
}

.submit-approval__user-item + .submit-approval__user-item {
  margin-top: 8px;
}
</style>
