<template>
  <section class="workbench-page">
    <header class="page-header">
      <h1 class="page-title">工作台</h1>
      <p class="page-subtitle">
        欢迎回来，
        <span class="page-subtitle__count">{{displayName}}</span>
        <span class="page-subtitle__dot">—</span>
        <span>{{ currentDateText }}</span>
      </p>
    </header>

    <div class="stats-grid">
      <article
        v-for="item in statCards"
        :key="item.title"
        class="stat-card"
      >
        <div class="stat-card__content">
          <p class="stat-card__label">{{ item.title }}</p>
          <div class="stat-card__value-row">
            <span class="stat-card__value">{{ item.value }}</span>
            <span class="stat-card__unit">{{ item.unit }}</span>
          </div>
        </div>
        <div class="stat-card__icon" :class="item.theme">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path :d="item.icon" />
          </svg>
        </div>
      </article>
    </div>

    <section class="trend-card">
      <div class="trend-card__header">
        <h2>近6个月业务趋势</h2>
      </div>
      <div class="trend-card__body">
        <div class="trend-chart">
          <div class="trend-chart__grid">
            <span
              v-for="line in 5"
              :key="line"
              class="trend-chart__grid-line"
            />
          </div>

          <div class="trend-chart__bars">
            <div
              v-for="item in trendData"
              :key="item.month"
              class="trend-chart__item"
            >
              <div class="trend-chart__bar-wrap">
                <span class="trend-chart__bar-value">{{ item.value }}</span>
                <div
                  class="trend-chart__bar"
                  :style="{ height: item.height + '%' }"
                />
              </div>
              <span class="trend-chart__label">{{ item.month }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </section>
</template>

<script>
import { getUserProfile } from '@/utils/auth'

const ICON_PATHS = {
  contract: 'M7 3h7l5 5v13a1 1 0 0 1-1 1H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2zm6 1.5V9h4.5',
  delivery:
    'M3 7.5A1.5 1.5 0 0 1 4.5 6h10A1.5 1.5 0 0 1 16 7.5V8h1.879a1.5 1.5 0 0 1 1.2.6l1.621 2.16A1.5 1.5 0 0 1 21 11.66V16.5A1.5 1.5 0 0 1 19.5 18H18a2.5 2.5 0 0 1-5 0H9a2.5 2.5 0 0 1-5 0H3.5A1.5 1.5 0 0 1 2 16.5v-9zM16 10v4.5h3V11.5h-2.086L16 10z',
  stock:
    'M4 7.5A2.5 2.5 0 0 1 6.5 5h11A2.5 2.5 0 0 1 20 7.5v9a2.5 2.5 0 0 1-2.5 2.5h-11A2.5 2.5 0 0 1 4 16.5v-9zm3 2a1 1 0 0 0 0 2h10a1 1 0 1 0 0-2H7zm0 4a1 1 0 0 0 0 2h6a1 1 0 1 0 0-2H7z',
  outbound:
    'M6 4h8a2 2 0 0 1 2 2v1h-2V6H6v12h8v-1h2v1a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2zm7.5 4 1.414-1.414L20.328 12l-5.414 5.414L13.5 16l3-3H9v-2h7.5l-3-3z'
}

function formatDate(date) {
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

function getRecentMonths(count) {
  const now = new Date()
  const months = []

  for (let i = count - 1; i >= 0; i -= 1) {
    const temp = new Date(now.getFullYear(), now.getMonth() - i, 1)
    months.push(`${temp.getMonth() + 1}月`)
  }

  return months
}

export default {
  name: 'DashboardPage',
  data() {
    const trendValues = [18, 24, 16, 29, 21, 35]
    const maxValue = Math.max(...trendValues)

    return {
      currentDateText: formatDate(new Date()),
      statCards: [
        {
          title: '本月外销合同',
          value: 100,
          unit: '单',
          theme: 'is-indigo',
          icon: ICON_PATHS.contract
        },
        {
          title: '本月发货单',
          value: 100,
          unit: '票',
          theme: 'is-green',
          icon: ICON_PATHS.delivery
        },
        {
          title: '本月入库单',
          value:87,
          unit: '单',
          theme: 'is-amber',
          icon: ICON_PATHS.stock
        },
        {
          title: '本月出库单',
          value: 172,
          unit: '单',
          theme: 'is-violet',
          icon: ICON_PATHS.outbound
        }
      ],
      trendData: getRecentMonths(6).map((month, index) => ({
        month,
        value: trendValues[index],
        height: Math.max(18, Math.round((trendValues[index] / maxValue) * 100))
      }))
    }
  },
    computed: {

    profile() {
      return getUserProfile() || {}
    },
    displayName() {
      return this.profile.userName || this.profile.code || 'Guest'
    },

  },
}
</script>

<style scoped>
.workbench-page {
  min-height: 100%;
  padding: 4px 6px 24px;
  background: #f6f8fc;
}

.page-header {
  margin-bottom: 18px;
}

.page-title {
  margin: 0;
  color: #1f2a44;
  font-size: 30px;
  font-weight: 700;
  line-height: 1.2;
}

.page-subtitle {
  margin: 10px 0 0;
  color: #8d97b0;
  font-size: 15px;
}

.page-subtitle__count,
.page-subtitle__dot {
  margin: 0 6px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 18px;
}

.stat-card,
.trend-card {
  background: #ffffff;
  border: 1px solid #edf0f7;
  border-radius: 18px;
  box-shadow: 0 8px 24px rgba(31, 42, 68, 0.06);
}

.stat-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 116px;
  padding: 20px 24px;
}

.stat-card__label {
  margin: 0 0 16px;
  color: #98a1b7;
  font-size: 16px;
}

.stat-card__value-row {
  display: flex;
  align-items: flex-end;
  gap: 6px;
  color: #17233d;
}

.stat-card__value {
  font-size: 52px;
  font-weight: 700;
  line-height: 0.95;
}

.stat-card__unit {
  padding-bottom: 6px;
  color: #7e879f;
  font-size: 18px;
}

.stat-card__icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  box-shadow: 0 10px 24px rgba(91, 106, 255, 0.22);
}

