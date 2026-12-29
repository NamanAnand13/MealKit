# MealBox Business Rules

## Status and interpretation

This is the central reference for MealBox business logic and operational rules.

- **Confirmed:** Established by `PROJECT.md`, existing requirements, or a founder decision.
- **Proposed:** A recommended approach that still requires founder or product approval.
- **Unresolved:** A decision existing project documents do not settle.
- **Conditional:** Applies only if a feature or integration is adopted.

Proposed, unresolved, and conditional statements must not be presented as current behaviour.

## 1. Product catalogue and variants

### Confirmed

- MealBox sells complete recipe-based meal kits and fresh-cut vegetable preparation kits. See `PROJECT.md` and `00_PRODUCT_OVERVIEW.md`.
- The initial market is Delhi NCR.
- Customers must create an account to manage orders and subscriptions.
- Recipe-based meal kits must present the recipe or meal, included items, and customer preparation information.
- Vegetable preparation kits must identify the included vegetables or mix and any preparation performed.
- A catalogue item must present customer-facing quantity or serving information.
- Catalogue or operations configuration may limit which serving size or preparation option is available for a product.
- Unsupported or unavailable products cannot be added to a cart or submitted at checkout.

### Proposed

- Represent catalogue choices as product variants with product-specific labels, prices, availability, and applicable dimensions.
- Keep the initial catalogue intentionally small and approved.
- Keep unavailable variants non-purchasable.

### Unresolved

- The exact initial catalogue and product combinations.
- Whether product quantities or stock are tracked beyond a simple availability flag.
- Which products support which configurations.
- Customer-facing quantity labels beyond the confirmed serving sizes.

References: `01_REQUIREMENTS.md` section 3; `03_DATABASE_SCHEMA.md` sections 3 and 12.

## 2. Serving sizes and preparation options

### Confirmed

- Supported serving sizes are **1, 2, and 4 people**.
- Supported preparation options are **fully prepared** and **ready-to-cook**.
- These choices apply only where an approved product variant supports them; they are not global defaults.
- The selected serving size and preparation option must be visible in the cart, checkout summary, and order record.
- Product preparation information must be accurate and understandable.

### Proposed

- Hide or disable unsupported serving-size and preparation choices.
- Show no preparation selector when no preparation option applies.
- Preserve the exact selected configuration through cart, checkout, order, subscription, and occurrence records.

### Unresolved

- Which categories, products, or variants support each choice.
- Exact meaning of “fully prepared” and whether it could be confused with cooked or ready-to-eat food. It must not be interpreted as cooked or ready-to-eat unless approved separately.

References: `00_PRODUCT_OVERVIEW.md` section 3; `01_REQUIREMENTS.md` section 4; `05_DESIGN_SYSTEM.md` section 7.

## 3. Pricing and product availability

### Confirmed

- Product prices, delivery fees, discounts, and coupons are configured and managed through the admin portal.
- No exact product price, subscription price, delivery fee, discount, coupon, or tax amount is confirmed.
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

- Tax and invoicing rules.
- Currency confirmation and exact monetary calculation.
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
- For an online-payment checkout, successful submission and order creation do not confirm payment. A pending online-payment order may be created, but it is not fulfilment-eligible until trusted server-side payment verification succeeds.
- COD checkout submission and order creation are separate from online-payment verification.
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

- Guest checkout.
- Post-checkout cart clearing, cart expiry, and multi-device behavior.
- Mandatory address fields and address validation.
- Customer name and phone requirements.
- Final confirmation notification channels and timing.

References: `01_REQUIREMENTS.md` section 5; `04_API_CONTRACT.md` sections 8 and 15.

## 5. One-time orders

### Confirmed

- A one-time order is a single-purchase order.
- One-time orders support **online payment and COD**.
- Wallet usage for one-time orders is **optional**.
- The order must retain purchased products, quantities, preparation preferences, delivery details, and status.
- Operationally, orders must distinguish new, in-progress, completed, cancelled, and failed states.
- A successful checkout submission creates exactly one order record containing the submitted products and details.
- For online payment, checkout submission may create a pending-payment order, but payment confirmation and fulfilment eligibility are separate outcomes. Trusted server-side verification must succeed before the order becomes fulfilment-eligible.
- **One-time orders cannot be cancelled.**
- Customers can view their submitted orders and current status.
- Administrators can view orders and update order status manually.

### Proposed

