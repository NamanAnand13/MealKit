# MealBox REST API Contract

## Status

This document proposes a REST API contract for the MealBox MVP. It is not a confirmed implementation specification where a section says **Proposed**, **Unresolved**, or **Conditional**.

The contract follows:

- `00_PRODUCT_OVERVIEW.md`
- `01_REQUIREMENTS.md`
- `02_ARCHITECTURE.md`
- `03_DATABASE_SCHEMA.md`

It does not add or replace confirmed business rules.

## 1. API Design Overview

MealBox uses one REST API backed by the Spring Boot modular monolith and PostgreSQL. The API is resource-oriented and exposes public DTOs; database entities must not be returned directly.

The proposed top-level resources are:

- Customers and customer addresses
- Product catalogue
- Carts
- One-time orders
- Subscriptions and subscription occurrences
- Wallet accounts and wallet ledger history
- Payment attempts
- Administrative catalogue, order, subscription, payment, and policy operations

The API must keep these financial paths separate:

- One-time online payment
- One-time COD
- Optional wallet usage for one-time orders
- Manual wallet top-up
- Subscription wallet debit

Wallet usage is optional for one-time customers and mandatory for subscriptions. The exact one-time wallet request field, wallet priority, and whether wallet use can be combined with another payment method are **Unresolved** and must not be inferred from the examples below.

A subscription debit is an internal wallet ledger operation. It must not use an external recurring payment endpoint.

## 2. API Conventions

### Base path and versioning

- Base URL: `https://<approved-host>/api`
- Current version: `/api/v1`
- Example: `GET /api/v1/products`

The version is placed in the URL. Breaking changes require a new major version. This is a proposed convention until deployment domains are approved.

### JSON request and response format

- Requests and responses use `application/json`.
- Request and response field names use `camelCase`.
- Resource identifiers are UUID strings.
- The server is authoritative for prices, totals, wallet balances, status transitions, and availability.
- Unknown request fields should be rejected with `400` or `422` rather than silently persisted.

**Successful resource response:**

```json
{
  "data": {
    "id": "3a9f5d4c-0f29-4d5d-bf80-a78e9b37c101"
  }
}
```

**Successful collection response:**

```json
{
  "data": [],
  "pagination": {
    "page": 1,
    "size": 20,
    "totalItems": 0,
    "totalPages": 0
  }
}
```

The collection response shape applies to paginated customer and admin resources.

### Naming conventions

- Use nouns and plural resource names.
- Use nested resources for ownership or resource relationships.
- Use action endpoints only for operations that are not ordinary CRUD.
- Proposed action suffixes:
  - `.../initiate` for external payment initiation
  - `.../reconcile` for server-side payment verification
  - `.../cancel` for a supported cancellation action
  - `.../reschedule` for a supported rescheduling action

Stable status and reason values use uppercase snake case where exposed in the API. Codes use uppercase snake case. Proposed examples include `PENDING_PAYMENT`, `INSUFFICIENT_WALLET_BALANCE`, `ONLINE`, `COD`, and `SUBSCRIPTION_WALLET`.

Examples of status values remain proposed until lifecycle decisions are approved.

### Pagination, filtering, and sorting

Use query parameters for collection operations:

- `page`: 1-based page number; default `1`
- `size`: page size; default `20`; an approved maximum must be enforced
- `sort`: comma-separated `field,direction` values, for example `sort=createdAt,desc`

Filters should use explicit names such as:

- `status`
- `category`
- `available`
- `from`
- `to`

Exact sort fields and filter values are proposed and must be backed by approved indexes.

Example:

```http
GET /api/v1/admin/orders?status=PENDING_PAYMENT&page=1&size=20&sort=createdAt,desc
```

### Date, time, and timezone handling

- API timestamps use ISO-8601 strings in UTC, such as `2026-12-28T10:30:00Z`.
- JSON timestamps use `createdAt`, `updatedAt`, `processedAt`, and `scheduledFor` as appropriate.
- Recurrence configuration uses an approved IANA timezone string; exact schedule fields are unresolved.
- The API must not accept a client-supplied processed or generated timestamp as authoritative.

The database stores instants in `TIMESTAMPTZ` and schedule timezone separately.

### Money representation

- API money values use decimal strings, never JSON numbers, for example `"499.00"`.
- Every monetary response includes `currency`, proposed as `INR`.
- A currency or monetary field must not be accepted from a customer as an authoritative checkout or wallet value.
- The database uses `NUMERIC(12,2)`. Currency confirmation remains unresolved.

