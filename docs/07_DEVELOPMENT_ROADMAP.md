# MealBox MVP Development Roadmap

## Purpose

This is the single execution plan for developing the MealBox MVP. It does not create new product requirements. Existing product, architecture, database, API, design, business, and testing documentation remains authoritative.

The plan uses React/TypeScript/Vite/Tailwind, Java/Spring Boot/Maven, PostgreSQL/Flyway, REST/JSON, and a modular monolith. It excludes microservices, Kubernetes, Kafka, Redis, and other distributed infrastructure unless a later approved decision changes the architecture.

## Execution rules

Before every implementation task:

1. Read `AGENTS.md`, `PROJECT.md`, `docs/07_DEVELOPMENT_ROADMAP.md`, `docs/08_TASK_LOG.md`, and `docs/09_DECISIONS.md`.
2. Read only the additional exact documentation files listed for that task.
3. Inspect only the additional source and test files needed for that task.
4. Implement exactly one assigned task.

Additional rules:

- Do not start dependent or subsequent tasks automatically.
- Do not invent or approve business rules, prices, schedules, statuses, providers, or policies.
- Do not implement unresolved or optional features.
- Do not introduce unapproved infrastructure or dependencies.
- Run relevant tests and report actual results.
- Update `docs/08_TASK_LOG.md` after completion.
- Update `docs/09_DECISIONS.md` only after an approved decision is made.
- Update the root `CHANGELOG.md` for meaningful project changes.
- Report modified files, tests, acceptance criteria, and unresolved issues.
- Stop and wait for explicit approval after one task.
- Label approved non-MVP work **Deferred beyond MVP**; do not mark deferred tasks completed.

## Phase dependency overview

```text
P0 Decisions and readiness
  -> P1 Environment and scaffolding
  -> P2 Database foundation
  -> P3 Backend foundation
  -> P4 Authentication and authorization
  -> P5 Catalogue
  -> P6 Customer profile and addresses
  -> P7 Cart and checkout
  -> P8 One-time COD orders
  -> P12 Customer frontend
  -> P13 Admin portal
  -> P14 Integration and end-to-end testing
  -> P15 Deployment and launch readiness
```

P9 (wallet foundation), P10 (subscription management), and P11 (subscription occurrence processing) are deferred beyond MVP. Online payments and associated work in P2, P8, P12, P13, and P14 are also deferred beyond MVP and are not launch blockers. Subscription/wallet-specific work in P2, P12, P13, and P14 is likewise deferred. Public P5 catalogue reads may proceed after P3 and P0-T04; P5 admin writes require P4-T04 and P0-T04. P6 depends on P4. COD P8-T01 proceeds after P7 and P0-T05. P12 journeys depend on their corresponding one-time COD order APIs. P14 and P15 cover only P0-T07's selected launch journeys.

---

## Phase 0: Final Decisions and Project Readiness

### Objective
Create a factual decision register and identify unresolved items that block implementation.

### Why this phase is needed
The documentation deliberately leaves product, provider, legal, schedule, and lifecycle items unresolved. Proposed values must not become requirements without approval.

### Prerequisites/dependencies
- None.
- Founder or operational review is required.

### Implementation tasks
1. **P0-T01 - Create a prioritized decision register**
   - Dependency: none.
   - Approval: founder required.
   - Read: `PROJECT.md`, `AGENTS.md`, `README.md`, `docs/00_PRODUCT_OVERVIEW.md`, `docs/01_REQUIREMENTS.md`, `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`.
   - Acceptance: unresolved items are grouped as (a) must be approved before scaffolding, (b) must be approved before a specific feature, or (c) can safely wait; no proposed or unresolved value is described as confirmed.

2. **P0-T02 - Confirm decisions required before local scaffolding**
   - Dependency: P0-T01.
   - Approval: founder required.
   - Read: `AGENTS.md`, `PROJECT.md`, `docs/02_ARCHITECTURE.md`, `docs/09_DECISIONS.md`.
   - Expected: `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`.
   - Acceptance: toolchain baseline, repository setup, and any security/provider configuration that truly blocks local setup are identified separately; unrelated feature decisions remain deferred.
   - **Status evidence:** DEC-030 records the approved local toolchain, and P1-T01-P1-T08 evidence local setup completion. P0-T02 itself has no completed task-log entry and must remain Pending; the available evidence does not substitute for the task's separate acceptance record.

3. **P0-T03 - Confirm authentication and administration scope**
   - Dependency: P0-T01.
   - Approval: founder required.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`.
   - Expected: `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`.
   - Acceptance: authentication, account recovery, guest checkout, and admin roles are approved or explicitly blocking.

4. **P0-T04 - Confirm catalogue and base checkout pricing fields**
   - Dependency: P0-T01.
   - Approval: founder/operations required.
   - Read: `docs/00_PRODUCT_OVERVIEW.md`, `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`.
   - Expected: `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`.
   - Acceptance: initial catalogue and variant applicability are documented or blocked; approved product currency and base product-price fields are separated from delivery fees, taxes, discounts, coupons, COD policy, and complete payable calculation.

5. **P0-T05 - Confirm COD and lifecycle scope**
   - Dependency: P0-T01.
   - Approval: founder/operations required.
   - Read: `docs/00_PRODUCT_OVERVIEW.md`, `docs/01_REQUIREMENTS.md`, `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`.
   - Expected: `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`.
   - Acceptance: COD policy, complete payable calculation, order lifecycle, and fulfilment prerequisites are documented or explicitly blocking P8-T01/P12-T05/P14-T01. Subscription and occurrence decisions are deferred beyond MVP.

6. **[Online payment decisions deferred beyond MVP] P0-T06 - Confirm online payment, notification, and production decisions**
   - Dependency: P0-T01.
   - Approval: founder/provider/legal/operations required.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`.
   - Expected: `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`.
   - Acceptance: online provider, verification, callback, payment lifecycle, retry/expiry, reconciliation, and online refund decisions remain future work under DEC-017 and do not block MVP. Notification, retention, and production decisions are linked only to the later tasks they actually affect. Wallet scope is deferred beyond MVP.

7. **P0-T07 - Select the initial approved MVP launch journeys**
   - Dependency: P0-T04/P0-T05; conditionally P0-T03 if selected launch journeys include customer-account functionality or admin functionality requiring authentication/authorization. P0-T03 is not a blanket prerequisite for scopes that can operate without those journeys.
   - Approval: founder/operations required.
   - Read: `docs/00_PRODUCT_OVERVIEW.md`, `docs/01_REQUIREMENTS.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`.
   - Expected: `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`.
   - Acceptance: the founder approves a specific launch journey list limited to one-time COD orders. Online-payment, subscription, and wallet journeys are excluded from MVP.
   - **Status evidence:** No completed P0-T07 task-log entry or approved launch-journey list is present. It remains Pending.

### Acceptance criteria
- Basic scaffolding may proceed after setup-blocking decisions are approved or explicitly isolated.
- Feature implementation waits only for decisions that block that feature.
- Every unresolved item is not required to be finalized before basic development begins.
- Approved decisions are explicit and traceable.
- Proposed values remain proposals until recorded as decisions.

### Testing and verification
- Review `docs/09_DECISIONS.md` for contradictions.
- Cross-check approvals against business, schema, and API documents.
- No application build or test is appropriate before scaffolding.

### Definition of Done
- P0-T01 through P0-T07 are complete as separate approved or explicitly blocked tasks.
- Every blocker is linked to the first phase that requires it.
- `docs/08_TASK_LOG.md` records all activity.

