# MealBox Development Task Log

This file is the execution history for MealBox development. Use it to record the work and verification completed for each roadmap task.

## Status Conventions

- **Not Started** — Work has not begun.
- **In Progress** — Work is underway.
- **Completed** — Work and verification are finished.
- **Blocked** — Work cannot continue until a blocker is resolved.

## Task Entry Template

Create an entry only for an actual task ID listed in [`07_DEVELOPMENT_ROADMAP.md`](./07_DEVELOPMENT_ROADMAP.md). Do not add roadmap tasks here in advance.

### Create a prioritized decision register

- **Task ID:** P0-T01
- **Task title:** Create a prioritized decision register
- **Status:** Completed
- **Start date:** 2026-12-30
- **Completion date:** 2026-12-30
- **Summary of changes:** Verified the existing decision-timing groups in `07_DEVELOPMENT_ROADMAP.md` and the Approved/Pending distinctions in `09_DECISIONS.md` against P0-T01 acceptance criteria. The groups distinguish decisions required before scaffolding, before specific features or phases, and those safe to defer; unresolved decisions remain marked Pending.
- **Files modified:** `docs/08_TASK_LOG.md`
- **Tests and verification:** Compared the existing decision register and roadmap groupings with the P0-T01 acceptance criteria.
- **Blockers or deviations:** None.

### Confirm authentication and administration scope

- **Task ID:** P0-T03
- **Task title:** Confirm authentication and administration scope
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Recorded founder-approved customer phone-number-and-OTP authentication, verified-phone requirement before ordering, OTP recovery with manual support if registered-phone access is lost, no guest checkout, and MVP admin scope limited to one `ADMIN` role with no public signup, role hierarchy, or fine-grained permissions. Customer and admin identities remain separate.
- **Files modified:** `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`
- **Tests and verification:** Checked the P0-T03 acceptance criteria against the approved DEC-026 decisions and confirmed all four required areas—authentication, account recovery, guest checkout, and admin roles—are decided or have implementation details explicitly deferred.
- **Blockers or deviations:** OTP provider selection and session/token strategy (including JWT, if applicable) remain for P4-T01. Admin provisioning and detailed admin access implementation remain for P4-T04. No authentication or admin functionality was implemented.

### Confirm catalogue and base checkout pricing fields

- **Task ID:** P0-T04
- **Task title:** Confirm catalogue and base checkout pricing fields
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Recorded the approved category-specific catalogue dimensions and recipe-kit preparation meanings in DEC-003, and approved INR and the variant-level `NUMERIC(12,2)` base selling-price field in DEC-014. Aligned the requirements, business rules, and schema documentation. Catalogue availability, inventory behavior, and subscription price-change behavior remain unresolved in DEC-013.
- **Files modified:** `docs/09_DECISIONS.md`, `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/06_BUSINESS_RULES.md`, `docs/07_DEVELOPMENT_ROADMAP.md`, and `docs/08_TASK_LOG.md`
- **Tests and verification:** Compared the approved DEC-003 and DEC-014 decisions against the P0-T04 roadmap acceptance criteria and reviewed the relevant requirements, business rules, and schema sections. `git diff --check` passed; no code tests apply to this documentation-only work.
- **Blockers or deviations:** None for P0-T04. Actual product prices remain unset; taxes, delivery charges, discounts, coupons, and final payable calculation remain deferred under DEC-015. Catalogue availability and inventory behavior remain unresolved under DEC-013; subscription price behavior is deferred beyond MVP.

### Confirm COD and lifecycle scope

- **Task ID:** P0-T05
- **Task title:** Confirm COD and lifecycle scope
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Recorded the approved COD availability and collection rules, normal order lifecycle and terminal states, admin rejection/cancellation rules, immutable status-history requirements, payable calculation, category-level tax treatment, delivery fee, one-time wallet application, refund source rules, customer order experience, and admin order-management scope in DEC-015, DEC-016, DEC-025, and DEC-032. Aligned DEC-004 with customer-only cancellation while preserving the approved admin cancellation lifecycle.
- **Files modified:** `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`
- **Tests and verification:** Compared the approved P0-T05 decisions against existing requirements, business rules, API, schema, and roadmap references; checked for contradictions between COD, lifecycle, wallet, refund, and cancellation entries. `git diff --check` passed; no code tests apply to this documentation-only work.
- **Blockers or deviations:** Actual GST rates and treatment require launch validation. The online-payment provider, verification, and refund-processing items noted as blockers at the time were later deferred beyond MVP by DEC-037/DEC-017 and do not block the COD-only MVP. Wallet legal classification/top-up policy and subscription cadence/occurrence decisions are deferred with those features and do not block MVP. Admin order modification is explicitly excluded from the MVP.

### Confirm online payment, notification, and production decisions

