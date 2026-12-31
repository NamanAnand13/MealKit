# MealBox Product Overview

## Purpose of this document

This document describes the confirmed product direction and separates it from assumptions that still require founder approval. Confirmed statements come from `PROJECT.md`. Items marked **Proposed assumption** are not decisions and must not be treated as final requirements.

## 1. Product vision and problem statement

### Confirmed

MealBox is a Delhi NCR-based food-tech platform that makes home cooking more convenient through:

- Recipe-based meal kits that provide ingredients and recipe support for meal preparation.
- Fresh-cut vegetable preparation kits that reduce the time and effort required to prepare vegetables.

The problem MealBox addresses is the convenience gap in everyday cooking: customers want ready-to-use food-kit solutions but do not have to be sold a broad or highly customized food product range.

The product vision is to provide a simple, reliable MVP built around these two category-focused offerings and one-time purchases. Recurring subscriptions are deferred beyond the MVP.

### Proposed assumption

- The primary customer need is convenience and reduced preparation effort rather than diet planning, recipe discovery, or fully prepared meals.
- MealBox may be positioned as a category-focused alternative to assembling ingredients independently or preparing vegetables from scratch.

These assumptions should be confirmed by the founder before detailed positioning, messaging, or feature prioritization.

## 2. Business model

### Confirmed

MealBox sells prepared food-kit solutions through:

- One-time orders.

The MVP supports one-time orders only. Recurring subscriptions are deferred beyond the MVP.

The initial market is Delhi NCR.

### Proposed assumption

- Taxes, refund terms, and pricing policy details must be defined through approved business processes.
- The MVP should use a simple order and fulfilment model rather than a marketplace or complex seller network.

Product prices, delivery fees, discounts, and coupons are managed by the administration through the admin portal. No exact values are confirmed. Subscription pricing is deferred with subscriptions.

## 3. Product categories

### Complete recipe-based meal kits

These are meal kits intended to support recipe preparation. A complete recipe-based meal kit should clearly identify the recipe or meal, its contents, and the customer-facing preparation requirements.

### Fresh-cut vegetable preparation kits

These are fresh-cut vegetable products intended to reduce preparation work. They should clearly identify the vegetables or vegetable mix, cut or preparation information when applicable, and quantity or serving information.

### Proposed assumption

- The initial catalogue should remain intentionally small and may cover a limited set of recipes and vegetable combinations.
- Recipe-based and fresh-cut product offering details may be recorded through the admin catalogue.

Preparation options are confirmed as **fully prepared** and **ready-to-cook**. Serving sizes are confirmed as **1, 2, or 4 people**. The specific catalogue and supported product combinations are not confirmed.

## 4. Target customer segments

### Confirmed

The initial target market is customers in Delhi NCR.

### Proposed assumptions

Final priority segments and household profiles require founder approval. The initial service area starts in Faridabad and will expand slowly across Delhi NCR.

## 5. Delhi NCR launch context

### Confirmed

MealBox is planned for launch in Delhi NCR.

### Proposed assumptions

- Launch operations begin in Faridabad and expand slowly to Delhi NCR.
- Launch availability and delivery capacity will be controlled through a limited catalogue and limited service-area configuration.
- Product freshness and delivery coordination are more important to the MVP than nationwide or multi-region capability.

Specific expansion areas after Faridabad, service hours, and pin-code coverage are unresolved.

## 6. Ordering models

### One-time orders

Customers must be able to select products, choose supported options, add them to a cart, and place an order for a single purchase.

One-time orders cannot be cancelled by customers. The approved admin rejection and cancellation lifecycle remains unchanged.

MVP one-time orders use cash on delivery (COD) only. Online payments are deferred until after MVP launch.

### Recurring subscriptions — deferred beyond MVP

Subscription creation and management, recurring schedules, automated order generation, occurrence processing, retries, and insufficient-balance handling are outside the MVP. All wallet functionality, including manual top-ups and automated deductions, is also deferred. These previously documented rules are retained as future-scope reference only and are not MVP requirements.

## 7. Customer value proposition

### Confirmed

- Convenient food-kit solutions for recipe preparation.
- Reduced vegetable preparation work.
- Support for one-time purchases.
- A simple, reliable, category-focused experience.

### Proposed assumptions

- A clear product description and preparation or recipe information will reduce ordering uncertainty.
- A small, dependable catalogue is preferable to an expansive catalogue during MVP launch.
- Transparent availability and order status will be important for customer trust.

## 8. High-level customer journey

### Proposed MVP journey

1. A customer identifies a meal or vegetable preparation need.
2. The customer browses the available MealBox catalogue.
3. The customer selects a product and any supported preparation options or serving size.
4. The customer reviews the items and quantities in the cart.
5. The customer provides checkout and delivery details.
6. The customer places a one-time order using cash on delivery (COD).
7. MealBox confirms and prepares the order.
8. The customer receives status updates and the order is delivered according to the approved launch process.

Delivery timing and status-update details are not confirmed. Online payments, subscriptions, and wallet functionality are deferred beyond MVP.

## 9. Operational considerations and unresolved assumptions

MealBox must be usable only within the operational capabilities that are approved for its launch. The following topics require founder or operational decisions:

- Service-area expansion sequence after Faridabad and delivery service hours.
- Delivery partners or in-house delivery model.
- Promised delivery timing.
- Freshness, storage, shelf-life, substitution, and rejection policies.
- Packaging and food-safety processes.
- Catalogue size and replenishment approach.
- Product substitution or removal rules for unavailable items.
- Refund and failed-delivery policies.
- Customer support channel and escalation process.
- Order-status labels and customer notification method.
- Tax and invoicing policy.
- Terms and policy documents required for customer and operational use.

Until these decisions are documented, implementation should use placeholders only in the product and operational design and must not claim unapproved business behavior.