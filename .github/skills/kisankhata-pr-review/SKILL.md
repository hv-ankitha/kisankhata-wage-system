---
name: kisankhata-pr-review
description: >-
  Reviews KisanKhata pull requests, feature branches, and diffs for defects
  involving the Java 25 and Spring Boot application, MySQL/JPA persistence,
  role authorization, wage calculations, advances, payouts, and web interface.
  Use before merging changes.
---

# KisanKhata PR Review Checklist

Target repository: KisanKhata. Refer to `pom.xml`, `README.md`,
`src/main/resources/application.yml`, `src/main/resources/schema.sql`, affected
Java source and tests, and `src/main/resources/static/` when relevant.

## 1. Review Workflow

1. **Inspect the PR and diff** against the actual target branch. Do not assume
   the target is `main`; use PR metadata or the repository's available refs.
   ```powershell
   git status --short
   git branch --show-current
   git log --oneline <target>..HEAD
   git diff --stat <target>...HEAD
   git diff <target>...HEAD
   ```
   - [ ] Review the complete diff and inspect affected callers, tests, and
     configuration.
   - [ ] Keep review read-only. Do not reset, overwrite, or include unrelated
     worktree changes.
   - [ ] Check that credentials, bootstrap keys, bearer tokens, `.env` files,
     logs, and generated build output are not included.
2. **Run relevant checks** with the repository's Maven wrapper and JDK 25:
   ```powershell
   .\mvnw.cmd test
   ```
   On Unix-like systems, use `./mvnw test`. Run focused tests first when
   appropriate; run the full suite when the change warrants it.
   - [ ] Report actual test counts and failures. Do not infer success from
     prior runs or documentation.
   - [ ] Do not run database-dependent checks against a shared or production
     database. Use an explicitly isolated test database if required.
3. **Review the affected behavior** in the sections below. Report only
   actionable findings supported by the diff and source evidence. Do not report
   style preferences, speculative risks, or pre-existing defects as introduced
   PR findings.

## 2. Architecture, Security & Authorization Checklist

### Spring Application Structure

- [ ] Keep HTTP mapping and request/response handling in controllers, business
  rules and transaction boundaries in services, and persistence operations in
  repositories.
- [ ] Keep API request and response types separate from JPA entities where the
  existing API does so. Preserve validation and consistent API error handling.
- [ ] Avoid broad exception catches, silent fallbacks, and error responses that
  expose internal details.
- [ ] For static web UI changes, verify authorization is enforced by the
  server, not only by hidden controls or client-side checks.

### Authentication, Roles & Sensitive Data

- [ ] Protected endpoints require a valid bearer session. Public endpoints
  remain limited to the intended health, login, owner bootstrap, and bootstrap
  status flows.
- [ ] Owner-only operations (user creation, audit-log access, and farm/budget
  creation) and owner/supervisor management operations retain their intended
  role restrictions.
- [ ] Worker accounts are linked to active worker records and can access only
  their own work logs, advances, payouts, and notifications. Notification-read
  operations must also enforce worker ownership.
- [ ] Authorization is checked for each affected route, HTTP method, and
  worker-filter parameter; do not rely on the UI to enforce access.
- [ ] Owner bootstrap remains unavailable without its configured secret and
  cannot initialize a second owner. Passwords remain hashed; session tokens
  remain random, expiring, and stored as hashes.
- [ ] Passwords, `KISANKHATA_BOOTSTRAP_KEY`, bearer tokens, and database
  credentials are not committed, logged, or returned in errors.

## 3. Farm Wage Domain & Transactional Integrity Checklist

- [ ] Wage calculations consistently use `BigDecimal`: base pay is quantity
  times rate per unit; overtime and allowance are added; deduction is
  subtracted; and currency rounding is consistent.
- [ ] Invalid quantities, negative rates/hours/allowances/deductions, and
  deductions greater than gross pay are rejected before persistence.
- [ ] Work logs retain correct worker, date, pay type, field/job associations,
  and calculated totals. Invalid related IDs or failed writes do not leave
  partial data.
- [ ] Payouts include only unpaid work logs for the requested worker and date
  range. A work log cannot be paid twice, including in concurrent settlement
  attempts.
- [ ] Outstanding advances are recovered oldest-first and up to net wages.
  Advance balances, payout totals, associated work logs, and worker
  notifications remain consistent.
- [ ] Payout settlement is atomic: a failure does not partially persist payout
  data, advance recovery, or notifications.
- [ ] Farm/field/job relationships, worker ownership, farm budgets, payroll
  reports, and audit entries remain consistent with existing business rules.
  Do not assume an undocumented budget-overrun policy.
- [ ] Notifications and audit records do not disclose credentials or tokens;
  audit behavior continues to represent the intended authenticated writes.

## 4. Spring Data JPA & MySQL Checklist

- [ ] Changes to JPA entities are consistent with
  `src/main/resources/schema.sql`, including columns, lengths, relationships,
  uniqueness constraints, and indexes.
- [ ] Preserve database constraints that prevent duplicate usernames/worker
  links, invalid relationships, duplicate farm-scoped names, and a work log
  being linked to multiple payouts.
- [ ] Account for `spring.jpa.hibernate.ddl-auto: validate` and SQL
  initialization at startup when changing schema or initialization behavior.
- [ ] Review transaction boundaries and locking where concurrent changes could
  violate payout, balance, or ownership invariants.
- [ ] Avoid destructive schema changes or database checks against shared data.
  Validate database behavior only with an explicitly isolated disposable
  database.

## 5. Required PR Review Output Format

Return every review using this structure:

```markdown
### Summary
- Branch / Diff Scope: `<source-branch> -> <target-branch>` (`<files changed>`)
- Verification: `<commands actually run and pass/fail counts>`
- Overview: <1-3 concise sentences summarizing purpose and risk level>

### Blockers
- **[Severity: Critical|High]** `<title>` — `<path>:<line>`
  - Issue: <concrete defect, impact, and triggering conditions>
  - Required Fix: <specific actionable remediation>

### Suggestions
- **[Severity: Medium|Low]** `<title>` — `<path>:<line>`
  - Note: <non-blocking improvement or missing test case>

### Checklist
- [ ] Workflow, Git Hygiene & Tests
- [ ] Architecture, Security & Authorization
- [ ] Farm Wage Domain & Transactional Integrity
- [ ] Spring Data JPA & MySQL

### Verdict
`Approve` | `Approve with Minor Comments` | `Request Changes` | `Review Incomplete`
```

List blockers before suggestions. Cite changed lines and concrete evidence;
never fabricate paths, line numbers, or test results. Say explicitly when there
are no actionable findings, and mark relevant checks as not run when evidence
is unavailable.