- **Task ID:** P0-T06
- **Task title:** Confirm online payment, notification, and production decisions
- **Status:** In Progress
- **Start date:** 2026-12-31
- **Summary of changes:** At the time, recorded DEC-034 through DEC-036, including online payment and COD as MVP methods, and aligned the project/scope documentation. DEC-037 later superseded the online-payment MVP portion: COD is the sole MVP method, and online payment APIs, persistence, provider work, callbacks, reconciliation, and refund workflows are deferred. P0-T06 remains in progress for decisions relevant to its later tasks; its online-payment portion is not an MVP blocker. Prior COD, order lifecycle, and cancellation rules remain unchanged.
- **Files modified:** `AGENTS.md`, `PROJECT.md`, `README.md`, `CHANGELOG.md`, `docs/00_PRODUCT_OVERVIEW.md`, `docs/01_REQUIREMENTS.md`, `docs/02_ARCHITECTURE.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/04_API_CONTRACT.md`, `docs/05_DESIGN_SYSTEM.md`, `docs/06_BUSINESS_RULES.md`, `docs/07_DEVELOPMENT_ROADMAP.md`, `docs/08_TASK_LOG.md`, `docs/09_DECISIONS.md`, and `docs/10_TESTING_STRATEGY.md`
- **Tests and verification:** This documentation alignment passed `git diff --check`. A search of the affected project and documentation files found no contradictory active MVP online-payment requirements; remaining references are explicitly deferred or retained as historical decision/task history.
- **Blockers or deviations:** P0-T06 remains in progress for decisions relevant to later tasks. Online-payment provider, verification/retry/expiry, reconciliation, and online refund decisions remain future work under DEC-017; notification and production/retention decisions remain unresolved where applicable. No subscription or wallet implementation was started.

### Identify and document compatible local tool versions

- **Task ID:** P1-T01
- **Task title:** Identify and document compatible local tool versions
- **Status:** Completed
- **Start date:** 2026-12-30
- **Completion date:** 2026-12-30
- **Summary of changes:** Documented the compatible local toolchain baseline in `PROJECT.md` and recorded founder approval in `09_DECISIONS.md`. At initial inspection, active versions were Java 21.0.3, Maven 3.9.12, Node.js 22.13.1, and npm 10.9.2; PostgreSQL client/server tools were not installed. Homebrew also had OpenJDK 25.0.1 and Node.js 24.9.0, neither active on the command path.
- **Files modified:** `PROJECT.md`, `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`
- **Tests and verification:** Checked local versions and executable resolution; checked Spring Boot system requirements, Node.js release status, PostgreSQL version support, and Maven 3.9.12 release notes. Founder approval recorded on 2026-12-30.
- **Blockers or deviations:** None for P1-T01. PostgreSQL 18 is not installed and will be needed before database development. No tools were installed or upgraded.

### Initialise React/TypeScript/Vite frontend workspace

- **Task ID:** P1-T02
- **Task title:** Initialise React/TypeScript/Vite frontend workspace
- **Status:** Completed
- **Start date:** 2026-12-30
- **Completion date:** 2026-12-30
- **Summary of changes:** Created the React/TypeScript/Vite frontend with Tailwind CSS and a responsive, static MealBox landing screen using the documented proposed design tokens. Added local setup instructions and a MealBox favicon. No authentication, APIs, backend integration, catalogue, cart, checkout, wallet, or subscription functionality was added.
- **Files modified/created:** `frontend/package.json`, `frontend/package-lock.json`, `frontend/index.html`, `frontend/vite.config.ts`, `frontend/README.md`, `frontend/src/App.tsx`, `frontend/src/App.css`, `frontend/src/index.css`, `frontend/public/mealbox.svg`, `frontend/.gitignore`, `frontend/src/main.tsx`, `frontend/tsconfig.json`, `frontend/tsconfig.app.json`, `frontend/tsconfig.node.json`, `docs/08_TASK_LOG.md`, and `CHANGELOG.md`.
- **Tests and verification:** Used Node.js v24.9.0 and npm 11.6.0. `cd frontend && npm install` completed with 0 vulnerabilities. An initial `cd frontend && npm run build` found the Vite config's expected `@types/node` definition missing after trimming template extras; added the required Node 24 type definitions. The final `cd frontend && npm run build` passed (`tsc -b` and Vite 8.4.6 production build). Started the Vite dev server and confirmed it returned the landing page via `curl`; browser verification confirmed the landing content renders at 390 px without horizontal overflow. `git diff --check` passed.
- **Blockers or deviations:** None.

### Initialise Spring Boot/Maven backend workspace

