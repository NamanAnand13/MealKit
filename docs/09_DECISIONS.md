# MealBox Decision Register

This register summarizes important MealBox decisions and their approval status. It records decisions but does not replace the detailed requirements, business rules, architecture, or API documents.

## Status Conventions

- **Approved** — Explicitly confirmed or identified as an approved baseline; may be treated as an implementation requirement.
- **Pending** — Unresolved; must not be assumed or implemented.
- **Rejected** — Considered and not accepted; must not be implemented.
- **Superseded** — Replaced by a later decision; retained for history.

Dates are left blank when the source documents do not record them. Proposed technical mechanisms remain pending unless explicitly approved below.

## Approved Decisions

### DEC-001 — Product scope and initial market

- **Decision ID:** DEC-001
- **Title:** Product scope and initial market
- **Category:** Product
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Establish the initial MealBox product focus and target market.
- **Options considered:** Not documented.
- **Decision:** MealBox's initial market is Delhi NCR, with recipe-based meal kits and fresh-cut vegetable preparation kits.
- **Reasoning:** This is the confirmed product direction in the project baseline.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md)
- **Notes / follow-up actions:** Faridabad-first rollout details, service coverage, and expansion sequence remain pending (DEC-023).

### DEC-002 — One-time orders and recurring subscriptions

- **Decision ID:** DEC-002
- **Title:** One-time orders and recurring subscriptions
- **Category:** Business
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Define the supported purchasing models.
- **Options considered:** Not documented.
- **Decision:** MealBox supports both one-time orders and recurring subscriptions.
- **Reasoning:** Both models are part of the confirmed MVP scope.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md)
- **Notes / follow-up actions:** Subscription cadence and renewal semantics remain pending (DEC-019).

### DEC-003 — Serving sizes and preparation options

- **Decision ID:** DEC-003
- **Title:** Serving sizes and preparation options
- **Category:** Product
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Establish the confirmed product configuration choices without assuming they apply to every product.
- **Options considered:** Not documented.
- **Decision:** Supported serving sizes are 1, 2, or 4 people; supported preparation options are “fully prepared” and “ready-to-cook,” only where a product variant offers them.
- **Reasoning:** These choices are explicitly confirmed in the product and requirements documentation.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md)
- **Notes / follow-up actions:** “Fully prepared” does not mean cooked or ready-to-eat absent separate approval. Product-specific applicability remains pending (DEC-013).

### DEC-004 — One-time payment methods and non-cancellation

- **Decision ID:** DEC-004
- **Title:** One-time payment methods and non-cancellation
- **Category:** Business
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Define the confirmed payment choices and cancellation rule for one-time orders.
- **Options considered:** Not documented.
- **Decision:** One-time orders support online payment and cash on delivery (COD), cannot be cancelled, and may optionally use the MealBox Wallet.
- **Reasoning:** These are explicit one-time order rules in the product and requirements documentation.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md)
- **Notes / follow-up actions:** Wallet/payment combinations, COD operations, refunds, and lifecycle details remain pending (DEC-015, DEC-016, DEC-018, DEC-025).

### DEC-005 — Subscription wallet and insufficient-balance behavior

- **Decision ID:** DEC-005
- **Title:** Subscription wallet and insufficient-balance behavior
- **Category:** Business
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Define how subscription occurrences are funded and handled when the wallet cannot cover one.
- **Options considered:** Not documented.
- **Decision:** Subscriptions require the prepaid MealBox Wallet; customers can manually top it up; scheduled subscription orders automatically debit the applicable amount. If funds are insufficient, notify the customer and skip the occurrence without an order or debit. No alternate payment or automatic top-up is used, and a later top-up does not restore the skipped occurrence.
- **Reasoning:** These behaviors are explicitly confirmed in the business rules and requirements.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md)
- **Notes / follow-up actions:** Production top-ups remain gated on payment-provider and regulatory decisions (DEC-017, DEC-018).

### DEC-006 — Subscription cancellation and rescheduling cutoff

