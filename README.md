# KisanKhata

KisanKhata is a Spring Boot and MySQL application for recording farm labor and calculating wages.

## Run locally

1. Start MySQL and create (or allow the application to create) the `kisankhata` database.
2. Set `MYSQL_USER` and `MYSQL_PASSWORD` if your local MySQL credentials differ from the defaults.
3. Set a private `KISANKHATA_BOOTSTRAP_KEY` to initialize the first owner account.
4. Run `.\mvnw.cmd spring-boot:run`.

The application listens on port `8080`. `schema.sql` creates the initial worker and work-log tables.

## Java package structure

Java code is organized under `com.kisankhata` by responsibility:

- `controller` — HTTP endpoints.
- `dto` — API requests, responses, and transfer types.
- `entity` — persistence and domain data models.
- `service` — business use cases and wage calculations.
- `repository` — database access.
- `config` — application configuration and request interceptors.
- `exception` — application exceptions and HTTP error handling.

## Available API

- `GET /api/health` — application and database status.
- `POST /api/auth/bootstrap` — initialize the first owner using the `X-Bootstrap-Key` header.
- `POST /api/auth/login` — create a 12-hour bearer-token session.
- `POST /api/auth/users` — owner-only creation of supervisor or worker accounts.
- `GET /api/auth/me` / `POST /api/auth/logout` — inspect or revoke the current session.
- `POST /api/farms` / `GET /api/farms` — create and list farms.
- `POST /api/fields` / `GET /api/fields` — create and list fields, optionally filter with `?farmId={id}`.
- `POST /api/jobs` / `GET /api/jobs` — create and list farm jobs, optionally filter with `?farmId={id}`.
- `POST /api/budgets` / `GET /api/budgets` — set and review farm budgets with labor costs and remaining balance.
- `POST /api/workers` — register a worker with `fullName` and unique `phone`.
- `GET /api/workers` — list registered workers.
- `POST /api/work-logs` — record work and calculate wages.
- `GET /api/work-logs` — list work logs; optionally filter with `?workerId={id}`.
- `POST /api/advances` — record a worker advance.
- `GET /api/advances` — list advances; optionally filter with `?workerId={id}`.
- `GET /api/notifications?workerId={id}` — read in-app advance and payout notifications.
- `PATCH /api/notifications/{notificationId}/read?workerId={id}` — mark a notification as read.
- `POST /api/payouts` — settle unpaid work logs for a worker and date range.
- `GET /api/payouts` — list payout history; optionally filter with `?workerId={id}`.
- `GET /api/reports/payroll?periodStart={date}&periodEnd={date}` — payroll totals by worker; optionally filter with `farmId`.
- `GET /api/audit-logs` — latest 100 successful write actions (owner only).

Payouts include only work logs not already associated with a payout. Outstanding advances are recovered oldest-first, up to the worker's net wages for the selected period; any remaining advance balance carries forward. A payout and its advance recovery are committed together.

Example work-log request:

```json
{
  "workerId": 1,
  "fieldId": 3,
  "jobId": 2,
  "workDate": "2026-05-17",
  "payType": "HOURLY",
  "quantity": 8,
  "ratePerUnit": 100,
  "overtimeHours": 2,
  "overtimeRate": 150,
  "allowance": 50,
  "deduction": 100,
  "notes": "Field preparation"
}
```

`quantity` is the number of applicable units (days, hours, pieces, or contract units). Base pay is `quantity × ratePerUnit`; overtime and allowance are added, then deduction is subtracted. Monetary results are rounded to two decimal places. For a fixed contract amount, use a quantity of `1` and the agreed amount as `ratePerUnit`.

The current implementation covers farm, field, and job setup; user roles; worker registration; field/job-linked work logs; wage calculation; advances; payout settlement; farm budget tracking; payroll summaries; in-app worker notifications; and an audit trail of successful authenticated write requests.

After bootstrap, send `Authorization: Bearer <token>` with protected requests. Owners can manage farms, accounts, budgets, and payroll. Supervisors can manage fields, jobs, workers, work logs, advances, payouts, and reports. Worker accounts must be linked to a worker record and can read their own work logs, advances, payouts, and notifications.

The web login screen is role-aware. The first-owner setup form appears only until an owner account exists; subsequent supervisors and workers are created by the owner from the team account section. Public signup is not enabled because the problem statement assigns worker and supervisor account administration to the owner.
