<template>
  <div class="viewport">
    <div class="screen-shell">
      <div class="screen-stage" :style="screenScaleStyle">
        <div class="page">
      <div class="bg"></div>
      <div class="top-title"></div>
      <div class="top-status">
        <div class="weather-icon">{{ weatherIcon }}</div>
        <div class="weather-temp">{{ weatherTemp }}</div>
        <div class="time-block">
          <div class="time-value">{{ currentTime }}</div>
          <div class="date-value">{{ currentDate }}</div>
        </div>
      </div>
      <div class="left-image">
        <!-- 左侧图片上的文字信息 - 五角星状分布 -->
        <div class="stats-container">
          <!-- 第一处：服务器总数量（五角星顶部） -->
          <div class="stat-item total-count" :style="totalCountStyle">
            <div class="stat-label">服务器总数量：{{ displayTotalServers }}台</div>
          </div>

          <!-- 第二处：已用/可用（五角星中央） -->
          <div class="stat-item usage-stats" :style="usageStatsStyle">
            <div class="stat-line">已用：{{ displayUsedServers }}台</div>
            <div class="stat-line">可用：{{ displayAvailableServers }}台</div>
          </div>

          <!-- 第三处：设备类型1（五角星左上） -->
          <div class="stat-item server-type" :style="serverType1Style">
            <div class="stat-label">{{ displayTypeSlots[0]?.deviceName || '-' }}</div>
            <div class="stat-line">已用：{{ displayTypeSlots[0]?.usedCount || 0 }}台</div>
            <div class="stat-line">可用：{{ displayTypeSlots[0]?.availableCount || 0 }}台</div>
          </div>

          <!-- 第四处：设备类型2（五角星右上） -->
          <div class="stat-item server-type" :style="serverType2Style">
            <div class="stat-label">{{ displayTypeSlots[1]?.deviceName || '-' }}</div>
            <div class="stat-line">已用：{{ displayTypeSlots[1]?.usedCount || 0 }}台</div>
            <div class="stat-line">可用：{{ displayTypeSlots[1]?.availableCount || 0 }}台</div>
          </div>

          <!-- 第五处：设备类型3（五角星左下） -->
          <div class="stat-item server-type" :style="serverType3Style">
            <div class="stat-label">{{ displayTypeSlots[2]?.deviceName || '-' }}</div>
            <div class="stat-line">已用：{{ displayTypeSlots[2]?.usedCount || 0 }}台</div>
            <div class="stat-line">可用：{{ displayTypeSlots[2]?.availableCount || 0 }}台</div>
          </div>

          <!-- 第六处：设备类型4（五角星右下） -->
          <div class="stat-item server-type" :style="serverType4Style">
            <div class="stat-label">{{ displayTypeSlots[3]?.deviceName || '-' }}</div>
            <div class="stat-line">已用：{{ displayTypeSlots[3]?.usedCount || 0 }}台</div>
            <div class="stat-line">可用：{{ displayTypeSlots[3]?.availableCount || 0 }}台</div>
          </div>
        </div>
      </div>
      <div class="board-base"></div>

      <div class="server-panel">
        <div class="server-panel-title">服务器设备租用列表</div>

        <div class="server-table">
          <div class="server-table-header table-row">
            <div>设备名称</div>
            <div>数量</div>
            <div>租用单位</div>
            <div>租用时间</div>
          </div>

          <div class="server-table-list">
            <template v-for="item in displayApplyRecords" :key="item.applyId">
              <div
                class="table-row table-body-row"
                :class="{ active: selectedServer && selectedServer.applyId === item.applyId }"
                @click="openDetail(item)"
              >
                <div class="cell-name">{{ item.deviceName || '-' }}</div>
                <div>{{ item.quantity || 0 }}</div>
                <div class="cell-company">{{ item.unitName || '-' }}</div>
                <div>{{ formatDate(item.createdAt) }}</div>
              </div>

              <div v-if="selectedServer && selectedServer.applyId === item.applyId" class="detail-inline">
                <div class="detail-inline-header">
                  <span>设备详情</span>
                  <span class="detail-inline-name">{{ selectedServer.deviceName || '-' }}</span>
                </div>

                <!-- 使用 grid 布局实现表格格式，无边框 -->
                <div class="detail-grid">
                  <div class="detail-label">联系人：</div>
                  <div class="detail-value">{{ selectedServer.contactPerson || '-' }}</div>
                  <div class="detail-label">联系电话：</div>
                  <div class="detail-value">{{ selectedServer.contactPhone || '-' }}</div>

                  <div class="detail-label">当前位置：</div>
                  <div class="detail-value">{{ selectedServer.preLocation || '-' }}</div>
                  <div class="detail-label">租用位置：</div>
                  <div class="detail-value">{{ selectedServer.postLocation || '-' }}</div>

                  <div class="detail-label">设备配置参数：</div>
                  <div class="detail-value full-width">{{ formatConfigParams(selectedServer.configParams) }}</div>

                  <div class="detail-label">设备序列号：</div>
                  <div class="detail-value full-width">{{ formatSerialNumbers(selectedServer.serialNumbers) }}</div>
                </div>
              </div>
            </template>
            <div v-if="!displayLoading && !displayApplyRecords.length" class="table-empty">暂无申请记录</div>
            <div v-if="displayLoading" class="table-empty">加载中...</div>
            <div v-if="displayLoadError" class="table-empty">{{ displayLoadError }}</div>
          </div>
        </div>
      </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { getScreenApplyRecords, getScreenStats } from "../../api/api.js";

