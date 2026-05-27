<template>
  <div id="designer-host">
    <div v-show="!previewMode" class="designer-panel">
      <JSDesigner
        ref="designer"
        language="zh"
        :onCreate="onCreateReport"
        :onOpen="onOpenReport"
        :onSave="onSaveReport"
        :onSaveAs="onSaveAsReport"
        :onRender="onRenderReport"
      ></JSDesigner>
    </div>
    <div v-show="previewMode" class="viewer-panel">
      <div class="viewer-toolbar">
        <button type="button" class="viewer-toolbar__button" @click="closePreview">
          返回设计器
        </button>
      </div>
      <reportViewer ref="viewer"></reportViewer>
    </div>
  </div>
</template>

<script>
import { listCompanyNames } from "@/api/companyName";
import { Designer,Viewer } from "@grapecity/activereports-vue";
import "@grapecity/activereports-localization/dist/designer/zh-locale.js";

const REPORT_STORAGE_KEY = "quote-entries-designer-report";

const BLANK_RDL_REPORT = {
  Name: "Report",
  Body: {
    Width: "8.5in",
    Height: "11in"
  }
};

export default {
  name: "App",
  components: {
    JSDesigner: Designer,
    reportViewer: Viewer,
  },
  data() {
    return {
      previewMode: false,
      reportCounter: 1,
    };
  },
  async mounted() {
    await this.getCompanyNames();
    const savedReport = this.loadSavedReport();
    if (!savedReport) {
      return;
    }

    await this.$nextTick();
    await this.$refs.designer.setReport(savedReport, "override");
  },
  methods: {
    async getCompanyNames() {
      const res = await listCompanyNames({
        companyName: this.$route.params.companyName
      });
      if (res.code === 200) {
        return res.data.map(item => item.companyName);
      }
      return [];
    },
    onCreateReport() {
      const reportId = "NewReport" + this.reportCounter++ + ".rdlx-json";
      return Promise.resolve({
        id: reportId,
        displayName: reportId,
        definition: BLANK_RDL_REPORT
      });
    },
    onOpenReport() {
        console.log("onOpenReport");
    },
    async onSaveReport(options) {
        console.log("onSaveReport", options);
        this.saveReportToBrowser(options);
        return {
          displayName: options.displayName
        };
    },
    async onSaveAsReport(options) {
        console.log("onSaveAsReport", options);

        const reportId = options.id || "SavedReport" + this.reportCounter++ + ".rdlx-json";
        const displayName = options.displayName || reportId;

        this.saveReportToBrowser({
          ...options,
          id: reportId,
          displayName
        });

        return {
          id: reportId,
          displayName
        };
    },
    async onRenderReport(reportInfo) {
        console.log(reportInfo);
      this.previewMode = true;
      await this.$nextTick();
      this.$refs.viewer.Viewer().open(reportInfo.definition);
      return Promise.resolve();
    },
    closePreview() {
      this.previewMode = false;
    },
    loadSavedReport() {
      const raw = window.localStorage.getItem(REPORT_STORAGE_KEY);
      if (!raw) {
        return null;
      }

      try {
        return JSON.parse(raw);
      } catch (error) {
        console.error("Failed to parse saved report", error);
        window.localStorage.removeItem(REPORT_STORAGE_KEY);
        return null;
      }
    },
    saveReportToBrowser(report) {
      window.localStorage.setItem(
        REPORT_STORAGE_KEY,
        JSON.stringify({
          id: report.id,
          displayName: report.displayName,
          definition: report.definition
        })
      );
    }
  },
};
</script>

<style src="../../../node_modules/@grapecity/activereports/styles/ar-js-ui.css"></style>
<style src="../../../node_modules/@grapecity/activereports/styles/ar-js-designer.css" ></style>

<style>
#designer-host {
  width: 100%;
  height: 100vh;
}

.designer-panel,
.viewer-panel {
  width: 100%;
  height: 100%;
}

.viewer-panel {
  display: flex;
  flex-direction: column;
}

.viewer-toolbar {
  display: flex;
  justify-content: flex-end;
  padding: 12px 16px;
  border-bottom: 1px solid #dcdfe6;
  background: #fff;
}

.viewer-toolbar__button {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #fff;
  color: #606266;
  cursor: pointer;
}

.viewer-toolbar__button:hover {
  border-color: #409eff;
  color: #409eff;
}
</style>
