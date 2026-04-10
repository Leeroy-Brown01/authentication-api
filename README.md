# auth-api README

`auth-api` is the identity service for Roomify. It should stay small, security-focused, and intentionally separate from the main business monolith.

## Why It Exists

Authentication has different concerns from the rest of the platform:

- credentials and password hashing
- token issuance and refresh
- verification flows
- session security
- auth-side audit logging

Separating it reduces coupling and keeps sensitive logic in one place.

## What Belongs in `auth-api`

- registration
- login and logout
- refresh tokens
- password reset
- email verification
- phone or OTP verification
- security and auth audit events
- frontend activity ingestion if you want auth-linked audit trails

## What Should Not Belong Here

- listing CRUD
- KYC business decisions
- subscription entitlement rules
- landlord or tenant profile details
- chat and notification delivery

## Suggested Route Groups

### Identity

- `/api/auth/register`
- `/api/auth/register/tenant`
- `/api/auth/register/landlord`
- `/api/auth/register/admin`
- `/api/auth/login`
- `/api/auth/logout`
- `/api/auth/refresh`
- `/api/auth/me`

### Recovery and verification

- `/api/auth/forgot-password`
- `/api/auth/reset-password`
- `/api/auth/send-email-verification`
- `/api/auth/verify-email`
- `/api/auth/send-otp`
- `/api/auth/verify-otp`

### Audit

- `/api/audit/frontend-activity`

## Data Ownership

`auth-api` owns:

- auth users / identity records
- password hashes
- refresh tokens / session records
- verification tokens / OTP records
- security audit logs

JWT claims include:

- `userId`
- `email`
- `role`

## Relationship With `core-api`

`auth-api` should be the source of truth for:

- who the user is
- whether the token is valid
- what top-level role the user has

`core-api` should be the source of truth for:

- profile completeness
- KYC status
- subscription entitlements
- business permissions derived from platform state

## Relationship With `messaging-api`

`auth-api` can publish events such as:

- user registered
- user logged in
- user logged out
- password reset requested

`messaging-api` can use those events for security notifications, welcome flows, and related communication logic.

## Operational Notes

- default local port: `8080`
- database: PostgreSQL
- auth events: Kafka topic publishing
- keep the service intentionally small as platform scope grows

## Package Structure

Current implementation uses:

- `audit`
- `config`
- `constant`
- `controller`
- `dto`
- `enums`
- `event`
- `exception`
- `kafka`
- `mapper`
- `model`
- `monitoring`
- `repository`
- `security`
- `service`
- `util`
- `validation`