## 3. Authentication and Authorization

**Confirmed:**

- Customers create an account to manage orders and subscriptions.
- An admin portal is required.
- Protected APIs must enforce authentication and authorization on every request.
- Customer APIs must only access resources owned by the authenticated customer.

**Proposed mechanism:**

Spring Security should use one approved authentication mechanism for customer and admin sessions. Tokens or session cookies must use HTTPS and secure browser handling. Password credentials, if managed by MealBox, must use standard password hashing.

**Unresolved:**

- Session cookies versus JWTs
- Identity provider
- Account registration and recovery
- Guest checkout
- MFA
- Admin role names and permission matrix
- Customer account deletion

No endpoint below should be considered confirmed until authentication decisions are approved.

### Customer access

- `/api/v1/me/**`
- `/api/v1/cart/**`
- `/api/v1/orders/**`
- `/api/v1/subscriptions/**`
- `/api/v1/wallet/**`
- `/api/v1/payments/**`

require a customer identity.

Customers may view and manage only their own profile, addresses, cart, orders, subscriptions, wallet, and payment attempts.

### Admin access

All `/api/v1/admin/**` endpoints require an authenticated admin identity with the required approved permission. If `/api/v1/admin/**` is used in a single frontend, the exact role/permission matrix remains unresolved.

### Proposed authorization rules

| Operation | Access |
|---|---|
| Customer profile and addresses | Customer owner |
| Cart | Customer owner |
| One-time order | Customer owner |
| Subscription | Customer owner |
| Wallet read/top-up | Customer owner |
| Payment initiation | Customer owner |
| Payment reconciliation | Trusted provider callback, internal background processing, or approved admin/system operation |
| Catalogue read | Public or customer |
| Catalogue write | Approved admin |
| Order status update | Approved admin |
| Subscription administrative view/update | Approved admin |
| Payment reconciliation and view | Approved admin |
| Policy terms update | Approved admin |

## 4. Common Response Structure

### Success

Create or update operations return `data` with the created or updated resource. Collection operations return `data` and `pagination`.

Acceptable status codes:

- `200 OK`: read or synchronous update
- `201 Created`: resource created successfully
- `202 Accepted`: accepted for asynchronous verification or processing
- `204 No Content`: successful delete or cancellation with no response body

`POST /orders/checkout` is the only operation where `202` is normal for a pending online payment.

### Resource timestamps

