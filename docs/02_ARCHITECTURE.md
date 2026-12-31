# MealBox Technical Architecture

This document describes the proposed technical architecture for the MealBox MVP. It distinguishes:

- **Confirmed**: established by `PROJECT.md` or the requirements documents.
- **Proposed**: a reasonable technical safeguard or implementation approach that requires approval.
- **Unresolved**: a product, operational, provider, legal, or deployment decision still to be made.

The approved MVP is limited to one-time orders paid by COD. Online payments will be introduced in a future phase after MVP launch. Subscription scheduling/processing and all wallet functionality described in this document are deferred beyond MVP and are retained only as future-scope reference.

Detailed product rules remain in `00_PRODUCT_OVERVIEW.md`, `01_REQUIREMENTS.md`, and later project documents. This document does not override those sources.

## 1. Architecture Overview

MealBox will use a **modular monolith** deployed as one independently runnable application containing separate domain modules. This keeps the MVP maintainable and avoids the operational cost of microservices.

The primary deployment units are:

- A React web application for customers and administrators.
- A Java Spring Boot REST API for business logic and persistence.
- A PostgreSQL database for transactional data.

Confirmed:
- React, TypeScript, Vite, Tailwind CSS, Java, Spring Boot, Maven, PostgreSQL, Flyway, and REST.
- Recipe-based meal kits and fresh-cut vegetable preparation kits.
- One-time orders.
- Serving sizes of 1, 2, and 4 people.
- COD for one-time orders; online payments are deferred beyond MVP under DEC-037.
- Subscriptions and wallet functionality are deferred beyond MVP.

Proposed:
- Domain modules for Catalogue, Cart and Checkout, Orders, Customers, and Administration. An online Payments module is future scope only.
- A module may depend on a public application service or domain interface from another module, but must not access that module's tables directly.

## 2. Technology Stack

| Area | Confirmed or proposed choice | Status |
|---|---|---|
| Frontend | React, TypeScript, Vite | Confirmed |
| Styling | Tailwind CSS | Confirmed |
| Backend | Java, Spring Boot, Maven | Confirmed |
| API | REST/JSON | Confirmed |
| Database | PostgreSQL | Confirmed |
| Migrations | Flyway | Confirmed |
| Backend scheduling | Subscription scheduler | Deferred beyond MVP |
| Authentication | Spring Security with a provider or session strategy to be selected | Proposed |
| Deployment | A single application build deployed on an MVP hosting platform | Proposed |

The system will not use microservices, Kubernetes, Kafka, Redis, or other advanced infrastructure unless a later documented requirement makes it necessary.

## 3. High-Level System Architecture

```text
Browser (Customer/Admin)
        |
        | HTTPS / REST JSON
        v
Spring Boot Modular Monolith
  |-- Catalogue
  |-- Cart / Checkout
  |-- Orders
  |-- Payments
  |-- Customers
  `-- Administration
        |
        | JDBC / JPA
        v
     PostgreSQL

