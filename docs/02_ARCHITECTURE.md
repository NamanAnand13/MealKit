# MealBox Technical Architecture

This document describes the proposed technical architecture for the MealBox MVP. It distinguishes:

- **Confirmed**: established by `PROJECT.md` or the requirements documents.
- **Proposed**: a reasonable technical safeguard or implementation approach that requires approval.
- **Unresolved**: a product, operational, provider, legal, or deployment decision still to be made.

Detailed product rules remain in `00_PRODUCT_OVERVIEW.md`, `01_REQUIREMENTS.md`, and later project documents. This document does not override those sources.

## 1. Architecture Overview

MealBox will use a **modular monolith** deployed as one independently runnable application containing separate domain modules. This keeps the MVP maintainable and avoids the operational cost of microservices.

The primary deployment units are:

- A React web application for customers and administrators.
- A Java Spring Boot REST API for business logic and persistence.
- A PostgreSQL database for transactional data and wallet records.

Confirmed:
- React, TypeScript, Vite, Tailwind CSS, Java, Spring Boot, Maven, PostgreSQL, Flyway, and REST.
- Recipe-based meal kits and fresh-cut vegetable preparation kits.
- One-time orders and recurring subscriptions.
- Serving sizes of 1, 2, and 4 people.
- Online payment and COD for one-time orders.
- Optional wallet for one-time customers and mandatory wallet for subscriptions.

Proposed:
- Domain modules for Catalogue, Cart and Checkout, Orders, Subscriptions, Wallet, Payments, Customers, and Administration.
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
| Backend scheduling | Spring scheduling or a scheduled JVM task | Proposed |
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
  |-- Subscriptions
  |-- Wallet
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
- **Backend:** authentication, authorization, business rules, payment verification, scheduling, wallet transactions, and operational workflows.
- **Database:** durable source of truth for catalogue, orders, subscriptions, wallet ledger, payments, and audit records.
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
- Order, subscription, and wallet views.
- Admin catalogue, order, subscription, payment, and policy screens.

The frontend must not calculate authoritative prices or wallet balances. The server must recalculate and validate totals, availability, and permitted actions.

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
- **Subscriptions:** subscription configuration, schedule state, rescheduling/cancellation rules, and occurrence generation.
- **Wallet:** balances and append-only transaction ledger.
- **Payments:** payment intents, provider callbacks, verification, COD records, and refund handling if approved.
- **Customers:** account and delivery information.
- **Administration:** operational catalogue, order, payment, subscription, and policy management.

No module should expose its internal entities directly as REST response models. Public DTOs should define the API contract.

## 6. Database Architecture

PostgreSQL is the system of record. Flyway owns schema migrations; database changes must be explicit and reviewable.

The proposed data groups are:

- Customer and account data.
- Product catalogue, category, preparation options, serving sizes, price, and availability.
- Cart, checkout, order, and order-item snapshots.
- Subscription, schedule, and scheduled-occurrence records.
- Wallet account, balance state, and append-only ledger.
- Payment attempts, provider references, and payment status.
- Audit/status history and administrative changes.

Order, subscription, and wallet records must preserve the submitted or applicable configuration rather than relying only on later catalogue changes.

Financial and scheduling operations will use PostgreSQL transactions where consistency is required. Constraints and unique keys should prevent duplicate critical records. Administrative and status changes should produce auditable records according to `01_REQUIREMENTS.md`.

The exact schema, entity relationships, and constraints remain unresolved until `03_DATABASE_SCHEMA.md` is completed.

## 7. Authentication and Authorization

**Confirmed:**
- Customers must create an account to manage orders and subscriptions.
- Administrators have access to an admin portal.
- Authentication provider and role model are unresolved.