- **Task ID:** P1-T03
- **Task title:** Initialise Spring Boot/Maven backend workspace
- **Status:** Completed
- **Start date:** 2026-12-30
- **Completion date:** 2026-12-30
- **Summary of changes:** Generated a minimal Java 21 Spring Boot 4.2.1 Maven project in `backend/` with Maven Wrapper pinned to 3.9.12, a `com.mealbox` application entry point, Spring Web MVC, and an application context startup test. No controllers, routes, database integration, migrations, or business functionality were added. Corrected the generated parent version coordinate from `4.2.1.RELEASE` to the available Maven Central version `4.2.1`.
- **Files modified/created:** `backend/.gitattributes`, `backend/.gitignore`, `backend/.mvn/wrapper/maven-wrapper.properties`, `backend/HELP.md`, `backend/mvnw`, `backend/mvnw.cmd`, `backend/pom.xml`, `backend/src/main/java/com/mealbox/MealBoxApplication.java`, `backend/src/main/resources/application.properties`, `backend/src/test/java/com/mealbox/MealBoxApplicationTests.java`, `docs/08_TASK_LOG.md`, and `CHANGELOG.md`.
- **Tests and verification:** Java 21.0.3 is active. `cd backend && ./mvnw -version` reported Maven 3.9.12. The final `cd backend && ./mvnw test` passed with 1 test, 0 failures, and 0 errors; `cd backend && ./mvnw package` also passed with the same test result. `cd backend && ./mvnw dependency:tree -Dincludes=org.springframework.boot:spring-boot-starter-tomcat,org.springframework.boot:spring-boot-starter-web-server` confirmed the embedded Tomcat dependency. The initial Java debugger session did not remain active. Subsequent manual verification ran `./mvnw spring-boot:run` and confirmed `http://localhost:8080/` returned HTTP 404 with a Spring Boot JSON error response; this is expected because no root endpoint or controller exists and confirms the embedded server accepted the request. `git diff --check` passed.
- **Blockers or deviations:** None.

### Add local PostgreSQL configuration

- **Task ID:** P1-T04
- **Task title:** Add local PostgreSQL configuration
- **Status:** Completed
- **Start date:** 2026-12-30
- **Completion date:** 2026-12-30
- **Summary of changes:** Installed PostgreSQL 18.7 with Homebrew and initialized its independent cluster at `/opt/homebrew/var/postgresql@18`. Kept the existing PostgreSQL 15 service and its databases untouched. Because PostgreSQL 15 already uses port 5432, configured PostgreSQL 18 to listen on localhost port 5433 and started it as a Homebrew service. Created the empty `mealbox_dev` database using the cluster's local `trust` authentication. No application tables, Spring Boot database integration, Flyway, or application code were added.
- **Files modified:** `docs/08_TASK_LOG.md`
- **Tests and verification:** `HOMEBREW_NO_AUTO_UPDATE=1 brew install postgresql@18` installed PostgreSQL 18.7. `brew services start postgresql@18` succeeded; `brew services info postgresql@18` reported `Running: true` and `Loaded: true`. `/opt/homebrew/opt/postgresql@18/bin/psql --version` reported PostgreSQL 18.7. `createdb --host=127.0.0.1 --port=5433 --username=namananand mealbox_dev` succeeded. A `psql` connection to `mealbox_dev` returned the database name, user, port 5433, PostgreSQL 18.7 version, and `1 + 1 = 2`; the public schema has zero tables. The PostgreSQL 15 service remained running on port 5432.
- **Blockers or deviations:** Homebrew upgraded eight installed dependency formulae while installing PostgreSQL 18. The existing PostgreSQL 15 cluster was not modified; port 5433 avoids conflict with its existing port 5432 listener.

### Add Flyway database migration support

- **Task ID:** P1-T05
- **Task title:** Add Flyway database migration support
- **Status:** Completed
- **Start date:** 2026-12-30
- **Completion date:** 2026-12-30
- **Summary of changes:** Added Spring Boot's managed Flyway starter, Flyway's PostgreSQL database module, and the PostgreSQL JDBC driver. Configured the local PostgreSQL 18 connection and standard `classpath:db/migration` location with environment-overridable host, port, database, username, and password. Added a migration-directory README; no schema migration, entity, repository, or business table was added.
- **Files modified:** `backend/pom.xml`, `backend/src/main/resources/application.properties`, `backend/src/main/resources/db/migration/README.md`, and `docs/08_TASK_LOG.md`
- **Tests and verification:** `cd backend && ./mvnw test` passed (1 test, 0 failures/errors). `cd backend && ./mvnw package` passed and reran the same test. Both startup logs connected to `jdbc:postgresql://localhost:5433/mealbox_dev` on PostgreSQL 18.7; Flyway validated 0 migrations and reported the schema up to date. The database catalog contains 0 application tables and 1 Flyway-managed `flyway_schema_history` metadata table. No initial migration was needed. `./mvnw dependency:tree` confirmed `spring-boot-starter-flyway` 4.2.1, Flyway 12.11.0, and PostgreSQL JDBC 42.7.15. An HTTP request to the running backend at `localhost:8080/` returned the expected 404 because no root route exists. `git diff --check` passed.
- **Blockers or deviations:** The Flyway debug launch reported startup, but its debug session was not active at the follow-up check. The Maven test context independently verified successful database and Flyway startup. Flyway automatically created its own metadata table; it did not create an application table.

