# MealBox Database Schema

## Status and interpretation

This document proposes a relational schema for the MealBox MVP. It distinguishes:

- **Confirmed:** explicitly established in the available project documentation.
- **Proposed:** a recommended database structure or safeguard that still requires approval.
- **Unresolved:** a policy or technical choice that the available documentation does not settle.

The product and business requirements remain in [`00_PRODUCT_OVERVIEW.md`](./00_PRODUCT_OVERVIEW.md), [`01_REQUIREMENTS.md`](./01_REQUIREMENTS.md), and [`06_BUSINESS_RULES.md`](./06_BUSINESS_RULES.md). The architecture context is in [`02_ARCHITECTURE.md`](./02_ARCHITECTURE.md). In particular, `06_BUSINESS_RULES.md`, `08_TASK_LOG.md`, and `09_DECISIONS.md` were empty when this proposal was prepared. This document does not turn unapproved suggestions into confirmed business rules.

All tables and their columns below are **Proposed** unless a requirement explicitly confirms the stored information or behavior. No migrations or application implementation are included.

## 1. Database Design Overview

**Confirmed:** PostgreSQL is the system of record, and Flyway will manage future schema migrations. MealBox is planned as a modular monolith, not a distributed set of services. The database must support a web catalogue, customer accounts, carts and checkout, one-time orders, subscriptions, wallet activity, payments, and basic administration.

**Proposed:** Use a normalized relational schema with UUID primary keys and explicit foreign keys. Keep catalogue configuration separate from transaction records. Copy the relevant item, price, preparation, and delivery data onto orders and scheduled occurrences so later catalogue or profile edits do not rewrite history. Keep wallet ledger entries append-only and use PostgreSQL transactions and row-level locks for financial and scheduled-order consistency.