- Use one shared order structure for one-time and subscription-generated orders.
- Preserve immutable product, variant, preparation, price, address, and delivery snapshots.
- Keep COD separate from online payment verification.

### Unresolved

- Final order status names and allowed transitions.
- Exact meaning of confirmed, in-progress, failed, and cancelled states.
- One-time wallet request format, wallet priority, and whether wallet use can be combined with another method.
- Refund, failed-delivery, cancellation-policy, and COD collection behavior.
- Exact delivery timing and fulfilment process.

References: `00_PRODUCT_OVERVIEW.md` section 6; `01_REQUIREMENTS.md` section 6; `04_API_CONTRACT.md` section 9.

## 6. Subscription plans and scheduling

### Confirmed

- A customer can select a recurring subscription for a supported product or product combination.
- A subscription retains selected products, quantities, preparation preferences, delivery details, schedule, and status.
- Prepaid MealBox Wallet use is **mandatory** for subscriptions.
- Customers can manually top up their MealBox Wallet.
- Customers can reschedule or cancel an active subscription until **12 AM before the scheduled order**.
- The subscription processing cutoff is **12 AM**.
- The MVP generates scheduled orders according to approved subscription rules.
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

## 7. Subscription occurrences and processing

### Confirmed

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

## 8. Wallet accounts and transactions

### Confirmed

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
- Top-up amount limits and currency confirmation.
- Ledger reason codes beyond approved operations.

References: `02_ARCHITECTURE.md` section 9; `03_DATABASE_SCHEMA.md` section 7; `04_API_CONTRACT.md` section 12.

## 9. Payments and payment verification

### Confirmed

- One-time orders support online payment and COD.
- Manual wallet top-ups use external payment confirmation.
- A browser redirect or browser-reported success is not sufficient proof of payment.
- Payment success requires trusted server-side verification or a verified provider callback reconciled by the backend.
- Pending online-payment orders are not eligible for fulfilment.
- COD is separate from online payment verification.
- Subscription wallet deductions are internal ledger operations, not recurring external charges.

### Proposed

- Create a local payment attempt before provider initiation.
- Persist provider-neutral references and reconcile outcomes transactionally.
- Update payment and order or wallet state together after successful verification.
- Prevent duplicate callbacks or reconciliation retries from repeating payment transitions, orders, or wallet credits.
- Keep provider-specific integration behind a server-side abstraction.
- Do not store raw card details.

### Unresolved

- Payment provider.
- Redirect flow and callback/signature mechanism.
- Pending-payment expiry.
- Payment failure, cancellation, retry, refund, and reversal behavior.
- Whether a retry creates a new attempt or reuses an existing attempt.
- How COD collection is recorded and settled.
- Tax, invoice, currency, and split-payment rules.
- Exact payment status names.

### Conditional

- A provider callback event table applies only if the selected provider uses callbacks requiring durable event deduplication.
- A COD collection payment record applies only if an approved operational process requires it.

References: `02_ARCHITECTURE.md` section 8; `03_DATABASE_SCHEMA.md` section 8; `04_API_CONTRACT.md` section 13.

## 10. Order lifecycle and fulfilment eligibility

### Confirmed

- An order retains products, quantities, preparation preferences, delivery details, and status.
- Operational states must distinguish new, in-progress, completed, cancelled, and failed.
- Administrators can update order status manually.
- One-time orders cannot be cancelled.
- An online payment attempt may remain pending while provider confirmation is outstanding.
- Pending online-payment orders are not eligible for fulfilment.
- Fulfilment eligibility begins only after trusted payment verification and the corresponding approved state transition.

### Proposed

- Represent a pending online order with a pending-payment status before provider initiation.
- Create COD orders through a separate path.
- Transition orders only through approved administrative or operational actions.
- Preserve status history and key administrative changes under an approved audit scope.
- Use small, understandable customer-facing status labels.

### Unresolved

- Exact order status names and transitions.
- The exact post-verification state.
- In-progress, delivery, failed-delivery, and completion semantics.
- Which fulfilment actions require delivery or inventory integrations.
- Delivery partners, fulfilment process, and service-area rules.
- Substitution or rejection behavior.

References: `01_REQUIREMENTS.md` section 6; `02_ARCHITECTURE.md` section 10; `03_DATABASE_SCHEMA.md` section 5.

## 11. Cancellation, refunds and reversals

### Confirmed

