# MealBox Decision Register

This register summarizes important MealBox decisions and their approval status. It records decisions but does not replace the detailed requirements, business rules, architecture, or API documents.

## Status Conventions

- **Approved** — Explicitly confirmed or identified as an approved baseline; may be treated as an implementation requirement.
- **Pending** — Unresolved; must not be assumed or implemented.
- **Rejected** — Considered and not accepted; must not be implemented.
- **Superseded** — Replaced by a later decision; retained for history.
- **Deferred** — Future-scope only; not an MVP requirement or implementation prerequisite.

Dates are left blank when the source documents do not record them. Proposed technical mechanisms remain pending unless explicitly approved below.

## Current Status Index

- **Approved:** DEC-001, DEC-003, DEC-004, DEC-009, DEC-010, DEC-011, DEC-014, DEC-015, DEC-016, DEC-025, DEC-026, DEC-028, DEC-030, DEC-031, DEC-032, DEC-033, DEC-034, DEC-035, and DEC-037.
- **Pending:** DEC-012, DEC-013, DEC-023, DEC-024, DEC-027, and DEC-029.
- **Deferred beyond MVP:** DEC-005, DEC-006, DEC-007, DEC-008, DEC-017, DEC-018, DEC-019, DEC-020, DEC-021, and DEC-022.
- **Superseded in whole or in part:** DEC-002, DEC-036, and the MVP wallet/subscription/online-payment portions of DEC-004, DEC-015, DEC-025, and DEC-032.
- **Rejected:** None currently recorded.

Status sections are the authority for whether a decision is currently applicable. Historical entries remain below to preserve their original context.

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

## Superseded Decisions

Historical supersession details remain in the entry below.

### DEC-002 — One-time orders and recurring subscriptions

- **Decision ID:** DEC-002
- **Title:** One-time orders and recurring subscriptions
- **Category:** Business
- **Status:** Superseded in the MVP scope
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Define the supported purchasing models.
- **Options considered:** Not documented.
- **Decision:** MealBox supports both one-time orders and recurring subscriptions.
- **Reasoning:** Both models are part of the confirmed MVP scope.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md)
- **Notes / follow-up actions:** Subscription cadence and renewal semantics remain pending (DEC-019).
- **Supersession:** Partially superseded by DEC-034, DEC-036, and DEC-037. DEC-002's historical statement remains a future-scope reference, but the MVP is limited to one-time COD orders. Online payments and recurring subscriptions are deferred beyond MVP.

## Approved Decisions (continued)

### DEC-003 — Serving sizes and preparation options

- **Decision ID:** DEC-003
- **Title:** Serving sizes and preparation options
- **Category:** Product
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** Establish the confirmed product configuration choices without assuming they apply to every product.
- **Options considered:** Not documented.
- **Decision:** Recipe-kit variants use `serving_size` values of 1, 2, or 4 people and may offer `FULLY_PREPARED` or `READY_TO_COOK`. `FULLY_PREPARED` means ingredients are washed, peeled, chopped, and portioned as required; the customer still cooks the meal. `READY_TO_COOK` means ingredients are supplied in the required quantities, and the customer handles necessary preparation before cooking. Fresh-cut kit variants use `weight` values of 250 g, 500 g, or 1 kg and do not have a preparation option. Neither recipe-kit preparation option means cooked or ready-to-eat.
- **Reasoning:** The founder approved the category-specific variant dimensions and preparation meanings.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md)
- **Notes / follow-up actions:** Which specific products or variants offer each supported choice, catalogue availability, inventory behavior, and subscription price-change behavior remain pending (DEC-013).

### DEC-004 — One-time payment methods and non-cancellation

