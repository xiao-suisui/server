<template>
  <div class="viewport">
    <div class="page">
      <div class="bg"></div>
      <div class="top-title"></div>
      <div class="top-status">
        <div class="weather-icon">☀</div>
        <div class="weather-temp">18℃~26℃</div>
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
            <div class="stat-label">服务器总数量：{{ totalServers }}台</div>
          </div>

          <!-- 第二处：已用/可用（五角星中央） -->
          <div class="stat-item usage-stats" :style="usageStatsStyle">
            <div class="stat-line">已用：{{ usedServers }}台</div>
            <div class="stat-line">可用：{{ availableServers }}台</div>
          </div>

          <!-- 第三处：设备类型1（五角星左上） -->
          <div class="stat-item server-type" :style="serverType1Style">
            <div class="stat-label">{{ typeSlots[0]?.deviceName || '-' }}</div>
            <div class="stat-line">已用：{{ typeSlots[0]?.usedCount || 0 }}台</div>
            <div class="stat-line">可用：{{ typeSlots[0]?.availableCount || 0 }}台</div>
          </div>

          <!-- 第四处：设备类型2（五角星右上） -->
          <div class="stat-item server-type" :style="serverType2Style">
            <div class="stat-label">{{ typeSlots[1]?.deviceName || '-' }}</div>
            <div class="stat-line">已用：{{ typeSlots[1]?.usedCount || 0 }}台</div>
            <div class="stat-line">可用：{{ typeSlots[1]?.availableCount || 0 }}台</div>
          </div>

          <!-- 第五处：设备类型3（五角星左下） -->
          <div class="stat-item server-type" :style="serverType3Style">
            <div class="stat-label">{{ typeSlots[2]?.deviceName || '-' }}</div>
            <div class="stat-line">已用：{{ typeSlots[2]?.usedCount || 0 }}台</div>
            <div class="stat-line">可用：{{ typeSlots[2]?.availableCount || 0 }}台</div>
          </div>

          <!-- 第六处：设备类型4（五角星右下） -->
          <div class="stat-item server-type" :style="serverType4Style">
            <div class="stat-label">{{ typeSlots[3]?.deviceName || '-' }}</div>
            <div class="stat-line">已用：{{ typeSlots[3]?.usedCount || 0 }}台</div>
            <div class="stat-line">可用：{{ typeSlots[3]?.availableCount || 0 }}台</div>
          </div>
        </div>
      </div>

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
            <template v-for="item in applyRecords" :key="item.applyId">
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
            <div v-if="!loading && !applyRecords.length" class="table-empty">暂无申请记录</div>
            <div v-if="loading" class="table-empty">加载中...</div>
            <div v-if="loadError" class="table-empty">{{ loadError }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from "vue";

// 假设这些数据是从 props 或 store 中获取的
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
    default: ''
  }
});

const selectedServer = ref(null);
const weatherIcon = ref("☀");
const weatherTemp = ref("加载中...");

// 格式化配置参数
const formatConfigParams = (configParams) => {
  if (!configParams || !Array.isArray(configParams)) return '-';
  return configParams.join('；');
};