Payment Provider <--- webhooks / API ---> Spring Boot
Notification Provider <--- API ---> Spring Boot
```

Responsibilities are separated as follows:

- **Frontend:** presentation, browser state, validation for user experience, and REST API interaction.
- **Backend:** authentication, authorization, business rules, payment verification, and operational workflows.
- **Database:** durable source of truth for catalogue, orders, payments, and audit records. Subscription and wallet data are deferred.
- **External providers:** payment processing and approved notifications. External systems must not be assumed authoritative until their response or webhook is verified by MealBox.

## 4. Frontend Architecture

The frontend is a single React application with separate customer and administrator routes or layouts. The implementation should use:

- Typed API request/response models.
- Route-level page components.
- Shared UI components.
- A small client API layer that centralizes authentication headers, base URLs, and error mapping.
- Centralized cart state and minimal server-independent state.

Frontend responsibilities:
- Catalogue and product-detail presentation.
- Cart totals and preparation/quantity selection.
- Checkout submission and payment/COD selection.
- Order views.
- Admin catalogue, order, payment, and policy screens.

The frontend must not calculate authoritative prices or totals. The server must recalculate and validate totals, availability, and permitted actions.

## 5. Backend Architecture

The backend is a Spring Boot modular monolith organized by domain rather than technical package. A typical module contains:

- REST controllers.
- Application services.
- Domain entities or value objects.
- Repositories.
- Module-specific configuration and integration code.

Cross-cutting concerns include validation, authentication, authorization, logging, audit data, and consistent error responses.

Backend modules:

- **Catalogue:** product categories, serving sizes, preparation options, pricing, and availability.
- **Cart and Checkout:** customer cart and checkout validation.
- **Orders:** one-time order records and status changes.
- **Online Payments (future scope only):** payment intents, provider callbacks, verification, and online refund handling if approved. No online-payments package is part of the MVP.
- **Customers:** account and delivery information.
- **Administration:** operational catalogue, order, payment, subscription, and policy management.

No module should expose its internal entities directly as REST response models. Public DTOs should define the API contract.

The initial Java package boundaries under `com.mealbox` are:

```text
com.mealbox
|-- catalogue
|-- customers
|-- cart
|-- orders
`-- administration
```

Each module has an `application` package for explicitly exposed public application services/interfaces and an `internal` package for module-owned implementation. A module may import another module only through its `application` package; module internals and database tables are not cross-module APIs. Existing cross-cutting configuration and health-check packages remain under `com.mealbox.config` and `com.mealbox.health`. This initial structure does not add a generic shared package or the deferred online-payments module, and it does not imply that module business functionality has been implemented.

## 6. Database Architecture

PostgreSQL is the system of record. Flyway owns schema migrations; database changes must be explicit and reviewable.

The proposed data groups are:

- Customer and account data.
- Product catalogue, category, preparation options, serving sizes, price, and availability.
- Cart, checkout, order, and order-item snapshots.
- Future online payment attempts, provider references, and payment status (deferred beyond MVP).
- Audit/status history and administrative changes.

One-time order records must preserve the submitted configuration rather than relying only on later catalogue changes. Subscription and wallet schema proposals remain deferred; existing V4 fields are retained unchanged.

Financial and scheduling operations will use PostgreSQL transactions where consistency is required. Constraints and unique keys should prevent duplicate critical records. Administrative and status changes should produce auditable records according to `01_REQUIREMENTS.md`.

The exact schema, entity relationships, and constraints remain unresolved until `03_DATABASE_SCHEMA.md` is completed.

## 7. Authentication and Authorization

**Confirmed:**
- Customers authenticate with a phone number and OTP.
- Customers must verify their phone number before ordering; guest checkout is not allowed.
- Account recovery re-verifies the registered phone number. Loss of access requires manual support.
- Administrators use a separate identity/access system with one MVP role, `ADMIN`.
- There is no public admin signup, admin role hierarchy, or fine-grained permission system.
- Protected APIs enforce authentication and authorization, and customer resources are owner-only.

**Proposed:**
- Use Spring Security and secure the selected session or token mechanism over HTTPS.
- Separate customer and admin identities and authorization checks at every protected API.
- Keep admin permissions limited to the single approved `ADMIN` role unless a later decision changes them.
- Use a standard password-hashing mechanism only if MealBox later manages password credentials; password management is not required by the approved phone/OTP approach.
- Implement only provider-neutral OTP/session interfaces until P4-T01 selects the provider and session strategy.
- Do not expose secrets or payment credentials in frontend code or repository files.

**Unresolved:**
- OTP provider.
- Session-cookie versus JWT strategy and token/session configuration.
- Customer OTP delivery, throttling, expiry, and account-lockout details.
- Admin provisioning mechanism and MFA.

## 8. Online Payment Integration — Deferred beyond MVP

