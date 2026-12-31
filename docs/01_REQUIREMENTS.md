# MealBox MVP Requirements

## Status and interpretation

This document defines MVP requirements at a high level. Requirements are divided into:

- **Confirmed:** established by `PROJECT.md` or the project instructions.
- **Proposed:** a small, reasonable MVP assumption that is not yet a confirmed business decision.

Proposed items must receive founder approval before they become authoritative requirements.

The approved MVP supports one-time orders using cash on delivery (COD) only. Online payments will be introduced in a future phase after MVP launch. Subscriptions and all wallet functionality are deferred beyond the MVP; retained subscription/wallet requirements and examples below are explicitly marked as future scope.

## 1. MVP objectives

### Confirmed

The MVP must:

- Provide a simple and reliable MealBox experience.
- Support complete recipe-based meal kits.
- Support fresh-cut vegetable preparation kits.
- Support one-time orders.
- Support one-time orders using COD only.
- Establish a maintainable foundation for incremental development.

The MVP must not introduce unnecessary infrastructure or advanced features.

### Proposed future scope

- Launch with a deliberately small catalogue.
- Launch from Faridabad, then expand slowly to Delhi NCR.
- Keep administrative workflows basic and operationally manageable.

## 2. Customer-facing functional requirements

### Confirmed

- FR-001: Customers must be able to view the MealBox catalogue.
- FR-002: Customers must be able to view product details for recipe-based meal kits and vegetable preparation kits.
- FR-003: Customers must be able to add available products to a cart.
- FR-004: Customers must be able to place a one-time order.
- FR-005: **Deferred beyond MVP.** Customers may be able to start a supported recurring subscription in a later phase.
- FR-006: Customers must be able to view their order status.
- FR-007: **Deferred beyond MVP.** Customers may be able to view subscription status in a later phase.
- FR-008: Customers must be able to browse and place an order through a web application.
- FR-009: Customers must create an account to manage orders.

### Proposed

- FR-P003: Customers may receive order updates by an approved communication channel.
- FR-P004: Customers may see catalogue availability and service-area availability before checkout.
- FR-P005: Customers must be able to view applicable terms and policies.

## 3. Product catalogue and serving-size requirements

### Confirmed

- CAT-001: The catalogue must distinguish recipe-based meal kits (`RECIPE_KIT`) from fresh-cut vegetable preparation kits (`FRESH_CUT_KIT`).
- CAT-002: Recipe-based meal kits must present the recipe or meal, included items, and preparation information required for the customer.
- CAT-003: Vegetable preparation kits must identify the included vegetables or mix and any preparation performed.
- CAT-004: Products must have customer-facing quantity or serving information.
- CAT-005: Recipe-kit variants use `serving_size` values of 1, 2, and 4 people.
- CAT-006: Fresh-cut kit variants use `weight_grams` values of 250, 500, and 1000, representing 250 g, 500 g, and 1 kg respectively.

### Proposed

- CAT-P002: The initial catalogue should include a small, approved set of products in each category.
- CAT-P003: Only products available for the selected delivery area should be purchasable.

## 4. Preparation preferences

### Confirmed

- PREP-001: Recipe kits may offer `FULLY_PREPARED` or `READY_TO_COOK`; preparation options do not apply to fresh-cut kits.
- `FULLY_PREPARED`: Ingredients are washed, peeled, chopped, and portioned as required. The customer still cooks the meal.
- `READY_TO_COOK`: Ingredients are supplied in the required quantities, but the customer handles necessary preparation before cooking.
- Neither preparation option means cooked or ready-to-eat.
- PREP-002: Product preparation information must be accurate and understandable to the customer.
- PREP-003: The selected preparation option must be visible in the cart, checkout summary, and order record.
- PREP-004: Catalogue and operations configuration may limit which preparation option is available for a product.

### Proposed


## 5. Cart and checkout requirements

### Confirmed

- CART-001: Customers must be able to add and remove products.
- CART-002: Customers must be able to change product quantities.
- CART-003: The cart must show selected products, quantities, applicable preparation preferences, and the calculated order total.
- CART-004: Checkout must collect the customer and delivery information required to fulfil the order.
- CART-005: Checkout must present the order summary before final submission.
- CART-006: The system must create an order record only after successful checkout.