### Potential risks/blockers
- Authentication and operational decisions block only the affected MVP implementation. Online payment decisions do not block the COD-only MVP.
- Proposed design values must not be mistaken for approval.

---

## Phase 1: Development Environment and Project Scaffolding

### Objective
Create runnable local frontend and backend projects plus a controlled PostgreSQL development setup.

### Why this phase is needed
Later implementation needs reproducible builds, database setup, and local configuration.

### Prerequisites/dependencies
- P0-T01 must classify the setup-blocking decisions.
- P0-T02 should be complete or the affected toolchain/setup decision must remain TODO.
- Authentication decisions are not required to scaffold the frontend/backend or configure local PostgreSQL/Flyway.
- Hosting, deployment, and production provider decisions are not local environment setup dependencies.

### Implementation tasks
1. **P1-T01 - Identify and document compatible local tool versions**
   - Dependency: P0-T01.
   - Approval: founder/toolchain approval is required either to approve the proposed baseline or to explicitly authorize scaffolding against a documented proposed baseline. The roadmap must not silently select versions.
   - Read: `AGENTS.md`, `PROJECT.md`, `docs/02_ARCHITECTURE.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: version documentation in the relevant root or setup documentation, with no deployment configuration.
   - Acceptance: Java, Maven, Node.js, PostgreSQL, and a compatible frontend package manager are identified as supported stable choices; the decision record states whether the founder approved the versions or authorized P1-T02 through P1-T08 to proceed against a clearly marked proposed local baseline.

2. **P1-T02 - Initialise React/TypeScript/Vite frontend workspace**
   - Dependency: P1-T01.
   - Read: `AGENTS.md`, `PROJECT.md`, `docs/02_ARCHITECTURE.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: `package.json`, Vite config, `src/`, `public/`, local scripts.
   - Acceptance: frontend starts and builds locally without unapproved dependencies.

3. **P1-T03 - Initialise Spring Boot/Maven backend workspace**
   - Dependency: P1-T01.
   - Read: `AGENTS.md`, `PROJECT.md`, `docs/02_ARCHITECTURE.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: Maven wrapper/project, application entry point, test structure.
   - Acceptance: backend builds and starts locally with no route or domain features.

4. **P1-T04 - Add local PostgreSQL configuration**
   - Dependency: P1-T03/P1-T01.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: local environment template and backend database configuration.
   - Acceptance: backend connects using environment configuration.

5. **P1-T05 - Add Flyway**
   - Dependency: P1-T04.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: Flyway dependency/configuration and migration directory.
   - Acceptance: Flyway starts and reports migration status without an invented schema migration.

6. **P1-T06 - Add environment and secret boundaries**
   - Dependency: P1-T02/P1-T03/P1-T04.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: environment templates and configuration modules.
   - Acceptance: secrets are not committed and missing configuration fails clearly.

7. **P1-T07 - Add basic health checks**
   - Dependency: P1-T03/P1-T06.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: backend health endpoint and minimal frontend shell.
   - Acceptance: health endpoint and frontend shell run locally.

8. **P1-T08 - Verify local development workflow**
   - Dependency: P1-T01 through P1-T07.
   - Read: `AGENTS.md`, `PROJECT.md`, `docs/02_ARCHITECTURE.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: relevant setup documentation.
   - Acceptance: clean local setup runs frontend, backend, PostgreSQL, and Flyway.

### Acceptance criteria
- Frontend and backend build independently.
- PostgreSQL and Flyway run locally.
- Health checks are available.
- No secrets or provider credentials are committed.

### Testing and verification
- Run frontend install/build/test commands.
- Run Maven compile/test and Flyway migration status.
- Verify local health response and database connectivity.

### Definition of Done
- P1-T01 through P1-T08 are complete and tested.
- Local setup instructions are accurate.
- No business module or migration is implemented beyond readiness infrastructure.

### Potential risks/blockers
- Tool versions must be chosen and recorded explicitly; the roadmap must not silently select a version.
- P1 must not choose hosted database or deployment providers.

---

## Phase 2: Database Foundation

### Objective
Create the minimum Flyway schema for the approved modular-monolith MVP.

### Why this phase is needed
Backend modules require explicit tables, foreign keys, constraints, and indexes.

### Prerequisites/dependencies
- P1 complete.
- Database decisions from P0 and `docs/03_DATABASE_SCHEMA.md`.
- P2-T04 is the MVP order migration after P2-T01/P2-T02. P2-T05, P2-T06, P2-T07, and P2-T09 are deferred beyond MVP.

### Implementation tasks
1. **P2-T01 - Add customer and address migration**
   - Dependency: P1-T08.
   - Approval: P0-T03 for account fields.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`.
   - Expected: customer/address migration.
   - Acceptance: approved customer/address columns, keys, and timestamps exist; optional auth fields are omitted.

2. **P2-T02 - Add category, product, and variant migration**
   - Dependency: P2-T01.
   - Approval: P0-T04 for exact applicability.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: catalogue migration.
   - Acceptance: the `RECIPE_KIT` and `FRESH_CUT_KIT` categories can be represented; variant serving, `weight_grams`, and preparation columns follow approved nullability and allowed-value rules. No catalogue products or actual prices are seeded.

3. **P2-T03 - Add cart migration**
   - Dependency: P2-T02.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: cart migration.
   - Acceptance: one current cart, unique cart lines, positive quantities, and required foreign keys are enforced.

4. **P2-T04 - Add order and order-item snapshot migration**
   - Dependency: P2-T01/P2-T02.
   - Approval: P0-T05 for COD/order lifecycle and P0-T04 for complete approved payable fields.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: order migration.
   - Acceptance: one-time COD orders and immutable item/delivery snapshots, COD payment method, idempotency key, and checks exist; preserve existing subscription, wallet, and online-payment snapshot fields in V4 without implementing deferred behavior or changing the migration.

5. **[Deferred beyond MVP] P2-T05 - Add subscription and occurrence migration**
   - Dependency: P2-T01/P2-T02.
   - Approval: P0-T06 for schedule and occurrence lifecycle.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: subscription migration.
   - Acceptance: subscriptions, items, occurrences, occurrence items, and `(subscription_id, scheduled_for)` uniqueness exist; no cadence values are invented. The occurrence table is created before the ledger or order constraints that reference it.

6. **[Deferred beyond MVP] P2-T06 - Add wallet and ledger migration**
   - Dependency: P2-T01.
   - Approval: core wallet/ledger structure follows the approved base schema; production top-up policy remains P0-T06.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: wallet/ledger migration.
   - Acceptance: wallet accounts and append-only ledger columns exist with balance/amount checks and ledger uniqueness; `subscription_occurrence_id` and `payment_id` foreign keys are omitted in this task and added only after their target tables exist, preventing an orphaned migration. Optional refund, callback, and audit tables remain excluded until approved.

7. **[Deferred beyond MVP] P2-T07 - Add payment migration foundations**
   - Dependency: P2-T04.
   - Approval: P0-T06 for provider-neutral one-time payment/base fields; provider selection is not required to create this foundation.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: payment attempt migration and optional provider-event migration only if approved.
   - Acceptance (future phase only): online payment-attempt and provider-event schema may be designed after a later approved scope change. No payment-attempt table, provider reference, callback table, or online-payment migration is part of MVP.

8. **[Completed] P2-T08 - Add core one-time-order foreign keys, indexes, and verify core migrations**
   - Dependency: P2-T01, P2-T02, P2-T03, P2-T04.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: migrations for core deferred foreign keys, indexes, and migration verification documentation.
   - Acceptance: core one-time catalogue, cart, order, and customer foreign keys, uniqueness constraints, and base indexes are present; no subscription occurrence, wallet-ledger, online-payment, or provider-event foreign key is added; clean migrate-from-empty and repeat migration status pass. This task does not add `payments`, `payment_provider_events`, or `order_status_history`; payment schema is deferred, and order history remains proposed P8-T09 scope.

9. **[Deferred beyond MVP] P2-T09 - Add approved payment foreign keys and verify payment foundations**
   - Dependency: P2-T07/P2-T08.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: payment-reference migration verification and an optional provider-event migration only if approved.
   - Acceptance (future phase only): verify payment-to-order references and provider-neutral schema only after online payments are approved for a later phase. This task is not a dependency or acceptance criterion for the MVP database milestone.

### Acceptance criteria
- Schema matches approved parts of `docs/03_DATABASE_SCHEMA.md`.
- Primary, foreign, unique, and non-negative constraints are present.
- COD-only order schema does not depend on payment-attempt foundations or provider choices.
- Subscription and wallet tables remain deferred. Optional provider-specific callback/event fields, refund, and audit tables remain absent until approved.

### Testing and verification
- Create a disposable PostgreSQL database.
- Run every migration from empty.
- Verify foreign keys, checks, unique constraints, and repeat migration status.
- Test COD checkout idempotency constraints only; online-payment constraints are deferred beyond MVP.

### Definition of Done
- Migrations are incremental and reviewable.
- Migration verification is recorded in `docs/08_TASK_LOG.md`.
- No application feature implementation is mixed into this phase.

### Potential risks/blockers
- Proposed status enums and lifecycle values are not approved.
- Optional provider-event and audit tables must remain excluded.

---

## Phase 3: Backend Foundation

### Objective
Establish modular-monolith structure and cross-cutting concerns.

### Why this phase is needed
Feature modules must share validation, errors, logging, configuration, and boundaries.

### Prerequisites/dependencies
- P1 complete.
- P2-T01 through P2-T04 and P2-T08 are complete. P2-T07 and P2-T09 are deferred beyond MVP and are not prerequisites for backend package/module setup.

### Implementation tasks
1. **P3-T01 - Create modular package boundaries**
   - Dependency: P2-T08 (Completed).
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`.
   - Expected: catalogue, customers, cart, orders, and administration packages. The online-payments module is deferred beyond MVP.
   - Acceptance: modules use public application services/interfaces and do not access other modules' tables directly.
   - Status: Completed.