const DESIGN_WIDTH = 1920;
const DESIGN_HEIGHT = 1080;

const props = defineProps({
  applyRecords: {
    type: Array,
    default: () => []
  },
  typeSlots: {
    type: Array,
    default: () => []
  },
  totalServers: {
    type: Number,
    default: 0
  },
  usedServers: {
    type: Number,
    default: 0
  },
  availableServers: {
    type: Number,
    default: 0
  },
  loading: {
    type: Boolean,
    default: false
  },
  loadError: {
    type: String,
    default: ""
  }
});

const selectedServer = ref(null);
const weatherIcon = ref("☀");
const weatherTemp = ref("18℃~26℃");
const now = ref(new Date());
const internalApplyRecords = ref([]);
const internalTypeSlots = ref([]);
const internalTotalServers = ref(0);
const internalUsedServers = ref(0);
const internalAvailableServers = ref(0);
const internalLoading = ref(false);
const internalLoadError = ref("");
const viewportWidth = ref(typeof window !== "undefined" ? window.innerWidth : DESIGN_WIDTH);
const viewportHeight = ref(typeof window !== "undefined" ? window.innerHeight : DESIGN_HEIGHT);
let clockTimer = null;

const updateViewportSize = () => {
  viewportWidth.value = window.innerWidth;
  viewportHeight.value = window.innerHeight;
};

const hasExternalStats = computed(
  () =>
    props.totalServers > 0 ||
    props.usedServers > 0 ||
    props.availableServers > 0 ||
    props.typeSlots.length > 0
);
const hasExternalRecords = computed(() => props.applyRecords.length > 0);

const displayApplyRecords = computed(() =>
  hasExternalRecords.value ? props.applyRecords : internalApplyRecords.value
);
const displayTypeSlots = computed(() => {
  const source = hasExternalStats.value ? props.typeSlots : internalTypeSlots.value;
  return Array.from({ length: 4 }, (_, index) => source[index] || null);
});
const displayTotalServers = computed(() =>
  hasExternalStats.value ? props.totalServers : internalTotalServers.value
);
const displayUsedServers = computed(() =>
  hasExternalStats.value ? props.usedServers : internalUsedServers.value
);
const displayAvailableServers = computed(() =>
  hasExternalStats.value ? props.availableServers : internalAvailableServers.value
);
const displayLoading = computed(() => props.loading || internalLoading.value);
const displayLoadError = computed(() => props.loadError || internalLoadError.value);
const screenScale = computed(() =>
  Math.min(viewportWidth.value / DESIGN_WIDTH, viewportHeight.value / DESIGN_HEIGHT)
);
const screenScaleStyle = computed(() => ({
  width: `${DESIGN_WIDTH}px`,
  height: `${DESIGN_HEIGHT}px`,
  transform: `scale(${screenScale.value})`
}));

