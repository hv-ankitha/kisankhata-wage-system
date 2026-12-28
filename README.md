# KisanKhata

KisanKhata is a Spring Boot and MySQL application for recording farm labor and calculating wages.

## Run locally

1. Start MySQL and create (or allow the application to create) the `kisankhata` database.
2. Set `MYSQL_USER` and `MYSQL_PASSWORD` in the same terminal before starting the application.
3. Set a private `KISANKHATA_BOOTSTRAP_KEY` to initialize the first owner account.
4. Run `.\mvnw.cmd spring-boot:run`.

For PowerShell, configure these values as environment variables (replace the placeholders with your own local credentials):

```powershell
$env:MYSQL_USER = "root"
$env:MYSQL_PASSWORD = "<your-MySQL-password>"
$env:KISANKHATA_BOOTSTRAP_KEY = "<private-bootstrap-key>"
.\mvnw.cmd spring-boot:run
```

The application listens on port `8080`. Flyway creates the schema on a fresh database and applies additive migrations to an existing database; existing records are retained. The legacy `schema.sql` is not executed automatically.

## Background image attribution

The sign-in page background is a cropped photo by Basile Morin, "[Two farmers driving a tractor towing a raft loaded with green rice sheaves in a paddy field of Vang Vieng Laos](https://commons.wikimedia.org/wiki/File:Two_farmers_driving_a_tractor_towing_a_raft_loaded_with_green_rice_sheaves_in_a_paddy_field_of_Vang_Vieng_Laos.jpg)," from Wikimedia Commons. It is licensed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).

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
- `GET /api/auth/users`, `PUT /api/auth/users/{id}`, `PATCH /api/auth/users/{id}/deactivate` — owner-only team account management.
- `GET /api/auth/me` / `POST /api/auth/logout` — inspect or revoke the current session.
- `POST /api/farms`, `PUT /api/farms/{id}`, `GET /api/farms` — owner-managed farms.
- `POST /api/fields`, `PUT /api/fields/{id}`, `GET /api/fields` — owner-managed fields, optionally filter with `?farmId={id}`.
- `POST /api/jobs`, `PUT /api/jobs/{id}`, `PATCH /api/jobs/{id}/deactivate`, `GET /api/jobs` — owner-managed jobs, pay agreements, and hazard allowances.
- `POST /api/budgets` / `GET /api/budgets` — set and review farm budgets with labor costs and remaining balance.
- `PUT /api/budgets/{id}` — owner-only update of an existing budget allocation.
- `POST /api/workers`, `PUT /api/workers/{id}`, `PATCH /api/workers/{id}/deactivate`, `GET /api/workers` — register, update, and deactivate workers and their wage defaults.
- `POST /api/work-logs`, `PUT /api/work-logs/{id}`, `DELETE /api/work-logs/{id}` — record, edit, or cancel unpaid work entries.
- `POST /api/work-logs/contracts` — record one fixed-price contract task split evenly across selected workers.
- `GET /api/work-logs` — list or filter work logs by worker, field, job, or date.
- `POST /api/advances` — submit an advance request; owners approve or reject it with `PATCH /api/advances/{id}/decision`.
- Worker advance requests are limited by the owner-configured outstanding limit on the worker profile.
- `GET /api/advances` — list advances; optionally filter with `?workerId={id}`.
- `GET /api/notifications?workerId={id}` — read in-app advance and payout notifications.
- `PATCH /api/notifications/{notificationId}/read?workerId={id}` — mark a notification as read.
- `POST /api/pay-cycles` — create daily, weekly, or seasonal pay cycles.
- `GET /api/pay-cycles` / `GET /api/pay-cycles/{id}/summary` — review cycles and unpaid work by worker.
- `POST /api/payouts/cycles/{id}` — record a cash, UPI, or bank payout and generate a receipt code.
- `PATCH /api/pay-cycles/{id}/close` — close a cycle once all its work entries are paid.
- `GET /api/payouts` — list payout history; optionally filter with `?workerId={id}`.
- `GET /api/reports/payroll?periodStart={date}&periodEnd={date}` — payroll totals by worker; optionally filter with `farmId`.
- `GET /api/reports/worker-statement` — worker work, paid/pending wages, and outstanding advances for a date range.
- `GET /api/reports/costs` — labor cost grouped by job, field, or crop.
- `GET /api/reports/productivity?dimension={WORKER|JOB|FIELD|CROP}&periodStart={date}&periodEnd={date}` — work-log and worker counts with daily days, hourly hours, piece-rate units, and contract-task totals kept separate.
- `GET /api/reports/pending-payouts` / `GET /api/reports/outstanding-advances` — review unpaid wages and outstanding advances.
- `GET /api/wage-rules`, `PUT /api/wage-rules` — review and owner-configure minimum rates for each wage method.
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
  "quantity": 10,
  "ratePerUnit": 100,
  "allowance": 50,
  "deduction": 100,
  "notes": "Field preparation"
}
```

`quantity` is the number of applicable units (days, hours, or pieces). For hourly work, it represents total hours: the first 8 hours use the regular rate and any additional hours are automatically paid at 1.5×. Other pay types continue to use explicitly entered overtime hours and rate. Base pay, overtime, and allowance are added, then deduction is subtracted. Monetary results are rounded to two decimal places. Record fixed-price contract tasks through `/api/work-logs/contracts`; the task total is divided among the selected workers, with any remaining cent assigned to the first worker.

When a job with a configured rate is selected for a work log, the job's rate and pay type are applied; the form displays these as job-controlled values. Without a configured job rate, the work-log rate and pay type are entered manually (the worker's default rate is suggested when available). Fields and jobs belong to farms; selecting one filters the other to the same farm.

The application includes role-aware owner, supervisor, and worker workflows; wage agreements and configurable minimum rates; shared contract tasks; duplicate-entry checks; attendance editing before settlement; capped advance requests and approvals; pay-cycle closure and printable payment receipts; editable budget allocations and dashboard alerts; payroll, printable worker-statement, cost, and productivity reports; worker notifications; and an audit trail.

After bootstrap, send `Authorization: Bearer <token>` with protected requests. Owners manage farm records, accounts, budgets, advance decisions, wage rules, pay cycles, and payouts. Supervisors can record and review work, submit advances, and view reports. Worker accounts must be linked to a worker record and can read their own work logs, wage statement, advances, payouts, and notifications, and can submit advance requests.

The web login screen is role-aware. The first-owner setup form appears only until an owner account exists; subsequent supervisors and workers are created by the owner from the team account section. Public signup and self-service password recovery are not enabled. Store the owner credentials securely; the application does not provide an owner password-reset flow.