### Add environment and secret boundaries

- **Task ID:** P1-T06
- **Task title:** Add environment and secret boundaries
- **Status:** Completed
- **Start date:** 2026-12-30
- **Completion date:** 2026-12-30
- **Summary of changes:** Kept the local PostgreSQL defaults (`localhost:5433/mealbox_dev`) and Flyway migration location. Required explicit `DB_USERNAME` and `DB_PASSWORD` environment variables, with clear startup errors when either is missing. Added a backend `.env.example`, safe local setup instructions, and ignored local Spring profile configuration. Documented that frontend environment values are public and must not contain secrets.
- **Files modified/created:** `backend/.gitignore`, `backend/.env.example`, `backend/README.md`, `backend/src/main/java/com/mealbox/config/DatabaseEnvironmentConfiguration.java`, `backend/src/main/resources/application.properties`, `backend/src/test/java/com/mealbox/config/DatabaseEnvironmentConfigurationTests.java`, `frontend/README.md`, `CHANGELOG.md`, and `docs/08_TASK_LOG.md`.
- **Tests and verification:** With the local PostgreSQL username and an explicitly empty password, `cd backend && ./mvnw test` passed (3 tests, 0 failures/errors), and `cd backend && ./mvnw package` passed. Both runs connected to PostgreSQL 18.7 at `localhost:5433/mealbox_dev`; Flyway validated 0 migrations and reported the schema up to date. Separate checks confirmed application startup fails with explicit messages when `DB_USERNAME` or `DB_PASSWORD` is absent. `git check-ignore` confirmed local `.env` files and backend `application-local` overrides are ignored while `backend/.env.example` is trackable. `git diff --check` passed.
- **Blockers or deviations:** None. No credentials were added to tracked files; the example contains only a role placeholder and an empty password.

### Add basic health checks

- **Task ID:** P1-T07
- **Task title:** Add basic health checks
- **Status:** Completed
- **Start date:** 2026-12-30
- **Completion date:** 2026-12-30
- **Summary of changes:** Added a minimal `GET /health` backend endpoint returning `{"status":"UP"}` and a focused MVC test. Preserved the existing React application shell and MealBox landing page without adding frontend features or dependencies.
- **Files modified/created:** `backend/src/main/java/com/mealbox/health/HealthController.java`, `backend/src/test/java/com/mealbox/health/HealthControllerTests.java`, `docs/08_TASK_LOG.md`, and `CHANGELOG.md`.
- **Tests and verification:** `cd backend && DB_USERNAME=namananand DB_PASSWORD= ./mvnw test` passed (4 tests, 0 failures/errors), including database/Flyway startup. `cd frontend && npm run build` passed. Started the backend on port 8081 and verified `GET http://127.0.0.1:8081/health` returned HTTP 200 with `{"status":"UP"}`; started the frontend on port 5174 and verified `GET http://127.0.0.1:5174/` returned HTTP 200 with the MealBox page entry point. Both temporary servers were stopped after verification; their launcher commands then exited with code 143. The first test/build invocations from the repository root failed because project files are in their respective subdirectories; reruns from `backend/` and `frontend/` passed.
- **Blockers or deviations:** None. The health endpoint reports application availability only; database readiness is outside P1-T07.

### Verify local development workflow