2. **P3-T02 - Add configuration properties and environment validation**
   - Dependency: P3-T01.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: configuration classes.
   - Acceptance: required MVP settings fail clearly; any future online-provider secrets remain outside source control.

3. **P3-T03 - Add common validation and error responses**
   - Dependency: P3-T01.
   - Read: `docs/04_API_CONTRACT.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: exception advice and error DTOs.
   - Acceptance: stable JSON errors cover validation, auth, conflict, not-found, provider, and unavailable cases.
   - Status: Completed.

4. **P3-T04 - Add structured logging and correlation IDs**
   - Dependency: P3-T01.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: logging/filter configuration.
   - Acceptance: correlation IDs exist and passwords/secrets are redacted.

5. **P3-T05 - Add health and readiness boundaries**
   - Dependency: P3-T02.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: health configuration and tests.
   - Acceptance: startup/liveness/readiness behavior is safe.

### Acceptance criteria
- Modules use public DTO/application-service boundaries.
- Common error and validation behavior is tested.
- Database access is parameterized and framework-managed.

### Testing and verification
- Run backend unit and slice tests.
- Test representative success/error responses.
- Test missing configuration startup behavior.
- Verify health endpoint and log redaction.

### Definition of Done
- Backend foundation builds and tests.
- No feature endpoint is implemented in P3 beyond foundation surfaces.
- Module structure is recorded.

### Potential risks/blockers
- Authentication decisions can change security setup.
- Payment-provider configuration must remain provider-neutral until approved.

---

## Phase 4: Authentication and Authorization

### Objective
Add approved customer and administrator authentication plus ownership checks.

### Why this phase is needed
Protected profile, cart, one-time order, and admin APIs need verified identities.

### Prerequisites/dependencies
- P3 complete.
- P0-T03 authentication and P0-T04 catalogue decisions.

### Implementation tasks
1. **P4-T01 - Implement approved customer authentication flow**
   - Dependency: P3-T03.
   - Approval: P0-T03.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: customer authentication integration and security configuration.
   - Acceptance: approved phone/OTP account creation/login/recovery works; guest checkout remains excluded under DEC-026.

2. **P4-T02 - Implement credential/provider safeguards**
   - Dependency: P4-T01.
   - Approval: P0-T03.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: credential configuration/account data handling.
   - Acceptance: standard password hashing or external identity is used; credentials are not logged.

3. **P4-T03 - Implement `/me` authorization and ownership utilities**
   - Dependency: P4-T01.
   - Read: `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: security utilities and customer module.
   - Acceptance: customers cannot access another customer's resources.

4. **P4-T04 - Implement admin identity and permission enforcement**
   - Dependency: P4-T01.
   - Approval: P0-T03.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: administration security module and admin user mapping.
   - Acceptance: admin routes require authentication and approved permissions.

5. **P4-T05 - Add security and ownership integration tests**
   - Dependency: P4-T01 through P4-T04.
   - Read: `docs/10_TESTING_STRATEGY.md`, `docs/04_API_CONTRACT.md`.
   - Expected: security tests.
   - Acceptance: 401/403 behavior and cross-customer access prevention pass.

### Acceptance criteria
- Customer/admin identities are separate and protected.
- Ownership checks cover future customer resources.
- No guest checkout or unapproved account behavior is added.

### Testing and verification
- Authentication and authorization unit/integration tests.
- Expired/invalid credential tests.
- Cross-owner access tests.
- Verify secrets/credentials are absent from logs and DTOs.

### Definition of Done
- Approved authentication is operational.
- Admin permission matrix matches approval.
- Security tests pass.

### Potential risks/blockers
- Session/JWT provider choice is unresolved.
- OTP provider, session strategy, and account-recovery implementation details block P4-T01 mechanics; guest checkout itself is already excluded.

---

## Phase 5: Product Catalogue

### Objective
Implement approved category, product, variant, pricing, and availability management.

### Why this phase is needed
Cart, one-time checkout, and admin workflows depend on catalogue data.

### Prerequisites/dependencies
- P3 complete.
- P4-T04 is required only for P5-T03 admin writes.
- P0-T04 catalogue decisions.

