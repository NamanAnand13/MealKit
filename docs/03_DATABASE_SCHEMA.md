# MealBox Database Schema

## Status and interpretation

This document proposes a relational schema for the MealBox MVP. It distinguishes:

- **Confirmed:** explicitly established in the available project documentation.
- **Proposed:** a recommended database structure or safeguard that still requires approval.
- **Unresolved:** a policy or technical choice that the available documentation does not settle.

The product and business requirements remain in [`00_PRODUCT_OVERVIEW.md`](./00_PRODUCT_OVERVIEW.md), [`01_REQUIREMENTS.md`](./01_REQUIREMENTS.md), and [`06_BUSINESS_RULES.md`](./06_BUSINESS_RULES.md). The architecture context is in [`02_ARCHITECTURE.md`](./02_ARCHITECTURE.md). DEC-028 approves the `customers` and `customer_addresses` definitions below for P2-T01. DEC-031 approves the fresh-cut variant weight representation below for P2-T02. Other schema proposals remain unapproved unless separately confirmed.

V1 implements the approved P2-T01 customer and address tables. V2 implements the P2-T02 catalogue tables and DEC-031 weight representation; it seeds the two category rows but no catalogue products or variants. V5 adds the product-specific variant-label uniqueness constraint and the documented nonredundant MVP access indexes without changing V1-V4.

The approved MVP uses one-time orders paid by COD only. Online payment tables and relationships below are future-scope proposals, not MVP requirements or migration plans. Subscription and wallet tables and relationships are also deferred beyond MVP. Preserve all existing migrations, especially V4: existing fields reserved for future subscription, wallet, and online-payment use remain unchanged and unused by the MVP.

## 1. Database Design Overview

**Confirmed:** PostgreSQL is the system of record, and Flyway will manage future schema migrations. MealBox is planned as a modular monolith, not a distributed set of services. The MVP database supports a web catalogue, customer accounts, carts and checkout, one-time COD orders, and basic administration.

**Proposed:** Use a normalized relational schema with UUID primary keys and explicit foreign keys. Keep catalogue configuration separate from transaction records. For MVP, copy the relevant item, price, preparation, and delivery data onto one-time orders so later catalogue or profile edits do not rewrite history. Subscription-occurrence snapshots, wallet ledgers, and their transaction/locking safeguards are deferred beyond MVP.