- **Task ID:** P1-T08
- **Task title:** Verify local development workflow
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Verified the existing local workflow end to end without changing application code or configuration. PostgreSQL 18.7 accepted the configured example environment values. Spring Boot started, Flyway validated the empty migration set, and `GET /health` returned HTTP 200 with `{"status":"UP"}`. The Vite server started and the existing MealBox landing page rendered in the browser.
- **Files modified:** `docs/08_TASK_LOG.md`
- **Tests and verification:** `/opt/homebrew/opt/postgresql@18/bin/psql --version` reported PostgreSQL 18.7. `set -a; . ./backend/.env.example; set +a; /opt/homebrew/opt/postgresql@18/bin/psql -X -v ON_ERROR_STOP=1 -At -h "${DB_HOST:-localhost}" -p "${DB_PORT:-5433}" -U "$DB_USERNAME" -d "${DB_NAME:-mealbox_dev}" -c "select current_database(), current_user, current_setting('server_version'), current_setting('server_version_num');"` connected to `mealbox_dev` as `namananand` and reported server version 18.7 (`180007`). `cd backend && set -a && . ./.env.example && set +a && ./mvnw test` passed (4 tests, 0 failures/errors); Spring Boot connected to PostgreSQL 18.7, Flyway validated 0 migrations, and the empty schema was up to date. `cd backend && set -a && . ./.env.example && set +a && ./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` started successfully; `curl --max-time 5 -fsS -w '\\nHTTP %{http_code}\\n' http://127.0.0.1:8081/health` returned `{"status":"UP"}` and HTTP 200. The existing backend on port 8080 also returned HTTP 200 with the same body and was left untouched. `cd frontend && /opt/homebrew/opt/node@24/bin/npm run build` passed (`tsc -b` and Vite production build). `cd frontend && /opt/homebrew/opt/node@24/bin/npm run dev -- --host 127.0.0.1` started Vite on port 5173; the page returned HTTP 200 and browser inspection showed the MealBox landing-page title, copy, and both kit sections. The temporary validation servers on ports 8081 and 5173 were stopped after checks. `git diff --check` passed.
- **Blockers or deviations:** None. No local `.env` was present, so the tracked example was sourced directly without creating or changing environment files; its empty password value and local role were used without exposing credentials. The default command path selects Node.js 22.13.1/npm 10.9.2 and does not include `psql`; verification used the installed approved Node.js 24.9.0/npm 11.6.0 and PostgreSQL 18 client via absolute paths. Flyway's “No migrations found” warning is expected because no application migrations exist yet; validation completed successfully. Temporary backend shutdown after the successful check caused its launcher to exit with code 143.

### Add customer and address migration

- **Task ID:** P2-T01
- **Task title:** Add customer and address migration
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Approved DEC-028 for the P2-T01 scope and added the first Flyway migration for `customers` and `customer_addresses`. The migration uses the approved customer fields and address field list/nullability, while omitting email and the deferred `is_default` field and constraint.
- **Files modified:** `backend/src/main/resources/db/migration/V1__create_customers_and_addresses.sql`, `backend/src/main/resources/db/migration/README.md`, `backend/src/test/java/com/mealbox/CustomerAddressMigrationTests.java`, `docs/03_DATABASE_SCHEMA.md`, `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`, and `CHANGELOG.md`
- **Tests and verification:** `cd backend && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p2_t01_verify_final_20261231_0811 DB_USERNAME=namananand DB_PASSWORD= ./mvnw test` passed (5 tests, 0 failures/errors). Flyway applied V1 to the clean disposable PostgreSQL 18.7 database and the focused test verified the approved customer/address columns, types, nullability, timestamp defaults, primary/unique/foreign keys, `ON DELETE RESTRICT`, omitted optional columns, and `flyway.validate()`. Direct `psql` catalog inspection confirmed the successful V1 history record and resulting schema. `git diff --check` passed.
- **Blockers or deviations:** None. Phone canonicalization and phone/address format validation are not implemented in the migration; inputs must follow the approved canonical-phone rule in a future implementation. Address validation, postal/service-area validation, and default-address behavior remain deferred to P6-T04.

### Add category, product, and variant migration

- **Task ID:** P2-T02
- **Task title:** Add category, product, and variant migration
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Recorded DEC-031 for fresh-cut weight storage as `weight_grams INTEGER` and aligned catalogue requirements, schema, business rules, and roadmap acceptance criteria. Added V2 for the two approved categories, products, and product variants. Seeded only the two category rows; no products, variants, or prices were seeded.
- **Files modified:** `backend/src/main/resources/db/migration/V2__create_catalogue_tables.sql`, `backend/src/main/resources/db/migration/README.md`, `backend/src/test/java/com/mealbox/CatalogueMigrationTests.java`, `docs/01_REQUIREMENTS.md`, `docs/03_DATABASE_SCHEMA.md`, `docs/06_BUSINESS_RULES.md`, `docs/07_DEVELOPMENT_ROADMAP.md`, `docs/08_TASK_LOG.md`, `docs/09_DECISIONS.md`, and `CHANGELOG.md`
- **Tests and verification:** The first schema assertion run exposed incorrect test expectations for PostgreSQL 18's `information_schema` integer precision values; the expectations were corrected. `cd backend && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p2_t02_verify_20261231_1229 DB_USERNAME=namananand DB_PASSWORD= ./mvnw -Dtest=CatalogueMigrationTests,CustomerAddressMigrationTests test` passed (3 tests, 0 failures/errors). `cd backend && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p2_t02_verify_20261231_1229 DB_USERNAME=namananand DB_PASSWORD= ./mvnw test` passed (7 tests, 0 failures/errors). Flyway applied and validated V1 and V2 on clean PostgreSQL 18.7. Direct catalog inspection verified all catalogue columns and nullability, `NUMERIC(12,2)`, foreign keys with `ON DELETE RESTRICT`, allowed-value and non-negative-price checks, the two category rows, and zero product/variant seed rows. `git diff --check` passed.
- **Blockers or deviations:** No blockers. Cross-table validation that a variant's nullable dimensions and preparation option match its product category remains application-level validation per the schema design; catalogue APIs are out of scope. Initial product/variant offerings, availability, and inventory behavior remain unresolved and out of P2-T02 scope; subscription price behavior is deferred beyond MVP.