### Implementation tasks
1. **P5-T01 - Implement public category and product reads**
   - Dependency: P3-T03/P2-T02.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/05_DESIGN_SYSTEM.md`.
   - Expected: catalogue entities, DTOs, services, repositories, public endpoints.
   - Acceptance: both approved categories and available products are returned through public DTOs.

2. **P5-T02 - Implement product detail and variant reads**
   - Dependency: P5-T01.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: catalogue detail endpoints and tests.
   - Acceptance: variants expose only approved serving/preparation combinations and server-confirmed prices.

3. **P5-T03 - Implement admin catalogue create/update/availability**
   - Dependency: P5-T01/P4-T04.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: admin catalogue endpoints/services.
   - Acceptance: approved admin can create/update products and variants; unavailable variants cannot be selected.

4. **P5-T04 - Implement server-side catalogue validation**
   - Dependency: P5-T02.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: catalogue domain validators and tests.
   - Acceptance: client-provided prices are ignored; unavailable/unsupported variants return stable errors.

### Acceptance criteria
- Catalogue distinguishes the two confirmed categories.
- Variant applicability is respected.
- Admin writes are authorized.
- No inventory, coupon, or delivery implementation is invented.

### Testing and verification
- Public read tests.
- Admin authorization tests.
- Variant/configuration tests.
- Unavailable variant purchase rejection tests.

### Definition of Done
- Catalogue API and admin operations build and pass tests.
- Next tasks depend on stable catalogue DTOs.

### Potential risks/blockers
- Exact catalogue and variant combinations are unresolved.
- Pricing, delivery fees, discounts, and tax rules are unresolved.

---

## Phase 6: Customer Profile and Addresses

### Objective
Implement authenticated customer profile and reusable delivery address management.

### Why this phase is needed
One-time checkout requires approved customer identity and address data.

### Prerequisites/dependencies
- P4 complete.
- P0-T03/P0-T04 address scope.

### Implementation tasks
1. **P6-T01 - Implement customer profile read/update**
   - Dependency: P4-T03.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: profile DTO/service/controller.
   - Acceptance: only approved editable fields are accepted and ownership is enforced.

2. **P6-T02 - Implement address create/list/read**
   - Dependency: P6-T01.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: address repository/services/endpoints.
   - Acceptance: customer can create and read only owned addresses; existing order snapshots remain unchanged.

3. **P6-T03 - Implement address update/delete**
   - Dependency: P6-T02.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: address update/delete service endpoints.
   - Acceptance: only the owning customer can update or delete an address; historical order snapshots remain unchanged.

4. **P6-T04 - Implement approved address validation/default behavior**
   - Dependency: P6-T03.
   - Approval: postal/service-area decision required.
   - Read: `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`.
   - Expected: address validators and tests.
   - Acceptance: only approved validation rules are enforced.

### Acceptance criteria
- Profile/address resources are protected.
- Address snapshots are not rewritten by later address changes.
- Invalid addresses return clear validation errors.

### Testing and verification
- Ownership tests.
- Address create/update/delete tests.
- Default-address tests only if approved.
- Required-field validation tests.

### Definition of Done
- Customer profile/address API passes tests.
- Address behavior matches approved rules.

### Potential risks/blockers
- Required address fields and service-area/postal validation are unresolved.

---

## Phase 7: Cart and Checkout Foundation

### Objective
Implement persistent cart operations and server-authoritative checkout validation.

### Why this phase is needed
One-time checkout requires consistent configuration snapshots and idempotency.

### Prerequisites/dependencies
- P5/P6 complete.
- P0-T04 approved base catalogue/pricing fields and P0-T05 lifecycle scope.

### Implementation tasks
1. **P7-T01 - Implement persistent cart get/add/update/remove**
   - Dependency: P5-T04/P4-T03.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: cart entities/services/controllers.
   - Acceptance: one owned cart, positive quantities, unique variant lines, and unavailable variants are enforced.

2. **P7-T02 - Implement approved product-price and subtotal calculation**
   - Dependency: P7-T01.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: cart pricing/application service limited to approved product-price fields.
   - Acceptance: line totals and subtotals use authoritative server catalogue prices and quantities; client totals are never persisted; this calculation does not invent fees, taxes, discounts, or coupons.

3. **P7-T03 - Implement checkout validation and summary**
   - Dependency: P7-T02/P6-T02.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: checkout application service/DTOs.
   - Acceptance: address ownership, cart content, availability, and option applicability are validated; the summary clearly distinguishes approved subtotal data from unresolved payable components.

4. **P7-T04 - Implement checkout idempotency**
   - Dependency: P7-T03.
   - Read: `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: idempotency utility and checkout repository/service.
   - Acceptance: same key/payload returns original result; key/payload mismatch conflicts; duplicate submission creates one order.

### Acceptance criteria
- No client-supplied price or balance is authoritative.
- Cart/checkout preserve product configuration.
- Approved product prices and basic line/subtotal calculations may proceed; delivery fees, taxes, discounts, coupons, and split pricing remain blocked.
- An incomplete or unresolved pricing configuration must not display or persist a misleading final payable total.
- Idempotency is tested.

### Testing and verification
- Cart operation tests.
- Price recalculation tests.
- Invalid/unavailable cart tests.
- Duplicate checkout replay tests.
- Test that unresolved delivery fees/taxes/discounts prevent a misleading final payable total rather than silently defaulting.

### Definition of Done
- Cart and checkout foundation is reusable by P8.
- No order or payment outcome is fabricated.

### Potential risks/blockers
- Cart expiry and post-checkout clearing remain unresolved. Guest checkout is excluded.
- Delivery fees, discounts, taxes, COD policy, and complete payable calculation block COD order creation and final checkout totals.
- Wallet and split-payment behavior are deferred beyond MVP.

---

## Phase 8: One-Time Orders and Payments

### Objective
Implement COD one-time orders and their approved lifecycle.

### Why this phase is needed
The MVP requires confirmed one-time COD ordering. Online payment verification is deferred beyond MVP.

### Prerequisites/dependencies
- P7 complete.
- P0-T05 COD policy, complete payable calculation, and order lifecycle decisions.
- P0-T06 online payment/provider decisions are deferred beyond MVP and do not gate COD order implementation.

### Implementation tasks
1. **P8-T01 - Implement COD checkout and order creation**
   - Dependency: P7-T04.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: COD order service/controller.
   - Acceptance: approved COD policy, lifecycle, address, delivery, tax/fee/discount rules that affect the payable amount, and server-calculated final payable total are complete; the COD order and snapshots are created atomically once; no online verification record is created; an incomplete payable configuration blocks checkout rather than creating or persisting a misleading amount.

2. **[Deferred beyond MVP] P8-T02 - Implement pending online order and payment attempt**
   - Dependency: P7-T04.
   - Approval: provider decision.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: payments module and order payment-state integration.
   - Acceptance: pending order/payment attempt are created atomically; pending order is not fulfilment-eligible.

3. **[Deferred beyond MVP] P8-T03 - Implement provider integration abstraction**
   - Dependency: P8-T02.
   - Approval: provider decision.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: provider-neutral interface and approved adapter.
   - Acceptance: credentials stay outside source and browser success is never trusted.

4. **[Deferred beyond MVP] P8-T04 - Implement trusted server-side reconciliation**
   - Dependency: P8-T03.
   - Approval: provider decision.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: reconciliation service/controller.
   - Acceptance: only trusted confirmation changes payment/order state; duplicate reconciliation has no duplicate effect.

5. **[Deferred beyond MVP] P8-T05 - Implement optional provider callback event handling**
   - Dependency: P8-T04.
   - Approval: conditional on provider.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: webhook/event table only if approved.
   - Acceptance: signatures are verified and events are deduplicated.

6. **P8-T06 - Implement customer and admin order read APIs**
   - Dependency: P8-T01 for COD reads.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: customer/admin order endpoints/status service.
   - Acceptance: owner-only customer reads and authorized admin detail/list reads work; one-time cancellation remains absent.