**Proposed:**
- Use Spring Security.
- Use one approved, secure authentication mechanism for all customer and admin sessions.
- Separate customers and administrators with explicit authorization checks on every protected API.
- Keep admin permissions limited to approved operational roles.
- Store password credentials using a standard password-hashing mechanism if passwords are managed by MealBox.
- Do not expose secrets or payment credentials in frontend code or repository files.

**Unresolved:**
- Session/JWT provider choice.
- Exact customer registration and account recovery flow.
- Guest checkout.
- Administrative role names and permission matrix.
- MFA and account-lockout requirements.

## 8. Payment Integration

**Confirmed:**
- One-time orders support online payment and COD.
- Wallet top-ups are manual.
- Wallet top-ups must be credited only after verified payment confirmation.

**Proposed:**
- Keep the following flows as separate payment paths:
  - **One-time online checkout:** create a local payment attempt, initiate provider payment, reconcile provider confirmation, and create or confirm the one-time order only after verified success.
  - **COD one-time order:** create the COD order without an external payment confirmation. Payment collection and fulfilment settlement remain subject to approved operational rules.
  - **Manual wallet top-up:** create a local top-up request, obtain provider confirmation, and credit the wallet only after provider confirmation. The provider result does not determine the order path.
  - **Subscription wallet debit:** deduct the preloaded MealBox Wallet in the database when a scheduled occurrence succeeds. This is an internal ledger debit, not an external recurring payment or recurring provider charge.
- A payment attempt may use pending and failed technical states while provider confirmation is outstanding or unsuccessful. These states must not invent the final order status or refund behavior.
- After provider confirmation, reconcile and make the payment outcome recoverable across webhook, redirect, retry, and server-confirmation paths.
- A browser redirect or response is not sufficient proof of payment; provider verification or a signed/verifiable provider callback must be reconciled by the backend.
- Integrate through a payment-provider abstraction with a server-side API.
- Create a local payment record before redirecting or invoking the provider flow.
- Use provider payment references and signed/verifiable webhooks or server-side confirmation.
- Confirm online payment before creating or committing a paid one-time order.
- Use provider idempotency keys and local unique constraints to prevent duplicate processing.
- Preserve COD as an order payment method and do not treat COD as a verified online payment.
- Model one-time order payment, COD, manual wallet top-up, and subscription wallet debit records or references separately.

The exact payment-provider states, order status labels, checkout flow, refund behavior, webhook handling, taxes, invoicing, failed-payment behavior, and pending-payment expiry are unresolved.

## 9. Subscription and Wallet Architecture

**Confirmed:**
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
- One-time orders cannot be cancelled.
- Exact status labels and operational fulfilment behavior are unresolved.

**Proposed flow:**
1. Validate cart, catalogue availability, pricing, service area, and payment selection.
2. For one-time online payment, preserve the local payment attempt in a pending state until provider confirmation. Do not create the fulfilled order as a successful payment until provider confirmation has been reconciled.
3. If verification fails or remains unsuccessful, reject or leave the checkout without committing a paid order; the exact failure and retry status labels are unresolved.
4. For COD, validate and create the order without an external payment confirmation.
5. Create the online-confirmed order or COD order and order items atomically, returning exactly one order record and confirmation state.
6. Transition status through approved administrative/operational actions and preserve status history.

**Unresolved order lifecycle:**
- Exact status names and transitions are not approved.
- The exact business meaning of a pending online-payment state, confirmed online-payment state, COD order state, and subsequent fulfilment states must be defined before implementation.
- The requirements confirm operational categories for new, in-progress, completed, cancelled, and failed states, but do not confirm the final customer-visible label set or which transitions are allowed.
- One-time orders cannot be cancelled; later status and fulfilment behavior remains subject to approved policy.

For scheduled subscriptions:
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
- Online payment provider.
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

The MVP should not store or process raw card details. PCI scope and the legal classification of the wallet are unresolved and require approved provider and legal review before launch.

## 13. Error Handling and Logging

The API will use a consistent JSON error format and stable, user-readable error codes. HTTP responses must distinguish validation errors, unauthorized/forbidden actions, missing resources, provider failures, and conflict/duplicate submissions.