### Add cart migration

- **Task ID:** P2-T03
- **Task title:** Add cart migration
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Added V3 for the documented `carts` and `cart_items` columns. A unique customer foreign key permits one cart per customer without inventing lifecycle/status fields; cart lines are unique by cart and product variant and require a positive quantity. Customer and variant references restrict deletion; removing a cart cascades only its disposable cart items.
- **Files modified:** `backend/src/main/resources/db/migration/V3__create_cart_tables.sql`, `backend/src/main/resources/db/migration/README.md`, `backend/src/test/java/com/mealbox/CartMigrationTests.java`, `backend/src/test/java/com/mealbox/CatalogueMigrationTests.java`, `docs/08_TASK_LOG.md`, and `CHANGELOG.md`
- **Tests and verification:** On a clean disposable PostgreSQL 18.7 database, Flyway applied V1, V2, and V3 and validated all 3 migrations. `cd backend && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p2_t03_verify_20261231 DB_USERNAME=namananand DB_PASSWORD= ./mvnw -Dtest=CartMigrationTests test` passed (3 tests, 0 failures/errors), verifying documented columns/defaults, keys and FK delete actions, one-cart and unique-line enforcement, positive quantity checks, and foreign-key enforcement. `cd backend && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p2_t03_verify_20261231 DB_USERNAME=namananand DB_PASSWORD= ./mvnw test` passed (10 tests, 0 failures/errors). The full-suite run required updating the existing catalogue migration test's expected applied versions from V1/V2 to V1/V2/V3; V1 and V2 migration files were not changed. `git diff --check` passed.
- **Blockers or deviations:** None. An initial focused assertion expected PostgreSQL's delete-restriction error to use SQLSTATE `23503`; PostgreSQL 18 reports `23001` for `ON DELETE RESTRICT`, so the test expectation was corrected. No cart lifecycle/status was introduced.

### Add order and order-item snapshot migration

- **Task ID:** P2-T04
- **Task title:** Add order and order-item snapshot migration
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Added V4 for one-time and subscription order headers and immutable order-item and delivery-address snapshots. The migration stores approved lifecycle statuses beginning at `PLACED`, payment-method and idempotency values, payable/tax/delivery/wallet/collection/refund snapshots, and nullable `subscription_occurrence_id` without its deferred foreign key. Added the approved `product_category_snapshot` field to the corrected schema and recorded DEC-033. Subsequent approved scope decisions defer subscription and wallet behavior; V4 and its fields remain unchanged and unused by those deferred MVP flows.
- **Files modified/created:** `backend/src/main/resources/db/migration/V4__create_orders_and_order_items.sql`, `backend/src/main/resources/db/migration/README.md`, `backend/src/test/java/com/mealbox/OrderMigrationTests.java`, `backend/src/test/java/com/mealbox/CartMigrationTests.java`, `backend/src/test/java/com/mealbox/CatalogueMigrationTests.java`, `docs/03_DATABASE_SCHEMA.md`, `docs/09_DECISIONS.md`, `docs/08_TASK_LOG.md`, and `CHANGELOG.md`
- **Tests and verification:** On a clean disposable PostgreSQL 18.7 database, Flyway applied and validated V1 through V4. `cd backend && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p2_t04_verify_20261231_194318 DB_USERNAME=namananand DB_PASSWORD= ./mvnw -Dtest=OrderMigrationTests test` passed (3 tests, 0 failures/errors). The focused tests verified column types/nullability/defaults, keys/checks, FK actions and enforcement, idempotency uniqueness, order and item constraints, nullable `subscription_occurrence_id` without its foreign key, and snapshot retention after address/catalogue edits and deletion. `cd backend && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p2_t04_verify_20261231_194318 DB_USERNAME=namananand DB_PASSWORD= ./mvnw test` passed (13 tests, 0 failures/errors). `git diff --check` passed.
- **Blockers or deviations:** None. V1, V2, and V3 were not modified. The existing `mealbox_dev` database was not used or changed. The nullable `subscription_occurrence_id` field is retained in V4 but has no foreign key; subscription-occurrence foreign-key work is deferred beyond MVP under DEC-034 and DEC-035.

### Add core one-time-order foreign keys, indexes, and verify core migrations