- **Decision ID:** DEC-006
- **Title:** Subscription cancellation and rescheduling cutoff
- **Category:** Business
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Set the customer cutoff for changing a scheduled subscription order.
- **Options considered:** Not documented.
- **Decision:** An active subscription may be cancelled or rescheduled until 12 AM before its scheduled order.
- **Reasoning:** The cutoff is explicitly stated in the product and requirements documentation.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md)
- **Notes / follow-up actions:** Timezone and exact boundary interpretation are unresolved; this entry does not define them (DEC-020).

### DEC-007 — Wallet ledger and balance integrity

- **Decision ID:** DEC-007
- **Title:** Wallet ledger and balance integrity
- **Category:** Technical
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Preserve an auditable wallet balance and prevent inconsistent or duplicate financial changes.
- **Options considered:** Not documented.
- **Decision:** The ledger is authoritative and append-only; any cached balance is read support only and must be transactionally consistent with ledger entries. Wallet balances cannot become negative, and financial operations require unique references and idempotency protections.
- **Reasoning:** These integrity principles are confirmed in the business rules and schema requirements.
- **Impacted documents or components:** [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md)
- **Notes / follow-up actions:** Database schema and implementation mechanisms remain subject to the relevant pending contract decisions (DEC-028).

### DEC-008 — Subscription occurrence and duplicate-prevention invariants

- **Decision ID:** DEC-008
- **Title:** Subscription occurrence and duplicate-prevention invariants
- **Category:** Technical
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Ensure scheduled subscription processing cannot silently create duplicate orders or wallet deductions.
- **Options considered:** Not documented.
- **Decision:** Each scheduled occurrence must have a durable, deterministic identity. Processing must prevent duplicate orders and deductions; a sufficient-balance order and debit are committed together, while an insufficient-balance skip creates neither.
- **Reasoning:** These are explicit business and data-integrity invariants.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [10_TESTING_STRATEGY.md](./10_TESTING_STRATEGY.md)
- **Notes / follow-up actions:** The exact uniqueness key, statuses, and retry/recovery mechanism are implementation details or unresolved decisions, not approved by this entry (DEC-021, DEC-028).

### DEC-009 — Modular-monolith and technology baseline

- **Decision ID:** DEC-009
- **Title:** Modular-monolith and technology baseline
- **Category:** Architecture
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Establish the intended architecture and technology direction for the MVP.
- **Options considered:** Not documented.
- **Decision:** Use a modular monolith with React, TypeScript, Vite, Tailwind CSS, Java, Spring Boot, Maven, PostgreSQL, Flyway, and REST APIs. Do not introduce microservices, Kubernetes, or unnecessary infrastructure for the MVP.
- **Reasoning:** The stack is the project baseline; the architecture document identifies the modular monolith as confirmed and aligned with the simple, maintainable MVP.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** This baseline does not authorize technology initialization before its relevant development phase is explicitly started. Tool versions and deployment providers are not selected here.

### DEC-010 — REST API and server-authoritative values

- **Decision ID:** DEC-010
- **Title:** REST API and server-authoritative values
- **Category:** Technical
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Establish the confirmed API style and authority for business-critical values.
- **Options considered:** Not documented.
- **Decision:** MealBox uses REST APIs. The server is authoritative for prices, totals, wallet balances, availability, and permitted actions; client-submitted values are not authoritative.
- **Reasoning:** REST is part of the confirmed technology baseline, and server authority is stated in the requirements and business rules.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md)
- **Notes / follow-up actions:** This approves neither the proposed endpoint list nor the detailed request, response, status, and error contract (DEC-027).

### DEC-011 — Documentation-first development guardrails

- **Decision ID:** DEC-011
- **Title:** Documentation-first development guardrails
- **Category:** Operational
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Keep implementation aligned with project requirements and limited to explicitly authorized work.
- **Options considered:** Not documented.
- **Decision:** Project documentation is the source of truth; work proceeds incrementally, one requested task at a time, with relevant testing. Do not start a development phase or implement the planned stack until explicitly requested for that phase, and do not invent unresolved requirements.
- **Reasoning:** These are explicit repository instructions and development guardrails.
- **Impacted documents or components:** [AGENTS.md](../AGENTS.md), [PROJECT.md](../PROJECT.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md), [08_TASK_LOG.md](./08_TASK_LOG.md), [10_TESTING_STRATEGY.md](./10_TESTING_STRATEGY.md)
- **Notes / follow-up actions:** Continue to record task execution in the task log when an actual roadmap task is performed.