### Proposed

- CART-P001: A customer may edit the cart until checkout is submitted.
- CART-P002: Checkout may require a customer name, phone number, delivery address, and selected delivery details.
- CART-P004: The customer should receive an order confirmation after successful submission.

### Confirmed

- CART-007: The only MVP payment method is cash on delivery (COD).
- CART-008: Delivery fees, pricing, discounts, and coupons are configured and managed through the admin portal.

Guest checkout is excluded by DEC-026. Account creation and recovery use verified-phone/OTP decisions; address validation, taxes, and notification channels remain unresolved.

## 6. Order management requirements

### Confirmed

- ORDER-001: An order must retain the purchased products, quantities, preparation preferences, customer delivery details, and order status.
- ORDER-002: The system must distinguish new, in-progress, completed, cancelled, and failed states at an operational level.
- ORDER-003: Customers must be able to view their submitted orders and current status.
- ORDER-004: Administrators must be able to view and update order status manually.
- ORDER-005: One-time orders cannot be cancelled.
- ORDER-006: Refund, rescheduling, and failed-delivery behavior must follow an approved policy.

### Proposed

- ORDER-P001: The MVP may use a small set of status labels that customers can understand.
- ORDER-P002: Administrators may update status manually in the MVP.
- ORDER-P003: **Deferred beyond MVP.** Subscription rescheduling or cancellation is allowed until 12 AM before the scheduled order.
- ORDER-P004: The system may notify customers when an approved order status changes.

DEC-016 approves the one-time order lifecycle and terminal states. Refund implementation timing, notification channels, and failed-delivery behavior remain unresolved.

## 7. Subscription requirements — deferred beyond MVP

The following previously approved subscription rules are retained for future reference only. They are not MVP requirements, acceptance criteria, or implementation prerequisites.

### Approved future-scope rules

- SUB-001: A customer may be able to select a recurring subscription for a supported product or product combination.
- SUB-002: A subscription must retain the selected products, quantity, preparation preferences, delivery details, schedule, and status.
- SUB-003: Customers must be able to view subscription details and status.
- SUB-004: Customers must be able to cancel or reschedule an active subscription until 12 AM before the scheduled order.
- SUB-005: A later subscription release may generate scheduled orders according to approved rules.
- SUB-006: Prepaid MealBox Wallet use was approved for subscriptions, which are deferred beyond MVP.
- SUB-007: A subscription must automatically deduct the applicable amount from the MealBox Wallet.
- SUB-008: Customers must be able to manually top up the MealBox Wallet.
- SUB-009: If wallet balance is insufficient for a scheduled order, the system must notify the customer and skip the scheduled order.

### Proposed

- SUB-P001: A future subscription release may support a limited set of predefined schedules.
- SUB-P004: Administrators may manage subscriptions manually when necessary.

Cadence and renewal timing are unresolved.

## 8. Basic administrative requirements

### Confirmed

- ADMIN-001: Administrators must be able to view orders. Subscription records are deferred beyond MVP.
- ADMIN-002: Administrators must be able to update order status.
- ADMIN-003: Administrators must be able to update and manage the product catalogue.
- ADMIN-004: Administrators must be able to manage pricing, delivery fees, discounts, and coupons.
- ADMIN-005: Administrators must be able to enable or disable COD; a setting change does not affect existing orders.
- ADMIN-006: Administrators must be able to access and manage the admin portal for catalogue, orders, pricing, discounts, and COD settings.
- ADMIN-007: Administrators must be able to create and update MealBox policy terms.

### Proposed

- ADMIN-P002: Administrators may update product inventory or availability manually in the MVP.
- ADMIN-P003: Administrators may view basic customer order information needed for fulfilment. Subscription information is deferred.
- ADMIN-P004: Role-specific permissions may be limited to the people approved to operate the MVP.

Customer phone/OTP authentication and the single `ADMIN` role are approved by DEC-026. OTP provider, session/token mechanism, admin provisioning, inventory source, and exact operational fields remain unresolved.

## 9. Non-functional requirements

### Confirmed