The following online-payment design is retained as future-scope reference only. Online provider integrations, payment-attempt persistence/APIs, callbacks, reconciliation, and online refund workflows are not MVP requirements, dependencies, or implementation plans. COD is the only MVP payment method.

**Future-scope proposals:**
- Keep the following flows as separate payment paths:
  - **One-time online checkout:** create a local payment attempt, initiate provider payment, reconcile provider confirmation, and create or confirm the one-time order only after verified success.
- A payment attempt may use pending and failed technical states while provider confirmation is outstanding or unsuccessful. These states must not invent the final order status or refund behavior.
- After provider confirmation, reconcile and make the payment outcome recoverable across webhook, redirect, retry, and server-confirmation paths.
- A browser redirect or response is not sufficient proof of payment; provider verification or a signed/verifiable provider callback must be reconciled by the backend.
- Integrate through a payment-provider abstraction with a server-side API.
- Create a local payment record before redirecting or invoking the provider flow.
- Use provider payment references and signed/verifiable webhooks or server-side confirmation.
- Confirm online payment before creating or committing a paid one-time order.
- Use provider idempotency keys and local unique constraints to prevent duplicate processing.
- Wallet top-ups and subscription debits are deferred beyond MVP and are not implemented as payment paths.

Provider selection, verification, callbacks, payment states/lifecycle, retries, expiry, reconciliation, and online refund processing remain future work under DEC-017. Do not introduce online payment APIs, payment-attempt tables, provider integrations, or callback infrastructure in the MVP.

## 9. Subscription and Wallet Architecture — Deferred beyond MVP

The rules and safeguards in this section are retained as future-scope reference only. They are not MVP requirements or implementation prerequisites.

**Approved future-scope rules:**
- The wallet is optional for one-time order use and mandatory for subscriptions.
- Wallet top-ups are manual.
- A scheduled subscription occurrence must be skipped when balance is insufficient.
- Insufficient balance causes customer notification and no alternate payment or automatic top-up.
- The applicable amount must be deducted automatically before a successful scheduled order is committed.

**Proposed safeguards:**
- Maintain an append-only wallet transaction ledger as the authoritative financial record. Recalculation or audit from ledger entries must be possible.
- A stored wallet balance may be maintained for efficient reads, but every update must be made consistently with the corresponding ledger entry in the same database transaction.
- Prevent concurrent transactions from spending the same wallet balance by locking or updating the wallet row as part of the debit transaction and rechecking the resulting balance before commit.
- Every credit, debit, refund, reversal, or other financial ledger entry must have a unique financial transaction reference.
- Credits, debits, refunds, and reversals must never share or reuse a reference for a separate financial operation. Refunds and reversals must create new ledger entries with references to the original operation where required.
- Store the wallet balance as a server-controlled value constrained so it cannot become negative.
- Maintain provider or internal idempotency references for top-ups and debits; provider references must not serve as substitute references for separate wallet operations.
- Verify top-ups only after confirmed payment-provider status, never from a browser redirect alone.
- Generate and retain a unique scheduled-occurrence key for each subscription schedule and due occurrence.
- Deduct from the wallet and create the subscription order in one PostgreSQL database transaction.
- Retry only a genuinely failed/uncommitted occurrence; do not debit or create the order twice.
- Record an insufficient-balance skipped occurrence with the scheduled time and reason.
- Notify the customer of skipped occurrences through an approved channel, where notification infrastructure is available.
- Make wallet refunds and reversals explicit ledger entries; do not delete or rewrite ledger history.

Duplicate occurrence processing is prevented by database-level uniqueness on the scheduled-occurrence key and by a transaction or row-lock around the occurrence claim and processing state. A scheduler instance may claim an occurrence, process it, and commit the order and wallet debit together. Another execution or backend instance encountering the same unique key must treat it as already processed or in progress and must not create another order or debit.