- **Task ID:** P2-T08
- **Task title:** Add core one-time-order foreign keys, indexes, and verify core migrations
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Compared V1-V4 with the database schema and confirmed all documented customer, address, catalogue, cart, order, and order-item foreign keys and established unique constraints were already present. Added V5 with unique `(product_id, variant_label)` and nonredundant customer-address, catalogue-browsing, and order-history indexes. Kept all V1-V4 migration files unchanged and added no deferred schema.
- **Files modified/created:** `backend/src/main/resources/db/migration/V5__add_core_integrity_constraints_and_indexes.sql`, `backend/src/main/resources/db/migration/README.md`, `backend/src/test/java/com/mealbox/CoreIntegrityMigrationTests.java`, `backend/src/test/java/com/mealbox/CartMigrationTests.java`, `backend/src/test/java/com/mealbox/CatalogueMigrationTests.java`, `backend/src/test/java/com/mealbox/OrderMigrationTests.java`, `docs/03_DATABASE_SCHEMA.md`, `docs/07_DEVELOPMENT_ROADMAP.md`, `docs/08_TASK_LOG.md`, `docs/10_TESTING_STRATEGY.md`, and `CHANGELOG.md`
- **Tests and verification:** On the new disposable PostgreSQL 18.7 database `mealbox_p2_t08_verify_20261231`, Spring Boot/Flyway applied V1-V5 from an empty schema and successfully validated all five. `cd backend && set -a && . ./.env.example && set +a && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p2_t08_verify_20261231 DB_USERNAME="$DB_USERNAME" DB_PASSWORD="$DB_PASSWORD" ./mvnw -Dtest='*MigrationTests' test` passed (13 tests, 0 failures/errors). The full `./mvnw test` suite passed (17 tests, 0 failures/errors). Tests verify the core FK definitions/delete actions, uniqueness, index definitions, invalid references, duplicate rejection, omitted deferred foreign keys, and no-op repeat migration. Two backend startups against the same migrated database both logged “Schema ... is up to date. No migration necessary”; the first returned HTTP 200 from `/health`. Direct PostgreSQL inspection confirmed five successful Flyway history rows and absence of `payments`, `payment_provider_events`, and `order_status_history`. `git diff --check` passed.
- **Blockers or deviations:** None. The cart-lines index listed as a suggested access path was not added separately because the existing unique index on `(cart_id, product_variant_id)` already supports cart-id lookups. The existing backend on port 8080 was left untouched; startup checks used port 18081.

### Create modular package boundaries

- **Task ID:** P3-T01
- **Task title:** Create modular package boundaries
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Established the `catalogue`, `customers`, `cart`, `orders`, and `administration` package roots under `com.mealbox`, each with documented `application` and `internal` packages. Added an automated test for required package structure and cross-module imports restricted to another module's `application` package. Documented that only public application services/interfaces are cross-module APIs and that module tables are not cross-module APIs. Kept configuration and health-check packages in place; added no business functionality or online-payments module.
- **Files modified/created:** `backend/src/main/java/com/mealbox/catalogue/package-info.java`, `backend/src/main/java/com/mealbox/catalogue/application/package-info.java`, `backend/src/main/java/com/mealbox/catalogue/internal/package-info.java`, `backend/src/main/java/com/mealbox/customers/package-info.java`, `backend/src/main/java/com/mealbox/customers/application/package-info.java`, `backend/src/main/java/com/mealbox/customers/internal/package-info.java`, `backend/src/main/java/com/mealbox/cart/package-info.java`, `backend/src/main/java/com/mealbox/cart/application/package-info.java`, `backend/src/main/java/com/mealbox/cart/internal/package-info.java`, `backend/src/main/java/com/mealbox/orders/package-info.java`, `backend/src/main/java/com/mealbox/orders/application/package-info.java`, `backend/src/main/java/com/mealbox/orders/internal/package-info.java`, `backend/src/main/java/com/mealbox/administration/package-info.java`, `backend/src/main/java/com/mealbox/administration/application/package-info.java`, `backend/src/main/java/com/mealbox/administration/internal/package-info.java`, `backend/src/test/java/com/mealbox/ModuleBoundariesTests.java`, `docs/02_ARCHITECTURE.md`, `docs/07_DEVELOPMENT_ROADMAP.md`, `docs/08_TASK_LOG.md`, and `CHANGELOG.md`
- **Tests and verification:** `cd backend && ./mvnw -Dtest=ModuleBoundariesTests test` passed (2 tests). The full backend suite `cd backend && set -a && . ./.env.example && set +a && DB_HOST=127.0.0.1 DB_PORT=5433 DB_NAME=mealbox_p3_t01_verify_20261231 ./mvnw test` passed (19 tests, 0 failures/errors), applying and validating Flyway V1-V5 on a newly created disposable database that was removed after verification. The Spring Boot application started and `GET http://127.0.0.1:8080/health` returned HTTP 200 with `{"status":"UP"}`. `git diff --check` passed.
- **Blockers or deviations:** The architecture document did not prescribe exact subpackage names, so the minimal conventional `application`/`internal` split was used. No module business or database-access code exists in this task; the architecture test prevents direct cross-module Java imports outside the public application package, while table ownership is documented for future implementations.