// 格式化序列号
const formatSerialNumbers = (serialNumbers) => {
  if (!serialNumbers || !Array.isArray(serialNumbers)) return '-';
  return serialNumbers.join('，');
};

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-';
  try {
    const date = new Date(dateStr);
    if (isNaN(date.getTime())) return dateStr;
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}/${month}/${day}`;
  } catch (error) {
    return dateStr;
  }
};

// 获取天气数据
const fetchWeather = async () => {
  try {
    const response = await fetch('https://wttr.in/Beijing?format=j1');
    const data = await response.json();
    
    const currentTemp = data.current_condition[0].temp_C;
    const maxTemp = data.weather[0].maxtempC;
    const minTemp = data.weather[0].mintempC;
    
    const weatherDesc = data.current_condition[0].weatherDesc[0].value;
    let icon = "☀";
    if (weatherDesc.includes("Cloud") || weatherDesc.includes("云")) icon = "☁";
    else if (weatherDesc.includes("Rain") || weatherDesc.includes("雨")) icon = "🌧";
    else if (weatherDesc.includes("Snow") || weatherDesc.includes("雪")) icon = "❄";
    else if (weatherDesc.includes("Thunder") || weatherDesc.includes("雷")) icon = "⛈";
    
    weatherIcon.value = icon;
    weatherTemp.value = `${currentTemp}℃~${maxTemp}℃/${minTemp}℃`;
  } catch (error) {
    console.error("获取天气失败:", error);
    weatherTemp.value = "18℃~26℃";
    weatherIcon.value = "☀";
  }
};

const now = new Date();
const currentTime = computed(
  () =>
    `${String(now.getHours()).padStart(2, "0")}:${String(
      now.getMinutes()
    ).padStart(2, "0")}:00`
);
const currentDate = computed(
  () =>
    `${now.getFullYear()}.${String(now.getMonth() + 1).padStart(
      2,
      "0"
    )}.${String(now.getDate()).padStart(2, "0")}`
);

function openDetail(item) {
  selectedServer.value = selectedServer.value?.applyId === item.applyId ? null : item;
}

// 五角星状位置配置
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

// 组件挂载时获取天气
onMounted(() => {
  fetchWeather();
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

.page {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: #03070d;
  color: #fff;
}

.bg {
  position: absolute;
  inset: 0;
  background: url("../images/index/切片 1 (2).png") no-repeat center;
  background-size: 100% 100%;
}

.top-title {
  position: absolute;
  top: calc(0.02 * 100vh);
  left: calc(0.03 * 100vw);
  width: calc(0.22 * 100vw);
  height: calc(0.06 * 100vh);
  background: url("../images/index/分组 1 (12).png") no-repeat center;
  background-size: 100% 100%;
}

.top-status {
  position: absolute;
  top: calc(35 / 1080 * 100vh);
  right: calc(55 / 1920 * 100vw);
  display: flex;
  align-items: center;
  gap: calc(15 / 1920 * 100vw);
  color: #edfaff;
}

.weather-icon {
  color: #ffd860;
  font-size: calc(17 / 1920 * 100vw);
}

.weather-temp {
  font-size: calc(15 / 1920 * 100vw);
}

.time-block {
  text-align: right;
  line-height: 1.2;
}

.time-value {
  font-size: calc(21 / 1920 * 100vw);
  font-weight: 700;
  line-height: 1;
  color: #edfaff;
}

.date-value {
  margin-top: calc(4 / 1080 * 100vh);
  font-size: calc(13 / 1920 * 100vw);
  opacity: 0.88;
  color: #edfaff;
  white-space: nowrap;
}

/* 左侧画板2 */
.left-image {
  position: absolute;
  left: calc(32 / 1920 * 100vw);
  top: calc(-70 / 1080 * 100vh);
  width: calc(0.675 * 100vw);
  height: calc(1.1 * 100vh);
  background: url("../images/index/画板 2.png") no-repeat center center;
  background-size: 100% 100%;
  background-color: transparent;
}

/* 左侧图片上的文字统计样式 */
.stats-container {
  position: relative;
  width: 100%;
  height: 100%;
}

.stat-item {
  position: absolute;
  color: #fff;
  font-family: "Microsoft YaHei", sans-serif;
  z-index: 10;
  text-align: center;
}

.stat-label {
  font-size: calc(30 / 1920 * 100vw);
  font-weight: 600;
  margin-bottom: calc(5 / 1080 * 100vh);
  text-align: center;
}

.stat-value {
  font-size: calc(45 / 1920 * 100vw);
  font-weight: 700;
  text-align: center;
}

.stat-line {
  font-size: calc(26 / 1920 * 100vw);
  line-height: 1.6;
  white-space: nowrap;
  text-align: center;
}

.server-type .stat-label {
  font-size: calc(15 / 1920 * 100vw);
  margin-bottom: calc(10 / 1080 * 100vh);
  text-align: center;
}

.server-type .stat-line {
  font-size: calc(15 / 1920 * 100vw);
  text-align: center;
}

/* ========== 右侧服务器租用面板 ========== */
.server-panel {
  position: absolute;
  top: calc(0.11 * 100vh);
  right: calc(45 / 1920 * 100vw);
  width: calc(515 / 1920 * 100vw);
}

.server-panel-title {
  height: calc(51 / 1080 * 100vh);
  padding-left: calc(35 / 1920 * 100vw);
  display: flex;
  align-items: center;
  color: #f1fbff;
  font-size: calc(16 / 1920 * 100vw);
  font-weight: 700;
  letter-spacing: 0.08em;
  background: url("../images/index/画板 1 (1).png") no-repeat center;
  background-size: 100% 100%;
  position: relative;
  z-index: 1;
}

.server-table {
  margin-top: 0;
  width: 100%;
  background: rgba(9, 16, 31, 0.6);
  border-radius: calc(5 / 1920 * 100vw);
  display: flex;
  flex-direction: column;
}

.server-table-header {
  min-height: calc(40 / 1080 * 100vh);
  padding: 0 calc(16 / 1920 * 100vw) 0 calc(35 / 1920 * 100vw);
  color: rgba(234, 252, 255, 0.92);
  font-size: calc(12 / 1920 * 100vw);
  font-weight: 700;
  background: url("../images/index/画板 1 (1).png") no-repeat center;
  background-size: 100% 100%;
  border-bottom: none;
  position: relative;
  z-index: 1;
}

.server-table-header.table-row {
  background: url("../images/index/画板 1.png") no-repeat center;
  background-size: 100% 100%;
}

.server-table-list {
  flex: 1;
  max-height: calc(680 / 1080 * 100vh);
  overflow-y: auto;
  padding: calc(6 / 1080 * 100vh) 0;
}

.server-table-list::-webkit-scrollbar {
  width: calc(4 / 1920 * 100vw);
}

.server-table-list::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.1);
  border-radius: calc(2 / 1920 * 100vw);
}

.server-table-list::-webkit-scrollbar-thumb {
  background: rgba(121, 221, 255, 0.5);
  border-radius: calc(2 / 1920 * 100vw);
}

.table-empty {
  text-align: center;
  padding: calc(20 / 1080 * 100vh) 0;
  color: rgba(234, 252, 255, 0.6);
  font-size: calc(12 / 1920 * 100vw);
}

.table-row {
  display: grid;
  grid-template-columns: 2.2fr 0.5fr 1.5fr 0.8fr;
  align-items: center;
  column-gap: calc(10 / 1920 * 100vw);
}

.table-body-row {
  min-height: calc(38 / 1080 * 100vh);
  margin: calc(4 / 1080 * 100vh) 0;
  padding: 0 calc(16 / 1920 * 100vw) 0 calc(35 / 1920 * 100vw);
  color: rgba(245, 251, 255, 0.95);
  font-size: calc(11 / 1920 * 100vw);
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
  margin: calc(6 / 1080 * 100vh) 0 calc(10 / 1080 * 100vh) 0;
  padding: calc(12 / 1080 * 100vh) calc(16 / 1920 * 100vw);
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
  margin-bottom: calc(12 / 1080 * 100vh);
  padding-bottom: calc(8 / 1080 * 100vh);
  color: #f3fcff;
  font-size: calc(13 / 1920 * 100vw);
  font-weight: 700;
  border-bottom: 1px solid rgba(121, 221, 255, 0.2);
}

.detail-inline-name {
  color: #7df9ff;
  font-size: calc(14 / 1920 * 100vw);
}

/* 使用 grid 实现表格布局，无边框 */
.detail-grid {
  display: grid;
  grid-template-columns: auto 1fr auto 1fr;
  gap: calc(8 / 1080 * 100vh) calc(16 / 1920 * 100vw);
  align-items: start;
  padding: calc(8 / 1080 * 100vh) 0;
}

.detail-label {
  color: #7df9ff;
  font-weight: 600;
  font-size: calc(11 / 1920 * 100vw);
  white-space: nowrap;
}

.detail-value {
  color: #e8f4ff;
  font-size: calc(11 / 1920 * 100vw);
  word-break: break-all;
}

/* 占满整行的项目 */
.full-width {
  grid-column: span 3;
}
</style>