7. **P8-T07 - Implement approved COD order status transitions**
   - Dependency: P8-T06/P0-T05.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: COD order status application service and authorized admin status endpoint.
   - Acceptance: only approved COD lifecycle transitions are enforced; one-time cancellation is unavailable; no online verification state is required.

8. **[Deferred beyond MVP] P8-T08 - Implement approved online-payment-dependent status transitions**
   - Dependency: P8-T04/P8-T06/P0-T06.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: online-order fulfilment eligibility and reconciled status transition service.
   - Acceptance: pending online orders remain fulfilment-ineligible until trusted server-side verification succeeds; duplicate reconciliation cannot repeat a transition; one-time cancellation remains unavailable.

9. **[Proposed] P8-T09 - Migrate and enforce immutable order status history**
   - Dependency: P4-T04/P8-T06/P8-T07 for the COD lifecycle.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: `order_status_history` migration, append-only repository/service behavior, and authorized status-transition integration.
   - Acceptance: every approved admin status change records previous status, new status, timestamp, admin identity, and optional reason; initial `PLACED` history is captured when the order is created; terminal states cannot be reopened or modified; direct application/API paths cannot rewrite history.

**New-task proposal:** P8-T09 is proposed for roadmap reconciliation. It is implementation work, not a founder decision. DEC-016 already approves the lifecycle and immutable history requirement. P8-T09 should not be folded automatically into P2-T08 because P2-T08 is database verification/core one-time foreign-key scope and status history depends on the admin identity established in P4.

### Acceptance criteria
- Exactly one COD order is created per accepted checkout.
- COD order transitions follow the approved lifecycle and do not depend on online payment.
- Online order/payment state transitions, provider verification, callbacks, and online refund workflows are deferred beyond MVP.
- No refund or cancellation behavior is invented; wallet-funded and split-payment flows are deferred.

### Testing and verification
- COD success/replay tests.
- Online pending-payment, provider, and callback tests are deferred beyond MVP.
- One-time cancellation rejection test.

### Definition of Done
- COD order flows pass focused integration tests.
- Online payment flows are explicitly excluded from MVP acceptance.

### Potential risks/blockers
- Online provider, refund, retry, expiry, and payment-status decisions are deferred under DEC-017 and do not block MVP.
- Wallet and split-payment behavior are deferred beyond MVP.

---

## Phase 9: Wallet Foundation — Deferred beyond MVP

This entire phase is outside MVP scope under DEC-035. Do not start or mark these tasks completed without a later approved scope change.

### Objective
Implement the wallet account and append-only ledger with balance consistency, concurrency, and idempotency safeguards using controlled test data. Production customer top-ups remain separate and gated.

### Why this phase is needed
Subscriptions require a mandatory wallet, and wallet operations require a reliable financial foundation before external top-up integration.

### Prerequisites/dependencies
- P2 wallet/ledger migration complete.
- P3/P4 owner and module foundations complete.
- P0-T06 is required only for production top-up policy; it is not required for internal ledger foundation or controlled test credits/debits.

### Implementation tasks
1. **[Deferred beyond MVP] P9-T01 - Implement wallet account creation/read**
   - Dependency: P2-T06/P4-T03.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: wallet account entity/service/controller.
   - Acceptance: one wallet per customer, non-negative balance, and stable owner-only `GET /api/v1/wallet` read API are available.

2. **[Deferred beyond MVP] P9-T02 - Implement append-only ledger operations**
   - Dependency: P9-T01.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: wallet ledger repository/service and database safeguards.
   - Acceptance: controlled test credits/debits use unique references and idempotency; application paths cannot rewrite history; a stable owner-only `GET /api/v1/wallet/transactions` ledger-history API is available and no customer mutation endpoint is exposed.

3. **[Deferred beyond MVP] P9-T03 - Implement wallet concurrency and insufficient-balance safeguards**
   - Dependency: P9-T02.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: wallet locking/conditional update logic.
   - Acceptance: concurrent debits cannot overspend; insufficient balance leaves no partial state; duplicate operations are replayed safely or rejected.

4. **[Deferred beyond MVP] P9-T04 - Add controlled test-data credit/debit verification**
   - Dependency: P9-T03.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: non-production wallet test fixtures/services and focused tests.
   - Acceptance: ledger entries, cached balance, and reconciliation are verified without a payment provider or production customer-credit endpoint.

5. **[Deferred beyond MVP] P9-T05 - Implement manual top-up initiation**
   - Dependency: P9-T04/P8-T03.
   - Approval: P0-T06 plus payment-provider and regulatory approval.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: top-up payment service/controller.
   - Acceptance: local payment attempt is created once and no credit occurs before trusted verification.

6. **[Deferred beyond MVP] P9-T06 - Implement verified production top-up credit transaction**
   - Dependency: P9-T05/P8-T04.
   - Approval: P0-T06 plus payment-provider and regulatory approval.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: wallet credit reconciliation service.
   - Acceptance: payment, ledger, and balance update atomically once; duplicate callbacks cannot double-credit.

### Acceptance criteria
- Cached balance and ledger are transactionally consistent.
- Wallet account/ledger/concurrency foundation can be completed and tested independently of a payment-provider integration.
- Production top-ups credit only after trusted server-side verification.
- P9-T05/P9-T06 remain blocked until provider and regulatory approval.
- Wallet history is append-only.
- No refund/reversal/adjustment/expiry behavior until approved.

### Testing and verification
- Balance/read tests.
- Concurrent debit tests.
- Ledger-balance reconciliation tests.
- Negative-balance prevention tests.
- Controlled test credit/debit tests.
- Duplicate production top-up callback tests only after P9-T06 is approved and implemented.

### Definition of Done
- Wallet foundation passes concurrency and idempotency tests.
- Top-up provider/legal decisions are documented.

### Potential risks/blockers
- Wallet regulatory and provider classification requires approval.
- Limits, refunds, reversals, and expiry are unresolved.

---

## Phase 10: Subscription Management — Deferred beyond MVP

This entire phase is outside MVP scope under DEC-034. Do not start or mark these tasks completed without a later approved scope change.

### Objective
Implement approved subscription creation, configuration, rescheduling, cancellation, and status visibility.

### Why this phase is needed
Recurring orders require durable subscriptions and approved schedule semantics.

### Prerequisites/dependencies
- P9 wallet foundation complete.
- P0-T04 base catalogue scope.
- P0-T06 cadence, recurrence format, timezone, cutoff, and subscription status decisions are prerequisites for P10-T01, P10-T02, and P10-T03. P10-T01 must not be started as unscheduled or draft subscription behavior.

### Implementation tasks
1. **[Deferred beyond MVP] P10-T01 - Implement subscription creation/item snapshots**
   - Dependency: P7-T03/P9-T01/P0-T06 approved cadence and recurrence decisions.
   - Approval: founder approval for supported cadence and recurrence configuration.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: subscription module create/list/detail.
   - Acceptance: subscription creation requires a wallet, snapshot address/items/configuration, and an approved supported recurrence/schedule configuration; it validates availability and does not create draft or unscheduled subscriptions.

2. **[Deferred beyond MVP] P10-T02 - Implement approved schedule representation**
   - Dependency: P10-T01.
   - Approval: founder.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/09_DECISIONS.md`.
   - Expected: schedule value objects/validation.
   - Acceptance: only approved recurrence fields are accepted; timezone/cutoff semantics match approved decisions.

3. **[Deferred beyond MVP] P10-T03 - Implement reschedule/cancellation cutoff**
   - Dependency: P10-T02.
   - Approval: exact cutoff interpretation.
   - Read: `docs/00_PRODUCT_OVERVIEW.md`, `docs/01_REQUIREMENTS.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: reschedule/cancel services.
   - Acceptance: no change/cancel after confirmed cutoff; duplicate actions are safe.

