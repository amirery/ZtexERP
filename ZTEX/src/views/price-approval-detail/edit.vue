<template>
  <section class="page-section">
    <div class="panel-card price-approval-detail-form-page" v-loading="loading">
      <div class="price-approval-detail-form-page__header">
        <div class="price-approval-detail-form-page__title">{{ dialogTitle || '编辑明细' }}</div>
        <div class="price-approval-detail-form-page__actions">
          <el-button @click="handleBackToList">返回列表</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm">保存</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmitButtonClick">
            {{ getSubmitButtonText() }}
          </el-button>
        </div>
      </div>

      <el-form ref="formRef" :key="formRenderKey" :model="form" :rules="rules" label-width="108px">
        <el-row :gutter="16">
          <el-col v-for="field in formFields" :key="`${formRenderKey}-${field.key}`" :xs="24" :sm="12" :lg="8">
            <el-form-item :label="field.label" :prop="field.key">
              <el-input v-model.trim="form[field.key]" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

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
    </div>
  </section>
</template>

<script>
import priceApprovalDetailFormPageMixin from './formPageMixin'

export default {
  name: 'PriceApprovalDetailEditPage',
  mixins: [priceApprovalDetailFormPageMixin],
  async created() {
    await this.initializeEditPage()
  }
}
</script>

<style scoped>
.price-approval-detail-form-page {
  padding: 20px 24px 24px;
}

.price-approval-detail-form-page__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.price-approval-detail-form-page__title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.price-approval-detail-form-page__actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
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
