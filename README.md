# Server Device Management Backend

Minimal intranet backend for device management with these rules:

- Device status only has 2 states: `0` in stock, `1` borrowed.
- Applying import means already approved and borrowed.
- No return workflow is included.
- Device import supports Excel (`.xlsx`) only.
- SN conflict in Excel import is rejected directly.

## Database

Use schema from `src/main/resources/new_server_manage.sql`.

## Run

1. Update MySQL credentials in `src/main/resources/application.properties`.
2. Start app:

```bash
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## API Overview

- `GET /api/devices` page query
- `GET /api/devices/{id}` detail
- `POST /api/devices` create
- `PUT /api/devices/{id}` update
- `DELETE /api/devices/{id}` delete (forbidden when status=1)
- `POST /api/devices/import/excel` device import (`multipart/form-data`, field: `file`)
- `POST /api/apply-import/preview` preview parsed apply payload
- `POST /api/apply-import/confirm` persist apply and set related devices to status=1

## Excel Template (first sheet)

Header row + data rows:

1. `device_name`
2. `sn_code`
3. `params` (split by line break or `;`)
4. `location`

Example params cell:

`1. CPU...;2. Memory...;3. Disk...`