4. **[Deferred beyond MVP] P10-T04 - Implement subscription detail/list read APIs**
   - Dependency: P10-T01.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: customer subscription detail/list endpoints.
   - Acceptance: owner-only subscription details and approved subscription status codes are available without requiring occurrence processing.

### Acceptance criteria
- Only approved schedule values are accepted.
- Cutoff behavior is timezone-aware according to recorded decisions.
- Subscription item/address snapshots remain stable.

### Testing and verification
- Subscription create tests.
- Cadence/timezone tests.
- Cutoff boundary tests.
- Reschedule/cancel replay tests.

### Definition of Done
- Subscription management passes approved schedule/cutoff tests.
- No occurrence processing/wallet debit is implemented in P10.

### Potential risks/blockers
- Cadence, timezone, daylight-saving, renewal/end behavior, and cutoff semantics are unresolved.

---

## Phase 11: Subscription Occurrence Processing — Deferred beyond MVP

This entire phase is outside MVP scope under DEC-034 and DEC-035. Do not start or mark these tasks completed without a later approved scope change.

### Objective
Generate and process occurrences deterministically and atomically.

### Why this phase is needed
Recurring orders must not duplicate, overspend, or leave partial transactions.

### Prerequisites/dependencies
- P9/P10 complete.
- P0-T06 schedule, occurrence status, retry, and notification decisions.

### Implementation tasks
1. **[Deferred beyond MVP] P11-T01 - Implement deterministic occurrence generation**
   - Dependency: P10-T02.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: scheduler/occurrence service.
   - Acceptance: `(subscription_id, scheduled_for)` uniqueness prevents duplicate generation and snapshots are consistent.

2. **[Deferred beyond MVP] P11-T02 - Implement occurrence claim and row locking**
   - Dependency: P11-T01.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: occurrence processor repository/service.
   - Acceptance: competing executions observe one committed state and never create duplicate records.

3. **[Deferred beyond MVP] P11-T03 - Implement sufficient-balance debit and order transaction**
   - Dependency: P11-T02/P9-T03.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: occurrence processor, order creation, wallet ledger.
   - Acceptance: order/items/debit/balance/outcome commit atomically.

4. **[Deferred beyond MVP] P11-T04 - Implement insufficient-balance skip**
   - Dependency: P11-T02.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: occurrence outcome handling.
   - Acceptance: skip creates no order/debit and is durably recorded.

5. **[Deferred beyond MVP] P11-T05 - Implement scheduler recovery and failed-outcome handling**
   - Dependency: P11-T03/P11-T04.
   - Approval: retry semantics.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: scheduler recovery configuration/tests.
   - Acceptance: restart/retry re-reads state and repeats only genuinely uncommitted work.

6. **[Deferred beyond MVP] P11-T06 - Add approved skip notification hook**
   - Dependency: P11-T04.
   - Approval: conditional notification.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: notification interface/after-commit event.
   - Acceptance: notification occurs after committed skip and no duplicated delivery unless approved deduplication exists.

7. **[Deferred beyond MVP] P11-T07 - Implement occurrence-history read APIs**
   - Dependency: P11-T01/P11-T03/P11-T04.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: customer occurrence list/detail endpoints and read models.
   - Acceptance: owner-only occurrence history displays generated occurrences, approved successful outcomes, and insufficient-balance skipped outcomes without exposing raw wallet debit or occurrence creation operations.

### Acceptance criteria
- Generation and processing are idempotent.
- Sufficient balance commits all financial/order state together.
- Insufficient balance creates no order/debit.
- Restart cannot duplicate or reverse a committed outcome.
- Owner-only occurrence-history reads expose approved generated, successful, and skipped outcomes.

### Testing and verification
- Scheduler success tests.
- Insufficient balance tests.
- Duplicate execution/concurrency tests.
- Restart/recovery tests.
- Transaction rollback tests.
- After-commit notification tests.

### Definition of Done
- Occurrence processing passes integration/concurrency tests.
- P11-T07 occurrence-history read APIs pass owner-access and outcome tests.
- Notification/retry limitations are documented.

### Potential risks/blockers
- Retry, notification, lease, and failed status semantics are unresolved.
- Multi-instance scheduling is not required by MVP but database uniqueness remains mandatory.

---

## Phase 12: Frontend Customer Experience

### Objective
Implement responsive customer-facing web journeys.

### Why this phase is needed
Customers need approved web experiences for catalogue, one-time checkout, and orders.

### Prerequisites/dependencies
- Each customer journey starts only when its corresponding API is stable.
- P0-T04 catalogue/base-pricing scope and P0-T05 COD/lifecycle scope are feature gates. Online-payment decisions are deferred beyond MVP and are not customer-frontend gates.

### Implementation tasks
1. **P12-T01 - Establish customer route shell and shared API/error components**
   - Dependency: P1-T08/P3-T03.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`.
   - Expected: React routes/layout/API client/error mapping.
   - Acceptance: mobile-first shell and server error states are usable.

2. **P12-T02 - Implement catalogue/product detail pages**
   - Dependency: P12-T01/P5-T02.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`.
   - Expected: catalogue pages/components.
   - Acceptance: categories, variants, options, price, and availability are server-authoritative.

3. **P12-T03 - Implement profile and address pages**
   - Dependency: P12-T01/P6 APIs.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: profile/address UI.
   - Acceptance: owner-only profile/address actions and server validation are recoverable.

4. **P12-T04 - Implement cart page**
   - Dependency: P12-T01/P7 APIs.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: cart UI.
   - Acceptance: quantity, availability, server subtotal, and duplicate/unavailable-item errors are clear.

5. **P12-T05 - Implement COD checkout experience**
   - Dependency: P12-T03/P12-T04/P8-T01.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: COD checkout/order confirmation UI.
   - Acceptance: COD is a separate method and submission is idempotent; no online success is implied.

6. **[Deferred beyond MVP] P12-T06 - Implement online pending-payment experience**
   - Dependency: P12-T03/P12-T04/P8-T02/P8-T04.
   - Approval: provider decisions.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: pending-payment/provider-return/status UI.
   - Acceptance: pending payment is explicit and browser-only success is never shown.

7. **P12-T07 - Implement order history/detail**
   - Dependency: P8-T06/P12-T05 for the COD MVP order history journey.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: customer order pages.
   - Acceptance: no one-time cancellation control; MVP order history displays the approved COD order status only.

8. **[Deferred beyond MVP] P12-T08 - Implement wallet balance/history pages**
   - Dependency: P9-T01/P9-T02/P9-T03.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: wallet UI.
   - Acceptance: stable balance and append-only history APIs are available, wallet consistency safeguards are enforced, and browser state never changes or credits wallet; controlled test-fixture verification is not required for UI implementation.

9. **[Deferred beyond MVP] P12-T09 - Implement subscriptions/occurrence views**
   - Dependency: P10-T04/P11-T01/P11-T03/P11-T04/P11-T07.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: subscription UI.
   - Acceptance: cutoff controls are clear; generated occurrences, successful order/debit outcomes, and insufficient-balance skipped outcomes are displayed through approved APIs and statuses.