The base schema does not define a separate inventory system, discount/coupon engine, delivery-provider integration, or authentication implementation. Requirements mention catalogue availability, pricing, delivery fees, discounts, coupons, payments, and administration, but the rules needed to model some of these are not yet specified. Those gaps are listed in [Unresolved Database Decisions](#12-unresolved-database-decisions).

## 2. Entity Overview

| Entity | Responsibility | Status |
|---|---|---|
| `customers` | Customer account and contact identity | **Confirmed** account-based customer ordering; table shape **Proposed** |
| `customer_addresses` | Reusable customer delivery addresses | Address collection is required; address model **Proposed** |
| `product_categories` | Distinguish recipe meal kits and vegetable preparation kits | Categories **Confirmed**; table **Proposed** |
| `products` | Customer-facing catalogue identity and description | Catalogue **Confirmed**; table **Proposed** |
| `product_variants` | Product-specific purchasable option, current price, and only the applicable quantity/serving/preparation details | Serving-size and preparation choices **Confirmed**; variant structure **Proposed**; per-product applicability **Unresolved** |
| `carts`, `cart_items` | Store an account's selected product variants and quantities before checkout | Cart behavior **Confirmed**; persistence shape **Proposed** |
| `orders`, `order_items` | One-time and subscription-generated orders, status, totals, and immutable item/delivery snapshots | Order requirements **Confirmed**; schema **Proposed** |
| `subscriptions`, `subscription_items` | Customer's recurring configuration, selected variants/quantities, schedule, and delivery details | Subscription behavior **Confirmed**; schema **Proposed** |
| `subscription_occurrences`, `subscription_occurrence_items` | Identify each due subscription event, preserve its configuration, and record its processing outcome | Scheduled orders and skip behavior **Confirmed**; schema **Proposed** |
| `wallet_accounts` | Optional customer wallet account and cached non-negative balance | Optional one-time use / mandatory for subscriptions **Confirmed**; cached balance **Proposed** |
| `wallet_ledger_entries` | Append-only authoritative financial record for wallet credits, debits, refunds, reversals, or approved adjustments | Financial rules in this task **Confirmed**; schema **Proposed** |
| `payments` | Provider-neutral record of online order payments, COD payment collection, and manual top-ups | Payment flows **Confirmed**; schema **Proposed** |
| `payment_provider_events` | Optionally deduplicate provider callback events | Conditional **Proposed** safeguard; depends on selected provider |
| `admin_users` | Identify administrative accounts and, if adopted, audit actors | Admin portal **Confirmed**; table and identity/authentication shape **Proposed** |
| `audit_events` | Optionally preserve key administrative and system changes | Basic audit history is a **Proposed** requirement in `01_REQUIREMENTS.md`; table **Proposed**, scope unresolved |

No separate serving-size lookup table is proposed: where applicable, a product variant and transaction snapshot can store one of the confirmed 1, 2, or 4 person choices. The documentation does not require every product or category to support all choices. No separate subscription-order structure is needed; a subscription occurrence points to the common `orders`/`order_items` structure.

## 3. Table-by-Table Design

### Conventions for the tables

- Every `id` is a UUID primary key. **Proposed:** generate UUIDs in the application; no database extension is required.
- `created_at` and `updated_at` use `TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP` where shown. The application updates `updated_at`; a trigger is not assumed.
- `TEXT` status values are intentionally not database enums. Candidate values are suggestions only and need approval before adding restrictive checks.
- `NUMERIC(12,2)` is **Proposed** for monetary amounts; floating-point types must not be used. `INR` is a **Proposed** currency default based on the launch market, not an approved pricing/tax decision.
- “Nullable” below means `NULL` is allowed. All other listed columns are `NOT NULL`.

### `customers`

Purpose: customer account and contact identity used to own carts, addresses, orders, subscriptions, and optionally a wallet.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `email` | `TEXT` | Nullable | Unique when present; case-normalized comparison policy is unresolved |
| `phone` | `TEXT` | Nullable | Optional contact detail; no uniqueness or verification assumption |
| `display_name` | `TEXT` | NOT NULL | |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

Credential hashes, authentication-provider identifiers, recovery fields, and guest identities are excluded until the authentication approach is approved. A database unique constraint on nullable email permits multiple `NULL` values in PostgreSQL.

### `customer_addresses`

Purpose: reusable addresses for checkout and customer profile management.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | FK to `customers.id` |
| `label` | `TEXT` | Nullable | |
| `recipient_name` | `TEXT` | NOT NULL | |
| `phone` | `TEXT` | NOT NULL | |
| `address_line1` | `TEXT` | NOT NULL | |
| `address_line2` | `TEXT` | Nullable | |
| `locality` | `TEXT` | Nullable | |
| `city` | `TEXT` | NOT NULL | |
| `state` | `TEXT` | NOT NULL | |
| `postal_code` | `TEXT` | NOT NULL | |
| `delivery_instructions` | `TEXT` | Nullable | |
| `is_default` | `BOOLEAN` | NOT NULL | Default `FALSE` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

Do not make an address the only delivery record for an order: orders and subscription configurations keep their own snapshots.

### `product_categories`

Purpose: categorize catalogue products. Seed data is expected for recipe-based meal kits and fresh-cut vegetable preparation kits; adding arbitrary category-management features is not implied.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `name` | `TEXT` | NOT NULL | Unique |
| `slug` | `TEXT` | NOT NULL | Unique |
| `description` | `TEXT` | Nullable | |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

### `products`

Purpose: catalogue identity and product information shared by supported purchase variants.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `category_id` | `UUID` | NOT NULL | FK to `product_categories.id` |
| `name` | `TEXT` | NOT NULL | |
| `description` | `TEXT` | NOT NULL | |
| `included_items` | `TEXT` | Nullable | Appropriate for ingredient/content detail; structured format unresolved |
| `preparation_details` | `TEXT` | Nullable | Customer-facing product preparation information |
| `is_available` | `BOOLEAN` | NOT NULL | Default `TRUE`; does not imply inventory tracking |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**Proposed constraints:** FK deletion should be restricted while products exist. Keep products and variants unavailable rather than deleting anything referenced by transactions.

### `product_variants`

Purpose: represent a product-specific purchasable option and its current unit price. Variants do not imply that every product needs serving-size or preparation dimensions.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `product_id` | `UUID` | NOT NULL | FK to `products.id` |
| `variant_label` | `TEXT` | NOT NULL | Product-specific customer-facing option/quantity label |
| `servings` | `SMALLINT` | Nullable | If set, check in `(1, 2, 4)`; not required for every category or product |
| `preparation_option` | `TEXT` | Nullable | Used only where applicable; stored value/mapping is unresolved |
| `preparation_details` | `TEXT` | Nullable | Variant-specific detail, if needed |
| `unit_price` | `NUMERIC(12,2)` | NOT NULL | Must be `>= 0`; currency convention unresolved |
| `is_available` | `BOOLEAN` | NOT NULL | Default `TRUE` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**Proposed unique constraint:** `(product_id, variant_label)`. The label supports product-specific options without a generic attribute system. The confirmed serving-size choices are available where relevant, but the documentation does not require every product/category to offer all three. Preparation terms are confirmed as “fully prepared” and “ready-to-cook”; the meaning of “fully prepared” must not imply cooked/ready-to-eat unless that meaning is approved. Which product supports which options, and the stored code/label mapping, remain **Unresolved**.

### `carts`

Purpose: persist the current cart for an authenticated customer.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | FK to `customers.id`; unique for one current cart per customer |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

One persistent cart per customer is a **Proposed** simplification. Cart retention and whether completed carts are cleared or reused are unresolved.

### `cart_items`

Purpose: store selected purchasable variants and quantities; checkout must revalidate current price and availability.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `cart_id` | `UUID` | NOT NULL | FK to `carts.id` |
| `product_variant_id` | `UUID` | NOT NULL | FK to `product_variants.id` |
| `quantity` | `INTEGER` | NOT NULL | Check `> 0` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**Proposed unique constraint:** `(cart_id, product_variant_id)`; a repeated add increments quantity rather than creating duplicate lines.

### `orders`

Purpose: common order header for one-time customer orders and subscription-generated orders. A subscription order uses the same item and address snapshot model.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | FK to `customers.id` |
| `checkout_idempotency_key` | `TEXT` | Nullable | Unique when present; proposed for one-time checkout retries |
| `order_type` | `TEXT` | NOT NULL | Candidate `one_time` or `subscription` |
| `subscription_occurrence_id` | `UUID` | Nullable | Unique FK to `subscription_occurrences.id`; required for subscription orders, absent for one-time orders |
| `customer_address_id` | `UUID` | Nullable | FK to `customer_addresses.id`; nullable to preserve order if address is later removed |
| `delivery_recipient_name` | `TEXT` | NOT NULL | Snapshot |
| `delivery_phone` | `TEXT` | NOT NULL | Snapshot |
| `delivery_address_line1` | `TEXT` | NOT NULL | Snapshot |
| `delivery_address_line2` | `TEXT` | Nullable | Snapshot |
| `delivery_locality` | `TEXT` | Nullable | Snapshot |
| `delivery_city` | `TEXT` | NOT NULL | Snapshot |
| `delivery_state` | `TEXT` | NOT NULL | Snapshot |
| `delivery_postal_code` | `TEXT` | NOT NULL | Snapshot |
| `delivery_instructions` | `TEXT` | Nullable | Snapshot |
| `subtotal` | `NUMERIC(12,2)` | NOT NULL | Snapshot; check `>= 0` |
| `discount_total` | `NUMERIC(12,2)` | NOT NULL | Default `0`; check `>= 0`; discount rules unresolved |
| `delivery_fee` | `NUMERIC(12,2)` | NOT NULL | Default `0`; check `>= 0`; fee calculation unresolved |
| `total_amount` | `NUMERIC(12,2)` | NOT NULL | Snapshot; check `>= 0` |
| `currency` | `CHAR(3)` | NOT NULL | Proposed default `INR` |
| `payment_method` | `TEXT` | NOT NULL | Candidate `online`, `cod`, `subscription_wallet`; one-time wallet application is unresolved |
| `status` | `TEXT` | NOT NULL | `pending_payment` is a proposed initial status for online orders; remaining values and transitions require approval |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**Proposed database constraints:** unique `checkout_idempotency_key` when present; unique FK on `subscription_occurrence_id`; and a same-row check that a subscription order has an occurrence while a one-time order does not. These constraints do not verify that the occurrence belongs to the same customer as the order; that cross-table relationship needs application validation (or a deliberately designed composite foreign key). Exact payment combinations, taxes, discount/coupon snapshots, and final status values require approval. Total calculation is server-side; persisted totals preserve what was accepted at checkout.

### `order_items`

Purpose: preserve the historical facts of each purchased line even if catalogue data changes.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `order_id` | `UUID` | NOT NULL | FK to `orders.id` |
| `product_id` | `UUID` | Nullable | FK to `products.id`, `ON DELETE SET NULL`; snapshot remains usable |
| `product_variant_id` | `UUID` | Nullable | FK to `product_variants.id`, `ON DELETE SET NULL`; snapshot remains usable |
| `product_name_snapshot` | `TEXT` | NOT NULL | |
| `variant_label_snapshot` | `TEXT` | NOT NULL | |
| `included_items_snapshot` | `TEXT` | Nullable | |
| `servings_snapshot` | `SMALLINT` | Nullable | If present, check in `(1, 2, 4)` |
| `preparation_option_snapshot` | `TEXT` | Nullable | Selected option, when applicable |
| `preparation_details_snapshot` | `TEXT` | Nullable | Relevant instructions/details at order time |
| `quantity` | `INTEGER` | NOT NULL | Check `> 0` |
| `unit_price` | `NUMERIC(12,2)` | NOT NULL | Accepted unit price; check `>= 0` |
| `line_total` | `NUMERIC(12,2)` | NOT NULL | Accepted line total; check `>= 0` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

The product/variant FKs are references for traceability, not the source of historical display data. Product name, selected serving size, quantity, unit price, preparation option/details, totals, and delivery address are captured by the order and item snapshot columns.

### `subscriptions`

Purpose: store the customer's recurring configuration and current subscription state.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | FK to `customers.id` |
| `customer_address_id` | `UUID` | Nullable | FK to `customer_addresses.id`; optional source address |
| `status` | `TEXT` | NOT NULL | Candidate values require approval |
| `schedule_definition` | `JSONB` | NOT NULL | **Proposed placeholder only**; schema cannot be finalized until cadence and recurrence rules are approved |
| `time_zone` | `TEXT` | NOT NULL | Proposed IANA time-zone identifier; actual schedule/time-zone behavior unresolved |
| `delivery_recipient_name` | `TEXT` | NOT NULL | Configuration snapshot |
| `delivery_phone` | `TEXT` | NOT NULL | Configuration snapshot |
| `delivery_address_line1` | `TEXT` | NOT NULL | Configuration snapshot |
| `delivery_address_line2` | `TEXT` | Nullable | Configuration snapshot |
| `delivery_locality` | `TEXT` | Nullable | Configuration snapshot |
| `delivery_city` | `TEXT` | NOT NULL | Configuration snapshot |
| `delivery_state` | `TEXT` | NOT NULL | Configuration snapshot |
| `delivery_postal_code` | `TEXT` | NOT NULL | Configuration snapshot |
| `delivery_instructions` | `TEXT` | Nullable | Configuration snapshot |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

No renewal, end-date, or cancellation policy is encoded here. Fields for those behaviors must not be added until their meaning is approved.

### `subscription_items`

Purpose: store selected product variants and quantities for the subscription.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `subscription_id` | `UUID` | NOT NULL | FK to `subscriptions.id` |
| `product_variant_id` | `UUID` | NOT NULL | FK to `product_variants.id` |
| `variant_label_snapshot` | `TEXT` | NOT NULL | Selected variant label at subscription configuration time |
| `servings_snapshot` | `SMALLINT` | Nullable | Selected serving size, where applicable; if present, check in `(1, 2, 4)` |
| `preparation_option_snapshot` | `TEXT` | Nullable | Selected preparation option, where applicable |
| `preparation_details_snapshot` | `TEXT` | Nullable | Selected configuration details, where applicable |
| `quantity` | `INTEGER` | NOT NULL | Check `> 0` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**Proposed unique constraint:** `(subscription_id, product_variant_id)`. The nullable configuration snapshots preserve only the selected serving/preparation details that apply to that product; they do not impose these fields on every category. Occurrence generation must copy the subscription's saved item configuration rather than silently adopting later catalogue defaults. Price is snapshotted separately on each occurrence when generated. Whether future occurrences retain the subscription's original price or use the then-current catalogue price requires founder approval.

### `subscription_occurrences`

Purpose: persist one uniquely identifiable scheduled attempt and its processing outcome.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `subscription_id` | `UUID` | NOT NULL | FK to `subscriptions.id` |
| `scheduled_for` | `TIMESTAMPTZ` | NOT NULL | Due instant; recurrence/time-zone conversion rules unresolved |
| `status` | `TEXT` | NOT NULL | **Proposed** values: `pending`, `created`, `skipped_insufficient_balance`, `failed` |
| `outcome_reason` | `TEXT` | Nullable | For a skip or failure; controlled reason values unresolved |
| `processed_at` | `TIMESTAMPTZ` | Nullable | Set when an outcome is recorded |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**Required proposed unique constraint:** `(subscription_id, scheduled_for)`. Together with the primary key, this gives every due occurrence a stable identity and prevents duplicate generation for the same subscription and scheduled instant. A subscription may have many occurrences.

The outcome meanings are all **Proposed**: `pending` means awaiting processing; `created` means the order and wallet debit were committed successfully in the same transaction; `skipped_insufficient_balance` means no order or debit was created; and `failed` means processing failed without a committed order or debit. Retry and recovery behavior for `failed` remains **Unresolved**.

### `subscription_occurrence_items`

Purpose: snapshot the selected products and quantities when an occurrence is generated, including an occurrence later skipped for insufficient funds.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `occurrence_id` | `UUID` | NOT NULL | FK to `subscription_occurrences.id` |
| `product_id` | `UUID` | Nullable | FK to `products.id`, `ON DELETE SET NULL` |
| `product_variant_id` | `UUID` | Nullable | FK to `product_variants.id`, `ON DELETE SET NULL` |
| `product_name_snapshot` | `TEXT` | NOT NULL | |
| `variant_label_snapshot` | `TEXT` | NOT NULL | |
| `included_items_snapshot` | `TEXT` | Nullable | |
| `servings_snapshot` | `SMALLINT` | Nullable | If present, check in `(1, 2, 4)` |
| `preparation_option_snapshot` | `TEXT` | Nullable | When applicable |
| `preparation_details_snapshot` | `TEXT` | Nullable | |
| `quantity` | `INTEGER` | NOT NULL | Check `> 0` |
| `unit_price` | `NUMERIC(12,2)` | NOT NULL | Price applied to this occurrence; check `>= 0` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

Every occurrence preserves the saved subscription item configuration and the price applied when that occurrence is generated; it does not inherit changed catalogue configuration defaults. Whether that price is the subscription's original price or the current catalogue price is **Unresolved**. The subscription itself can subsequently be edited without changing prior occurrence records.

When an occurrence reaches the **Proposed** `created` outcome, item snapshots are also copied into `order_items`. This intentional duplication keeps skipped occurrence details available and makes each order independently readable if subscription or occurrence records change. It costs storage and requires both copies to be written consistently in the same transaction. If the team later chooses a normalized reference from order items to occurrence items, that trade-off should be revisited rather than adding a second snapshot casually.

### `wallet_accounts`

Purpose: one optional wallet per customer with a cached balance for efficient reads. The ledger, not this cache, is the authoritative financial record.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | Unique FK to `customers.id` |
| `balance` | `NUMERIC(12,2)` | NOT NULL | Default `0`; check `>= 0` |
| `currency` | `CHAR(3)` | NOT NULL | Proposed default `INR` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

Wallet accounts are created only as needed. Subscription creation requires a wallet under the confirmed rules; one-time customers need not have one.

### `wallet_ledger_entries`

Purpose: append-only authoritative records of wallet financial operations.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `wallet_account_id` | `UUID` | NOT NULL | FK to `wallet_accounts.id` |
| `entry_type` | `TEXT` | NOT NULL | Proposed reason such as `top_up`, `subscription_debit`, `refund`, `reversal`, or `adjustment`; approved usage rules required |
| `direction` | `TEXT` | NOT NULL | Proposed values `CREDIT` or `DEBIT`; check against these values |
| `amount` | `NUMERIC(12,2)` | NOT NULL | Positive magnitude; check `> 0`; direction determines its effect |
| `balance_after` | `NUMERIC(12,2)` | NOT NULL | Non-negative snapshot after this entry |
| `reference` | `TEXT` | NOT NULL | Globally unique reference for this financial operation |
| `idempotency_key` | `TEXT` | NOT NULL | Unique request/operation key |
| `payment_id` | `UUID` | Nullable | Unique FK to `payments.id`; set for a verified wallet top-up credit, or only where applicable under an approved refund flow |
| `subscription_occurrence_id` | `UUID` | Nullable | Unique FK to `subscription_occurrences.id`; required for a subscription debit |
| `related_entry_id` | `UUID` | Nullable | Self-FK to the original ledger entry; required for a refund/reversal |
| `description` | `TEXT` | Nullable | |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp; immutable |

`direction` determines the sign; `entry_type` describes why the entry exists. The balance from a zero opening balance is `SUM(amount WHERE direction = 'CREDIT') - SUM(amount WHERE direction = 'DEBIT')`. A subscription debit links to exactly one `subscription_occurrence_id` and no `payment_id`. A verified wallet top-up credit links to exactly one `payment_id` and no `subscription_occurrence_id`; verification and ownership matching are transactional application checks. A refund or reversal requires its original ledger entry in `related_entry_id`; a payment reference is included only where applicable under the approved refund flow. A manual adjustment requires a unique approved `reference` and an approved authorization process; no payment or occurrence source link is presumed without approval. No refund or adjustment policy is implied here.

The payment, wallet, and customer ownership relationships must match: a verified top-up payment, its wallet account, and resulting ledger entry must belong to the same customer and wallet; a subscription occurrence's wallet must belong to the customer who owns that subscription. Verify these relationships transactionally in application logic or enforce them with deliberately designed composite constraints; an ordinary row-level `CHECK` cannot validate ownership across tables.

### `payments`

Purpose: record provider-neutral payment attempts and outcomes for online one-time orders, COD collection where tracked, and manually initiated wallet top-ups. A subscription wallet debit is an internal ledger operation, not a recurring external payment.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | FK to `customers.id` |
| `purpose` | `TEXT` | NOT NULL | Candidate `one_time_order`, `cod_collection`, `wallet_top_up`; approval required |
| `order_id` | `UUID` | Nullable | FK to `orders.id`; multiple attempts may be associated with an order |
| `wallet_account_id` | `UUID` | Nullable | FK to `wallet_accounts.id`; set for top-up |
| `amount` | `NUMERIC(12,2)` | NOT NULL | Check `>= 0` |
| `currency` | `CHAR(3)` | NOT NULL | Proposed default `INR` |
| `status` | `TEXT` | NOT NULL | Candidate values require provider/business approval |
| `provider_name` | `TEXT` | Nullable | Provider-neutral identifier; required only for a provider-managed flow |
| `provider_reference` | `TEXT` | Nullable | Unique with provider name when present |
| `idempotency_key` | `TEXT` | NOT NULL | Unique local operation key |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

For one-time online checkout, the proposed lifecycle creates the order first with `pending_payment`, then creates and associates a payment attempt. `order_id` is therefore populated for that attempt. COD uses a separate order path and is not treated as an online payment. Wallet top-ups credit the ledger only after verified provider success. Exact payment states, failure/expiry/cancellation/retry behavior, COD collection recording, and any payment splitting are unresolved.

### `payment_provider_events`

Purpose: optional provider-webhook support. Include this table only if the selected payment integration uses callbacks that need durable event-level deduplication; it is not required for every possible provider flow.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `provider_name` | `TEXT` | NOT NULL | |
| `provider_event_reference` | `TEXT` | NOT NULL | Unique together with `provider_name` |
| `payment_id` | `UUID` | Nullable | FK to `payments.id`; may be unknown until reconciliation |
| `processing_status` | `TEXT` | NOT NULL | Candidate values require approval |
| `received_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `processed_at` | `TIMESTAMPTZ` | Nullable | Optional operational diagnostic |

The provider/event reference and processing state support idempotency; `payment_id` supports reconciliation. `processed_at` is optional diagnostic data. Do not persist raw callback payloads by default; their retention, sensitivity, and provider verification requirements need approval.

### `admin_users`

Purpose: identify administrators who perform auditable actions.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `login_identifier` | `TEXT` | NOT NULL | Unique; exact authentication source unresolved |
| `display_name` | `TEXT` | NOT NULL | |
| `is_active` | `BOOLEAN` | NOT NULL | Default `TRUE` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

This table does not prescribe passwords, roles, identity provider, or MFA.

### `audit_events`

Purpose: record significant administrative and system changes without turning the audit log into a copy of sensitive customer or payment data.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `actor_admin_user_id` | `UUID` | Nullable | FK to `admin_users.id`; null for system actions |
| `actor_type` | `TEXT` | NOT NULL | Candidate `admin`, `system`; approval required |
| `entity_type` | `TEXT` | NOT NULL | Entity/table label |
| `entity_id` | `UUID` | NOT NULL | Polymorphic reference; no FK because multiple entity tables are possible |
| `action` | `TEXT` | NOT NULL | |
| `occurred_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

This optional table is a minimal event record, not a full before/after data-history system. Basic audit history is a proposed requirement, but the schema can omit this table until its scope is approved. If adopted, audit rows should be append-only for application roles; event coverage and retention remain unresolved.

## 4. Entity Relationships

### Relationship summary

- One `customer` has many `customer_addresses`, `orders`, and `subscriptions`; one customer has at most one `cart` and at most one `wallet_account` in this proposal.
- One `product_category` has many `products`; one product has many purchasable `product_variants`.
- One `cart` has many `cart_items`; each cart item selects one variant. This is the cart-to-variant many-to-many association represented by `cart_items`.
- One `order` has many `order_items`. An order item may reference its source product/variant for traceability, while its snapshots remain sufficient for historical display.
- One `subscription` has many `subscription_items` and `subscription_occurrences`. Each occurrence has many occurrence-item snapshots.
- For an occurrence with the **Proposed** `created` outcome, one order and one wallet debit are committed with that outcome; unique occurrence links prevent duplicate order/debit records.
- A customer may have no wallet or one wallet. A wallet has many ledger entries. Each ledger entry has a unique financial reference and idempotency key.
- A payment belongs to one customer and may link to an order or wallet account according to its purpose. A payment may have multiple provider events; each `(provider_name, provider_event_reference)` is unique.
- One administrator may produce many audit events. Audit entity references are polymorphic and deliberately do not create arbitrary cross-table foreign keys.

### Mermaid ER diagram

```mermaid
erDiagram
    CUSTOMERS ||--o{ CUSTOMER_ADDRESSES : has
    CUSTOMERS ||--o| CARTS : owns
    CARTS ||--o{ CART_ITEMS : contains
    PRODUCT_CATEGORIES ||--o{ PRODUCTS : categorizes
    PRODUCTS ||--o{ PRODUCT_VARIANTS : offers
    PRODUCT_VARIANTS ||--o{ CART_ITEMS : selected_in
    CUSTOMERS ||--o{ ORDERS : places
    ORDERS ||--|{ ORDER_ITEMS : contains
    PRODUCTS o|--o{ ORDER_ITEMS : source_of
    PRODUCT_VARIANTS o|--o{ ORDER_ITEMS : source_of
    CUSTOMERS ||--o{ SUBSCRIPTIONS : configures
    SUBSCRIPTIONS ||--|{ SUBSCRIPTION_ITEMS : selects
    PRODUCT_VARIANTS ||--o{ SUBSCRIPTION_ITEMS : selected_in
    SUBSCRIPTIONS ||--o{ SUBSCRIPTION_OCCURRENCES : schedules
    SUBSCRIPTION_OCCURRENCES ||--|{ SUBSCRIPTION_OCCURRENCE_ITEMS : snapshots
    SUBSCRIPTION_OCCURRENCES o|--o| ORDERS : may_create
    CUSTOMERS ||--o| WALLET_ACCOUNTS : has
    WALLET_ACCOUNTS ||--o{ WALLET_LEDGER_ENTRIES : records
    CUSTOMERS ||--o{ PAYMENTS : initiates
    ORDERS o|--o{ PAYMENTS : may_have
    PAYMENTS o|--o{ PAYMENT_PROVIDER_EVENTS : receives
    WALLET_ACCOUNTS o|--o{ PAYMENTS : top_up
    ADMIN_USERS o|--o{ AUDIT_EVENTS : performs
```

The diagram omits address snapshot columns and nullable product references to keep the relationships legible. Optionality and exact foreign-key actions are specified in the table descriptions.

## 5. Order and Order Item Design

**Confirmed:** orders retain purchased products, quantities, preparation preferences, delivery details, and status; one-time and subscription orders both need to be represented. One-time orders cannot be cancelled. See `01_REQUIREMENTS.md` and `00_PRODUCT_OVERVIEW.md` for the business rules.

**Proposed:** use one `orders` table with `order_type` and an optional unique `subscription_occurrence_id`, and one `order_items` table. A same-row check enforces that a subscription order references an occurrence and a one-time order does not. This avoids separate order structures while preventing an occurrence from creating more than one order.

For online payment, a validated checkout submission creates an order in the proposed `pending_payment` state before provider initiation. In this flow, successful checkout means that the order request was accepted and persisted; it does not mean payment has settled. COD follows a distinct path and does not use this pending-online-payment flow.

An order in `pending_payment` must not enter fulfilment. Online-order fulfilment eligibility begins only after trusted payment verification and the corresponding approved order-state transition. The final post-payment status name and transition are **Unresolved**.

At order acceptance, persist:

- Product name and selected serving size, where applicable.
- Preparation option and relevant preparation details, where applicable.
- Quantity, unit price, line total, subtotal, discounts and delivery fee as applicable, and total.
- Delivery recipient/contact and address fields as a snapshot, optionally retaining a nullable reference to the saved customer address.
- Payment method and current order status.

Current product or address rows are never used as the sole source for the historical order display. Catalogue price changes, variant edits, customer contact changes, or address removal therefore do not silently rewrite an existing order. The server validates current catalogue price/availability at checkout and stores the accepted values in the same transaction that creates the order.

Exact status labels, tax calculation, discount/coupon details, delivery-fee calculation, and rules for applying a one-time customer's wallet are **Unresolved**.

## 6. Subscription and Occurrence Design

**Confirmed:** subscriptions retain selected products, quantities, preparation preferences, delivery details, schedule, and status. The wallet is mandatory; the applicable amount is automatically deducted per scheduled order. An insufficient balance causes notification and the scheduled order is skipped. Rescheduling/cancellation cutoff and exact cadence/renewal behavior are described in existing product documentation; do not extend or reinterpret them here.

**Proposed representation:**

1. `subscriptions` stores a customer, current configuration, delivery snapshot, time-zone identifier, and schedule definition.
2. `subscription_items` stores the selected product variants, quantities, and nullable snapshots of applicable serving/preparation selections.
3. Before processing, create a durable `subscription_occurrences` row identified by both UUID and unique `(subscription_id, scheduled_for)`.
4. Copy the product configuration from the saved `subscription_items` snapshots—not changed catalogue defaults—and record the price applied at generation in `subscription_occurrence_items`.
5. Record one outcome using the **Proposed** statuses. `created` means the order and wallet debit are successfully committed together; insufficient balance uses `skipped_insufficient_balance` and creates neither order nor debit.

The proposed `JSONB schedule_definition` is only a placeholder so that this document does not invent a recurrence format. It must be replaced or constrained once cadence, local-time interpretation, daylight-saving behavior, renewal, and end-date behavior are approved. `scheduled_for` is stored as a `TIMESTAMPTZ` instant; the conversion from an approved local schedule and its zone to that instant remains an implementation decision.

The occurrence outcomes `pending`, `created`, `skipped_insufficient_balance`, and `failed` are all **Proposed**, not Confirmed. Their meanings are defined in the `subscription_occurrences` table design. Retry, recovery, and failure classification rules need approval. The occurrence's unique constraint remains required regardless of status vocabulary.

For each generated occurrence, its item rows preserve the price applied at generation. Whether an active subscription retains its original price or uses the current catalogue price for future occurrences is **Unresolved** and requires founder approval.

## 7. Wallet and Ledger Design

### Confirmed rules

- Wallet use is optional for one-time customers and mandatory for subscriptions.
- Customers manually top up wallets.
- Subscription occurrences automatically debit the applicable amount.
- Insufficient balance skips the occurrence and the customer is notified; there is no automatic top-up or alternate payment method for that subscription occurrence.

The following integrity requirements are also specified for this schema task: the append-only ledger is authoritative; a cached balance is optional; balance and ledger updates must be transactionally consistent; balances cannot become negative; financial operations need unique references and idempotency; history cannot be deleted or rewritten; concurrent spending must be prevented. Credit, debit, refund, reversal, and adjustment types may be supported only under approved business rules.

### Proposed database safeguards

- Store the authoritative event in `wallet_ledger_entries`; `wallet_accounts.balance` is a cache only.
- Make `wallet_accounts.balance >= 0` a database check. Every debit transaction locks the account row (`SELECT ... FOR UPDATE`) or uses an equivalent conditional update that succeeds only when the balance covers the debit.
- In the same transaction, update the cached balance and insert its unique ledger entry. A failed insert, duplicate idempotency key, or insufficient balance rolls the entire transaction back.
- Enforce `UNIQUE(reference)` and `UNIQUE(idempotency_key)` on ledger entries. Use a unique payment-to-ledger link for top-up credits and a unique occurrence-to-ledger link for subscription debits. A repeated request or callback cannot apply the same financial operation twice.
- Restrict application database privileges so normal application paths cannot update or delete ledger history. A refund or reversal is a new compensating ledger row, linked to the original entry where applicable.
- Compute signed ledger value as positive `amount` for `CREDIT` and negative `amount` for `DEBIT`; the account balance from inception is the sum of those signed values (with a zero opening balance). Reconciliation compares the cached balance with that signed ledger sum, not with `balance_after` alone.

For each transaction, the cached balance delta is `+amount` for `CREDIT` and `-amount` for `DEBIT`; apply that delta and insert the corresponding ledger row atomically.

### Atomic subscription debit and order

For a due occurrence, a single PostgreSQL transaction should:

1. Lock the occurrence row and wallet account row. Confirm the occurrence has not already reached an outcome and that the subscription remains eligible under approved rules.
2. Recheck the balance while holding the wallet lock.
3. If insufficient, set the occurrence outcome to the approved skipped-insufficient-balance state and record its reason/time. Commit without creating an order or ledger debit. Queue/emit the customer notification only after commit.
4. If sufficient, create the order and its item/address snapshots; insert one debit ledger entry with unique operation and idempotency references; update the cached wallet balance; and set the occurrence status to **Proposed** `created`.
5. Commit all of those writes together. If any step fails, the transaction rolls back, leaving no partial debit, order, or `created` outcome.

A retry must re-read persisted occurrence and ledger state and must not repeat a committed outcome. Notification delivery is outside this financial transaction; notification retry/deduplication behavior is **Unresolved**.

## 8. Payment Design

Keep the four payment paths distinct:

| Flow | Proposed persistence |
|---|---|
| One-time online order | Validate checkout and calculate the server-side total; create an order with proposed `pending_payment` status; create and associate a `payments` attempt with purpose `one_time_order`; then initiate provider payment. Verify through trusted server-side confirmation or a verified webhook. After successful verification, update the payment and order state together in a database transaction. The order must not enter fulfilment while `pending_payment`; fulfilment eligibility begins only after verification and the corresponding approved order-state transition. Final status names/transitions are unresolved. |
| One-time COD order | Create the order with COD method; an optional `payments` row with purpose `cod_collection` may record later collection/outcome if that operational process is approved. COD is not a successful online provider payment. |
| Manual wallet top-up | A `payments` attempt with purpose `wallet_top_up` linked to the customer's wallet. Credit the wallet only after verified provider success, with payment reconciliation and one ledger credit in one database transaction. |
| Subscription wallet debit | Internal wallet ledger debit linked to the unique occurrence. It is not an external payment attempt or recurring provider charge. Commit with occurrence and order as described above. |

Store provider references and normalized outcomes without assuming a provider or provider-specific fields. Enforce uniqueness for `(provider_name, provider_reference)` when both are present and, if the optional event table is used, `(provider_name, provider_event_reference)`. Record local idempotency keys as well. A duplicate confirmation must not duplicate a payment transition, order, or wallet credit. Payment failure, expiry, cancellation, and retry behavior remain **Unresolved**.

**Unresolved:** provider selection, exact outcome/status values, payment failure/expiry/cancellation/retry behavior, how COD collection is recorded, refund rules, one-time wallet payment/splitting, and the final customer-visible states after pending payment. Do not store raw card credentials or assume provider-specific data columns.

## 9. Constraints and Indexes

### Required primary, unique, and check constraints

**Proposed:**

- Primary key on every table's `id`.
- Unique category name/slug; optional customer email when supplied; one cart and one wallet per customer. Do not make customer phone unique until account matching, normalization, and verification rules are approved.
- Unique variant `(product_id, variant_label)`. A `servings` check applies only when the nullable value is set.
- Unique cart line `(cart_id, product_variant_id)` and subscription line `(subscription_id, product_variant_id)`.
- Unique order `subscription_occurrence_id` and `checkout_idempotency_key` when present; pair occurrence linkage with the same-row order-type nullability check.
- Unique occurrence `(subscription_id, scheduled_for)`.
- Unique ledger financial `reference`, `idempotency_key`, and each applicable payment/occurrence source link; check `direction IN ('CREDIT', 'DEBIT')`. Proposed same-row source-link checks should require an occurrence link for a subscription debit, a payment link for a top-up credit, and a related-entry link for refunds/reversals. Payment verification and cross-table ownership matching are not ordinary row-level checks.
- Unique payment `idempotency_key`; unique provider payment reference per provider when present; unique provider event reference per provider if the optional event table is adopted.
- Checks for non-null servings in `(1, 2, 4)`, positive item quantities and ledger magnitudes, and non-negative monetary totals, prices, balances, and balance-after snapshots.
- Restrict deletion of customer/product/variant/category records that would compromise linked data. Order and occurrence snapshots remain intact if an optional catalogue reference is intentionally nulled.
- Use `ON DELETE CASCADE` only for disposable dependent rows, such as cart items when a cart is intentionally removed. Do not cascade delete orders, subscriptions, wallets, or ledger history.

Candidate status values should not be enforced by check constraints until the product owner approves the state names and transitions. A `payments.purpose` check can enforce same-row `order_id`/`wallet_account_id` nullability once the purpose rules are approved. Do not add a one-payment-per-order unique constraint: an order may have retry attempts; each attempt has its own idempotency key.

### Database-enforceable versus application-level rules

Ordinary PostgreSQL constraints can enforce primary/foreign keys, unique keys, individual-row checks (including allowed direction, positive quantity, non-negative amounts, and `order_type`/`subscription_occurrence_id` nullability), and a unique occurrence identity. A trigger or privilege design is needed to enforce append-only ledger behavior against direct SQL updates/deletes; an application convention alone is insufficient for a database-wide guarantee.

Application validation and transactional logic are still required for cross-row or cross-table rules that an ordinary `CHECK` cannot enforce, including:

- The order customer matching the customer who owns the referenced subscription occurrence.
- The address, wallet, and payment belonging to the same customer as the order/payment operation. In particular, a top-up payment, its wallet account, and the resulting ledger entry must match in customer and wallet ownership.
- Whether a product variant belongs to the product referenced by a snapshot, and whether required serving/preparation options apply to that product.
- Whether `line_total = quantity * unit_price`, order totals equal the aggregate of items/fees/discounts, or a cached wallet balance equals the ledger aggregate. A row-local line-total check is possible, but aggregate checks require transactional logic or triggers.
- Permitted order/payment/occurrence state transitions and successful-payment reconciliation.

Use the relevant row locks and one transaction for state transitions and financial aggregates; do not describe these cross-table invariants as ordinary `CHECK` constraints.

### Suggested indexes for MVP access patterns

- `customer_addresses(customer_id)`; consider a partial unique index on `(customer_id) WHERE is_default` only if exactly one default address is approved.
- `products(category_id, is_available)` and `product_variants(product_id, is_available)` for catalogue browsing and variant selection.
- `cart_items(cart_id)` and `orders(customer_id, created_at DESC)` for cart display and customer order history.
- `orders(status, created_at)` for the administrative order queue; status values remain unapproved.
- `subscriptions(customer_id, status)` for account views.
- `subscription_occurrences(status, scheduled_for)` for due-work lookup; status vocabulary unresolved.
- `wallet_ledger_entries(wallet_account_id, created_at DESC)` for wallet history.
- `payments(customer_id, created_at DESC)` and `payments(status, created_at)` for payment reconciliation/administration.
- If `payment_provider_events` is adopted, `(processing_status, received_at)` for unprocessed callback reconciliation.
- If `audit_events` is adopted, `(entity_type, entity_id, occurred_at DESC)` for entity audit history.

Primary keys and unique constraints create their own indexes in PostgreSQL; do not add redundant indexes. Add or adjust indexes only after checking actual MVP query plans and volume.

## 10. Transaction and Concurrency Requirements

- **Wallet credit/debit:** lock the wallet row or conditionally decrement only when balance is sufficient. Write the balance and ledger entry in one transaction. Enforce unique financial and idempotency references. Never accept a client-supplied balance as authoritative.
- **Occurrence processing:** generate an occurrence under unique `(subscription_id, scheduled_for)`, then process with a row lock and a transaction. Competing scheduler executions must either process the same locked row once or observe its committed outcome. Do not call external payment/notification services while holding the financial transaction open.
- **Concurrent scheduler execution:** PostgreSQL is the coordination boundary. `FOR UPDATE` and uniqueness constraints are required even if the MVP initially runs one scheduler process. A future multi-instance deployment must preserve these safeguards. Lease duration/recovery semantics are not decided.
- **Duplicate payment callbacks:** if the selected provider uses webhooks, persist/claim each event using its unique provider/event reference, then reconcile payment and any order or wallet ledger effect transactionally. A duplicate event is recognized as already handled, not applied again. If no webhook is used, rely on trusted server-side confirmation and the payment/order idempotency keys instead. The provider-event table is conditional, not a universal requirement.
- **One-time online order creation:** validate the cart and recalculate totals server-side. In one transaction, insert the order with `pending_payment`, its item/address snapshots, and an associated pending payment attempt using unique idempotency keys. Initiate provider payment after persistence. After trusted server confirmation or a verified webhook, lock/recheck the order and update payment and order state in one transaction. An order in `pending_payment` is ineligible for fulfilment; eligibility starts only after verification and the corresponding approved order-state transition. Failure, expiry, cancellation, retry behavior, and final status names/transitions remain unresolved.
- **COD order creation:** validate checkout and create the COD order through its separate path; do not treat it as an online payment or wait for online provider verification.
- **Subscription order and debit:** create order, order items, debit ledger row, cached balance update, and the **Proposed** occurrence state `created` in the same PostgreSQL transaction. Insufficient balance records the **Proposed** `skipped_insufficient_balance` outcome but creates neither order nor debit.
- **Auditing:** write audit events in the same transaction as the corresponding administrative state change when audit completeness is required. Avoid including unnecessary sensitive values.

These are compatible with PostgreSQL and the modular-monolith design in `02_ARCHITECTURE.md`; no distributed lock, queue, Redis, or Kafka is proposed.

## 11. Data Types and Naming Conventions

**Proposed conventions:**

- Lowercase `snake_case` for table and column names; plural table names; foreign keys named `<referenced_entity>_id`.
- UUID identifiers, generated in the application unless a later migration standard chooses otherwise.
- `NUMERIC(12,2)` for money, never `FLOAT`, `REAL`, or `DOUBLE PRECISION`. Store a currency code with order/payment/wallet values if multi-currency is ever approved; current `INR` is a proposal.
- `TIMESTAMPTZ` for event instants and audit timestamps. Store schedule time-zone identifiers separately; recurrence/time-zone interpretation remains unresolved. Use UTC at application/database boundaries while preserving the configured zone where local scheduling matters.
- `BOOLEAN` with explicit `NOT NULL` and a default where a meaningful default exists (`is_available`, `is_default`, `is_active`).
- `TEXT` for statuses and option codes until values are approved. Prefer approved stable codes over display labels; do not create PostgreSQL enum types before lifecycle decisions are final.
- `created_at` and `updated_at` audit columns for mutable configuration and operational records. Immutable events such as ledger entries and audit events have `created_at`/`occurred_at`, not an editable `updated_at`.
- Snapshot columns retain accepted transaction facts; do not recompute historical order totals from current catalogue rows.

## 12. Unresolved Database Decisions

The following items need approval before implementation or before the related schema can be finalized:

1. **Subscription schedule representation:** cadence options, recurrence rules, delivery local time, time zone, daylight-saving handling, renewal timing, end date/renewal behavior, and occurrence generation horizon.
2. **Statuses and transitions:** final order, subscription, occurrence, payment, webhook-event, and audit action codes; allowed transitions; retry/recovery semantics.
3. **Wallet policy:** legal/payment-provider classification; one-time wallet application or split payments; refund and reversal eligibility; wallet expiry; adjustment authorization; approved source references. The ledger direction records the actual wallet movement; refund/reversal direction follows the money movement and the reversal target.
4. **Refunds and failed outcomes:** online payment refund policy, wallet-credit vs external refund behavior, failed delivery/payment handling, and idempotent refund/reversal workflow.
5. **Inventory representation:** source of product availability, whether quantities/stock are tracked, reservation timing, and how unavailable subscription items are handled. `is_available` alone is not stock management.
6. **Address and delivery requirements:** mandatory address fields, phone/address validation, service-area or postal-code model, delivery windows/instructions, address-edit behavior, and delivery-fee calculation.
7. **Product configuration:** which categories/products use serving sizes or preparation options; customer-facing quantity labels; exact meaning and stored representation of “fully prepared” so it cannot be confused with cooked/ready-to-eat food.
8. **Pricing, discounts, and coupons:** tax/invoice rules, discount/coupon data model and stacking/eligibility, whether active subscriptions keep their original price or use current catalogue prices for future occurrences, currency confirmation, and price-effective timing.
9. **Payment provider and integration:** provider name, provider IDs/events/signature verification, final payment outcomes, failure/expiry/cancellation/retry behavior, COD collection tracking, and operational reconciliation. Whether a separate provider-event table is needed depends on the selected callback integration.
10. **Authentication and administration:** customer credential/provider identity, admin identity source, roles/permissions, MFA, and account deletion behavior. Customer phone uniqueness, normalization, and verification must be decided before adding a phone unique constraint.
11. **Retention and deletion:** legal/operational retention periods for accounts, addresses, orders, payment metadata, ledger entries, callbacks, and audit history; anonymization/deletion policy. Ledger and financial history must not be rewritten or deleted.
12. **Cart lifecycle and audit scope:** cart persistence/expiry, post-checkout clearing, and multiple-device behavior; whether audit records are required for MVP, which events to retain, and audit retention/redaction rules.
13. **Notification records:** whether notification delivery attempts need a persisted table, which channel/provider is used, and retry/deduplication policy. Notification infrastructure is not introduced by this schema proposal.

When this schema proposal was prepared, `06_BUSINESS_RULES.md`, `08_TASK_LOG.md`, and `09_DECISIONS.md` were incomplete; details not yet established in those sources were provisional and required later validation.

## 13. Schema Summary

### Proposed table list

The base proposal has 17 tables. `payment_provider_events` and `audit_events` are conditional tables and can be omitted from an MVP migration if the selected payment integration and approved audit scope do not require them.

1. `customers`
2. `customer_addresses`
3. `product_categories`
4. `products`
5. `product_variants`
6. `carts`
7. `cart_items`
8. `orders`
9. `order_items`
10. `subscriptions`
11. `subscription_items`
12. `subscription_occurrences`
13. `subscription_occurrence_items`
14. `wallet_accounts`
15. `wallet_ledger_entries`
16. `payments`
17. `payment_provider_events` (conditional)
18. `admin_users`
19. `audit_events` (conditional)

### Key relationships and integrity safeguards

- Customers own their addresses, one current cart, orders, subscriptions, and optionally one wallet.
- Products belong to a category and offer priced, product-specific variants. A variant may carry applicable serving/preparation details; those dimensions are not forced onto every category. Cart and subscription line tables associate selected variants with quantities.
- One shared order/order-item structure supports both one-time purchases and subscription occurrences while preserving immutable product, preparation, price, and delivery snapshots.
- A unique `(subscription_id, scheduled_for)` identifies each occurrence; unique order linkage prevents duplicate generated orders. The **Proposed** `created` outcome means the occurrence's order and wallet debit were committed together.
- The wallet ledger is append-only and authoritative; unique references and idempotency keys prevent duplicate financial operations. A non-negative cached balance and row locking prevent overspending.
- Provider-neutral payment references support distinct payment paths and idempotency; event-level callback records are conditional on the selected provider. Audit records are likewise conditional on approved MVP scope.
- Foreign keys, positive-quantity checks, monetary checks, and transaction boundaries protect core data consistency.

This proposal supports the documented MVP catalogue, account cart, one-time orders, recurring subscriptions, wallet, payment, and basic administrative needs with a PostgreSQL-backed modular monolith. It does not prescribe unapproved subscription, payment, inventory, delivery, refund, or retention policies. Approval of the unresolved decisions is needed before implementing migrations.