- NFR-001: The MVP must be maintainable and readable.
- NFR-002: The MVP must use a simple modular structure and avoid microservices and unnecessary infrastructure.
- NFR-003: Changes must be made incrementally and tested.
- NFR-004: Customer-facing one-time order actions must not silently produce an incorrect or duplicated order.
- NFR-005: Sensitive customer, payment, and account information must be handled only as required for approved MVP operations.
- NFR-006: Core customer and administrative actions must be recoverable through clear status and error handling.

### Proposed

- NFR-P001: The system should provide basic validation and user-visible error messages for invalid inputs and unavailable actions.
- NFR-P002: The catalogue and order views should work on common mobile and desktop browsers.
- NFR-P003: MVP performance should support the approved launch volume, with no advanced scalability targets specified at this stage.
- NFR-P004: Data should be backed up and customer data retained according to an approved operational and legal policy.
- NFR-P005: Basic audit information should show key status changes and administrative updates.

Availability targets, response-time targets, backup policy, retention period, security certification needs, and expected launch volume are unresolved.

## 10. Explicit MVP exclusions

The following are excluded unless the founder approves a later phase:

- All subscription functionality, including creation/management, recurring schedules, automated order generation, occurrence processing, retries, and insufficient-balance handling.
- All wallet functionality, including balances, top-ups, ledger/history, checkout use/deductions, refunds, and related APIs.
- Online payment provider integrations, payment-attempt APIs and persistence, callbacks/reconciliation, and online refund workflows; all are future-phase work after MVP launch.
- AI recommendations or automated meal planning.
- Loyalty, rewards, referral, or gamification programs.
- Marketplace or seller-onboarding features.
- Microservices and Kubernetes.
- Advanced inventory forecasting or automated supply-chain optimization.
- Advanced personalization or customer recommendation engines.
- In-app chat or a full customer-support platform.
- Real-time delivery tracking unless an approved integration is added later.
- Complex nutrition planning or medical diet programs.
- Multi-region operations outside the approved Delhi NCR launch scope.
- Customer reviews or ratings.
- Multi-vendor payments or seller settlements.

## 11. Acceptance criteria

### Confirmed objective acceptance criteria

Subscription and wallet criteria retained below are deferred reference criteria and are not MVP acceptance criteria.

- AC-001: The catalogue displays both MealBox product categories.
- AC-002: A customer can view product details and add an available product to the cart.
- AC-003: A customer can complete a one-time checkout using COD.
- AC-004: A successful one-time checkout creates exactly one order record containing the submitted products and details.
- AC-005: A customer can view a submitted order and its current status.
- AC-006: **Deferred beyond MVP.** A customer can start a supported subscription using the prepaid MealBox Wallet.
- AC-007: **Deferred beyond MVP.** A subscription creates scheduled orders according to the approved subscription rules.
- AC-008: **Deferred beyond MVP.** A customer can cancel or reschedule an active subscription until 12 AM before the scheduled order.
- AC-009: An administrator can view orders and update their status.
- AC-010: An administrator can view and update catalogue availability.
- AC-011: Unsupported or unavailable products cannot be added to a cart or submitted at checkout.
- AC-012: Invalid one-time checkout submissions are rejected with a clear error and do not create duplicate records.
- AC-013: An administrator can manage product pricing, delivery fees, discounts, and coupons through the admin portal.
- AC-014: An administrator can manage COD availability and customer-facing policy terms through the admin portal.
- AC-015: Customers can view policy terms.
- AC-016: **Deferred beyond MVP.** A customer can manually top up the MealBox Wallet.
- AC-017: **Deferred beyond MVP.** A scheduled subscription deducts the applicable amount automatically from the MealBox Wallet.
- AC-018: **Deferred beyond MVP.** If insufficient wallet balance exists, the customer is notified and the scheduled order is skipped.

### Proposed acceptance criteria

- AC-P001: A customer can receive a confirmation for a successful one-time order.
- AC-P002: **Deferred beyond MVP.** A customer can view the active or scheduled state of a subscription.
- AC-P003: Customers receive only the order status updates approved for MVP launch.
- AC-P004: The MVP catalogue and checkout remain usable on common mobile and desktop browsers.

Final MVP acceptance criteria depend on founder decisions for delivery, cancellation, notification, and catalogue behavior. Online payment, subscription, and wallet acceptance criteria are deferred beyond MVP.