10. **[Deferred beyond MVP] P12-T10 - Implement production wallet top-up pages**
   - Dependency: P9-T05/P9-T06/P12-T08.
   - Approval: payment-provider and regulatory approval.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: top-up initiation/status UI.
   - Acceptance: pending, success, and failure states follow trusted server/provider status and never credit the wallet from browser state.

### Acceptance criteria
- Customer journeys work on mobile/desktop.
- Server state remains authoritative.
- Accessibility rules are tested.
- No unapproved notification, branding, or payment UI is added.

### Testing and verification
- Component/unit tests.
- Browser integration tests for catalogue-to-checkout.
- COD checkout/order UI tests. Online payment UI tests are deferred beyond MVP.
- Keyboard and contrast spot checks.

### Definition of Done
- Customer journeys build and pass focused tests.
- UI copy does not imply unapproved outcomes.

### Potential risks/blockers
- Final design/copy are proposed, not confirmed.
- Provider redirect UX and notification behavior remain unresolved.

---

## Phase 13: Admin Portal

### Objective
Implement approved operational management for catalogue, one-time COD orders, COD settings, and policies.

### Why this phase is needed
The MVP requires basic administrative control and operational visibility.

### Prerequisites/dependencies
- The approved admin role and only the module APIs selected for the launch scope are stable.
- P0-T03 role decisions and P0-T05 COD/lifecycle decisions.

### Implementation tasks
1. **P13-T01 - Create admin route shell and permission-aware navigation**
   - Dependency: P4-T04.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: admin layout/routes/navigation.
   - Acceptance: only approved roles reach each route.

2. **P13-T02 - Implement admin catalogue/availability views**
   - Dependency: P13-T01/P5-T03.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: admin catalogue UI.
   - Acceptance: approved product/variant/pricing/availability fields are manageable.

3. **P13-T03 - Implement admin order queue/status controls**
   - Dependency: P13-T01/P8-T06/P8-T07 for COD orders.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: admin order UI.
   - Acceptance: COD order management follows the approved lifecycle; one-time customer cancellation remains unavailable.

4. **[Deferred beyond MVP] P13-T04 - Implement subscription/occurrence visibility**
   - Dependency: P13-T01/P10-T04/P11-T01/P11-T03/P11-T04/P11-T07.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: admin subscription UI.
   - Acceptance: admin can view subscriptions and occurrence history, including successful order/debit outcomes and insufficient-balance skipped outcomes; raw debit/occurrence creation controls are excluded.

5. **[Deferred beyond MVP] P13-T05 - Implement payment reconciliation queue**
   - Dependency: P13-T01/P8-T08 in a future online-payment phase; no MVP dependency.
   - Approval: provider and trusted reconciliation decisions.
   - Read: `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: admin payment UI.
   - Acceptance (future phase only): reconciliation uses trusted backend/provider flow and never accepts free-text success. This task is not part of MVP acceptance.

6. **P13-T06 - Implement approved policy management**
   - Dependency: P13-T01.
   - Approval: founder.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`.
   - Expected: admin/public policy UI.
   - Acceptance: only approved policy types/text are publishable.

### Acceptance criteria
- Admin routes enforce permissions.
- Operational actions match approved rules.
- No dashboard, inventory, online refund, or delivery feature is invented.

### Testing and verification
- Admin authorization tests.
- Catalogue/order action tests.
- Payment reconciliation tests.
- Responsive admin data-table checks.

### Definition of Done
- Admin portal passes focused integration tests.
- Operational actions are auditable when audit scope is approved.

### Potential risks/blockers
- Role matrix, policy types, status transitions, and COD/reconciliation workflows are unresolved.

---

## Phase 14: Integration and End-to-End Testing

### Objective
Verify complete customer/admin journeys and failure recovery.

### Why this phase is needed
Cross-module and financial workflows require end-to-end verification beyond unit tests.

### Prerequisites/dependencies
- Available approved API journeys only.
- P0-T07 defines the selected initial launch journey list.
- The full P13 admin portal is not a dependency for customer-only COD verification.

### Implementation tasks
1. **P14-T01 - Build catalogue-to-COD-order journey**
   - Dependency: P7-T04/P8-T01/P8-T07/P12-T05.
   - Conditional: run only if COD is included in P0-T07's selected launch scope.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: end-to-end test suite.
   - Acceptance: one COD order is created once with immutable snapshots.

2. **[Deferred beyond MVP] P14-T02 - Build catalogue-to-online-payment journey**
   - Dependency: P7-T04/P8-T02/P8-T04/P8-T08/P12-T06.
   - Approval: payment provider and trusted verification decisions.
   - Conditional: only after a later approved phase introduces online payments; it is excluded from P0-T07 MVP journeys.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: provider test adapter/E2E tests.
   - Acceptance: pending, success, failure, duplicate callback, and reconciliation behavior pass.

3. **[Deferred beyond MVP] P14-T03 - Build controlled wallet ledger journey**
   - Dependency: P9-T04.
   - Conditional: internal financial-integrity verification for wallet functionality; may proceed independently of production top-up or P0-T07 customer launch selection.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: ledger/concurrency integration tests.
   - Acceptance: controlled credits/debits reconcile balance and ledger, prevent overspend, and reject duplicate operations.

4. **[Deferred beyond MVP] P14-T04 - Build approved production top-up journey**
   - Dependency: P9-T06.
   - Approval: provider/legal.
   - Conditional: run only if production wallet top-up is included in P0-T07's selected launch scope.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: verified top-up/concurrency tests.
   - Acceptance: verified top-up credits once and a duplicate callback creates no duplicate ledger entry.

5. **[Deferred beyond MVP] P14-T05 - Build subscription success/insufficient-balance journeys**
   - Dependency: P9-T03/P10-T04/P11-T01/P11-T03/P11-T04/P11-T07/P12-T09.
   - Conditional: run only if subscriptions are included in P0-T07's selected launch scope.
   - Read: `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: scheduler integration tests.
   - Acceptance: sufficient balance creates order/debit atomically; insufficient balance skips with no order/debit.

6. **P14-T06 - Build duplicate request/concurrency/authorization suite**
   - Dependency: the corresponding approved API/security journeys being verified.
   - Conditional: execute only the duplicate/concurrency/authorization cases covered by one-time order journeys selected in P0-T07.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: integration suite.
   - Acceptance: duplicate idempotency, cross-owner access, and stale state fail safely.

7. **P14-T07 - Run responsive and accessibility verification**
   - Dependency: each selected P12 journey task and, if selected, the corresponding P13 admin task being verified.
   - Conditional: verify only the P12/P13 journeys and admin areas included in P0-T07's selected launch scope.
   - Read: `docs/05_DESIGN_SYSTEM.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: browser/accessibility checks.
   - Acceptance: core screens work at approved breakpoints and use semantic labels/focus/error announcements.

### Acceptance criteria
- Every journey in the P0-T07 selected launch scope has at least one passing end-to-end test.
- COD checkout/order replay cases are tested.
- Deferred online-payment journeys do not block approval or launch of the COD-only MVP.
- Authorization/failure cases do not create partial or duplicate records.

### Testing and verification
- Run complete frontend/backend test suites.
- Run migration plus integration environment setup.
- Run browser smoke/E2E tests.
- Record unresolved cases rather than claiming them pass.

### Definition of Done
- Integration/E2E report is recorded.
- Pass/fail counts and unresolved issues are in `docs/08_TASK_LOG.md`.
- No unapproved feature is present.

