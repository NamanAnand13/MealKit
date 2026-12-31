# MealBox Business Rules

## Status and interpretation

This is the central reference for MealBox business logic and operational rules.

- **Confirmed:** Established by `PROJECT.md`, existing requirements, or a founder decision.
- **Proposed:** A recommended approach that still requires founder or product approval.
- **Unresolved:** A decision existing project documents do not settle.
- **Conditional:** Applies only if a feature or integration is adopted.

Proposed, unresolved, and conditional statements must not be presented as current behaviour.

The approved MVP supports one-time orders paid by COD only. Online payments will be introduced in a future phase after MVP launch. Subscription functionality and every wallet feature are deferred beyond MVP. Retained online-payment, subscription, and wallet rules describe previously approved future-scope behavior only; they are not MVP requirements.

## 1. Product catalogue and variants

### Confirmed

- MealBox sells complete recipe-based meal kits and fresh-cut vegetable preparation kits. See `PROJECT.md` and `00_PRODUCT_OVERVIEW.md`.
- The initial market is Delhi NCR.
- Customers must create an account to manage orders.
- Recipe-based meal kits must present the recipe or meal, included items, and customer preparation information.
- Vegetable preparation kits must identify the included vegetables or mix and any preparation performed.
- A catalogue item must present customer-facing quantity or serving information.
- Recipe-kit variants use `serving_size` values of 1, 2, or 4 people; fresh-cut kit variants use `weight_grams` values of 250, 500, or 1000, representing 250 g, 500 g, or 1 kg (DEC-031).
- Preparation options apply only to recipe kits; fresh-cut kits do not have a preparation option.
- Catalogue or operations configuration may limit which serving size or preparation option is available for a product.
- Unsupported or unavailable products cannot be added to a cart or submitted at checkout.

### Proposed

- Represent catalogue choices as product variants with product-specific labels, prices, availability, and applicable dimensions.
- Keep the initial catalogue intentionally small and approved.
- Keep unavailable variants non-purchasable.

### Unresolved

- The exact initial catalogue and product combinations.
- Whether product quantities or stock are tracked beyond a simple availability flag.
- Which specific products or variants offer each supported value.
- Customer-facing labels or presentation for the approved variant dimensions.

References: `01_REQUIREMENTS.md` section 3; `03_DATABASE_SCHEMA.md` sections 3 and 12.

## 2. Serving sizes and preparation options

### Confirmed

- Recipe-kit variants use serving sizes of **1, 2, and 4 people**; fresh-cut kit variants store weights in `weight_grams` as **250, 500, and 1000** (representing **250 g, 500 g, and 1 kg**) (DEC-003 and DEC-031).
- Recipe kits may offer **`FULLY_PREPARED`** or **`READY_TO_COOK`**; fresh-cut kits have no preparation option.
- Recipe-kit variants have `weight_grams = NULL`; fresh-cut variants have `serving_size = NULL`.
- **Fully prepared** means ingredients are washed, peeled, chopped, and portioned as required; the customer still cooks the meal.
- **Ready-to-cook** means ingredients are supplied in the required quantities, but the customer handles necessary preparation before cooking.
- Neither preparation option means cooked or ready-to-eat.
- These choices apply only where an approved product variant supports them; they are not global defaults.
- The selected serving size and preparation option must be visible in the cart, checkout summary, and order record.
- Product preparation information must be accurate and understandable.

### Proposed

- Hide or disable unsupported serving-size and preparation choices.
- Show no preparation selector when no preparation option applies.
- Preserve the exact selected configuration through cart, checkout, and order records. Subscription and occurrence snapshots are deferred.

### Unresolved

- Which specific products or variants offer each supported value.

References: `00_PRODUCT_OVERVIEW.md` section 3; `01_REQUIREMENTS.md` section 4; `05_DESIGN_SYSTEM.md` section 7.

## 3. Pricing and product availability

### Confirmed

- Product prices, delivery fees, discounts, and coupons are configured and managed through the admin portal.
- Currency is INR. Each purchasable product variant has a base selling price; the field is `NUMERIC(12,2)` (DEC-014).
- Actual product price values are not set. DEC-015 sets product prices as tax-inclusive, the initial delivery fee to ₹0, and excludes discounts/coupons; actual GST rates require launch validation.
- The server must be authoritative for prices, totals, availability, and permitted actions.
- Customers must not submit arbitrary prices or totals as authoritative checkout values.
- Administrators can update catalogue availability.
- Unavailable products cannot be purchased.