- **Decision ID:** DEC-004
- **Title:** One-time payment methods and non-cancellation
- **Category:** Business
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Define the confirmed payment choices and cancellation rule for one-time orders.
- **Options considered:** Not documented.
- **Decision:** One-time orders support online payment and cash on delivery (COD), cannot be cancelled by customers, and may optionally use the MealBox Wallet. Administrators may cancel an order at an allowed pre-delivery lifecycle stage under DEC-016.
- **Reasoning:** These are explicit one-time order rules in the product and requirements documentation.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md)
- **Notes / follow-up actions:** Wallet/payment combinations, COD operations, lifecycle details, and refunds remain subject to DEC-015, DEC-016, DEC-018, and DEC-025.
- **Supersession:** The wallet portion was superseded for MVP by DEC-035. The online-payment portion is superseded for MVP by DEC-037 and is future scope only. COD remains the sole MVP payment method; customer non-cancellation and approved admin lifecycle rules remain in force.

## Deferred Decisions

### DEC-005 — Subscription wallet and insufficient-balance behavior

- **Decision ID:** DEC-005
- **Title:** Subscription wallet and insufficient-balance behavior
- **Category:** Business
- **Status:** Deferred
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
- **Status:** Deferred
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
- **Status:** Deferred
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
- **Status:** Deferred
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Ensure scheduled subscription processing cannot silently create duplicate orders or wallet deductions.
- **Options considered:** Not documented.
- **Decision:** Each scheduled occurrence must have a durable, deterministic identity. Processing must prevent duplicate orders and deductions; a sufficient-balance order and debit are committed together, while an insufficient-balance skip creates neither.
- **Reasoning:** These are explicit business and data-integrity invariants.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [10_TESTING_STRATEGY.md](./10_TESTING_STRATEGY.md)
- **Notes / follow-up actions:** The exact uniqueness key, statuses, and retry/recovery mechanism are implementation details or unresolved decisions, not approved by this entry (DEC-021, DEC-028).

## Approved Decisions (continued)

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

### DEC-026 — Authentication and authorization approach

- **Decision ID:** DEC-026
- **Title:** Authentication and authorization approach
- **Category:** Technical
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** Customer accounts and an admin portal require approved authentication, recovery, guest-checkout, and admin-role scope before implementation.
- **Options considered:** Not documented.
- **Decision:** Customer authentication uses a phone number and OTP. Guest checkout is not allowed; customers must verify their phone number before ordering. Account recovery uses OTP re-verification of the registered phone number; loss of access to that number requires manual support. The MVP has one admin role, `ADMIN`; there is no public admin signup, and admin identity/access is separate from customer accounts. The MVP has no additional admin role hierarchy or fine-grained permission system.
- **Reasoning:** These customer authentication, recovery, guest-checkout, and admin-scope decisions were explicitly approved by the founder.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** OTP provider selection and session/token strategy (including JWT, if applicable) are deferred to P4-T01. Admin provisioning and detailed admin access implementation are deferred to P4-T04. P0-T03 is complete; no authentication or admin functionality is implemented by this decision.

### DEC-028 — Database schema and implementation constraints