## Pending Decisions

### DEC-012 — Design-system and brand approval

- **Decision ID:** DEC-012
- **Title:** Design-system and brand approval
- **Category:** Product
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** The design system gives a detailed proposed visual direction but explicitly says it is not an approved brand guideline.
- **Options considered:** The document contains proposed palette, typography, layout, and component guidance; no approved alternatives are recorded.
- **Decision:** Confirm whether and which proposed design tokens, typography, breakpoints, visual assets, and brand direction are accepted. Until then, they are not approved requirements.
- **Reasoning:** The source document marks the visual direction and tokens as proposed and pending approval.
- **Impacted documents or components:** [05_DESIGN_SYSTEM.md](./05_DESIGN_SYSTEM.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T01; final logo and font assets are also identified as safe to defer beyond MVP.

### DEC-013 — Catalogue, variants, and availability rules

- **Decision ID:** DEC-013
- **Title:** Catalogue, variants, and availability rules
- **Category:** Product
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Product categories and supported serving/preparation choices are confirmed, but the initial catalogue and product-specific combinations are not.
- **Options considered:** Not documented.
- **Decision:** Confirm the initial products and variants, which products support which serving/preparation options, availability and inventory behavior, and whether active subscriptions keep their original price or use current catalogue prices.
- **Reasoning:** These details are identified as unresolved; proposed variant and inventory structures do not constitute approval.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T04; P2-T02; P5-T01 through P5-T04; related price behavior also gates P10/P11.

### DEC-014 — Currency and base product pricing

- **Decision ID:** DEC-014
- **Title:** Currency and base product pricing
- **Category:** Business
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** The launch market is Delhi NCR, but the currency and actual product prices are not confirmed.
- **Options considered:** Not documented.
- **Decision:** Confirm currency and approved base product-price fields and values. INR is an assumption in technical examples, not an approved decision.
- **Reasoning:** The schema, API, and business rules explicitly leave currency confirmation and prices unresolved.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T04; P2-T02; P7-T02. Do not treat INR as approved.

### DEC-015 — Complete payable amount and one-time wallet application

- **Decision ID:** DEC-015
- **Title:** Complete payable amount and one-time wallet application
- **Category:** Business
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Product prices alone do not define the final checkout payable amount.
- **Options considered:** Not documented.
- **Decision:** Confirm taxes, invoicing, delivery fees, discounts/coupons and their calculation rules, and whether or how optional one-time wallet use combines with other payment methods.
- **Reasoning:** The source documents explicitly leave these components and wallet priority/payment combinations unresolved.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T04; P7-T02 through P7-T03; P8-T01. Do not calculate or persist a misleading final payable amount while these rules are unresolved.

### DEC-016 — COD operations and order lifecycle

- **Decision ID:** DEC-016
- **Title:** COD operations and order lifecycle
- **Category:** Operational
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** COD is a confirmed payment method, but its collection workflow and the detailed order lifecycle are not defined.
- **Options considered:** Not documented.
- **Decision:** Confirm COD handling and collection/settlement, order status names and allowed transitions, fulfilment prerequisites, and the COD-specific lifecycle.
- **Reasoning:** The requirements and roadmap identify these behaviors as unresolved and as prerequisites for COD implementation.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T05; P8-T01, P8-T06, P8-T07; P12-T05; P14-T01.

### DEC-017 — Online payment provider and lifecycle

- **Decision ID:** DEC-017
- **Title:** Online payment provider and lifecycle
- **Category:** Technical
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Online order payments and wallet top-ups require a selected provider and approved reconciliation behavior.
- **Options considered:** Not documented.
- **Decision:** Select the provider and approve its integration, trusted verification/callback method, payment states, retry and expiry behavior, and reconciliation process.
- **Reasoning:** Provider and lifecycle specifics are explicitly unresolved; provider-neutral examples are proposals only.
- **Impacted documents or components:** [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T06; P8-T02 through P8-T06; P9-T05/P9-T06; P12-T06/P12-T10; P14-T02/P14-T04.

### DEC-018 — Wallet legal classification and top-up policy

- **Decision ID:** DEC-018
- **Title:** Wallet legal classification and top-up policy
- **Category:** Business
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** A prepaid wallet is required for subscriptions, while its legal/provider classification and production top-up limits are not settled.
- **Options considered:** Not documented.
- **Decision:** Obtain the required legal and provider review and confirm wallet classification, provider support, production top-up limits, and related operating constraints.
- **Reasoning:** Architecture, schema, and roadmap explicitly identify wallet classification and top-up limits as unresolved and requiring approval.
- **Impacted documents or components:** [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T06; P9-T05/P9-T06; P12-T10; P14-T04; production top-ups remain gated pending provider and regulatory approval.

### DEC-019 — Subscription cadence and recurrence

- **Decision ID:** DEC-019
- **Title:** Subscription cadence and recurrence
- **Category:** Business
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Recurring subscriptions are in scope, but their schedule and lifecycle are not specified.
- **Options considered:** A limited set of predefined schedules is proposed, not approved.
- **Decision:** Confirm supported cadence, recurrence format, renewal timing, and end-date behavior.
- **Reasoning:** These are explicitly unresolved in product, schema, API, business-rule, and roadmap documents.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T06; P10-T01/P10-T02; P11-T01.

### DEC-020 — Schedule timezone and exact cutoff interpretation

- **Decision ID:** DEC-020
- **Title:** Schedule timezone and exact cutoff interpretation
- **Category:** Business
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** A 12 AM subscription cutoff is approved, but its timezone and exact boundary meaning are not.
- **Options considered:** Not documented.
- **Decision:** Confirm the timezone used for subscription schedules and the precise interpretation of the 12 AM cancellation/rescheduling boundary, including relevant daylight-saving behavior.
- **Reasoning:** The business rules, testing strategy, and roadmap explicitly reserve these semantics for approval.
- **Impacted documents or components:** [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [10_TESTING_STRATEGY.md](./10_TESTING_STRATEGY.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T06; P10-T02/P10-T03; P11-T01. Do not infer a timezone or exact boundary.

### DEC-021 — Occurrence statuses, retry, and recovery

- **Decision ID:** DEC-021
- **Title:** Occurrence statuses, retry, and recovery
- **Category:** Technical
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Duplicate prevention and insufficient-balance skip outcomes are confirmed, but failure classification and scheduler recovery details are not.
- **Options considered:** Proposed status names and retry mechanisms appear in technical documents; none are approved.
- **Decision:** Confirm occurrence status names, failed-outcome classification, retry/recovery behavior, and scheduler claim/lease semantics.
- **Reasoning:** The schema, architecture, business rules, and roadmap mark these details unresolved or proposed.
- **Impacted documents or components:** [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T06; P11-T05; P11-T07. Approved duplicate-prevention invariants remain in DEC-008.

### DEC-022 — Customer notification channels and delivery behavior

- **Decision ID:** DEC-022
- **Title:** Customer notification channels and delivery behavior
- **Category:** Operational
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Insufficient subscription wallet balance requires customer notification, but no delivery channel or provider is selected.
- **Options considered:** Not documented.
- **Decision:** Select notification channel/provider and approve which order/subscription updates are sent, with their timing, retries, and deduplication behavior.
- **Reasoning:** Notification infrastructure and delivery behavior are explicitly unresolved.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T06; P11-T06; P12 customer notification journeys; P15-T03 as operationally required.

### DEC-023 — Delivery model and service-area operations

- **Decision ID:** DEC-023
- **Title:** Delivery model and service-area operations
- **Category:** Operational
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Delhi NCR is the initial target market, but launch coverage and delivery operations are not finalized.
- **Options considered:** In-house delivery and delivery partners are mentioned as possibilities; no selection is recorded.
- **Decision:** Confirm the initial service area and expansion sequence, delivery model, service hours, service-area/address validation, and delivery/fulfilment process.
- **Reasoning:** Product, architecture, business rules, and roadmap identify these operational details as unresolved.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T04/P0-T05; P6-T04; P15-T06. Faridabad-first expansion is proposed, not approved.

### DEC-024 — Food handling and product substitution policies

- **Decision ID:** DEC-024
- **Title:** Food handling and product substitution policies
- **Category:** Operational
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Product freshness and fulfilment may depend on operational policies that are not established in the current documents.
- **Options considered:** Not documented.
- **Decision:** Confirm freshness, storage, shelf-life, packaging, food-safety, product substitution/removal, and unavailable-item handling policies.
- **Reasoning:** These topics are listed as unresolved operational assumptions and launch decisions.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [05_DESIGN_SYSTEM.md](./05_DESIGN_SYSTEM.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T04/P0-T05; P5-T04; P11; P15-T06.

### DEC-025 — Refunds, failed delivery, and customer policies

- **Decision ID:** DEC-025
- **Title:** Refunds, failed delivery, and customer policies
- **Category:** Business
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** The one-time non-cancellation rule and subscription cutoff are confirmed, but related refund and fulfilment remedies are not.
- **Options considered:** Not documented.
- **Decision:** Confirm refund eligibility, timing and destination; failed-payment and failed-delivery handling; replacement or partial-refund rules; customer support/escalation; and required customer policy terms.
- **Reasoning:** The source documents require approved policies before implementing refund, failed-delivery, or related customer behavior.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T05/P0-T06; P8; P9; P13-T06; P15-T06. This does not change the approved rule that one-time orders cannot be cancelled.

### DEC-026 — Authentication and authorization approach

- **Decision ID:** DEC-026
- **Title:** Authentication and authorization approach
- **Category:** Technical
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Customer accounts and an admin portal are required, but the identity and permission approach is undecided.
- **Options considered:** Session cookies versus JWTs and an external versus MealBox-managed identity are raised in the documents; no selection is recorded.
- **Decision:** Confirm authentication provider/mechanism, account registration and recovery, guest checkout, admin roles/permissions, MFA, and account lifecycle requirements.
- **Reasoning:** Architecture, API, business rules, and roadmap explicitly list these as unresolved.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T03; P4-T01 through P4-T05; P13-T01.

### DEC-027 — Detailed REST API contract

- **Decision ID:** DEC-027
- **Title:** Detailed REST API contract
- **Category:** Technical
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** REST is the approved API style, but the detailed contract document labels its endpoints, shapes, status values, and conventions as proposed or unresolved.
- **Options considered:** The API document records proposed conventions and endpoint examples; no complete contract is approved.
- **Decision:** Ratify the resource/endpoint scope, request and response shapes, error/status codes, versioning, pagination, and API lifecycle values before implementation.
- **Reasoning:** The API document explicitly states it is a proposal and that endpoints should not be considered confirmed.
- **Impacted documents or components:** [04_API_CONTRACT.md](./04_API_CONTRACT.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T01; relevant endpoint tasks in P5-P13. DEC-010 approves REST style and server authority only, not these details.

### DEC-028 — Database schema and implementation constraints

- **Decision ID:** DEC-028
- **Title:** Database schema and implementation constraints
- **Category:** Technical
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** The schema document is a proposal; exact entities, fields, constraints, and optional tables are not all approved.
- **Options considered:** Proposed relational structures and safeguards are documented; no complete schema alternative decision is recorded.
- **Decision:** Approve the schema details needed for each implementation phase, including status values, references, constraints, optional audit/provider-event structures, and any unresolved cross-entity rules.
- **Reasoning:** The schema marks its tables and columns proposed unless explicitly confirmed and lists unresolved decisions before migration implementation.
- **Impacted documents or components:** [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T01; P2-T01 through P2-T09. Do not treat the proposed schema as an approved migration specification.

### DEC-029 — Hosting, backups, monitoring, and production operations

- **Decision ID:** DEC-029
- **Title:** Hosting, backups, monitoring, and production operations
- **Category:** Operational
- **Status:** Pending
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Production deployment requires operational choices that have not been selected.
- **Options considered:** Managed or separately maintained database hosting and several deployment arrangements are discussed as proposals; no provider or operating model is chosen.
- **Decision:** Confirm hosting and database providers, domains/TLS, secret and environment management, backup/restore and retention requirements, recovery targets, monitoring/alerting, and production deployment process.
- **Reasoning:** Architecture and roadmap explicitly leave deployment and operational infrastructure unresolved.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md), [10_TESTING_STRATEGY.md](./10_TESTING_STRATEGY.md)
- **Notes / follow-up actions:** P0-T06; P15-T01 through P15-T06. These decisions are production-readiness items, not prerequisites for unrelated local development.