The backend will record:
- Application startup and shutdown.
- API errors and failed business operations.
- Authentication failures without exposing credentials.
- Payment verification and reconciliation outcomes.
- Wallet credit/debit/refund/reversal outcomes.
- Scheduled-occurrence success, skip, and failure outcomes.
- Key order and subscription status changes.
- Administrative updates.

Logs must include a correlation ID for tracing a request or scheduled occurrence where practical. Sensitive fields must be omitted or redacted.

The frontend should map API errors to clear user-visible messages and avoid silently retrying an operation that might have side effects.

## 14. Deployment Architecture

**Proposed MVP deployment:**
- Build and deploy the React frontend as static web assets.
- Build the Spring Boot application as one deployable artifact.
- Run PostgreSQL in a managed or separately maintained database service.
- Configure the frontend, backend, database, payment, and notification environments independently.
- Run Flyway migrations before or safely during backend startup using a controlled deployment process.
- Use an in-process scheduler within the modular monolith for the initial single-instance MVP. This is suitable for the confirmed MVP scale if the application is operated as one backend instance.
- Persist scheduled-occurrence state in PostgreSQL and use database-level uniqueness and transaction/locking mechanisms so an application restart or scheduler retry cannot duplicate an order or wallet debit.

If multiple backend instances are introduced later, each instance must coordinate occurrence claims through PostgreSQL row locks or transaction-safe lease/processing-state mechanisms; database unique constraints remain mandatory. Duplicate-instance execution must not create duplicate orders or wallet debits. Distributed scheduling infrastructure, Redis, and Kafka are not required for the MVP and should not be introduced without a later documented requirement.

This remains one application deployment. Kubernetes and container orchestration are not required for the MVP.

**Unresolved:**
- Hosting provider.
- Environment and domain names.
- Database hosting and backup procedure.
- TLS, DNS, and certificate management.
- Scheduler reliability and monitoring.
- Retention and data-deletion policy.

## 15. Scalability Considerations

The MVP should scale vertically and with a small number of application instances only if later load requires it. PostgreSQL is the first scaling and consistency boundary.

Proposed controls:
- Add database indexes for expected catalogue, order, subscription, and wallet queries.
- Keep scheduled processing batched and idempotent.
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
| PostgreSQL transactions | Confirmed stack; proposed strategy | Strong consistency for wallet and scheduled orders | Database must remain the consistency boundary |
| Spring-scheduled subscription processing | Proposed | Simple for launch and no extra infrastructure | Scheduling and recovery must be designed carefully |
| Append-only wallet ledger | Proposed | Supports auditability and reversals | More storage and implementation complexity than a balance-only model |
| Provider-neutral payment adapter | Proposed | Limits coupling and supports provider reconciliation | Provider-specific callback behavior still needs implementation |

## 17. Unresolved Technical Questions

The following decisions require founder, operational, legal, or technical approval:

1. Payment provider and exact online-payment/checkout integration.
2. Wallet legal and payment-provider classification, including RBI and pre-launch legal review.
3. Authentication provider, account recovery, guest checkout, admin roles, and MFA.
4. Exact database entities and constraints in `03_DATABASE_SCHEMA.md`.
5. REST endpoints and response shapes in `04_API_CONTRACT.md`.
6. Subscription cadence, renewal timing, end behavior, and recurrence format.
7. Exact order and subscription status names.
8. Refund, failed-payment, failed-delivery, cancellation, and substitution policies.
9. Notification channel/provider and notification retry policy.
10. Delivery model, service-area data, fulfilment process, and delivery partner.
11. Inventory source and availability behavior.
12. Taxes, invoicing, discounts, coupons, delivery fees, and exact pricing rules.
13. Hosting, database backup/restore, retention, and recovery targets.
14. Launch volume, availability targets, and performance targets.