- **Decision ID:** DEC-028
- **Title:** Database schema and implementation constraints
- **Category:** Technical
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** The customer and customer-address schema must be approved before the first business migration; unrelated schema areas remain out of scope.
- **Options considered:** Approve the proposed customer/address tables for P2-T01 with the founder's explicit refinements.
- **Decision:** Approval is limited to P2-T01 and the `customers` and `customer_addresses` tables. `customers` has `id UUID NOT NULL` as primary key, `phone TEXT NOT NULL` containing a canonical phone number and unique, `display_name TEXT NOT NULL`, and `created_at`/`updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP`; omit `email`. `customer_addresses` has the proposed columns and nullability: `id UUID NOT NULL` primary key; `customer_id UUID NOT NULL` referencing `customers.id` with `ON DELETE RESTRICT`; nullable `label TEXT`, `address_line2 TEXT`, `locality TEXT`, and `delivery_instructions TEXT`; required `recipient_name TEXT`, `phone TEXT`, `address_line1 TEXT`, `city TEXT`, `state TEXT`, and `postal_code TEXT`; and `created_at`/`updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP`. Omit `is_default` and any one-default-per-customer constraint until P6-T04. Phone/address format validation, postal/service-area validation, and default-address behavior are outside this migration. All other schema decisions remain subject to approval for their respective implementation phases.
- **Reasoning:** The founder explicitly approved the P2-T01 scope and these customer/address definitions, including the specified exclusions and deferred behavior.
- **Impacted documents or components:** [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** This approval is limited to P2-T01. Obtain the applicable phase-specific approvals before implementing other schema areas.

### DEC-034 — Subscription functionality deferred beyond MVP

- **Decision ID:** DEC-034
- **Title:** Subscription functionality deferred beyond MVP
- **Category:** Product
- **Status:** Approved
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** The existing project baseline described recurring subscriptions as part of the MVP, but the founder approved a one-time-order MVP.
- **Options considered:** Include subscriptions in the MVP or defer them to a later approved phase.
- **Decision:** Subscription creation and management, recurring schedules, automated order generation, occurrence processing, retries, and insufficient-balance handling are entirely outside the MVP. The prior subscription decisions remain future-scope reference and are not MVP requirements.
- **Reasoning:** The founder explicitly approved deferring all subscription functionality so the MVP can focus on one-time ordering.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [05_DESIGN_SYSTEM.md](./05_DESIGN_SYSTEM.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md), [10_TESTING_STRATEGY.md](./10_TESTING_STRATEGY.md)
- **Notes / follow-up actions:** P2-T05 and subscription-specific P2-T08 work, P10, P11, and subscription customer/admin UI and tests are deferred beyond MVP. Existing V4 migration fields remain unchanged.

### DEC-035 — Wallet functionality deferred beyond MVP

- **Decision ID:** DEC-035
- **Title:** Wallet functionality deferred beyond MVP
- **Category:** Product
- **Status:** Approved
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** Wallet rules had been documented for one-time orders and subscriptions, but the founder approved an MVP without wallet functionality.
- **Options considered:** Include wallet functionality in the MVP or defer it in full.
- **Decision:** All wallet functionality is outside the MVP, including customer balances, manual top-ups, wallet ledger and transaction history, wallet checkout payments and deductions, wallet refunds, and related APIs.
- **Reasoning:** The founder explicitly approved excluding wallet functionality from the MVP.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [05_DESIGN_SYSTEM.md](./05_DESIGN_SYSTEM.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md), [10_TESTING_STRATEGY.md](./10_TESTING_STRATEGY.md)
- **Notes / follow-up actions:** P2-T06, P9, wallet-specific P2-T08 work, and wallet customer/admin UI and tests are deferred. This decision supersedes wallet-specific MVP implementation language in earlier decisions, including one-time wallet checkout. DEC-037 subsequently defers online payment from MVP; COD, order lifecycle, and approved COD collection rules remain in force. Wallet-related refund paths remain deferred.

### DEC-036 — MVP payment methods

- **Decision ID:** DEC-036
- **Title:** MVP payment methods
- **Category:** Business
- **Status:** Superseded
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** Clarify which payment methods are available for the one-time-order MVP after wallet functionality is deferred.
- **Options considered:** Not documented.
- **Decision:** MVP supports one-time orders using online payment or cash on delivery (COD) only. No subscription payment or wallet balance/top-up/checkout flow is part of MVP.
- **Reasoning:** This preserves the approved one-time payment choices while excluding wallet functionality and subscriptions from MVP scope.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Supersession:** Superseded for MVP by DEC-037. Its historical approval of online payment is retained, but online payment is future scope; its COD-only, no-subscription, and no-wallet limits are consistent with the newer decision.
- **Notes / follow-up actions:** DEC-004's non-cancellation and DEC-016's COD/order-lifecycle rules remain unchanged. Online payment provider selection, verification, callbacks, payment lifecycle, retries, expiry, reconciliation, and online refunds are deferred beyond MVP under DEC-017.

### DEC-037 — COD-only MVP; online payments deferred

- **Decision ID:** DEC-037
- **Title:** COD-only MVP; online payments deferred
- **Category:** Business
- **Status:** Approved
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** The approved MVP payment scope must be limited to the COD operating model and must not depend on online-payment infrastructure or decisions.
- **Options considered:** Include online payments in MVP or defer them until after MVP launch.
- **Decision:** One-time MVP orders support COD only. Online payments will be introduced in a future phase after MVP launch. Online payment APIs, payment-attempt tables, provider integrations, callbacks, reconciliation, and online refund workflows are not MVP requirements or implementation plans. The existing V1-V4 migrations remain unchanged, and no payment table, placeholder field, or payment infrastructure is to be added for this decision.
- **Reasoning:** The founder approved a COD-only MVP and explicitly deferred online payments to a future phase.
- **Impacted documents or components:** [AGENTS.md](../AGENTS.md), [PROJECT.md](../PROJECT.md), [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [05_DESIGN_SYSTEM.md](./05_DESIGN_SYSTEM.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md), [10_TESTING_STRATEGY.md](./10_TESTING_STRATEGY.md)
- **Notes / follow-up actions:** The COD rules in DEC-016 remain unchanged: COD is available for every one-time order in the serviceable area, with no minimum or maximum amount; full cash is collected on delivery; admin can enable/disable COD; and later setting changes do not affect existing orders. Existing order lifecycle and cancellation rules are unchanged. DEC-017 is deferred for MVP and retains provider selection, verification, callbacks, payment lifecycle, retries, expiry, and reconciliation as future work.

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
- **Context / problem:** Category-specific variant dimensions and preparation meanings are approved, but the initial catalogue and some product and operational rules are not.
- **Options considered:** Not documented.
- **Decision:** Confirm the initial products and variants, which specific products or variants offer each supported value, and catalogue availability and inventory behavior. The fresh-cut weight representation is approved separately by DEC-031.
- **Reasoning:** These details remain unresolved; the approved category dimensions do not determine the initial catalogue, per-product offerings, availability, inventory, or subscription repricing behavior.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T04; P2-T02; P5-T01 through P5-T04. Subscription repricing behavior is deferred with P10/P11 and is not an MVP catalogue decision.

## Approved Decisions (continued)

### DEC-014 — Currency and base product pricing

- **Decision ID:** DEC-014
- **Title:** Currency and base product pricing
- **Category:** Business
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** Establish the currency and base selling-price field for purchasable product variants without setting catalogue prices or deciding final checkout amounts.
- **Options considered:** Not documented.
- **Decision:** The currency is INR (Indian Rupees). Each purchasable product variant has a base selling price stored in a `NUMERIC(12,2)` field. Actual product prices are not set or seeded.
- **Reasoning:** The founder approved INR and the variant-level base price field and precision, while explicitly deferring actual price values and final payable components.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T04 is complete; P2-T02 and P7-T02 apply the approved base-price field. Actual product prices are not set. Taxes, delivery charges, discounts, coupons, and final payable calculations remain pending under DEC-015; catalogue availability, inventory behavior, and subscription price-change behavior remain pending under DEC-013.

### DEC-015 — Complete payable amount and one-time wallet application

- **Decision ID:** DEC-015
- **Title:** Complete payable amount and one-time wallet application
- **Category:** Business
- **Status:** Approved
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** Product prices alone do not define the final checkout payable amount.
- **Options considered:** Not documented.
- **Historical scope note:** The online-payment creation, retry, and payment-source refund clauses below are superseded for MVP by DEC-037 and remain future-scope only. COD checkout calculation remains applicable.
- **Decision:** Failed online payment must not create an order; customers may retry failed online payments from checkout; order creation follows successful server-side payment verification. Product prices are tax-inclusive. Applicable tax is recorded separately and is not added again. Tax rates are configurable independently for `RECIPE_KIT` and `FRESH_CUT_KIT`, with no product-level tax override. Actual GST rates and treatment require validation before launch. Delivery fee is a separate line item, initially ₹0, and is configurable by the admin with changes affecting new orders only. The MVP has no discounts or coupons. The initial payable amount is product subtotal plus delivery fee. Optional one-time wallet use is opt-in at checkout; if selected, the system applies the maximum available wallet balance up to the payable amount with no custom or partial wallet selection. Full wallet payment is supported. The remaining amount may be paid online or COD only when COD is enabled. Wallet deduction occurs only when the order is successfully created. Refunds return to the original payment sources.
- **Reasoning:** The founder approved the server-authoritative payable calculation, tax treatment, delivery-fee behavior, and automatic one-time wallet application while explicitly deferring actual GST rates and treatment pending launch validation.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P7-T02/P7-T03 implement server-side calculation and P8-T01 applies COD checkout. Online-payment implementation is deferred under DEC-037/DEC-017. Actual GST rates and treatment require validation before launch. Wallet legal/top-up policy remains deferred. Discounts and coupons remain excluded from the MVP.
- **Supersession:** Wallet portions are superseded for MVP by DEC-035. Online-payment order creation, retries, and online payment-source refund implementation are superseded for MVP by DEC-037 and are future-scope only. The approved tax-inclusive product pricing, informational tax snapshot, initial ₹0 delivery fee, subtotal-plus-fee payable amount, no-discounts/coupons rules, and COD checkout calculation remain applicable.

### DEC-016 — COD operations and order lifecycle

- **Decision ID:** DEC-016
- **Title:** COD operations and order lifecycle
- **Category:** Operational
- **Status:** Approved
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** COD is a confirmed payment method, but its collection workflow and the detailed order lifecycle are not defined.
- **Options considered:** Not documented.
- **Decision:** COD is available for every one-time order in the serviceable delivery area with no minimum or maximum order amount. Full cash payment is collected on delivery, with no advance deposit. Admin can enable or disable COD through the admin portal, but existing orders are unaffected by later setting changes. The normal order lifecycle is `PLACED → CONFIRMED → PREPARING → READY_FOR_DISPATCH → OUT_FOR_DELIVERY → DELIVERED`. Admin may reject an order only before `CONFIRMED`. Admin may cancel an order at any stage before `DELIVERED`. `DELIVERED`, `REJECTED`, and `CANCELLED` are terminal states; invalid transitions and modifications to terminal orders are prohibited. Admin may skip intermediate statuses only when operationally necessary and subject to transition validation. Admin status changes are recorded in immutable history with previous status, new status, timestamp, and admin identity. Cancellation reason is optional. Customer-initiated cancellation of a one-time order is not allowed.
- **Reasoning:** The founder approved a COD workflow without order-value constraints or advance collection and approved explicit lifecycle, transition, terminal-state, and audit rules.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T05 is complete. P8-T01/P8-T06/P8-T07, P12-T05, P13-T06, and P14-T01 implement and verify this scope. Admin order modification is excluded from the MVP. Subscription order and occurrence lifecycle decisions remain assigned to P10/P11.

## Deferred Decisions (continued)

### DEC-017 — Online payment provider and lifecycle

- **Decision ID:** DEC-017
- **Title:** Online payment provider and lifecycle
- **Category:** Technical
- **Status:** Deferred
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Online order payments and wallet top-ups require a selected provider and approved reconciliation behavior, but online payments are outside the approved MVP under DEC-037.
- **Options considered:** Not documented.
- **Decision:** Defer provider selection and online-payment implementation until a future phase. Before that phase, select the provider and approve its integration, trusted verification/callback method, payment states and lifecycle, retries, expiry, and reconciliation process.
- **Reasoning:** The founder approved a COD-only MVP. Provider and lifecycle specifics remain unresolved future work; provider-neutral examples are not MVP requirements.
- **Impacted documents or components:** [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** Provider selection, trusted verification, callbacks, payment lifecycle/states, retries, expiry, reconciliation, online payment APIs/tables, and online refund workflows are deferred beyond MVP. They do not block P0-T07, COD P8 tasks, COD customer/admin UI, or COD launch verification. Wallet top-ups remain deferred separately under DEC-035.

### DEC-018 — Wallet legal classification and top-up policy

- **Decision ID:** DEC-018
- **Title:** Wallet legal classification and top-up policy
- **Category:** Business
- **Status:** Deferred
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
- **Status:** Deferred
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Recurring subscriptions are deferred beyond the MVP, but their future schedule and lifecycle are not specified.
- **Options considered:** A limited set of predefined schedules is proposed, not approved.
- **Decision:** Confirm supported cadence, recurrence format, renewal timing, and end-date behavior.
- **Reasoning:** These are explicitly unresolved in product, schema, API, business-rule, and roadmap documents.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T06; P10-T01/P10-T02; P11-T01.

### DEC-020 — Schedule timezone and exact cutoff interpretation

- **Decision ID:** DEC-020
- **Title:** Schedule timezone and exact cutoff interpretation
- **Category:** Business
- **Status:** Deferred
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
- **Status:** Deferred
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
- **Status:** Deferred
- **Date proposed:**
- **Date approved or rejected:**
- **Context / problem:** Insufficient subscription wallet balance requires customer notification, but no delivery channel or provider is selected.
- **Options considered:** Not documented.
- **Decision:** Select notification channel/provider and approve which order/subscription updates are sent, with their timing, retries, and deduplication behavior.
- **Reasoning:** Notification infrastructure and delivery behavior are explicitly unresolved.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T06; P11-T06; P12 customer notification journeys; P15-T03 as operationally required.

## Pending Decisions (continued)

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

## Approved Decisions (continued)

### DEC-025 — Refunds, failed delivery, and customer policies

- **Decision ID:** DEC-025
- **Title:** Refunds, failed delivery, and customer policies
- **Category:** Business
- **Status:** Approved
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** The one-time non-cancellation rule and subscription cutoff are confirmed, but related refund and fulfilment remedies are not.
- **Options considered:** Not documented.
- **Decision:** Rejected paid online orders receive a full refund to the original payment method. Admin-cancelled paid orders receive full refunds to their original payment sources. Wallet-funded amounts return to the wallet. Split payments are refunded proportionally to their original sources. COD amounts that have not been collected require no refund. Refund timing and operational processing details remain implementation items; failed-delivery, replacement or partial-refund, customer-support, and customer-policy terms are not approved by this entry.
- **Reasoning:** The founder approved source-preserving refunds for rejection and cancellation outcomes and clarified that uncollected COD has no refund obligation.
- **Impacted documents or components:** [00_PRODUCT_OVERVIEW.md](./00_PRODUCT_OVERVIEW.md), [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [02_ARCHITECTURE.md](./02_ARCHITECTURE.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P0-T05/P0-T06; P8-T06/P8-T07; P9; P13-T06; P15-T06. Online refund processing is future-scope only under DEC-037/DEC-017 and is not an MVP workflow. This does not change the approved rule that customers cannot cancel one-time orders or that admins may cancel before delivery under DEC-016. Failed-delivery and refund timing policies require later operational approval.
- **Supersession:** Wallet-funded, wallet-return, and split-payment refund portions are deferred by DEC-035. The approved online-original-source refund policy remains historical and future-scope only under DEC-037; online refund processing is not an MVP workflow. The uncollected-COD rule remains applicable.

## Pending Decisions (continued)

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

## Approved Decisions (continued)

### DEC-030 — Approved local development toolchain baseline

- **Decision ID:** DEC-030
- **Title:** Approved local development toolchain baseline
- **Category:** Development
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:** 2026-12-30
- **Context / problem:** Select compatible local versions for the planned MealBox stack before scaffolding.
- **Options considered:** Compatible stable versions were identified and documented in `PROJECT.md`.
- **Decision:** Approve Java 21 LTS, Maven 3.9.12, Node.js 24 LTS, PostgreSQL 18, and npm bundled with Node.js.
- **Reasoning:** The founder explicitly approved this compatible local development baseline.
- **Impacted documents or components:** [PROJECT.md](../PROJECT.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P1-T01. Approval covers the local toolchain baseline; it does not mean tools have been installed or configured.

### DEC-031 — Fresh-cut variant weight representation

- **Decision ID:** DEC-031
- **Title:** Fresh-cut variant weight representation
- **Category:** Product
- **Status:** Approved
- **Date proposed:**
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** DEC-003 approves fresh-cut variant weights but did not define their database representation.
- **Options considered:** Not documented.
- **Decision:** Store fresh-cut variant weight in `product_variants.weight_grams` as PostgreSQL `INTEGER`, with supported values 250, 500, and 1000 representing grams. Recipe-kit variants have `weight_grams = NULL`; fresh-cut variants have `serving_size = NULL`. Fresh-cut variants do not have a preparation option. DEC-003's recipe-kit serving-size and preparation decisions and DEC-014's INR and `NUMERIC(12,2)` base-price decision remain unchanged.
- **Reasoning:** The founder approved the stored unit, database type, supported values, and category-specific nullability to resolve the outstanding schema representation without setting catalogue prices or choosing product offerings.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P2-T02 applies this representation. Initial products and per-product variant offerings, catalogue availability, inventory behavior, and subscription price-change behavior remain unresolved under DEC-013.

### DEC-032 — Customer and admin order-management scope

- **Decision ID:** DEC-032
- **Title:** Customer and admin order-management scope
- **Category:** Operational
- **Status:** Approved
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** Define the MVP order-history, status-timeline, reporting, search, refund, snapshot, and notification scope.
- **Options considered:** Not documented.
- **Decision:** Customers can view order history, current status, status timelines, COD method and collection details where available, refund details where applicable, the delivery-address snapshot, and purchased-item snapshots. SMS notifications are excluded from the current MVP and deferred. Admins have a central order-management screen for all customer orders. Admin search supports order ID, customer name, and phone number. Admin filters support order status, order date, delivery date, and payment method. Daily summaries support custom date ranges and show total orders, COD orders, and total payable amount. Reporting separates order value, COD collection, and any applicable refund information. Rejected and cancelled orders remain in total order counts but are excluded from active fulfilment counts. Reporting distinguishes order date from delivery date. CSV export and internal admin notes are excluded from the MVP.
- **Reasoning:** The founder approved a complete customer order-view scope and a central operational admin view while explicitly excluding SMS, CSV export, and internal admin notes.
- **Impacted documents or components:** [01_REQUIREMENTS.md](./01_REQUIREMENTS.md), [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [04_API_CONTRACT.md](./04_API_CONTRACT.md), [06_BUSINESS_RULES.md](./06_BUSINESS_RULES.md), [07_DEVELOPMENT_ROADMAP.md](./07_DEVELOPMENT_ROADMAP.md)
- **Notes / follow-up actions:** P12 and P13 implement customer order views and the central admin order-management screen. P14 verifies the approved journeys and reporting rules. Admin order modification remains excluded. Subscription order views and subscription occurrence lifecycle remain P10/P11 scope.
- **Supersession:** Wallet-funded orders, wallet usage, split-payment, and wallet refund reporting portions are deferred by DEC-035. Online-payment breakdowns, payment reconciliation, and online refund reporting are future-scope only under DEC-037. MVP summaries and reports cover COD orders and collections only.

### DEC-033 — Order-item category snapshot

- **Decision ID:** DEC-033
- **Title:** Order-item category snapshot
- **Category:** Technical
- **Status:** Approved
- **Date proposed:** 2026-12-31
- **Date approved or rejected:** 2026-12-31
- **Context / problem:** The approved order-item snapshot requirements include product category, but the schema's order-item column list did not define a category snapshot.
- **Options considered:** Follow the current order-item columns without a category snapshot, or add a category value directly to the order-item snapshot.
- **Decision:** Add `product_category_snapshot TEXT NOT NULL` to `order_items`. It stores the category at order time and is not a foreign key to mutable catalogue data.
- **Reasoning:** The founder confirmed that purchased-item history must include an immutable category snapshot alongside the product name and variant details.
- **Impacted documents or components:** [03_DATABASE_SCHEMA.md](./03_DATABASE_SCHEMA.md), [backend order migration](../backend/src/main/resources/db/migration/V4__create_orders_and_order_items.sql)
- **Notes / follow-up actions:** P2-T04 persists the field with the other order-item snapshots. No catalogue relationship or lifecycle behavior is added by this decision.