### Proposed

- Recalculate and validate cart totals and availability server-side.
- Store the accepted product price, delivery fee, discount, subtotal, and total in the same transaction that creates an order.
- Keep historical order values as immutable snapshots.
- Use a simple availability flag until a real inventory system is approved.

### Unresolved

- Tax and invoicing rules; DEC-015 establishes tax-inclusive pricing and separately recorded informational tax, but actual GST rates require launch validation.
- Exact product-price values and final payable calculation.
- Delivery-fee calculation and service-area applicability.
- Discount/coupon data, eligibility, stacking, and expiry.
- Inventory source, reservation timing, substitutions, and stock quantities.
- Whether a future active subscription uses its original price or the later catalogue price.
- Service hours and exact launch delivery coverage.

References: `00_PRODUCT_OVERVIEW.md` sections 2 and 9; `01_REQUIREMENTS.md` sections 5 and 8; `03_DATABASE_SCHEMA.md` section 12.

## 4. Cart and checkout

### Confirmed

- An authenticated customer can add and remove products.
- A customer can change product quantities.
- The cart must show selected products, quantities, applicable preparation preferences, and the calculated order total.
- Checkout must collect the customer and delivery information required to fulfil the order.
- Checkout must present the order summary before final submission.
- A successful checkout submission is a validated and accepted checkout request; it creates the applicable order record for the selected flow.
- MVP checkout creates one COD order; there is no online-payment checkout flow in MVP.
- Full cash is collected on delivery. Creating a COD order does not create a payment-attempt or collection-payment record.
- Cart lines, addresses, quantities, and totals used for checkout must come from server-validated data.
- Invalid or duplicate-sensitive checkout submissions must not create duplicate records.

### Proposed

- Use one persistent cart per customer.
- Allow cart edits until checkout is submitted.
- Use a customer name, phone number, delivery address, and approved delivery details at checkout.
- Send a confirmation after successful submission if notifications are approved.
- Repeat identical submissions with the same idempotency key should return the original result.
- Reusing an idempotency key with a different payload must be rejected.

### Unresolved

- Guest checkout is excluded.
- Post-checkout cart clearing, cart expiry, and multi-device behavior.
- Mandatory address fields and address validation.
- Customer name and phone requirements.
- Final confirmation notification channels and timing.

References: `01_REQUIREMENTS.md` section 5; `04_API_CONTRACT.md` sections 8 and 15.

## 5. One-time orders

### Confirmed

- A one-time order is a single-purchase order.
- MVP one-time orders use **COD only**. Online payments are deferred until after MVP launch.
- The order must retain purchased products, quantities, preparation preferences, delivery details, and status.
- The one-time lifecycle is `PLACED → CONFIRMED → PREPARING → READY_FOR_DISPATCH → OUT_FOR_DELIVERY → DELIVERED`.
- `DELIVERED`, `REJECTED`, and `CANCELLED` are terminal states.
- A successful checkout submission creates exactly one order record containing the submitted products and details.
- COD is available for every one-time order in the serviceable area, with no minimum or maximum order amount.
- Full cash is collected on delivery; no advance deposit is required.
- Admin can enable or disable COD. A setting change affects new orders only; existing orders are unaffected.
- Customer-initiated cancellation of a one-time order is not permitted.
- Admin may reject an order only before `CONFIRMED`.
- Admin may cancel an order at any stage before `DELIVERED`.
- Admin may skip intermediate statuses only when transition validation permits it.
- Status history is immutable and records previous status, new status, timestamp, admin identity, and optional reason.
- Customers can view their submitted orders and current status.
- Administrators can view orders and update order status manually.

### Proposed

- Preserve immutable one-time order product, variant, preparation, price, address, and delivery snapshots.
- COD availability and collection follow DEC-016; no online payment verification is part of MVP.

### Unresolved

- Online provider-pending and verification mechanics are deferred beyond MVP under DEC-017.
- Wallet checkout fields and wallet-funded order behavior are deferred beyond MVP.
- Online refund processing is deferred beyond MVP. Failed-delivery policy remains unresolved; COD availability, collection amount/timing, and cancellation lifecycle are approved in DEC-016.
- Exact delivery timing and fulfilment process.

