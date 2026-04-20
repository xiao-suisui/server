## Plan: 新大屏后端重构对齐方案

以数据库字段为主线，重建“设备统计 + 领用列表 + 详情预览”后端契约，并允许前端字段名统一重命名。先冻结大屏展示字段，再补后端聚合接口与DTO映射，最后再回调前端消费层，避免重复改动和接口返工，确保新大屏能直接使用真实数据替换当前静态样例。

### Steps
1. 盘点新大屏字段与交互，建立 [ScreenView.vue](frontend/server-manage/src/views/screen/ScreenView.vue) 到 `t_device`/`t_device_apply` 字段映射清单。  
2. 统一接口契约命名，定义统计与列表DTO（以 [Device](src/main/java/com/example/server/device/entity/Device.java)、[DeviceApply](src/main/java/com/example/server/apply/entity/DeviceApply.java) 为准）。  
3. 新增大屏专用聚合查询服务，在 [ApplyImportService](src/main/java/com/example/server/apply/service/ApplyImportService.java) 与 [DeviceService](src/main/java/com/example/server/device/service/DeviceService.java) 提供统计、列表、详情数据。  
4. 在 [ApplyImportController](src/main/java/com/example/server/apply/controller/ApplyImportController.java) 增加大屏读取接口（统计、分页列表、详情、图片预览），复用 [ApiResponse](src/main/java/com/example/server/common/ApiResponse.java) 与 [PageResponse](src/main/java/com/example/server/common/PageResponse.java)。  
5. 前端改造为接口驱动：将 [ScreenView.vue](frontend/server-manage/src/views/screen/ScreenView.vue) 的 `serverList` 静态数据替换为后端响应，并统一字段名到数据库语义。  
6. 收敛路由与页面入口，修正 [index.js](frontend/server-manage/src/router/index.js) 对 `ScreenView` 的路径引用，避免新大屏无法加载导致联调阻塞。  

### Further Considerations
1. 大屏接口粒度：Option A 单聚合接口（一次返回全部）/ Option B 统计与列表分离（更易缓存）/ Option C 再拆详情接口。  
2. 字段命名策略：Option A 全量改前端到数据库命名 / Option B 后端DTO兼容旧字段 / Option C 渐进双字段过渡。  
3. 申请记录展示深度：Option A 仅列表+展开基础信息 / Option B 增加 `applyNo` 与图片预览 / Option C 增加按单位与时间筛选。  

请先确认这版是你要的方向（这是第一版草案），我再按你选的 Option 细化成可直接执行的任务清单。