### Add configuration properties and environment validation

- **Task ID:** P3-T02
- **Task title:** Add configuration properties and environment validation
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Added typed `mealbox.database.*` configuration properties for PostgreSQL host, port, database name, username, and password. Preserved `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD` and the existing local defaults. Startup rejects missing/blank `DB_USERNAME`, absent `DB_PASSWORD` (while allowing an explicitly empty value), blank host/name, and ports outside 1-65535 with messages that identify the configuration field without printing the password. Updated backend setup documentation and replaced the example's local username with a placeholder; no payment-provider settings or credentials were added.
- **Files modified/created:** `backend/src/main/java/com/mealbox/config/DatabaseProperties.java`, `backend/src/main/java/com/mealbox/config/DatabaseEnvironmentConfiguration.java`, `backend/src/main/resources/application.properties`, `backend/src/test/java/com/mealbox/config/DatabaseEnvironmentConfigurationTests.java`, `backend/.env.example`, `backend/README.md`, `CHANGELOG.md`, and `docs/08_TASK_LOG.md`
- **Tests and verification:** `cd backend && DB_USERNAME=namananand DB_PASSWORD= ./mvnw -Dtest=DatabaseEnvironmentConfigurationTests test` passed (4 tests). `cd backend && DB_USERNAME=namananand DB_PASSWORD= ./mvnw test` passed (21 tests, 0 failures/errors). The application started against local PostgreSQL with `DB_USERNAME=namananand` and an explicitly empty `DB_PASSWORD`; `GET http://127.0.0.1:18082/health` returned HTTP 200 with `{"status":"UP"}`. Starting with both required variables unset exited during Spring context initialization with `Required environment variable DB_USERNAME must be set.` The `.env.example` contains only a role placeholder and an empty password, and `git check-ignore` confirmed `.env`, `.env.local`, and local Spring configuration remain ignored while `.env.example` is trackable. `git diff --check` passed.
- **Blockers or deviations:** None. `.gitignore` already protected local environment files and required no change. No roadmap task beyond P3-T02 was started.

### Add common validation and error responses

- **Task ID:** P3-T03
- **Task title:** Add common validation and error responses
- **Status:** Completed
- **Start date:** 2026-12-31
- **Completion date:** 2026-12-31
- **Summary of changes:** Added a common immutable API error DTO with the documented `error` envelope, stable code, safe message, generated correlation ID, and field-error list. Centralized Spring MVC exception handling for request/body/parameter validation, malformed requests, missing resources, documented application errors, and unexpected failures. Validation messages and field errors omit rejected values and framework messages; unexpected failures are logged and return a generic response. Payment failure maps to `PAYMENT_FAILED`/422 and payment-provider unavailability to `PAYMENT_PROVIDER_UNAVAILABLE`/503. Per user clarification, non-provider operational failures use the generic `INTERNAL_SERVER_ERROR`/500 response. No authentication or provider integration was implemented, and the API contract was unchanged.
- **Files modified/created:** `backend/pom.xml`, `backend/src/main/java/com/mealbox/common/error/ApiErrorCode.java`, `backend/src/main/java/com/mealbox/common/error/ApiException.java`, `backend/src/main/java/com/mealbox/common/error/ApiErrorResponse.java`, `backend/src/main/java/com/mealbox/common/error/ApiExceptionHandler.java`, `backend/src/test/java/com/mealbox/common/error/ApiExceptionHandlerTests.java`, `docs/07_DEVELOPMENT_ROADMAP.md`, `docs/08_TASK_LOG.md`, and `CHANGELOG.md`
- **Tests and verification:** `cd backend && ./mvnw -Dtest=ApiExceptionHandlerTests,HealthControllerTests test` passed (10 tests, 0 failures/errors). `cd backend && DB_USERNAME=namananand DB_PASSWORD= DB_NAME=mealbox_p3_t03_verify_20261231_2140 ./mvnw test` passed (30 tests, 0 failures/errors) against a disposable PostgreSQL database, which was removed after testing. `HealthControllerTests` verified `GET /health` returns HTTP 200; `MealBoxApplicationTests` passed in the full suite. `git diff --check` passed.
- **Blockers or deviations:** The requested generic operational 503 code was unspecified, so following user clarification these errors use the generic HTTP 500 response; no payment code was reused for them. A separate debugger-launched live HTTP probe exited before curl connected, so live-server `/health` was not independently verified; the focused `/health` MockMvc test and full application-context test passed. No API contract changes or roadmap task beyond P3-T03 were made.
