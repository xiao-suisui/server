# Server Manage Frontend

极简内网页面（Vue 3 + Vite），已对接后端接口：

- 设备列表分页/筛选
- 设备新增、编辑、删除
- 设备 Excel 导入（`.xlsx`）
- 申请导入预览与确认（确认后设备状态改为已领用）

## Development

```powershell
npm install
npm run dev
```

默认通过 `vite.config.js` 把 `/api` 代理到 `http://localhost:8080`。

## Build

```powershell
npm run build
```

## Key API

- `GET /api/devices`
- `POST /api/devices`
- `PUT /api/devices/{id}`
- `DELETE /api/devices/{id}`
- `POST /api/devices/import/excel`
- `POST /api/apply-import/preview`
- `POST /api/apply-import/confirm`