### Potential risks/blockers
- Missing COD E2E prerequisites can block MVP verification. Provider test facilities and online lifecycle decisions affect only the deferred online-payment phase.

---

## Phase 15: Deployment and Launch Readiness

### Objective
Prepare the MVP for a controlled production deployment.

### Why this phase is needed
A tested application also needs migration, secret, backup, logging, security, and deployment controls.

### Prerequisites/dependencies
- P0-T07 has selected the initial launch journeys.
- P14 tasks for every selected launch journey are complete and passing.
- P0 deployment/retention/hosting decisions relevant to COD MVP launch; online payment provider/legal decisions are deferred beyond MVP.

### Implementation tasks
1. **P15-T01 - Configure production environment/secrets**
   - Dependency: P14-T07 and all P14 tasks required by the selected launch journeys.
   - Approval: founder/operations.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: deployment configuration/environment templates.
   - Acceptance: secrets are external; origins are configured; no dev credentials are used.

2. **P15-T02 - Document and automate controlled Flyway deployment**
   - Dependency: P15-T01.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: deployment scripts/workflow/migration instructions.
   - Acceptance: migrations run controllably and recovery is documented.

3. **P15-T03 - Configure logging, monitoring, and alerting**
   - Dependency: P15-T01.
   - Approval: operations.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/06_BUSINESS_RULES.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: logging/health/monitoring configuration.
   - Acceptance: application/COD order/database health is observable without secrets.

4. **P15-T04 - Implement backup and restore procedure**
   - Dependency: P15-T01.
   - Approval: founder/operations/legal.
   - Read: `docs/01_REQUIREMENTS.md`, `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: operational documentation/backup configuration.
   - Acceptance: approved backup and restore drill meet retention/recovery decisions.

5. **P15-T05 - Run security checks/final configuration review**
   - Dependency: P15-T01 through P15-T04.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`.
   - Expected: security configuration/report.
   - Acceptance: HTTPS/CORS/CSRF/authentication/log redaction reviewed; online provider verification and raw-card handling are deferred beyond MVP.

6. **P15-T06 - Deploy and run smoke tests**
   - Dependency: P15-T01 through P15-T05.
   - Approval: founder/operations.
   - Read: `docs/02_ARCHITECTURE.md`, `docs/10_TESTING_STRATEGY.md`.
   - Expected: deployment/smoke report.
   - Acceptance: frontend, backend, database health, migration, authentication, and every selected P0-T07 launch smoke path work; no selected launch journey has unresolved blockers or failed tests.

### Acceptance criteria
- Production configuration has no committed secrets.
- Migration and backup/restore strategy are verified.
- Security and monitoring checks are complete.
- Smoke test proves deployed MVP is reachable.
- The deployed production scope exactly matches the P0-T07 approved launch journeys.

### Testing and verification
- Deployment smoke tests.
- Migration status/schema verification.
- Security configuration checks.
- Health/log verification.
- Backup restore drill.

### Definition of Done
- Deployment is approved and reproducible.
- The deployed scope matches P0-T07 and every selected journey has passed P14 verification.
- Launch blockers are resolved or recorded.
- Task log/changelog contain meaningful launch updates.

### Potential risks/blockers
- Hosting, domains, TLS, backup, retention, and monitoring decisions are unresolved.
- Online payment provider approval does not block the COD-only MVP and is future-phase work.

---

## Final roadmap overview

### Decision register by approval timing

#### Required before local scaffolding

1. Java, Maven, Node.js, PostgreSQL, and package-manager versions: either approve the proposed local baseline or explicitly authorize scaffolding against it. The versions must be documented and must not be silently selected.
2. Authentication provider/session strategy and account recovery scope only where required to approve the security foundation.
3. Repository local-development workflow and non-production environment configuration boundaries.

These items do not require every product or provider decision to be finalized.

#### Required before a specific feature or phase

1. **P2/P4:** authentication implementation details (OTP/session strategy, recovery implementation, and admin provisioning). DEC-026 approved no guest checkout and the one `ADMIN` role.
2. **P2/P5:** initial catalogue/product/variant combinations, which specific products or variants offer each approved value, and catalogue availability/inventory behavior. Serving/preparation meanings and the `weight_grams` representation are approved by DEC-003 and DEC-031.
3. **P2/P7/P8 COD:** currency, approved base product prices, delivery fees, taxes, invoice rules, discount/coupon rules, address/service-area validation, COD policy, complete payable calculation, and COD/order lifecycle.
4. **Deferred beyond MVP:** online payment provider, redirect flow, trusted server verification or verified callback, callback/signature mechanism, retry/expiry, reconciliation, online refund/reversal, and final payment status transitions.
5. **P12/P13:** customer/admin COD order journeys, COD settings, and relevant policy decisions.
6. **P13:** admin role-specific permissions, operational status transitions, and approved policy types.
7. **P5/P7:** inventory source, stock/reservation/substitution behavior.
8. **P8/P15:** approved COD collection, failed-delivery behavior, audit scope; online refund processing and optional provider-event tables are deferred beyond MVP.
9. **P14/P15:** the founder-selected initial launch journey list and all unresolved blockers for only the journeys included in that list.

#### Required before production launch

1. Hosting provider, database hosting, domain names, TLS/DNS, environment and secret-management strategy.
2. Database backup/restore schedule, retention/deletion policy, and recovery targets.
3. Production payment-provider and online-payment approvals are future-phase decisions and do not block MVP launch.
4. Notification/operational communication approval and customer-support/escalation policy.
5. Delivery model, service hours, fulfilment process, substitution/rejection, freshness/storage/packaging and failed-delivery policy.
6. Monitoring, logging, alerting, security review, and production smoke-test approval.

#### Safe to defer beyond MVP

1. All subscription creation/management, recurring schedules, automated order generation, occurrence processing, retries, and insufficient-balance handling.
2. All wallet balances, top-ups, ledger/history, wallet checkout/deductions, refunds, and related APIs.
3. Final brand logo and hosted font assets.
4. Advanced dashboard metrics.
5. Loyalty, referrals, gamification, recommendations, or AI.
6. Real-time delivery tracking.
7. Advanced inventory forecasting/reservations.
8. Multi-vendor payments/seller settlements.
9. Distributed scheduling infrastructure.
10. Redis, Kafka, Kubernetes, or microservices.
11. Advanced personalization.
12. Ratings/reviews.
13. Complex nutrition or medical meal planning.

### Recommended first implementation task

The first implementation task is **P0-T01 - Create the must-decide-now and can-decide-later register**.

It is documentation and decision work, not application implementation. Do not start P1 until the must-decide-now blockers that affect scaffolding and security are resolved or explicitly deferred with approval.

### Suggested Git commit checkpoint after each meaningful task

- `docs: record MealBox MVP decisions and readiness`
- `chore: scaffold React Vite frontend`
- `chore: scaffold Spring Boot Maven backend`
- `chore: configure PostgreSQL and Flyway foundations`
- `db: add customer and address migration`
- `db: add catalogue migration`
- `db: add cart and order migration`
- `feat: add backend validation and error foundations`
- `feat: add approved customer and admin authentication`
- `feat: implement catalogue reads and admin management`
- `feat: implement customer profile and addresses`
- `feat: implement cart and checkout foundation`
- `feat: implement COD and verified one-time orders`
- `feat: implement customer experience`
- `feat: implement admin portal`
- `test: add integration and end-to-end coverage`
- `chore: prepare production deployment`