References: `00_PRODUCT_OVERVIEW.md` section 6; `01_REQUIREMENTS.md` section 6; `04_API_CONTRACT.md` section 9.

## 6. Subscription plans and scheduling — Deferred beyond MVP

The following previously approved rules are retained for future reference and do not define current MVP behavior.

### Approved future-scope rules

- A customer can select a recurring subscription for a supported product or product combination.
- A subscription retains selected products, quantities, preparation preferences, delivery details, schedule, and status.
- Prepaid MealBox Wallet use is **mandatory** for subscriptions.
- Customers can manually top up their MealBox Wallet.
- Customers can reschedule or cancel an active subscription until **12 AM before the scheduled order**.
- The subscription processing cutoff is **12 AM**.
- A later approved subscription release may generate scheduled orders according to its approved rules.
- Subscription changes and processing must not silently create duplicate orders.

### Proposed

- Support only an initially approved, limited set of predefined schedules.
- Administrators may manage subscriptions manually when necessary.
- Preserve subscription item and delivery snapshots against later catalogue or profile changes.

### Unresolved

- Exact subscription cadence and recurrence format.
- Renewal timing and end-date behavior.
- Local scheduling, timezone, and daylight-saving rules.
- The exact timezone for interpreting 12 AM and the precise boundary semantics (for example, whether the cutoff means exactly before or as of 12 AM) are unresolved.
- Occurrence-generation horizon and renewal deadline.
- Whether an active subscription keeps its original price or uses a later catalogue price.
- Final subscription statuses and administrative status transitions.

References: `00_PRODUCT_OVERVIEW.md` section 6; `01_REQUIREMENTS.md` section 7; `04_API_CONTRACT.md` section 10.

## 7. Subscription occurrences and processing — Deferred beyond MVP

The following previously approved rules are retained for future reference and do not define current MVP behavior.

### Approved future-scope rules

- Each scheduled occurrence must have a durable, deterministic identity.
- A scheduled occurrence automatically deducts the applicable amount from the MealBox Wallet.
- Insufficient wallet balance must cause the customer to be notified and the scheduled order to be skipped.
- A skip creates no order and no wallet debit.
- A skipped occurrence is not automatically restored or reprocessed by a later wallet top-up.
- A sufficient-balance occurrence deducts the wallet and commits the successful scheduled order in one database transaction.
- Processing must prevent duplicate orders and duplicate wallet deductions.

### Proposed

- Use a unique identity based on subscription and scheduled instant.
- Lock or claim the occurrence before processing.
- Lock the wallet account and recheck balance sufficiency.
- Record insufficient-balance outcome with no order or debit.
- Retry only genuinely uncommitted work; persisted state must prevent repetition of a committed debit or order.
- Emit a skipped-occurrence notification after the database state is committed if notification infrastructure is available.

### Unresolved

- Occurrence status names and failed/retry classification.
- Notification channel, timing, delivery retry, and deduplication.
- Scheduler recovery and lease behavior.
- Whether occurrence prices are fixed or follow the catalogue.
- Unavailable or substituted occurrence items.

References: `01_REQUIREMENTS.md` section 7 and AC-018; `03_DATABASE_SCHEMA.md` sections 6 and 10; `05_DESIGN_SYSTEM.md` section 9.

## 8. Wallet accounts and transactions — Deferred beyond MVP

All wallet balances, top-ups, ledger/history, checkout use/deductions, refunds, and wallet APIs are excluded from MVP. The following previously approved rules are future-scope reference only.

### Approved future-scope rules

- Wallet use is optional for one-time orders and mandatory for subscriptions.
- Customers manually top up their wallet.
- Wallet top-ups are credited only after verified payment confirmation.
- The wallet ledger is authoritative.
- A cached wallet balance is for reads only.
- Wallet balances must never become negative.
- Cached balance updates and ledger entries must be transactionally consistent.
- Wallet ledger history cannot be deleted or rewritten.
- Financial operations require unique references and idempotency protections.

### Proposed

- Maintain one optional wallet account per customer and an append-only wallet ledger.
- Update the cached balance and add the corresponding ledger entry in the same transaction.
- Lock the wallet account or perform an equivalent conditional update before a debit.
- Add a unique reference and idempotency key to every ledger entry.
- Use ledger direction and signed movement to reconcile the authoritative balance.
- Record refunds or reversals as new compensating ledger entries linked to the original operation.
- Do not apply a repeat request or duplicate callback more than once.