An in-process scheduler suitable for the initial single-instance deployment must still persist the occurrence state and unique key in PostgreSQL. Scheduler restarts or retries must re-read persisted state and must not reverse or repeat an already committed order/debit. Appropriate transaction isolation and locking must prevent two executions from concurrently spending or processing the same occurrence.

The exact balance storage strategy, ledger schema, notification timing, retry policy, and subscription cadence/end behavior are unresolved.

## 10. Order Processing and Fulfilment

**Confirmed:**
- Orders retain products, quantities, preparation preferences, delivery details, and status.
- Administrators can update order status manually.
- Customer-initiated cancellation of one-time orders is not allowed.
- The approved lifecycle is `PLACED → CONFIRMED → PREPARING → READY_FOR_DISPATCH → OUT_FOR_DELIVERY → DELIVERED`.
- `REJECTED` is permitted only before `CONFIRMED`.
- `CANCELLED` is permitted only before `DELIVERED`.
- `DELIVERED`, `REJECTED`, and `CANCELLED` are terminal states.
- Admin may skip intermediate statuses only through valid transition validation.
- Status changes are recorded immutably with previous status, new status, timestamp, admin identity, and optional reason.

**Proposed flow:**
1. Validate cart, catalogue availability, pricing, service area, and COD eligibility.
2. For COD, calculate the server-side payable amount and create the order without external payment verification; full cash collection occurs on delivery.
3. Create the COD order and order items atomically, returning exactly one order record and confirmation state.
4. Transition status through approved administrative/operational actions and preserve status history.

Online checkout, payment verification, and payment-dependent order creation are deferred beyond MVP.

**Unresolved operational lifecycle details:**
- Exact provider-pending and verification technical states.
- Delivery/fulfilment process, failed-delivery behavior, and refund timing.
- Inventory, substitution, and unavailable-item behavior.

The following scheduled-subscription flow is deferred beyond MVP and is not part of MVP order processing:
1. Identify the due, approved occurrence.
2. Claim the occurrence with a database-level unique key and transaction/locking mechanism.
3. Atomically verify the wallet balance under a wallet-row lock.
4. If sufficient, create one order, one wallet debit ledger entry, and the updated balance in the same transaction.
5. If insufficient, create a skipped-occurrence record and no order or debit.
6. Emit a notification request only after the database state is committed.

Scheduled processing must be idempotent so scheduler restarts, duplicate executions, or retries cannot create duplicate orders or debits.

## 11. External Integrations

Integration boundaries should be provider-neutral and implementation-specific details should be isolated behind backend interfaces.

Likely external systems:
- Online payment provider and exact integration (deferred beyond MVP under DEC-017; not an MVP blocker).
- Customer notification provider, if approved.
- Delivery or fulfilment system, if selected.

**Proposed safeguards:**
- Store provider references and webhook/event identifiers.
- Validate webhook authenticity and provider-side signatures.
- Treat provider callbacks as events to reconcile, not as sole proof of arbitrary browser actions.
- Use retry with backoff only for provider calls that support safe retry.
- Keep provider credentials outside source control.

Unresolved:
- Payment-provider choice.
- Notification channel and provider.
- In-house versus partner delivery.
- Inventory and fulfilment integration.

## 12. Security Considerations

Minimum proposed controls:
- Use HTTPS for browser/API communication.
- Validate all REST inputs at server boundaries.
- Apply authentication and authorization consistently.
- Protect customer, account, payment, and delivery data from unauthorized access.
- Never log passwords, payment secrets, complete card data, or unnecessary sensitive fields.
- Store secrets in environment variables or a managed secret store.
- Configure CORS narrowly for the approved frontend origin.
- Apply CSRF protections appropriate to the selected authentication mechanism.
- Use parameterized database access and framework validation.
- Implement payment verification and webhook verification.
- Add audit records for key status and administrative changes.
- Limit logs and exports to approved operational need.

The MVP should not store or process raw card details. Any later wallet launch requires separate legal and provider review; this is not an MVP blocker while wallet functionality remains deferred.