- One-time orders cannot be cancelled. A generic cancelled or other status must not be used to override this confirmed non-cancellation rule.
- Subscription cancellation is a separate subscription operation and remains allowed only until 12 AM before the scheduled order.
- Subscription rescheduling or cancellation is allowed until 12 AM before the scheduled order.
- Insufficient subscription balance causes notification and skip; it does not cause an automatic top-up or alternate payment.
- A later top-up does not restore a skipped occurrence.
- Refund and failed-delivery behavior must follow an approved policy before implementation.

### Proposed

- Refunds and reversals, if approved, should create compensating ledger entries rather than rewriting history.
- Approved cancelled or failed operational states must not alter the one-time non-cancellation rule.

### Unresolved

- Refund eligibility and timing.
- Whether a refund goes to the wallet or external payment method.
- Failed-payment, failed-delivery, replacement, and partial-refund behavior.
- COD collection, refund, and failed collection policy.
- Administrative cancellation authority for subscription records.
- Renewal, end-date, and post-cutoff change behavior.

References: `00_PRODUCT_OVERVIEW.md` section 9; `01_REQUIREMENTS.md` section 6; `04_API_CONTRACT.md` section 17.

## 12. Customer and admin permissions

### Confirmed

- Customers create an account to manage orders and subscriptions.
- Protected APIs must enforce authentication and authorization on every request.
- A customer can access only their own profile, addresses, cart, orders, subscriptions, wallet, and payment attempts.
- An admin portal is required.
- Administrators can view and manage:
  - orders and subscriptions;
  - order status;
  - the product catalogue;
  - pricing, delivery fees, discounts, and coupons;
  - payments;
  - approved policy terms.
- An administrator must not confirm an online payment from a client-supplied success flag.
- An administrator must not move a pending online-payment order into fulfilment without trusted verification.
- An administrator must not cancel a one-time order.
- Customers cannot expose a wallet-credit or raw wallet-mutation endpoint.
- Customers cannot expose a raw debit or manual occurrence-order creation operation.

### Proposed

- Separate customer and admin permissions with explicit authorization checks.
- Limit admin roles to people approved to operate the MVP.
- Log key status changes and administrative updates according to an approved audit scope.

### Unresolved

- Authentication provider and session or token mechanism.
- Account registration and recovery.
- Customer account deletion.
- Admin role names and permission matrix.
- MFA and account-lockout requirements.
- Whether administrative rescheduling or cancellation is permitted.

References: `01_REQUIREMENTS.md` section 8; `02_ARCHITECTURE.md` section 7; `04_API_CONTRACT.md` section 3.

## 13. Notifications and operational policies

### Confirmed

- Insufficient wallet balance must cause the customer to be notified and the scheduled order to be skipped.
- Core customer and administrative actions must be recoverable through clear status and error handling.
- Sensitive customer, payment, account, and delivery information must be handled only as required for approved MVP operations.

### Proposed

- Use approved order, subscription, and wallet notification channels if customer communication infrastructure is added.
- Notify on skipped occurrences with the scheduled date and insufficient-balance reason.
- After a top-up, communicate that a prior skipped occurrence is not automatically restored.
- Emit notification requests after the corresponding database state is committed.
- Record key application, payment, wallet, occurrence, order, and administrative outcomes.
- Use correlation IDs for tracing customer and scheduled operations.

### Unresolved

- Notification provider and channel.
- Which order or subscription updates are approved for customers.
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
- online and COD one-time payment;
- optional one-time wallet use and mandatory subscription wallet use;
- manual wallet top-ups;
- insufficient-balance subscription skips;
- the 12 AM cutoff;
- the one-time order non-cancellation rule;
- server-side payment verification;
- pending online-payment fulfilment eligibility;
- and duplicate-safe occurrence and wallet processing.

### Unresolved overlaps

- Proposed technical status values in the database or API must not be treated as final customer-visible lifecycle rules.
- The meaning of “fully prepared” must not be inferred as cooked or ready-to-eat; founder approval is required.
- A proposed Faridabad-first launch or limited-catalogue approach is not a confirmed delivery or catalogue decision.
- The database schema previously referenced this file while it was empty. This document now consolidates existing source documents but does not create new confirmed decisions.

If approved documents later conflict, do not guess. Record the conflicting statements in this file and `09_DECISIONS.md`, obtain a founder decision, and update the affected documents consistently.