### Unresolved

- Wallet legal/payment-provider classification.
- Wallet expiry.
- Approved refund or reversal eligibility.
- Manual adjustment authorization.
- One-time wallet split-payment combinations.
- Top-up amount limits.
- Ledger reason codes beyond approved operations.

References: `02_ARCHITECTURE.md` section 9; `03_DATABASE_SCHEMA.md` section 7; `04_API_CONTRACT.md` section 12.

## 9. COD and future online payments

### Confirmed for MVP

- COD is the only MVP payment method.
- COD is available for every one-time order in the serviceable area, with no minimum or maximum order amount.
- Full cash is collected on delivery, with no advance deposit.
- Admin can enable or disable COD; later setting changes do not affect existing orders.
- COD orders do not require a separate payment-attempt or collection-payment record.

### Online payments — Deferred beyond MVP

The following previously documented payment behavior is retained as future-scope reference only. Online payment APIs, payment-attempt tables, provider integrations, callbacks, reconciliation, and online refund workflows are not MVP requirements or implementation plans.

### Future-scope proposals

- Create a local payment attempt before provider initiation.
- Persist provider-neutral references and reconcile outcomes transactionally.
- Update payment and one-time order state together after successful verification.
- Prevent duplicate callbacks or reconciliation retries from repeating payment transitions or orders.
- Keep provider-specific integration behind a server-side abstraction.
- Do not store raw card details.

### Unresolved

- Future online provider selection, redirect and callback/signature mechanism, payment states, retries, expiry, reconciliation, and refund workflow remain to be decided under DEC-017.
- COD collection follows full cash collection on delivery; no payment-record implementation is planned for MVP.
- Wallet top-ups, subscription wallet debits, and split-payment behavior are deferred beyond MVP.

References: `02_ARCHITECTURE.md` section 8; `03_DATABASE_SCHEMA.md` section 8; `04_API_CONTRACT.md` section 13.

## 10. Order lifecycle and fulfilment eligibility

### Confirmed

- An order retains products, quantities, preparation preferences, delivery details, status, and immutable payment snapshots.
- The one-time lifecycle is `PLACED → CONFIRMED → PREPARING → READY_FOR_DISPATCH → OUT_FOR_DELIVERY → DELIVERED`.
- `DELIVERED`, `REJECTED`, and `CANCELLED` are terminal states.
- Administrators can update order status manually.
- Customer-initiated cancellation of a one-time order is not permitted.
- Admin may reject an order only before `CONFIRMED`.
- Admin may cancel an order at any stage before `DELIVERED`.
- Admin may skip intermediate statuses only when valid transition rules permit.
- Status changes are recorded immutably with previous status, new status, timestamp, admin identity, and optional reason.
- COD orders are created without online verification; full cash is collected on delivery.
- Online-paid orders and their verification rules are deferred beyond MVP. Wallet-funded orders are also deferred.

### Proposed

- Create COD orders through a separate path.
- Transition orders only through approved administrative or operational actions.
- Preserve status history and key administrative changes.
- Use the approved customer-visible status labels.

### Unresolved

- Online provider-pending status and verification mechanics are deferred beyond MVP.
- Failed-delivery and completion operational semantics.
- Which fulfilment actions require delivery or inventory integrations.
- Delivery partners, fulfilment process, and service-area rules.
- Substitution or rejection behavior.

References: `01_REQUIREMENTS.md` section 6; `02_ARCHITECTURE.md` section 10; `03_DATABASE_SCHEMA.md` section 5.

## 11. Cancellation, refunds and reversals

### Confirmed

- Customer cancellation of one-time orders is not permitted.
- Admin may cancel a one-time order at any stage before `DELIVERED`; this is separate from customer cancellation.
- COD amounts not collected require no refund.
- The previously approved original-source refund policy for rejected/cancelled online-paid orders is future-scope only; online refund processing is deferred beyond MVP.
- Previously approved wallet-funded/split-payment refunds and subscription cancellation/rescheduling rules are retained for future scope only. Wallet-related refund paths and subscription actions are deferred beyond MVP.
- Refund and failed-delivery behavior must follow an approved policy before implementation.

### Proposed