## 13. Error Handling and Logging

The API will use a consistent JSON error format and stable, user-readable error codes. HTTP responses must distinguish validation errors, unauthorized/forbidden actions, missing resources, provider failures, and conflict/duplicate submissions.

The backend will record:
- Application startup and shutdown.
- API errors and failed business operations.
- Authentication failures without exposing credentials.
- Payment verification and reconciliation outcomes.
- Key one-time order status changes.
- Administrative updates.

Logs must include a correlation ID for tracing a request or background task where practical. Sensitive fields must be omitted or redacted.

The frontend should map API errors to clear user-visible messages and avoid silently retrying an operation that might have side effects.

## 14. Deployment Architecture

**Proposed MVP deployment:**
- Build and deploy the React frontend as static web assets.
- Build the Spring Boot application as one deployable artifact.
- Run PostgreSQL in a managed or separately maintained database service.
- Configure the frontend, backend, database, payment, and notification environments independently.
- Run Flyway migrations before or safely during backend startup using a controlled deployment process.
- Subscription scheduling is deferred beyond MVP and is not part of the initial deployment.

If subscription scheduling is approved for a later phase, its coordination and duplicate-prevention design must be revisited then. Distributed scheduling infrastructure, Redis, and Kafka are not required for the MVP.

This remains one application deployment. Kubernetes and container orchestration are not required for the MVP.

**Unresolved:**
- Hosting provider.
- Environment and domain names.
- Database hosting and backup procedure.
- TLS, DNS, and certificate management.
- Retention and data-deletion policy.

## 15. Scalability Considerations

The MVP should scale vertically and with a small number of application instances only if later load requires it. PostgreSQL is the first scaling and consistency boundary.

Proposed controls:
- Add database indexes for expected catalogue and one-time order queries.
- Avoid unnecessary synchronous external-provider calls.
- Monitor database and application health.
- Add caching only when measured data shows it is needed.

There is no confirmed launch volume or response-time target. Redis, distributed queues, and Kafka are not justified until they become documented requirements.

## 16. Architectural Decisions and Trade-offs

| Decision | Status | Rationale | Trade-off |
|---|---|---|---|
| Modular monolith | Confirmed | Matches MVP maintainability and the prohibition on microservices | Requires module discipline and eventual extraction if scale demands |
| React/TypeScript/Vite frontend | Confirmed | Browser application required by the MVP | SPA deployment and client state require care |
| Spring Boot modular backend | Confirmed | Fits Java/Spring/Maven stack and beginner-friendly implementation | A monolith can become large without module boundaries |
| PostgreSQL transactions | Confirmed stack; proposed strategy | Strong consistency for one-time orders and payments | Database must remain the consistency boundary |
| Subscription and wallet processing | Deferred beyond MVP | Excluded from MVP scope | Revisit design only after later approval |
| Provider-neutral payment adapter | Proposed | Limits coupling and supports provider reconciliation | Provider-specific callback behavior still needs implementation |

## 17. Unresolved Technical Questions

The following decisions require founder, operational, legal, or technical approval:

1. Payment provider and exact online-payment/checkout integration.
2. OTP provider, phone verification delivery/expiry, session/token strategy, admin provisioning, and MFA.
3. Exact database entities and constraints in `03_DATABASE_SCHEMA.md`.
4. REST endpoints and response shapes in `04_API_CONTRACT.md`.
5. Exact one-time order status names.
6. Refund, failed-payment, failed-delivery, cancellation, and substitution policies.
7. Notification channel/provider and notification retry policy.
8. Delivery model, service-area data, fulfilment process, and delivery partner.
9. Inventory source and availability behavior.
10. Taxes, invoicing, discounts, coupons, delivery fees, and exact pricing rules.
11. Hosting, database backup/restore, retention, and recovery targets.
12. Launch volume, availability targets, and performance targets.

Subscription cadence and wallet legal/provider decisions are deferred with those features and do not block the MVP.