Date and timestamp fields use the conventions in [Date, time, and timezone handling](#date-time-and-timezone-handling).

### Conditional concurrency

Where the database exposes `updatedAt`, `If-Match` may be used for configuration updates:

```http
If-Match: "2026-12-28T10:30:00Z"
```

This header and version format are proposed. A `409 Conflict` is returned if the resource changed. The exact ETag strategy is unresolved.

## 5. Error Handling and Error Codes

### Error response

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "The request contains invalid fields.",
    "correlationId": "4f0d1b5a-7bf5-4f0a-a2d7-6f19f1a9e210",
    "fieldErrors": [
      {
        "field": "address.postalCode",
        "code": "REQUIRED",
        "message": "Postal code is required."
      }
    ]
  }
}
```

`details` may be included only for approved, non-sensitive context.

### HTTP status mapping

| Status | Meaning |
|---|---|
| `400` | Malformed JSON or unsupported request data |
| `401` | Missing or invalid authentication |
| `403` | Authenticated but not authorized |
| `404` | Resource does not exist or is not visible to the caller |
| `409` | Conflict, duplicate key replay, state conflict, or concurrency conflict |
| `422` | Valid JSON that violates a business rule |
| `429` | Request rate limit, if limits are implemented |
| `503` | Approved temporary provider or operational dependency failure |

`202 Accepted` is not an error status. It may describe a successfully accepted operation whose provider verification or other asynchronous processing remains pending. Pending payment is a normal processing state and must be checked through a GET endpoint or reconciled by an authorized background/provider process.

### Stable error codes

| Code | Typical status | Meaning |
|---|---|---|
| `VALIDATION_ERROR` | `400` | Invalid JSON shape or field validation |
| `UNAUTHENTICATED` | `401` | Authentication missing or invalid |
| `FORBIDDEN` | `403` | Authentication exists but the caller is not authorized |
| `NOT_FOUND` | `404` | Resource unavailable |
| `IDEMPOTENCY_CONFLICT` | `409` | Idempotency key reused with different payload |
| `STATE_CONFLICT` | `409` | Resource state prevents the operation |
| `CONCURRENCY_CONFLICT` | `409` | Conditional update detected a stale resource |
| `PRODUCT_UNAVAILABLE` | `422` | Product or variant is unavailable |
| `INVALID_CART` | `422` | Cart is empty or contains invalid lines |
| `INSUFFICIENT_WALLET_BALANCE` | `422` | Wallet cannot cover a requested debit |
| `SUBSCRIPTION_CUTOFF_PASSED` | `422` | Cancellation/rescheduling cutoff has passed |
| `PAYMENT_NOT_CONFIRMED` | `422` | An operation requiring successful payment was attempted before provider confirmation |
| `PAYMENT_FAILED` | `422` | Verified provider payment failed |
| `PAYMENT_PROVIDER_UNAVAILABLE` | `503` | Provider cannot be reached |

Additional provider failure codes may be added without exposing provider secrets or raw credentials.

## 6. Customer and Address APIs

### Customer profile

Customer account creation and authentication endpoints are unresolved. The following resource endpoints are proposed after account authentication exists.

#### Get customer profile

`GET /api/v1/me`

- Authentication: customer
- `200`: customer profile

```json
{
  "data": {
    "id": "7f11c9a5-bf8e-4e09-9a5d-6b3a7d6df901",
    "displayName": "Sample Customer",
    "email": "customer@example.com",
    "phone": "9876543210",
    "createdAt": "2026-12-28T10:30:00Z"
  }
}
```

Email, phone, uniqueness, verification, and account recovery behavior are unresolved.

#### Update allowed profile fields

`PATCH /api/v1/me`

- Authentication: customer
- `200`: updated profile
- `400` or `422`: invalid fields
- `409`: concurrent update conflict, if conditional updates are enabled

Which fields are editable is unresolved; the initial proposal should limit this to `displayName` and approved contact fields.

### Addresses

#### List addresses

`GET /api/v1/me/addresses`

- Authentication: customer
- `200`: collection

#### Create address

`POST /api/v1/me/addresses`

- Authentication: customer
- `201`: created address
- `400` or `422`: invalid address

```json
{
  "label": "Home",
  "recipientName": "Sample Customer",
  "phone": "9876543210",
  "addressLine1": "12 Market Road",
  "addressLine2": "Apartment 4",
  "locality": "Sector 15",
  "city": "Faridabad",
  "state": "Haryana",
  "postalCode": "121001",
  "deliveryInstructions": "Call before arrival",
  "isDefault": true
}
```

Required fields and service-area/postal-code validation are unresolved. The proposed server fields follow `customer_addresses`.

#### Get address

`GET /api/v1/me/addresses/{addressId}`

#### Update address

`PATCH /api/v1/me/addresses/{addressId}`

- `200`: updated address
- `404`: address not owned or not found
- `409`: concurrent update conflict

#### Delete address

`DELETE /api/v1/me/addresses/{addressId}`

- `204`: deleted or made unavailable
- `409`: if deletion would violate an unresolved operational constraint

Existing order and subscription delivery snapshots must remain unchanged.

## 7. Product Catalogue APIs

### Public/product browsing

#### List categories

`GET /api/v1/catalogue/categories`

- Authentication: optional/public, proposed
- `200`: category collection

Categories include the confirmed recipe-based meal kits and fresh-cut vegetable preparation kits.

#### List products

`GET /api/v1/products`

- Authentication: optional/public, proposed
- Filters: `category`, `available`
- `200`: paginated products

#### Get product

`GET /api/v1/products/{productId}`

- Authentication: optional/public, proposed
- `200`: product details
- `404`: product not found or unavailable

```json
{
  "data": {
    "id": "d3a9b0f5-5f6d-4d70-a8cd-0a0a5d4f20a1",
    "category": {
      "id": "1a2d3c4e-5f60-7182-93a4-b5c6d7e8f901",
      "name": "Recipe-based meal kit",
      "slug": "recipe-meal-kits"
    },
    "name": "Example Meal Kit",
    "description": "Recipe ingredients and preparation information.",
    "includedItems": "Ingredients are shown after catalogue approval.",
    "preparationDetails": "Approved preparation information.",
    "isAvailable": true,
    "variants": [
      {
        "id": "4cb8fa4e-c1e9-4c1b-8eb8-a4fbb33b2912",
        "variantLabel": "Example 2-person option",
        "servings": 2,
        "preparationOption": "READY_TO_COOK",
        "unitPrice": {
          "amount": "499.00",
          "currency": "INR"
        },
        "isAvailable": true
      }
    ]
  }
}
```

`preparationOption` values are proposed as `FULLY_PREPARED` and `READY_TO_COOK`. The exact meaning and representation of `FULLY_PREPARED` are unresolved and must not imply cooked or ready-to-eat unless approved.

Supported serving sizes are `1`, `2`, and `4`.

Availability and service-area behavior are unresolved. An unavailable variant must not be added to a cart or submitted at checkout.

## 8. Cart APIs

The persistent-cart shape is proposed. One cart per customer is proposed.

#### Get cart

`GET /api/v1/cart`

- Authentication: customer
- `200`: cart with lines and server-calculated display totals

```json
{
  "data": {
    "id": "b8d5bb18-a0ca-4b6d-a9c4-c1ef74c2a100",
    "items": [
      {
        "id": "d64f0d6d-e5cb-4af7-a8ed-0fcf5cebd112",
        "productVariantId": "4cb8fa4e-c1e9-4c1b-8eb8-a4fbb33b2912",
        "productName": "Example Meal Kit",
        "variantLabel": "Example 2-person option",
        "servings": 2,
        "preparationOption": "READY_TO_COOK",
        "quantity": 1,
        "unitPrice": {
          "amount": "499.00",
          "currency": "INR"
        },
        "lineTotal": {
          "amount": "499.00",
          "currency": "INR"
        }
      }
    ],
    "subtotal": {
      "amount": "499.00",
      "currency": "INR"
    }
  }
}
```

#### Add or increment cart item

`POST /api/v1/cart/items`

- Authentication: customer
- `201`: created line
- `200`: existing line incremented
- `422`: unavailable or unsupported variant

```json
{
  "productVariantId": "4cb8fa4e-c1e9-4c1b-8eb8-a4fbb33b2912",
  "quantity": 1
}
```

Quantity must be greater than zero. Variant availability and serving/preparation applicability must be validated server-side.

#### Update cart item quantity

`PATCH /api/v1/cart/items/{cartItemId}`

```json
{
  "quantity": 2
}
```

- `200`: updated line
- `422`: invalid quantity
- `409`: stale cart item or concurrent update

#### Remove cart item

`DELETE /api/v1/cart/items/{cartItemId}`

- `204`: removed
- `404`: item not found

Cart reuse or clearing after checkout is unresolved.

## 9. One-Time Order APIs

### Checkout

`POST /api/v1/orders/checkout`

- Authentication: customer
- Idempotency: required with `Idempotency-Key`
- `201`: COD order created
- `202`: online order accepted with pending payment
- `400` or `422`: invalid checkout
- `409`: idempotency conflict or state conflict

Example request:

```json
{
  "addressId": "6a2b5cd7-a1e3-4f80-9c0a-44efb8a1d222",
  "paymentMethod": "COD",
  "deliveryInstructions": "Call before arrival"
}
```

The order line, address, quantity, and totals come from the server-side cart. The client must not submit arbitrary product prices or wallet balances.

**Unresolved one-time wallet usage:** Wallet usage is confirmed as optional for one-time orders. The proposed checkout contract may later expose an approved server-validated wallet option, but the exact request field, wallet priority, and whether a wallet amount can be combined with online payment or COD remain unresolved. No split-payment or payment-combination behavior is assumed here. COD and online flows remain separate from wallet top-ups and subscription wallet debits.

Online example:

```json
{
  "addressId": "6a2b5cd7-a1e3-4f80-9c0a-44efb8a1d222",
  "paymentMethod": "ONLINE"
}
```

Online checkout response:

```json
{
  "data": {
    "order": {
      "id": "d7058cc9-a123-4a33-9ff7-f7de06fe2001",
      "orderType": "ONE_TIME",
      "status": "PENDING_PAYMENT",
      "paymentMethod": "ONLINE",
      "totalAmount": {
        "amount": "499.00",
        "currency": "INR"
      }
    },
    "payment": {
      "id": "d1a55bc5-1fd7-4ab1-b8db-123456789abc",
      "status": "PENDING",
      "providerInitiation": {
        "required": true
      }
    }
  }
}
```

`providerInitiation` is a provider-neutral placeholder. Exact provider fields and checkout redirection are unresolved. The backend creates an order and pending attempt before provider initiation.

An order with `PENDING_PAYMENT` must not enter fulfilment. Fulfilment eligibility starts only after trusted server-side verification and an approved status transition.

COD and online order creation are separate server flows. COD must not create or depend on an online payment success record.

### List orders

`GET /api/v1/orders`

- Authentication: customer
- Filters: `status`, `from`, `to`
- `200`: paginated order summaries

### Get order

`GET /api/v1/orders/{orderId}`

- Authentication: customer owner
- `200`: order details and immutable item/address snapshots
- `404`: order not owned or not found

One-time orders cannot be cancelled. This cancellation rule is confirmed by `00_PRODUCT_OVERVIEW.md` and `01_REQUIREMENTS.md`. Refund and failed-delivery behavior remains unresolved.

## 10. Subscription APIs

### Create subscription

`POST /api/v1/subscriptions`

- Authentication: customer
- Idempotency: required with `Idempotency-Key`
- `201`: subscription created
- `422`: invalid items, schedule, address, or unavailable product
- `409`: duplicate submission

Example structure:

```json
{
  "items": [
    {
      "productVariantId": "4cb8fa4e-c1e9-4c1b-8eb8-a4fbb33b2912",
      "quantity": 1
    }
  ],
  "addressId": "6a2b5cd7-a1e3-4f80-9c0a-44efb8a1d222",
  "schedule": {
    "cadence": "APPROVED_CADENCE_VALUE",
    "timeZone": "Asia/Kolkata"
  },
  "deliveryInstructions": "Call before arrival"
}
```

Cadence values, recurrence format, renewal timing, end-date behavior, and daylight-saving behavior are unresolved. The example must not be interpreted as adding an approved cadence.

A subscription requires a wallet. One-time wallet use is optional and must not be inferred from a subscription.

### List subscriptions

`GET /api/v1/subscriptions`

- Authentication: customer
- Filters: `status`
- `200`: paginated subscriptions

### Get subscription

`GET /api/v1/subscriptions/{subscriptionId}`

- Authentication: customer owner
- `200`: subscription details
- `404`: not owned or not found

### Reschedule subscription

`POST /api/v1/subscriptions/{subscriptionId}/reschedule`

- Authentication: customer owner
- Idempotency: recommended with `Idempotency-Key`
- `200`: updated schedule
- `422`: cutoff passed or schedule unsupported
- `409`: stale state

Rescheduling is confirmed allowed until 12 AM before the scheduled order; the recurrence format and cadence remain unresolved.

### Cancel subscription

`POST /api/v1/subscriptions/{subscriptionId}/cancel`

- Authentication: customer owner
- Idempotency: recommended
- `200` or `204`: cancellation accepted
- `422`: cutoff passed
- `409`: already cancelled or stale state

## 11. Subscription Occurrence APIs

### List occurrences

`GET /api/v1/subscriptions/{subscriptionId}/occurrences`

- Authentication: customer owner
- Filters: `status`, `from`, `to`
- `200`: paginated occurrences

The proposed response status values are:

- `PENDING`
- `CREATED`
- `SKIPPED_INSUFFICIENT_BALANCE`
- `FAILED`

The status names and retry behavior require approval.

Example skipped occurrence:

```json
{
  "data": {
    "id": "a2f81d0a-1cb4-4e91-a333-cc71a1001001",
    "subscriptionId": "f0ac7ca8-c41f-42dd-8996-ecdcda999101",
    "scheduledFor": "2026-12-29T05:30:00Z",
    "status": "SKIPPED_INSUFFICIENT_BALANCE",
    "outcomeReason": "INSUFFICIENT_WALLET_BALANCE",
    "processedAt": "2026-12-29T05:30:01Z",
    "orderId": null
  }
}
```

### Get occurrence

`GET /api/v1/subscriptions/{subscriptionId}/occurrences/{occurrenceId}`

- Authentication: customer owner
- `200`: occurrence details and item snapshots
- `404`: occurrence not owned or not found

### Processing

Occurrence generation and processing are server-controlled. Customer and general admin endpoints must not provide a raw wallet debit or manual occurrence-order creation operation.

The scheduled application process may use an internal service or a protected system-only operational endpoint. It must:

1. Use `(subscriptionId, scheduledFor)` uniqueness.
2. Lock/claim the occurrence.
3. Lock the wallet account for sufficient balance.
4. Commit the order, occurrence state, ledger debit, and cached balance together.
5. Record `SKIPPED_INSUFFICIENT_BALANCE` with reason `INSUFFICIENT_WALLET_BALANCE` and no order or debit when insufficient.

The exact internal scheduler endpoint, retry policy, and failure outcome are unresolved and should not be exposed as a customer API. Occurrence processing uses the deterministic `(subscriptionId, scheduledFor)` identity, PostgreSQL uniqueness, and row/concurrency controls rather than a customer-generated idempotency key.

## 12. Wallet APIs

### Get wallet

`GET /api/v1/wallet`

- Authentication: customer owner
- `200`: cached balance and currency
- `404`: no wallet account yet

```json
{
  "data": {
    "balance": {
      "amount": "1250.00",
      "currency": "INR"
    }
  }
}
```

The balance is cached for efficient reads. The wallet ledger is authoritative.

### Wallet history

`GET /api/v1/wallet/transactions`

- Authentication: customer owner
- Filters: `direction`, `entryType`, `from`, `to`
- `200`: paginated append-only transaction history

Example:

```json
{
  "data": [
    {
      "id": "e312c13e-22a3-4bc3-9df1-7ad5c2e70011",
      "entryType": "SUBSCRIPTION_DEBIT",
      "direction": "DEBIT",
      "amount": {
        "amount": "499.00",
        "currency": "INR"
      },
      "balanceAfter": {
        "amount": "751.00",
        "currency": "INR"
      },
      "reference": "SUB_OCC-a2f81d0a",
      "subscriptionOccurrenceId": "a2f81d0a-1cb4-4e91-a333-cc71a1001001",
      "createdAt": "2026-12-29T05:30:01Z"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 20,
    "totalItems": 1,
    "totalPages": 1
  }
}
```

### Initiate manual top-up

`POST /api/v1/wallet/top-ups`

- Authentication: customer owner
- Idempotency: required with `Idempotency-Key`
- `201`: top-up payment attempt created
- `202`: provider initiation is pending
- `422`: invalid amount
- `503`: provider unavailable

```json
{
  "amount": {
    "amount": "1000.00",
    "currency": "INR"
  }
}
```

The top-up amount and amount limits are proposed. Approved limits and currency are unresolved.

The backend creates a local payment record for `WALLET_TOP_UP`, initiates the provider flow, and credits the ledger only after trusted provider confirmation.

### Top-up status

`GET /api/v1/wallet/top-ups/{paymentId}`

- Authentication: customer owner
- `200`: top-up attempt status
- `404`: payment not owned or not found

Customers must not expose a wallet-credit or ledger-mutation endpoint.

## 13. Payment APIs

### Initiate or replace a one-time online payment

`POST /api/v1/orders/{orderId}/payments/initiate`

- Authentication: customer owner
- Idempotency: required with `Idempotency-Key`
- `202`: provider flow initiated
- `409`: duplicate or payment already terminal
- `422`: order is not eligible or is COD

This endpoint is for retrying or initiating an online attempt, not marking an order paid.

Payment retry behavior is unresolved. The source documents do not define whether a retry creates a new payment attempt or reuses the existing attempt. The API must not choose or imply a retry model until it is approved. A retry must remain idempotent and must not duplicate the order or payment result.

### Server-side payment reconciliation

`POST /api/v1/payments/{paymentId}/reconcile`

- Authentication: approved system/admin reconciliation access only
- Idempotency: recommended
- `200`: reconciled verified status
- `202`: verification remains pending
- `422`: provider reports a verified failure
- `503`: provider unavailable

This operation is not available to ordinary customers. The backend, trusted provider callback, or approved admin/system reconciliation process calls the trusted provider verification API. A browser redirect is never sufficient. The caller does not submit a `success` or `paid` flag.

Customers must use `GET /api/v1/payments/{paymentId}` and `GET /api/v1/orders/{orderId}` to check status.

### Get payment

`GET /api/v1/payments/{paymentId}`

- Authentication: customer owner or approved admin
- `200`: provider-neutral payment attempt status
- `404`: payment not visible

Pending online payments must not set the order to successful or enter fulfilment.

### Provider callbacks

Provider callback handling is conditional on the selected provider. The endpoint may be provider-specific, such as:

`POST /api/v1/provider-webhooks/{providerName}`

The callback must be authenticated by provider signature or another approved verification mechanism. Callback payloads must not allow clients or unauthenticated callers to mark a payment successful.

Provider callback event persistence and exact signature mechanism are unresolved.

### COD

COD is represented only through the order's `paymentMethod: COD` and a COD collection payment record only if an approved operational process requires it. It must remain separate from online verification and subscription wallet debits.

## 14. Admin APIs

All admin endpoints require approved admin authentication and authorization.

### Catalogue

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/admin/products` | Search and manage the catalogue |
| `POST` | `/api/v1/admin/products` | Create a product |
| `PATCH` | `/api/v1/admin/products/{productId}` | Update product details or availability |
| `POST` | `/api/v1/admin/products/{productId}/variants` | Create a variant |
| `PATCH` | `/api/v1/admin/products/{productId}/variants/{variantId}` | Update variant, price, servings, preparation, or availability |

Exact inventory fields are unresolved. `isAvailable` alone is not inventory stock management.

### Pricing and fees

Pricing, delivery fees, discounts, and coupons are confirmed administration capabilities, but their exact API and data model are unresolved. Proposed endpoints should remain limited to:

| Method | Endpoint | Purpose |
|---|---|---|
| `GET/PATCH` | `/api/v1/admin/pricing` | Approved product-price configuration |
| `GET/PATCH` | `/api/v1/admin/delivery-fees` | Approved delivery-fee configuration |
| `GET/POST/PATCH/DELETE` | `/api/v1/admin/discounts` | Approved discounts/coupons if the founder approves this resource |

No exact pricing or coupon implementation is confirmed.

### Orders

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/admin/orders` | Paginated order queue |
| `GET` | `/api/v1/admin/orders/{orderId}` | Full order detail |
| `PATCH` | `/api/v1/admin/orders/{orderId}/status` | Approved manual status update |

Status names and allowed transitions are unresolved.

An admin update must not:

- Confirm an online payment from a client-supplied success flag
- Change an order out of `PENDING_PAYMENT` without trusted payment verification
- Cancel a one-time order

### Subscriptions

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/admin/subscriptions` | View subscriptions |
| `GET` | `/api/v1/admin/subscriptions/{subscriptionId}` | View subscription and occurrences |
| `PATCH` | `/api/v1/admin/subscriptions/{subscriptionId}/status` | Approved administrative status update |

Administrative rescheduling/cancellation rules remain unresolved. Admin APIs must not expose a raw wallet-debit operation.

### Payments

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/admin/payments` | Payment reconciliation queue |
| `GET` | `/api/v1/admin/payments/{paymentId}` | Payment detail |
| `POST` | `/api/v1/admin/payments/{paymentId}/reconcile` | Server-side provider reconciliation |

Admin APIs must not accept a status such as `SUCCESS` as the source of truth. Only approved provider verification or callback reconciliation may change a payment's verified outcome.

### Policy terms

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/policies/{policyType}` | Public approved policy terms |
| `GET` | `/api/v1/admin/policies` | Administrative policy list |
| `PUT` | `/api/v1/admin/policies/{policyType}` | Create or replace approved policy text |

Policy types and publication/versioning behavior are unresolved.

## 15. Idempotency and Concurrency

### Idempotency keys

Mutating financial or duplicate-sensitive requests must accept `Idempotency-Key`:

- Checkout
- Subscription creation
- Wallet top-up
- Online payment initiation

The following operations are excluded from customer-provided idempotency keys:

- Subscription occurrence processing, which uses deterministic occurrence identity, PostgreSQL uniqueness, and row/concurrency controls
- Payment reconciliation, which uses trusted provider callback/event identity or an approved internal reconciliation process
- Internal wallet debits, which use occurrence and ledger uniqueness

The key should be a client-generated unique UUID or another approved opaque string. The server must:

- Store the normalized operation key
- For an identical key and identical payload, return the original operation result, including the original status code and resource where applicable
- Return `409 IDEMPOTENCY_CONFLICT` if the same key is reused with a different payload
- Prevent an operation from being applied twice

Key retention and expiration are unresolved.

### Database idempotency

Required database uniqueness includes:

- `orders.checkout_idempotency_key`
- `subscription_occurrences(subscription_id, scheduled_for)`
- `orders.subscription_occurrence_id`
- `wallet_ledger_entries.reference`
- `wallet_ledger_entries.idempotency_key`
- A unique top-up payment-to-ledger link
- A unique subscription-debit occurrence-to-ledger link
- `payments.idempotency_key`
- Provider references and optional provider event references

These constraints must be implemented consistently with the current database schema.

### Wallet concurrency

Subscription debit and top-up credit must update the cached balance and append the ledger entry in one transaction. A subscription debit must lock the wallet and occurrence rows or use an equivalent conditional update. Balance cannot become negative.

The wallet ledger is authoritative; cached balance reconciliation must use the ledger.

### Payment concurrency

A duplicate provider callback or confirmation retry must claim the payment/event once and reconcile it transactionally. The same payment, order, or top-up ledger credit must not be applied twice.

### Subscription occurrence concurrency

Competing scheduler executions must use PostgreSQL uniqueness and row locking. One execution may process an occurrence; another must observe the committed state or already-held lock and not create a second order or debit.

## 16. API-to-Database Mapping

| API resource | Proposed database tables |
|---|---|
| Customer profile | `customers` |
| Addresses | `customer_addresses` |
| Catalogue category/product/variant | `product_categories`, `products`, `product_variants` |
| Cart | `carts`, `cart_items` |
| Order and order items | `orders`, `order_items` |
| Subscription | `subscriptions`, `subscription_items` |
| Occurrence | `subscription_occurrences`, `subscription_occurrence_items`, `orders`, `order_items` |
| Wallet read/history | `wallet_accounts`, `wallet_ledger_entries` |
| Top-up and online/COD payment | `payments`, optional `payment_provider_events` |
| Administrative actions | `admin_users`, `audit_events` if approved |

### Mapping rules

- The API must not expose `wallet_accounts.balance` as an independent mutable field.
- Wallet history comes from append-only `wallet_ledger_entries`; `wallet_accounts.balance` is only the cached read value.
- Orders and subscriptions use snapshot fields; catalogue IDs are references, not the sole source of historical display data.
- One shared order resource supports one-time and subscription-generated orders.
- An occurrence maps to at most one order through `orders.subscription_occurrence_id`.
- A subscription debit maps to exactly one occurrence through `wallet_ledger_entries.subscription_occurrence_id`.
- A top-up credit maps to exactly one payment through `wallet_ledger_entries.payment_id`.
- COD is a payment method and optional collection record, not an online payment verification.
- Pending online payments must not create fulfilment eligibility.
- Status fields should use stable API codes but remain proposed until approved in the database and lifecycle decisions.

## 17. Unresolved API Decisions

The following decisions must be approved before endpoint implementation. They are not confirmed by this contract.

1. Authentication mechanism and account registration/recovery flow.
2. Guest checkout and whether it is part of the MVP.
3. Admin role names and authorization permissions.
4. Final customer-visible order, subscription, occurrence, payment, and provider-event statuses.
5. Exact subscription cadence, recurrence JSON, renewal, end-date behavior, and local-time/daylight-saving rules.
6. Payment provider, redirect flow, callback/signature mechanism, retry/expiry behavior, and pending-payment expiry. Retry behavior is unresolved, including whether a retry creates a new attempt or reuses the existing attempt.
7. Final failure, refund, reversal, failed-delivery, and COD collection policies. One-time order cancellation is explicitly confirmed as not allowed; refund and failed-delivery behavior remain unresolved.
8. Tax, invoice, discount/coupon, delivery-fee, and currency rules.
9. Whether an active subscription keeps the original price or uses a later catalogue price, and whether/which one-time wallet usage combinations are approved. Split-payment behavior and wallet priority for one-time orders are unresolved.
10. Product-specific applicability of serving sizes and preparation options.
11. Inventory source and unavailable/substitution behavior.
12. Address validation, service-area/postal-code rules, delivery windows, and delivery fee behavior.
13. Notification channel/provider and retry/deduplication behavior.
14. Cart persistence, expiry, post-checkout clearing, and multiple-device behavior.
15. Idempotency key retention and error replay duration.
16. Pagination limits, sorting fields, and exact filtering fields.
17. The exact meaning of `FULLY_PREPARED` where it must not be confused with cooked or ready-to-eat food.
18. Policy types, versioning, retention, and publication behavior.
19. Whether callback/event and audit tables are included in the MVP migration.
20. ETag/version strategy and concurrency header format.