The base schema does not define a separate inventory system, discount/coupon engine, delivery-provider integration, or authentication implementation. Requirements mention catalogue availability, pricing, delivery fees, discounts, coupons, payments, and administration, but the rules needed to model some of these are not yet specified. Those gaps are listed in [Unresolved Database Decisions](#12-unresolved-database-decisions).

## 2. Entity Overview

| Entity | Responsibility | Status |
|---|---|---|
| `customers` | Customer account and contact identity | **Implemented in V1**; approved shape by DEC-028 |
| `customer_addresses` | Reusable customer delivery addresses | **Implemented in V1**; approved shape by DEC-028 |
| `product_categories` | Distinguish recipe meal kits and vegetable preparation kits | **Implemented in V2** |
| `products` | Customer-facing catalogue identity and description | **Implemented in V2** |
| `product_variants` | Product-specific purchasable option, current price, and only the applicable quantity/serving/preparation details | **Implemented in V2**; per-product applicability remains unresolved |
| `carts`, `cart_items` | Store an account's selected product variants and quantities before checkout | **Implemented in V3** |
| `orders`, `order_items` | MVP one-time orders, status, totals, and immutable item/delivery snapshots; subscription order generation is deferred | **Implemented in V4** |
| `order_status_history` | Immutable administrative order-status transitions | Required by DEC-016; **not implemented in V1-V5** |
| `subscriptions`, `subscription_items` | Future recurring configuration, selected variants/quantities, schedule, and delivery details | **Deferred beyond MVP**; schema retained as future proposal |
| `subscription_occurrences`, `subscription_occurrence_items` | Future scheduled event snapshots and processing outcomes | **Deferred beyond MVP**; schema retained as future proposal |
| `wallet_accounts` | Future customer wallet balance | **Deferred beyond MVP**; schema retained as future proposal |
| `wallet_ledger_entries` | Future wallet financial operations | **Deferred beyond MVP**; schema retained as future proposal |
| `payments` | Future provider-neutral record of online payment attempts | **Deferred beyond MVP**; no payment-attempt table is planned for MVP |
| `payment_provider_events` | Future optional provider callback-event deduplication | **Deferred beyond MVP**; depends on a later selected provider |
| `admin_users` | Identify administrative accounts and audit actors | Admin portal **Confirmed**; table is **not implemented in V1-V5** |
| `audit_events` | Optionally preserve key administrative and system changes | Conditional; table is **not implemented in V1-V5** |

No separate serving-size lookup table is proposed: where applicable, a product variant and transaction snapshot can store one of the confirmed 1, 2, or 4 person choices. The documentation does not require every product or category to support all choices. No separate subscription-order structure is needed; a subscription occurrence points to the common `orders`/`order_items` structure.

## 3. Table-by-Table Design

### Conventions for the tables

- Every `id` is a UUID primary key; this is approved for P2-T01. **Proposed:** generate UUIDs in the application; no database extension is required.
- `created_at` and `updated_at` use `TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP` where shown. The application updates `updated_at`; a trigger is not assumed.
- `TEXT` status values are intentionally not database enums. The one-time order lifecycle and values in DEC-016 are approved: `PLACED`, `CONFIRMED`, `PREPARING`, `READY_FOR_DISPATCH`, `OUT_FOR_DELIVERY`, `DELIVERED`, `REJECTED`, and `CANCELLED`. Payment and deferred subscription status vocabularies remain unresolved.
- `NUMERIC(12,2)` is approved by DEC-014 for the purchasable product variant base selling-price field; floating-point types must not be used for money. INR is the approved currency. This does not set actual product prices or decide taxes, delivery charges, discounts, coupons, or final payable calculations.
- “Nullable” below means `NULL` is allowed. All other listed columns are `NOT NULL`.

### `customers`

Purpose: customer account and contact identity used to own carts, addresses, and one-time orders. Subscription and wallet use is deferred.

**Approved columns for P2-T01**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `phone` | `TEXT` | NOT NULL | Canonicalized customer phone; unique |
| `display_name` | `TEXT` | NOT NULL | |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

Email, credential hashes, authentication-provider identifiers, OTP/session data, recovery fields, and guest identities are excluded from this migration.

### `customer_addresses`

Purpose: reusable addresses for checkout and customer profile management.

**Approved columns for P2-T01**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | FK to `customers.id`; `ON DELETE RESTRICT` |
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
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

`is_default` and any one-default-per-customer constraint are deferred to P6-T04.

Do not make an address the only delivery record for an order: orders and subscription configurations keep their own snapshots.

### `product_categories`

Purpose: categorize catalogue products. The approved category names are `RECIPE_KIT` and `FRESH_CUT_KIT`; the migration may seed these category rows but must not seed catalogue products. Adding arbitrary category-management features is not implied.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `name` | `TEXT` | NOT NULL | Unique |
| `slug` | `TEXT` | NOT NULL | Unique |
| `description` | `TEXT` | Nullable | |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**Approved P2-T02 constraint:** `name` is one of `RECIPE_KIT` or `FRESH_CUT_KIT`.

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
| `serving_size` | `SMALLINT` | Nullable | Recipe kits only; if set, check in `(1, 2, 4)` |
| `weight_grams` | `INTEGER` | Nullable | Fresh-cut kits only; allowed values are 250, 500, and 1000; recipe-kit variants have `NULL` |
| `preparation_option` | `TEXT` | Nullable | Recipe kits only; approved values are `FULLY_PREPARED` and `READY_TO_COOK` |
| `preparation_details` | `TEXT` | Nullable | Variant-specific detail, if needed |
| `unit_price` | `NUMERIC(12,2)` | NOT NULL | Base selling price in INR, approved by DEC-014; actual price values are not set; must be `>= 0` |
| `is_available` | `BOOLEAN` | NOT NULL | Default `TRUE` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**Approved P2-T02 constraints:** `serving_size`, when present, is in `(1, 2, 4)`; `weight_grams`, when present, is in `(250, 500, 1000)`; `preparation_option`, when present, is `FULLY_PREPARED` or `READY_TO_COOK`; and `unit_price >= 0`. Recipe-kit variants have `weight_grams IS NULL`; fresh-cut variants have `serving_size IS NULL` and `preparation_option IS NULL`.

The unique constraint `(product_id, variant_label)` is implemented in V5. The label supports product-specific options without a generic attribute system. Category-specific dimensions and preparation meanings are approved by DEC-003 and DEC-031; nullable fields reflect category applicability and product-specific offerings. Which specific products or variants offer each supported value remains unresolved. Catalogue availability, inventory behavior, and subscription price-change behavior remain unresolved (DEC-013).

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

Purpose: MVP one-time customer order header. Future subscription-generated orders were allowed in the original shared design, but subscription use is deferred beyond MVP.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | FK to `customers.id` |
| `checkout_idempotency_key` | `TEXT` | Nullable | Unique when present; proposed for one-time checkout retries |
| `order_type` | `TEXT` | NOT NULL | Candidate `one_time` or `subscription`; MVP orders use `one_time` |
| `subscription_occurrence_id` | `UUID` | Nullable | Reserved for future subscription linkage; no occurrence table or FK is required for MVP |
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
| `subtotal` | `NUMERIC(12,2)` | NOT NULL | Product line-total snapshot; sum of `order_items.line_total`; check `>= 0` |
| `tax_breakdown` | `JSONB` | NOT NULL | Snapshot of applicable tax transparency entries by category; approved keys and data shape are implementation details; no configured rates are assumed |
| `tax_amount` | `NUMERIC(12,2)` | NOT NULL | Informational tax amount included within product prices; default `0`; check `>= 0`; not added again to `total_amount` |
| `delivery_fee` | `NUMERIC(12,2)` | NOT NULL | Flat per-order snapshot; initially `0`; check `>= 0` |
| `total_amount` | `NUMERIC(12,2)` | NOT NULL | `subtotal + delivery_fee`; snapshot; check `>= 0` |
| `wallet_contribution` | `NUMERIC(12,2)` | NOT NULL | Reserved funding snapshot; wallet use is deferred; default `0`; check `>= 0` |
| `remaining_amount_due` | `NUMERIC(12,2)` | NOT NULL | Amount remaining after `wallet_contribution`; check `>= 0` |
| `online_amount_paid` | `NUMERIC(12,2)` | NOT NULL | Verified online amount paid for the order; default `0`; check `>= 0` |
| `cod_amount_due` | `NUMERIC(12,2)` | NOT NULL | Remaining amount to collect in cash at delivery; default `0`; check `>= 0` |
| `refund_amount` | `NUMERIC(12,2)` | NOT NULL | Total approved refund amount; default `0`; check `>= 0` |
| `refund_breakdown` | `JSONB` | NOT NULL | Snapshot breakdown of refunds by original payment source; default `[]` |
| `currency` | `CHAR(3)` | NOT NULL | `INR` (approved by DEC-014) |
| `payment_method` | `TEXT` | NOT NULL | MVP value is `cod`; any retained online/wallet/split values are not enabled in MVP |
| `status` | `TEXT` | NOT NULL | Initial one-time status is `PLACED`; lifecycle values are `PLACED`, `CONFIRMED`, `PREPARING`, `READY_FOR_DISPATCH`, `OUT_FOR_DELIVERY`, `DELIVERED`, `REJECTED`, `CANCELLED` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

**P2-T04 database constraints:** unique `checkout_idempotency_key` when present; preserve the existing nullable `subscription_occurrence_id` field without requiring its deferred foreign key; and retain the existing order-type consistency check. Cross-table ownership is application validation. Persisted totals preserve the server-accepted checkout calculation: `subtotal + delivery_fee = total_amount`; tax is informational and is not added to the total. Discounts and coupons are excluded. MVP orders use COD only. Existing wallet/split and online-payment snapshot fields remain unchanged but unused; wallet and online-payment refund workflows are deferred.

### `order_status_history`

Purpose: preserve immutable administrative order status changes.

**Approved columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `order_id` | `UUID` | NOT NULL | FK to `orders.id` |
| `previous_status` | `TEXT` | Nullable | Previous status; nullable only for the initial `PLACED` record |
| `new_status` | `TEXT` | NOT NULL | Approved lifecycle status |
| `changed_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `admin_user_id` | `UUID` | NOT NULL | FK to the approved admin identity used for the change |
| `reason` | `TEXT` | Nullable | Optional cancellation reason; may also hold an operational reason when configured |

Status-history rows are append-only. `REJECTED` is permitted only before `CONFIRMED`; `CANCELLED` is permitted before `DELIVERED`; terminal statuses cannot be reopened or modified.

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
| `product_category_snapshot` | `TEXT` | NOT NULL | Category at order time; snapshot, not a catalogue foreign key |
| `variant_label_snapshot` | `TEXT` | NOT NULL | |
| `included_items_snapshot` | `TEXT` | Nullable | |
| `servings_snapshot` | `SMALLINT` | Nullable | If present, check in `(1, 2, 4)` |
| `preparation_option_snapshot` | `TEXT` | Nullable | Selected option, when applicable |
| `preparation_details_snapshot` | `TEXT` | Nullable | Relevant instructions/details at order time |
| `quantity` | `INTEGER` | NOT NULL | Check `> 0` |
| `unit_price` | `NUMERIC(12,2)` | NOT NULL | Accepted unit price; check `>= 0` |
| `line_total` | `NUMERIC(12,2)` | NOT NULL | Accepted line total; check `>= 0` |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

The product/variant FKs are references for traceability, not the source of historical display data. Product name and category, selected serving size, quantity, unit price, preparation option/details, totals, and delivery address are captured by the order and item snapshot columns.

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
| `currency` | `CHAR(3)` | NOT NULL | `INR` (approved by DEC-014) |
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

Future-scope proposal only: record provider-neutral online payment attempts and outcomes. This table, online payment persistence, and COD collection records are not planned for MVP. Wallet top-ups and subscription debits are also deferred beyond MVP.

**Proposed columns**

| Column | Type | Nullability | Key, default, or notes |
|---|---|---|---|
| `id` | `UUID` | NOT NULL | Primary key |
| `customer_id` | `UUID` | NOT NULL | FK to `customers.id` |
| `purpose` | `TEXT` | NOT NULL | MVP candidates: `one_time_order`, `cod_collection`; `wallet_top_up` is deferred |
| `order_id` | `UUID` | Nullable | FK to `orders.id`; multiple attempts may be associated with an order |
| `wallet_account_id` | `UUID` | Nullable | FK to `wallet_accounts.id`; set for top-up |
| `amount` | `NUMERIC(12,2)` | NOT NULL | Check `>= 0` |
| `currency` | `CHAR(3)` | NOT NULL | `INR` (approved by DEC-014) |
| `status` | `TEXT` | NOT NULL | Candidate values require provider/business approval |
| `provider_name` | `TEXT` | Nullable | Provider-neutral identifier; required only for a provider-managed flow |
| `provider_reference` | `TEXT` | Nullable | Unique with provider name when present |
| `idempotency_key` | `TEXT` | NOT NULL | Unique local operation key |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | Default current timestamp |

Online payment-attempt behavior, provider verification, and related order creation are deferred beyond MVP. COD orders are created without external payment verification; full cash is collected on delivery. Wallet-funded orders and top-ups, and their related ledger operations, are also deferred beyond MVP. Online payment states, failure/expiry/cancellation/retry behavior, and online refund processing remain future work under DEC-017. No payment or provider-event table is planned for MVP.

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

**Confirmed:** MVP one-time orders retain purchased products, quantities, preparation preferences, delivery details, status, and immutable payment totals. The retained `order_type` field can represent future subscription orders, but subscriptions do not create or manage orders in MVP. Customer cancellation is not allowed for one-time orders; admin rejection/cancellation is allowed only under the approved lifecycle rules.

For MVP, use `orders` and `order_items` for one-time orders only. Retain the existing nullable `subscription_occurrence_id` field unchanged, but leave it unused and do not require an occurrence table or relationship. Subscription-generated orders and their integrity checks are deferred beyond MVP; no subscription-specific P2-T08 schema work is required for launch.

One-time orders begin at `PLACED`:

`PLACED → CONFIRMED → PREPARING → READY_FOR_DISPATCH → OUT_FOR_DELIVERY → DELIVERED`

`REJECTED` and `CANCELLED` are terminal. `REJECTED` is allowed only before `CONFIRMED`; admin `CANCELLED` is allowed before `DELIVERED`. Intermediate statuses may be skipped only through valid transition validation. Terminal rows and their snapshots cannot be reopened or modified.

COD orders are created without online verification. Online-paid order creation and provider-pending/verification behavior are deferred beyond MVP and must not add P2-T04 status values or provider fields. Existing online-related V4 snapshot columns remain unchanged and unused by MVP.

At order acceptance, persist:

- Product name and selected serving size, where applicable.
- Preparation option and relevant preparation details, where applicable.
- Quantity, unit price, line total, subtotal, informational tax breakdown, delivery fee, total payable, online amount paid, COD amount due, and refund breakdown. Wallet contribution and balance-due fields already present in the retained schema are unused in MVP.
- Delivery recipient/contact and address fields as a snapshot, optionally retaining a nullable reference to the saved customer address.
- MVP payment method (`COD`) and current order status; online-payment snapshot fields retained in V4 are unused.

Current product or address rows are never used as the sole source for the historical order display. Catalogue price changes, variant edits, customer contact changes, or address removal therefore do not silently rewrite an existing order. The server validates current catalogue price/availability at checkout and stores the accepted values in the same transaction that creates the order.

Product prices are tax-inclusive. Applicable tax is recorded separately and is not added again. Tax rates are configurable independently by category for `RECIPE_KIT` and `FRESH_CUT_KIT`, with no product override; actual GST rates and treatment require validation before launch. Delivery fee is a flat per-order snapshot, initially ₹0. Discounts and coupons are excluded from the MVP.

## 6. Subscription and Occurrence Design — Deferred beyond MVP

The design below is retained for future reference only; none of these tables or behaviors are MVP requirements.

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

## 7. Wallet and Ledger Design — Deferred beyond MVP

The design below is retained for future reference only; wallet balances, top-ups, ledger activity, checkout deductions, refunds, and wallet APIs are not part of MVP.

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

## 8. Online Payment Design — Deferred beyond MVP

The following online-payment designs are future-scope reference only. They are not MVP table or migration requirements. COD is represented by the order's payment method and does not require a separate payment record. Wallet top-ups and subscription wallet debits are also deferred beyond MVP.

Keep the MVP payment paths distinct:

| Flow | Proposed persistence |
|---|---|
| One-time online order | Future phase only: validate checkout and calculate the server-side total; do not create or fulfil the order until server-side verification succeeds. After verification, create the order at `PLACED` and preserve the accepted payable/payment snapshot in one transaction. |
| One-time COD order | MVP: create the order with COD method; full cash is collected on delivery. Do not create a payment-attempt or collection-payment row. |
| Manual wallet top-up | Deferred beyond MVP; retained only as future-scope reference. |
| Subscription wallet debit | Deferred beyond MVP; retained only as future-scope reference. |

For a future online-payment phase, provider references, normalized outcomes, idempotency, and event deduplication require approval. No such table, constraint, or index is part of the MVP schema. Online payment failure, expiry, cancellation, retry, and reconciliation behavior remain future work under DEC-017.

**Future work:** provider selection, exact outcome/status values, payment failure/expiry/cancellation/retry behavior, online refund processing, and customer-visible pending-payment states. COD collection recording is not needed for MVP; full cash is collected on delivery. One-time wallet payment and split-payment behavior are deferred by DEC-035 and DEC-037, not unresolved MVP requirements. Do not store raw card credentials or assume provider-specific data columns.

## 9. Constraints and Indexes

### Required primary, unique, and check constraints

**Approved for P2-T01:** `customers.phone` is unique; `customer_addresses.customer_id` references `customers.id` with `ON DELETE RESTRICT`.

**Proposed for remaining schema:**

- Primary key on every remaining proposed table's `id`.
- Unique category name/slug; one cart per customer. Wallet uniqueness is deferred.
- Unique variant `(product_id, variant_label)`. A `servings` check applies only when the nullable value is set.
- Unique cart line `(cart_id, product_variant_id)` and order `checkout_idempotency_key` when present. Retain existing deferred subscription-order fields without requiring occurrence tables or relationships in MVP.
- Subscription occurrence and wallet-ledger constraints are deferred with those features.
- Online-payment idempotency/provider-reference constraints and optional provider-event uniqueness are future-scope only; they are not MVP schema requirements.
- Checks for non-null servings in `(1, 2, 4)`, positive item quantities, and non-negative MVP order monetary values. Wallet-specific checks are deferred.
- Restrict deletion of customer/product/variant/category records that would compromise linked data. Order snapshots remain intact if an optional catalogue reference is intentionally nulled.
- Use `ON DELETE CASCADE` only for disposable dependent rows, such as cart items when a cart is intentionally removed. Do not cascade delete orders or deferred financial history.

The one-time order status values and transitions are approved by DEC-016 and may be enforced in V5 or later implementation. Payment and deferred subscription status vocabularies remain unresolved; a `payments.purpose` check can enforce same-row `order_id`/`wallet_account_id` nullability once deferred wallet purpose rules are approved. Do not add a one-payment-per-order unique constraint: an order may have retry attempts; each attempt has its own idempotency key.

### Database-enforceable versus application-level rules

Ordinary PostgreSQL constraints can enforce primary/foreign keys, unique keys, individual-row checks (including allowed direction, positive quantity, non-negative amounts, and `order_type`/`subscription_occurrence_id` nullability), and a unique occurrence identity. A trigger or privilege design is needed to enforce append-only ledger behavior against direct SQL updates/deletes; an application convention alone is insufficient for a database-wide guarantee.

Application validation and transactional logic are still required for cross-row or cross-table rules that an ordinary `CHECK` cannot enforce, including:

- The order customer matching the customer who owns the referenced subscription occurrence.
- The address, wallet, and payment belonging to the same customer as the order/payment operation. In particular, a top-up payment, its wallet account, and the resulting ledger entry must match in customer and wallet ownership.
- Whether a product variant belongs to the product referenced by a snapshot, and whether `serving_size`, `weight_grams`, and preparation options match the referenced product's category.
- Whether `line_total = quantity * unit_price`, order totals equal the aggregate of items/fees/discounts, or a cached wallet balance equals the ledger aggregate. A row-local line-total check is possible, but aggregate checks require transactional logic or triggers.
- Permitted order/payment/occurrence state transitions and successful-payment reconciliation.

Use the relevant row locks and one transaction for state transitions and financial aggregates; do not describe these cross-table invariants as ordinary `CHECK` constraints.

### Suggested indexes for MVP access patterns

- `customer_addresses(customer_id)`; consider a partial unique index on `(customer_id) WHERE is_default` only if exactly one default address is approved by P6-T04. No such index is part of P2-T01.
- `products(category_id, is_available)` and `product_variants(product_id, is_available)` for catalogue browsing and variant selection.
- `cart_items(cart_id)` and `orders(customer_id, created_at DESC)` for cart display and customer order history.
- `orders(status, created_at)` for the administrative order queue; the one-time order lifecycle is approved.
- `subscriptions(customer_id, status)` for account views.
- `subscription_occurrences(status, scheduled_for)` for due-work lookup; status vocabulary unresolved.
- `wallet_ledger_entries(wallet_account_id, created_at DESC)` for wallet history.
- Online-payment reconciliation indexes and any provider-event indexes are future-scope only; they are not MVP indexes.
- If `audit_events` is adopted, `(entity_type, entity_id, occurred_at DESC)` for entity audit history.

Primary keys and unique constraints create their own indexes in PostgreSQL; do not add redundant indexes. Add or adjust indexes only after checking actual MVP query plans and volume.

V5 implements the customer-address, catalogue, and order indexes above. It does not create a separate `cart_items(cart_id)` index because the existing unique index on `(cart_id, product_variant_id)` already supports left-prefix cart lookups.

## 10. Transaction and Concurrency Requirements

- **Wallet credit/debit:** lock the wallet row or conditionally decrement only when balance is sufficient. Write the balance and ledger entry in one transaction. Enforce unique financial and idempotency references. Never accept a client-supplied balance as authoritative.
- **Occurrence processing:** generate an occurrence under unique `(subscription_id, scheduled_for)`, then process with a row lock and a transaction. Competing scheduler executions must either process the same locked row once or observe its committed outcome. Do not call external payment/notification services while holding the financial transaction open.
- **Concurrent scheduler execution:** PostgreSQL is the coordination boundary. `FOR UPDATE` and uniqueness constraints are required even if the MVP initially runs one scheduler process. A future multi-instance deployment must preserve these safeguards. Lease duration/recovery semantics are not decided.
- **Future online-payment callbacks/order creation:** callback deduplication and trusted verification are deferred beyond MVP; no callback, payment-attempt, or provider schema is planned for MVP.
- **COD order creation:** validate checkout, calculate the payable amount server-side, and create the COD order at `PLACED`; full cash is collected on delivery and no online verification or payment record is required.
- **Subscription order and debit:** create order, order items, debit ledger row, cached balance update, and the **Proposed** occurrence state `created` in the same PostgreSQL transaction. Insufficient balance records the **Proposed** `skipped_insufficient_balance` outcome but creates neither order nor debit.
- **Auditing:** write audit events in the same transaction as the corresponding administrative state change when audit completeness is required. Avoid including unnecessary sensitive values.

These are compatible with PostgreSQL and the modular-monolith design in `02_ARCHITECTURE.md`; no distributed lock, queue, Redis, or Kafka is proposed.

## 11. Data Types and Naming Conventions

**Proposed conventions:**

- Lowercase `snake_case` for table and column names; plural table names; foreign keys named `<referenced_entity>_id`.
- UUID identifiers, generated in the application unless a later migration standard chooses otherwise.
- `NUMERIC(12,2)` for money, never `FLOAT`, `REAL`, or `DOUBLE PRECISION`. INR is the approved currency; store a currency code with order/payment values.
- `TIMESTAMPTZ` for event instants and audit timestamps. Subscription schedule/time-zone fields are deferred.
- `BOOLEAN` with explicit `NOT NULL` and a default where a meaningful default exists (`is_available`, `is_default`, `is_active`).
- `TEXT` for statuses and option codes until values are approved. Prefer approved stable codes over display labels; do not create PostgreSQL enum types before lifecycle decisions are final.
- `created_at` and `updated_at` audit columns for mutable configuration and operational records. Immutable events such as ledger entries and audit events have `created_at`/`occurred_at`, not an editable `updated_at`.
- Snapshot columns retain accepted transaction facts; do not recompute historical order totals from current catalogue rows.

## 12. Unresolved Database Decisions

The following items need approval before implementation or before the related schema can be finalized:

1. **Deferred beyond MVP:** subscription schedule representation, cadence, recurrence rules, timezone, renewal timing, and occurrence generation.
2. **Statuses and transitions:** payment, webhook-event, and audit action codes; allowed transitions; retry/recovery semantics. The one-time order lifecycle is approved by DEC-016; `order_status_history` migration and implementation remain pending.
3. **Deferred beyond MVP:** wallet legal/provider classification, top-ups, ledger operations, wallet checkout/refunds, expiry, and adjustment authorization.
4. **Refunds and failed outcomes:** online payment refund workflow is deferred beyond MVP. Failed delivery and COD collection outcome remain operational items; wallet-credit refunds and split-payment reversals are also deferred beyond MVP.
5. **Inventory representation:** source of product availability, whether quantities/stock are tracked, reservation timing, and how unavailable items are handled. `is_available` alone is not stock management.
6. **Address and delivery requirements:** phone/address format validation, service-area or postal-code validation, default-address behavior, delivery windows, address-edit behavior, and delivery-fee calculation. The P2-T01 stored fields and nullability are approved by DEC-028.
7. **Product configuration:** which specific products or variants offer each approved category-specific value. Fresh-cut variant weight storage is approved by DEC-031.
8. **Pricing, discounts, and coupons:** actual product prices and price-effective timing; tax/invoice rules; and discount/coupon data model and stacking/eligibility. Subscription pricing is deferred. INR and the variant base-price field are approved by DEC-014.
9. **Future online-payment phase:** provider name, provider IDs/events/signature verification, payment outcomes, failure/expiry/cancellation/retry behavior, online refunds, and reconciliation. No provider, payment-attempt table, callback table, or related migration is planned for MVP.
10. **Authentication and administration:** customer credential/provider identity, admin identity source, roles/permissions, MFA, and account deletion behavior. DEC-026 approves phone OTP authentication; DEC-028 approves storing a canonicalized, required, unique customer phone for P2-T01.
11. **Retention and deletion:** legal/operational retention periods for accounts, addresses, orders, payment metadata, ledger entries, callbacks, and audit history; anonymization/deletion policy. Ledger and financial history must not be rewritten or deleted.
12. **Cart lifecycle and audit scope:** cart persistence/expiry, post-checkout clearing, and multiple-device behavior; whether audit records are required for MVP, which events to retain, and audit retention/redaction rules.
13. **Notification records:** whether notification delivery attempts need a persisted table, which channel/provider is used, and retry/deduplication policy. Notification infrastructure is not introduced by this schema proposal.

This schema proposal contains future and proposed designs; only V1-V5 implementation evidence and approved decisions establish current requirements. Deferred and proposed sections must not be presented as implemented schema.

## 13. Schema Summary

### Implemented in V1-V5

The following application tables exist in the current Flyway migrations:

1. `customers`
2. `customer_addresses`
3. `product_categories`
4. `products`
5. `product_variants`
6. `carts`
7. `cart_items`
8. `orders`
9. `order_items`

V1-V5 do not implement `payments`, `payment_provider_events`, `order_status_history`, `admin_users`, `audit_events`, or any subscription/wallet table. V5 adds the product-variant label uniqueness constraint and the customer-address, catalogue-browsing, and order-history indexes. Migration tests verify schema structure, constraints, delete behavior, and indexes through V5.

### Additional proposed, conditional, or deferred tables

The following tables are not implemented by V1-V5:

1. `payments` - future-scope proposal, deferred beyond MVP
2. `payment_provider_events` - future-scope conditional proposal, deferred beyond MVP
3. `order_status_history` - proposed MVP table required by DEC-016
4. `admin_users` - proposed MVP identity table
5. `audit_events` - conditional proposed table

`subscriptions`, `subscription_items`, `subscription_occurrences`, `subscription_occurrence_items`, `wallet_accounts`, and `wallet_ledger_entries` remain proposed future-scope tables and are deferred beyond MVP.

### Key relationships and integrity safeguards

- Customers own their addresses, one current cart, and one-time orders. Subscription and wallet ownership relationships are deferred.
- Products belong to a category and offer priced, product-specific variants. A variant may carry applicable serving/preparation details; those dimensions are not forced onto every category. Cart and subscription line tables associate selected variants with quantities.
- The order/order-item structure preserves immutable product, preparation, price, and delivery snapshots for MVP one-time orders. Retained subscription fields are unused.
- Occurrence identity and wallet ledger safeguards are deferred beyond MVP.
- Online-payment references, idempotency, and event-level callback records are future-scope only; none are part of the MVP database. Audit records are likewise conditional on approved MVP scope.
- Foreign keys, positive-quantity checks, monetary checks, and transaction boundaries protect core data consistency.

This proposal supports the MVP catalogue, account cart, one-time COD orders, and basic administration with a PostgreSQL-backed modular monolith. Online payment, subscription, and wallet schema designs remain future-scope proposals. Preserve existing migrations and fields; do not implement deferred schema. Approval of remaining unresolved MVP decisions is needed before related migrations.