.stat-card__icon svg {
  width: 22px;
  height: 22px;
  fill: none;
  stroke: #ffffff;
  stroke-width: 1.8;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.stat-card__icon.is-indigo {
  background: linear-gradient(135deg, #7f72ff, #5864f8);
}

.stat-card__icon.is-green {
  background: linear-gradient(135deg, #39d98a, #18b67a);
  box-shadow: 0 10px 24px rgba(24, 182, 122, 0.24);
}

.stat-card__icon.is-amber {
  background: linear-gradient(135deg, #ffba31, #ffa100);
  box-shadow: 0 10px 24px rgba(255, 161, 0, 0.24);
}

.stat-card__icon.is-violet {
  background: linear-gradient(135deg, #aa79ff, #855cf8);
  box-shadow: 0 10px 24px rgba(133, 92, 248, 0.24);
}

.trend-card {
  overflow: hidden;
}

.trend-card__header {
  display: flex;
  align-items: center;
  min-height: 56px;
  padding: 0 24px;
  border-bottom: 1px solid #edf0f7;
}

.trend-card__header h2 {
  margin: 0;
  color: #1f2a44;
  font-size: 18px;
  font-weight: 700;
}

.trend-card__body {
  padding: 28px 24px 20px;
}

.trend-chart {
  position: relative;
  height: 320px;
}

.trend-chart__grid {
  position: absolute;
  inset: 0 0 38px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.trend-chart__grid-line {
  border-top: 1px dashed #ebeff7;
}

.trend-chart__bars {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  height: 100%;
  padding: 0 8px;
}

.trend-chart__item {
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  min-width: 0;
}

.trend-chart__bar-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  width: 100%;
  height: 282px;
}

.trend-chart__bar-value {
  margin-bottom: 10px;
  color: #7b85a1;
  font-size: 13px;
}

.trend-chart__bar {
  width: 48px;
  min-height: 24px;
  border-radius: 16px 16px 0 0;
  background: linear-gradient(180deg, #7f72ff 0%, #5b66ff 100%);
  box-shadow: 0 12px 24px rgba(91, 102, 255, 0.18);
}

.trend-chart__label {
  margin-top: 14px;
  color: #8d97b0;
  font-size: 14px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .workbench-page {
    padding: 0 0 18px;
  }

  .page-title {
    font-size: 26px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .stat-card {
    min-height: 104px;
    padding: 18px 18px;
  }

  .stat-card__value {
    font-size: 42px;
  }

  .trend-card__body {
    padding: 20px 12px 16px;
  }

  .trend-chart {
    height: 260px;
  }

  .trend-chart__bar-wrap {
    height: 220px;
  }

  .trend-chart__bar {
    width: 32px;
  }
}
</style>