const formatConfigParams = (configParams) => {
  if (!configParams || !Array.isArray(configParams)) return "-";
  return configParams.join("；");
};

const formatSerialNumbers = (serialNumbers) => {
  if (!serialNumbers || !Array.isArray(serialNumbers)) return "-";
  return serialNumbers.join("，");
};

const formatDate = (dateStr) => {
  if (!dateStr) return "-";
  try {
    const date = new Date(dateStr);
    if (isNaN(date.getTime())) return dateStr;
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${year}/${month}/${day}`;
  } catch (error) {
    return dateStr;
  }
};

const fetchWeather = async () => {
  try {
    const response = await fetch("https://wttr.in/Beijing?format=j1");
    const data = await response.json();

    const maxTemp = data.weather?.[0]?.maxtempC;
    const minTemp = data.weather?.[0]?.mintempC;
    const weatherDesc = data.current_condition?.[0]?.weatherDesc?.[0]?.value || "";
    let icon = "☀";
    if (weatherDesc.includes("Cloud") || weatherDesc.includes("云")) icon = "☁";
    else if (weatherDesc.includes("Rain") || weatherDesc.includes("雨")) icon = "🌧";
    else if (weatherDesc.includes("Snow") || weatherDesc.includes("雪")) icon = "❄";
    else if (weatherDesc.includes("Thunder") || weatherDesc.includes("雷")) icon = "⛈";

    weatherIcon.value = icon;
    weatherTemp.value = maxTemp && minTemp ? `${minTemp}℃~${maxTemp}℃` : "18℃~26℃";
  } catch (error) {
    console.error("获取天气失败:", error);
    weatherTemp.value = "18℃~26℃";
    weatherIcon.value = "☀";
  }
};

const loadScreenData = async () => {
  if (hasExternalStats.value && hasExternalRecords.value) return;

  internalLoading.value = true;
  internalLoadError.value = "";

  try {
    const [stats, records] = await Promise.all([
      getScreenStats(),
      getScreenApplyRecords({ page: 1, size: 50 })
    ]);

    internalTypeSlots.value = stats?.typeStats || stats?.typeSlots || [];
    internalTotalServers.value = stats?.totalCount ?? stats?.totalServers ?? 0;
    internalUsedServers.value = stats?.usedCount ?? stats?.usedServers ?? 0;
    internalAvailableServers.value = stats?.availableCount ?? stats?.availableServers ?? 0;
    internalApplyRecords.value = records?.records || [];
  } catch (error) {
    console.error("加载大屏数据失败:", error);
    internalLoadError.value = error.message || "数据加载失败";
  } finally {
    internalLoading.value = false;
  }
};

const currentTime = computed(
  () =>
    `${String(now.value.getHours()).padStart(2, "0")}:${String(
      now.value.getMinutes()
    ).padStart(2, "0")}:${String(now.value.getSeconds()).padStart(2, "0")}`
);
const currentDate = computed(
  () =>
    `${now.value.getFullYear()}.${String(now.value.getMonth() + 1).padStart(
      2,
      "0"
    )}.${String(now.value.getDate()).padStart(2, "0")}`
);

function openDetail(item) {
  selectedServer.value = selectedServer.value?.applyId === item.applyId ? null : item;
}

const totalCountStyle = {
  position: "absolute",
  left: "52%",
  top: "17%",
  transform: "translateX(-50%)",
};

const usageStatsStyle = {
  position: "absolute",
  left: "48%",
  top: "42%",
  transform: "translate(-50%, -50%)",
};

const serverType1Style = {
  position: "absolute",
  left: "14.8%",
  top: "31%",
};

const serverType2Style = {
  position: "absolute",
  left: "88%",
  top: "31%",
  transform: "translateX(-100%)",
};

const serverType3Style = {
  position: "absolute",
  left: "25%",
  top: "58%",
};

const serverType4Style = {
  position: "absolute",
  left: "79%",
  top: "58%",
  transform: "translateX(-100%)",
};

onMounted(() => {
  updateViewportSize();
  window.addEventListener("resize", updateViewportSize);

  clockTimer = window.setInterval(() => {
    now.value = new Date();
  }, 1000);

  fetchWeather();
  loadScreenData();
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", updateViewportSize);
  if (clockTimer) {
    window.clearInterval(clockTimer);
  }
});
</script>

<style lang="less" scoped>
.viewport {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #03070d;
}

.screen-shell {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.screen-stage {
  position: relative;
  flex: none;
  transform-origin: center center;
  will-change: transform;
}

.page {
  position: relative;
  width: 1920px;
  height: 1080px;
  overflow: hidden;
  background: #03070d;
  color: #fff;
  font-family: "youshehei", "Microsoft YaHei", sans-serif;
}

.bg {
  position: absolute;
  inset: 0;
  background: url("../../images/index/切片 1 (2).png") no-repeat center;
  background-size: 100% 100%;
  z-index: 0;
}

.top-title {
  position: absolute;
  top: 24px;
  left: 58px;
  width: 432px;
  height: 68px;
  background: url("../../images/index/分组 1 (12).png") no-repeat center;
  background-size: 100% 100%;
}

.top-status {
  position: absolute;
  top: 35px;
  right: 55px;
  display: flex;
  align-items: center;
  gap: 15px;
  color: #edfaff;
  text-shadow: 0 0 14px rgba(91, 220, 255, 0.35);
}

.weather-icon {
  width: 26px;
  text-align: center;
  color: #ffd860;
  font-size: 18px;
  line-height: 1;
}

.weather-temp {
  min-width: 118px;
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 0.06em;
}

.time-block {
  text-align: right;
  line-height: 1.2;
}

.time-value {
  font-family: "DIN Alternate", "Bahnschrift", "youshehei", sans-serif;
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
  color: #edfaff;
  letter-spacing: 0.08em;
}

.date-value {
  margin-top: 6px;
  font-size: 14px;
  font-weight: 500;
  opacity: 0.88;
  color: #edfaff;
  white-space: nowrap;
  letter-spacing: 0.18em;
}

.board-base {
  position: absolute;
  left: -660px;
  top: -750px;
  width: 2120px;
  height: 2468px;
  background: url("../../images/index/底座.png") no-repeat center center;
  background-size: 100% 100%;
  pointer-events: none;
  z-index: 1;  /* 中间层，悬浮在bg上 */
}

.left-image {
  position: absolute;
  left: 32px;
  top: 19px;
  width: 1093px;
  height: 1010px;
  background: url("../../images/index/画板 2.png") no-repeat center center;
  background-size: 100% 100%;
  background-color: transparent;
  z-index: 2;  /* 最上层，悬浮在board-base上 */
}

/* 左侧图片上的文字统计样式 */
.stats-container {
  position: relative;
  width: 100%;
  height: 100%;
}

.stat-item {
  position: absolute;
  color: #f2fbff;
  font-family: "youshehei", "Microsoft YaHei", sans-serif;
  z-index: 10;
  text-align: center;
  text-shadow: 0 0 16px rgba(71, 205, 255, 0.35), 0 0 30px rgba(34, 113, 255, 0.14);
}

.stat-label {
  font-size: 30px;
  font-weight: 400;
  line-height: 1.15;
  letter-spacing: 0.1em;
  margin-bottom: 6px;
  text-align: center;
}

.stat-value {
  font-size: 45px;
  font-weight: 700;
  text-align: center;
}

.stat-line {
  font-size: 26px;
  font-weight: 400;
  line-height: 1.6;
  white-space: nowrap;
  text-align: center;
  letter-spacing: 0.08em;
}

.server-type .stat-label {
  font-size: 18px;
  margin-bottom: 10px;
  text-align: center;
  letter-spacing: 0.12em;
}

.server-type .stat-line {
  font-size: 18px;
  text-align: center;
  line-height: 1.55;
}

/* ========== 右侧服务器租用面板 ========== */
.server-panel {
  position: absolute;
  top: 118px;
  right: 45px;
  width: 515px;
}

.server-panel-title {
  height: 51px;
  padding-left: 35px;
  display: flex;
  align-items: center;
  color: #f1fbff;
  font-size: 18px;
  font-weight: 400;
  letter-spacing: 0.16em;
  text-shadow: 0 0 15px rgba(108, 214, 255, 0.45);
  background: url("../../images/index/画板 1 (1).png") no-repeat center;
  background-size: 100% 100%;
  position: relative;
  z-index: 1;
}

.server-table {
  margin-top: 0;
  width: 100%;
  background: rgba(9, 16, 31, 0.6);
  border-radius: 5px;
  display: flex;
  flex-direction: column;
}

.server-table-header {
  min-height: 40px;
  padding: 0 16px 0 35px;
  color: rgba(234, 252, 255, 0.92);
  font-size: 13px;
  font-weight: 400;
  letter-spacing: 0.14em;
  background: url("../../images/index/画板 1 (1).png") no-repeat center;
  background-size: 100% 100%;
  border-bottom: none;
  position: relative;
  z-index: 1;
}

.server-table-header.table-row {
  background: url("../../images/index/画板 1.png") no-repeat center;
  background-size: 100% 100%;
}

.server-table-list {
  flex: 1;
  max-height: 680px;
  overflow-y: auto;
  padding: 6px 0;
}

.server-table-list::-webkit-scrollbar {
  width: 4px;
}

.server-table-list::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
}

.server-table-list::-webkit-scrollbar-thumb {
  background: rgba(121, 221, 255, 0.5);
  border-radius: 2px;
}

.table-empty {
  text-align: center;
  padding: 20px 0;
  color: rgba(234, 252, 255, 0.6);
  font-size: 13px;
  letter-spacing: 0.08em;
}

.table-row {
  display: grid;
  grid-template-columns: 2.2fr 0.5fr 1.5fr 0.8fr;
  align-items: center;
  column-gap: 10px;
}

.table-body-row {
  min-height: 38px;
  margin: 4px 0;
  padding: 0 16px 0 35px;
  color: rgba(245, 251, 255, 0.95);
  font-size: 12px;
  font-weight: 400;
  letter-spacing: 0.08em;
  background: linear-gradient(
    90deg,
    rgba(255, 255, 255, 0) 0%,
    rgba(208, 224, 241, 0.08) 100%
  );
  cursor: pointer;
  transition: all 0.2s ease;
}

.table-body-row:hover,
.table-body-row.active {
  background: linear-gradient(
    90deg,
    rgba(255, 255, 255, 0.03) 0%,
    rgba(220, 237, 255, 0.2) 100%
  );
}

.cell-name,
.cell-company {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

/* 详情区域 - 使用 grid 表格格式，无边框 */
.detail-inline {
  margin: 6px 0 10px 0;
  padding: 12px 16px 12px 35px;
  background: linear-gradient(
      90deg,
      rgba(255, 255, 255, 0) 0%,
      rgba(208, 224, 241, 0.08) 100%
  );
}

.detail-inline-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  padding-bottom: 8px;
  color: #f3fcff;
  font-size: 14px;
  font-weight: 400;
  letter-spacing: 0.12em;
  border-bottom: 1px solid rgba(121, 221, 255, 0.2);
}

.detail-inline-name {
  color: #7df9ff;
  font-size: 15px;
}

/* 使用 grid 实现表格布局，无边框 */
.detail-grid {
  display: grid;
  grid-template-columns: auto 1fr auto 1fr;
  gap: 8px 16px;
  align-items: start;
  padding: 8px 0;
}

.detail-label {
  color: #7df9ff;
  font-weight: 400;
  font-size: 12px;
  letter-spacing: 0.08em;
  white-space: nowrap;
}

.detail-value {
  color: #e8f4ff;
  font-size: 12px;
  letter-spacing: 0.04em;
  word-break: break-all;
}

/* 占满整行的项目 */
.full-width {
  grid-column: span 3;
}
</style>
