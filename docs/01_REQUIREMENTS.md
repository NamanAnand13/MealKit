# MealBox MVP Requirements

## Status and interpretation

This document defines MVP requirements at a high level. Requirements are divided into:

- **Confirmed:** established by `PROJECT.md` or the project instructions.
- **Proposed:** a small, reasonable MVP assumption that is not yet a confirmed business decision.

Proposed items must receive founder approval before they become authoritative requirements.

## 1. MVP objectives

### Confirmed

The MVP must:

- Provide a simple and reliable MealBox experience.
- Support complete recipe-based meal kits.
- Support fresh-cut vegetable preparation kits.
- Support one-time orders.
- Support recurring subscriptions.
- Establish a maintainable foundation for incremental development.

The MVP must not introduce unnecessary infrastructure or advanced features.

### Proposed

- Launch with a deliberately small catalogue.
- Launch from Faridabad, then expand slowly to Delhi NCR.
- Keep administrative workflows basic and operationally manageable.

## 2. Customer-facing functional requirements

### Confirmed

- FR-001: Customers must be able to view the MealBox catalogue.
- FR-002: Customers must be able to view product details for recipe-based meal kits and vegetable preparation kits.
- FR-003: Customers must be able to add available products to a cart.
- FR-004: Customers must be able to place a one-time order.
- FR-005: Customers must be able to start a supported recurring subscription.
- FR-006: Customers must be able to view their order status.
- FR-007: Customers must be able to view their subscription status.
- FR-008: Customers must be able to browse and place an order through a web application.
- FR-009: Customers must create an account to manage orders and subscriptions.

### Proposed

- FR-P003: Customers may receive order and subscription updates by an approved communication channel.
- FR-P004: Customers may see catalogue availability and service-area availability before checkout.
- FR-P005: Customers must be able to view applicable terms and policies.

## 3. Product catalogue and serving-size requirements

### Confirmed

- CAT-001: The catalogue must distinguish recipe-based meal kits from fresh-cut vegetable preparation kits.
- CAT-002: Recipe-based meal kits must present the recipe or meal, included items, and preparation information required for the customer.
- CAT-003: Vegetable preparation kits must identify the included vegetables or mix and any preparation performed.
- CAT-004: Products must have customer-facing quantity or serving information.
- CAT-005: Supported serving sizes are 1, 2, and 4 people.

### Proposed

- CAT-P002: The initial catalogue should include a small, approved set of products in each category.
- CAT-P003: Only products available for the selected delivery area and schedule should be purchasable.

## 4. Preparation preferences

### Confirmed

- PREP-001: Supported preparation options are fully prepared and ready-to-cook.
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

- CART-007: Available payment methods are online payment and cash on delivery.
- CART-008: Delivery fees, pricing, discounts, and coupons are configured and managed through the admin portal.
- CART-009: Prepaid MealBox Wallet usage is optional for one-time orders.

Guest checkout, account creation, address validation, taxes, and notification channels are unresolved.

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
- ORDER-P003: Subscription rescheduling or cancellation is allowed until 12 AM before the scheduled order.
- ORDER-P004: The system may notify customers when an approved order status changes.

Exact status names, refund rules, and notifications are unresolved.

## 7. Subscription requirements at MVP level

### Confirmed

- SUB-001: A customer must be able to select a recurring subscription for a supported product or product combination.
- SUB-002: A subscription must retain the selected products, quantity, preparation preferences, delivery details, schedule, and status.
- SUB-003: Customers must be able to view subscription details and status.
- SUB-004: Customers must be able to cancel or reschedule an active subscription until 12 AM before the scheduled order.
- SUB-005: The MVP must generate scheduled orders according to the approved subscription rules.
- SUB-006: Prepaid MealBox Wallet use is mandatory for subscriptions.
- SUB-007: A subscription must automatically deduct the applicable amount from the MealBox Wallet.
- SUB-008: Customers must be able to manually top up the MealBox Wallet.
- SUB-009: If wallet balance is insufficient for a scheduled order, the system must notify the customer and skip the scheduled order.

### Proposed

- SUB-P001: The MVP may support a limited set of predefined subscription schedules.
- SUB-P004: Administrators may manage subscriptions manually when necessary.

Cadence and renewal timing are unresolved.

## 8. Basic administrative requirements

### Confirmed

- ADMIN-001: Administrators must be able to view orders and subscription records.
- ADMIN-002: Administrators must be able to update order status.
- ADMIN-003: Administrators must be able to update and manage the product catalogue.
- ADMIN-004: Administrators must be able to manage pricing, delivery fees, discounts, and coupons.
- ADMIN-005: Administrators must be able to manage payments.
- ADMIN-006: Administrators must be able to access and manage the admin portal for catalogue, orders, pricing, discounts, and payments.
- ADMIN-007: Administrators must be able to create and update MealBox policy terms.

### Proposed

- ADMIN-P002: Administrators may update product inventory or availability manually in the MVP.
- ADMIN-P003: Administrators may view basic customer order and subscription information needed for fulfilment.
- ADMIN-P004: Role-specific permissions may be limited to the people approved to operate the MVP.

Authentication provider, administrative roles, inventory source, and exact operational fields are unresolved.

## 9. Non-functional requirements

### Confirmed

- NFR-001: The MVP must be maintainable and readable.
- NFR-002: The MVP must use a simple modular structure and avoid microservices and unnecessary infrastructure.
- NFR-003: Changes must be made incrementally and tested.
- NFR-004: Customer-facing order and subscription actions must not silently produce an incorrect or duplicated order.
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

- AC-001: The catalogue displays both MealBox product categories.
- AC-002: A customer can view product details and add an available product to the cart.
- AC-003: A customer can complete a one-time checkout using online payment or cash on delivery.
- AC-004: A successful one-time checkout creates exactly one order record containing the submitted products and details.
- AC-005: A customer can view a submitted order and its current status.
- AC-006: A customer can start a supported subscription using the prepaid MealBox Wallet.
- AC-007: A subscription creates scheduled orders according to the approved subscription rules.
- AC-008: A customer can cancel or reschedule an active subscription until 12 AM before the scheduled order.
- AC-009: An administrator can view orders and update their status.
- AC-010: An administrator can view and update catalogue availability.
- AC-011: Unsupported or unavailable products cannot be added to a cart or submitted at checkout.
- AC-012: Invalid checkout or subscription submissions are rejected with a clear error and do not create duplicate records.
- AC-013: An administrator can manage product pricing, delivery fees, discounts, and coupons through the admin portal.
- AC-014: An administrator can manage payment records and customer-facing policy terms through the admin portal.
- AC-015: Customers can view policy terms.
- AC-016: A customer can manually top up the MealBox Wallet.
- AC-017: A scheduled subscription deducts the applicable amount automatically from the MealBox Wallet.
- AC-018: If insufficient wallet balance exists, the customer is notified and the scheduled order is skipped.

### Proposed acceptance criteria

- AC-P001: A customer can receive a confirmation for a successful order or subscription action.
- AC-P002: A customer can view the active or scheduled state of a subscription.
- AC-P003: Customers receive only the order status updates approved for MVP launch.
- AC-P004: The MVP catalogue and checkout remain usable on common mobile and desktop browsers.

Final acceptance criteria depend on founder decisions for delivery, payment, subscription, cancellation, notification, and catalogue behavior.