- Refunds and reversals, if approved, should create compensating ledger entries rather than rewriting history.
- Approved cancelled or failed operational states must not alter the one-time non-cancellation rule.

### Unresolved

- Refund eligibility and timing.
- Online refund processing, wallet refund, reversal, and split-source behavior are deferred beyond MVP. The COD collection and order cancellation rules remain unchanged.
- Failed-payment, failed-delivery, replacement, and partial-refund behavior.
- COD collection follows DEC-016; failed collection and any resulting operational handling remain unresolved.
- Subscription cancellation authority and renewal/end-date behavior are deferred with subscriptions.

References: `00_PRODUCT_OVERVIEW.md` section 9; `01_REQUIREMENTS.md` section 6; `04_API_CONTRACT.md` section 17.

## 12. Customer and admin permissions

### Confirmed

- Customers create an account to manage orders.
- Protected APIs must enforce authentication and authorization on every request.
- A customer can access only their own profile, addresses, cart, and one-time orders.
- An admin portal is required.
- Administrators can view and manage:
  - one-time orders;
  - order status;
  - the product catalogue;
  - pricing, delivery fees, discounts, and coupons;
  - COD settings, including enabling or disabling COD for new orders;
  - approved policy terms.
- Customer-initiated cancellation of a one-time order is prohibited.
- An administrator may cancel a one-time order only before `DELIVERED`; this is an approved operational cancellation, separate from customer cancellation.
- Subscription and wallet endpoints are not part of MVP.

### Proposed

- Separate customer and admin permissions with explicit authorization checks.
- Limit admin roles to people approved to operate the MVP.
- Log key status changes and administrative updates according to an approved audit scope.

### Unresolved

- OTP provider and delivery/throttling/expiry mechanism.
- Session or token mechanism.
- Customer account deletion.
- Admin provisioning and MFA.
- Account-lockout requirements.
- Whether future subscription administrative rescheduling or cancellation is permitted; this remains deferred.

References: `01_REQUIREMENTS.md` section 8; `02_ARCHITECTURE.md` section 7; `04_API_CONTRACT.md` section 3.

## 13. Notifications and operational policies

### Confirmed

- Insufficient-wallet notifications and scheduled-order skips are deferred beyond MVP.
- Core customer and administrative actions must be recoverable through clear status and error handling.
- Sensitive customer, payment, account, and delivery information must be handled only as required for approved MVP operations.

### Proposed

- Use approved order notification channels if customer communication infrastructure is added.
- Emit notification requests after the corresponding database state is committed.
- Record key application, payment, one-time order, and administrative outcomes.
- Use correlation IDs for tracing customer operations.

### Unresolved

- Notification provider and channel.
- Which order updates are approved for customers.
- Notification retry and deduplication behavior.
- Customer support channel and escalation process.
- Delivery, freshness, storage, shelf-life, packaging, and food-safety processes.
- Product substitution or removal rules.
- Retention, backup, deletion, and operational data policies.
- Terms and policy documents not yet approved.

References: `00_PRODUCT_OVERVIEW.md` section 9; `01_REQUIREMENTS.md` section 9; `04_API_CONTRACT.md` section 14.

## 14. Contradictions and unresolved overlaps

### Contradictions found

No two existing project documents establish incompatible confirmed business rules. The confirmed rules are consistent on:

- the two product categories;
- the 1, 2, and 4 serving-size choices;
- the fully prepared and ready-to-cook preparation options;
- COD-only one-time ordering for MVP;
- one-time orders paid by COD only;
- the 12 AM cutoff;
- the one-time order non-cancellation rule;
- COD availability and full cash collection on delivery;
- and duplicate-safe one-time COD order processing.

Online payment, subscription, and wallet rules above remain future-scope only; subscription and wallet functionality is explicitly deferred beyond MVP.

### Unresolved overlaps

- Proposed technical status values in the database or API must not be treated as final customer-visible lifecycle rules.
- The meaning of “fully prepared” must not be inferred as cooked or ready-to-eat; founder approval is required.
- A proposed Faridabad-first launch or limited-catalogue approach is not a confirmed delivery or catalogue decision.
- The database schema previously referenced this file while it was empty. This document now consolidates existing source documents but does not create new confirmed decisions.

If approved documents later conflict, do not guess. Record the conflicting statements in this file and `09_DECISIONS.md`, obtain a founder decision, and update the affected documents consistently.