<template>
  <section class="page-section">
    <div class="panel-card price-approval-detail-form-page" v-loading="loading">
      <div class="price-approval-detail-form-page__header">
        <div class="price-approval-detail-form-page__title">{{ dialogTitle || '新增明细' }}</div>
        <div class="price-approval-detail-form-page__actions">
          <el-button @click="handleBackToList">返回列表</el-button>
          <el-button
            v-for="action in extraActions"
            :key="action.key"
            :type="action.type || 'default'"
            :plain="action.plain"
            :loading="action.loading"
            @click="action.onClick"
          >
            {{ action.label }}
          </el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm">保存</el-button>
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
    </div>
  </section>
</template>

<script>
import priceApprovalDetailFormPageMixin from './formPageMixin'

export default {
  name: 'PriceApprovalDetailCreatePage',
  mixins: [priceApprovalDetailFormPageMixin],
  async created() {
    await this.initializeCreatePage()
  },
  mounted(){
    console.log(this.form)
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
</style>
