## Plan: 内网服务器设备管理平台一期

基于当前项目是 Spring Boot + Vue 初始模板状态，先补齐后端数据与接口骨架，再落地“设备 CRUD + 批量导入 + 申请表导入预览入库”的业务闭环，前端采用极简单页后台样式。重点保证导入流程可追踪、设备状态更新一致、以及后���你提供的第三方解析 API 能无缝接入。

### Steps
1. 梳理领域模型与状态流转，依据 [src/main/resources/ server_manage.sql](src/main/resources/%20server_manage.sql) 定义 `Device`、`DeviceApply`、`DeviceStatus`、`ApplyStatus`。
2. 扩展后端基础能力，在 [pom.xml](pom.xml) 增加 Web/JPA/MySQL/校验/文件处理依赖，并在 [src/main/resources/application.properties](src/main/resources/application.properties) 补全数据源与上传限制配置。
3. 设计设备管理 API，在 `controller/service/repository` 分层实现 `DeviceController`、`DeviceService` 的分页查询、详情、新增、编辑、删除与设备导入入口，统一返回 [src/main/java/com/example/server/common/ApiResponse.java](src/main/java/com/example/server/common/ApiResponse.java)。
4. 设计申请表导入与预览流程，实现 `ApplyImportController`：上传 Word/PDF、调用第三方解析 API、返回字段预览、确认后写入 `t_device_apply` 并事务性更新 `t_device.status`。
5. 重构前端为极简内网页面，在 [frontend/server-manage/src/App.vue](frontend/server-manage/src/App.vue) 拆分“设备管理/申请导入预览”模块，封装 API 请求与状态映射，提供导入进度、字段校对与提交确认交互。

### Further Considerations
1. 第三方解析 API 交互方式需确认：Option A 同步 HTTP 直接返回 JSON；Option B 异步任务轮询；Option C 回调通知。
2. 设备导入文件格式需确认：Option A Excel（推荐）；Option B CSV；Option C 两者都支持并统一模板校验。
3. 申请导入后的冲突策略需确认：Option A SN 冲突拒绝并提示；Option B 跳过冲突记录；Option C 允许覆盖但保留审计日志。

