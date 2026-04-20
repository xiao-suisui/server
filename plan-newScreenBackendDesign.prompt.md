## Plan: 新大屏后端重构对齐方案（已选定 1B / 2A / 3A）

### 已确认决策
1. 接口粒度：采用 **Option B**（统计接口与列表接口��离，便于缓存和局部刷新）。
2. 字段命名：采用 **Option A**（前端字段全量对齐数据库语义，减少映射歧义）。
3. 展示深度：采用 **Option A**（申请记录仅列表 + 基础展开信息，本期不做图片预览入口）。

### 目标
基于 `t_device` 与 `t_device_apply` 重建大屏数据来源，替换 [ScreenView.vue](frontend/server-manage/src/views/screen/ScreenView.vue) 中静态 `serverList`，实现“左侧统计 + 右侧申请列表 + 点击展开详情”的真实数据联动。

### 执行清单（按开发顺序）
1. 字段对齐清单冻结  
   - 输出大屏字段到数据库字段映射表（以 `t_device`、`t_device_apply` 为准）。  
   - 前端字段统一命名：`deviceName`、`quantity`、`unitName`、`createdAt`、`contactPerson`、`contactPhone`、`preLocation`、`postLocation`、`configParams`、`serialNumbers`。  

2. 后端统计接口（大屏左侧）  
   - 新增 `GET /api/screen/stats`。  
   - 返回结构建议：`totalCount`、`usedCount`、`availableCount`、`typeStats[]`（按设备名聚合在库/已用）。  
   - 数据来源：`t_device.status`（0 在库，1 已领用）。  

3. 后端申请列表接口（大屏右侧）  
   - 新增 `GET /api/screen/apply-records?page=1&size=20&keyword=`。  
   - 返回 `PageResponse`，记录项字段仅保留当前大屏所需基础字段。  
   - 排序规则：`createdAt desc`。  
   - 关键字范围：`unit_name`、`contact_person`、`device_name`。  

4. 后端服务层实现  
   - 在 service 层增加 `screenStats()` 与 `pageApplyRecords(...)`。  
   - 统一 DTO 转换，避免 controller 直接拼装数据。  
   - `config_params`、`serial_numbers` 使用现有 `JsonHelper` 反序列化为数组。  

5. 前端大屏改造  
   - [ScreenView.vue](frontend/server-manage/src/views/screen/ScreenView.vue) 去除静态 `serverList` 主数据依赖。  
   - 页面加载时并行请求统计接口与申请列表接口。  
   - 点击行展开仅展示基础详情（联系人、电话、前后位置、配置参数、SN）。  
   - 保留当前视觉样式不大改，仅替换数据来源与字段名。  

6. 路由与目录校验  
   - 修正 [index.js](frontend/server-manage/src/router/index.js) 对 `ScreenView` 的导入路径，确保指向 `views/screen/ScreenView.vue`。  

7. 联调与验收  
   - 验收点 A：左侧总量/已用/可用与数据库一致。  
   - 验收点 B：右侧列表分页与排序正确。  
   - 验收点 C：点击展开详情字段完整且不再使用硬编码默��值。  

### 本期边界（不做）
1. 申请记录图片在大屏内预览。  
2. 多维筛选（时间区间、单位下拉、状态组合筛选）。  
3. 单接口返回全量大屏数据聚合。

### 下一步
按本计划进入实现阶段：先后端接口与 DTO，再前端替换数据源，最后联调校验。
