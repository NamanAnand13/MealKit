# MealBox REST API Contract

## Status

This document proposes a REST API contract for the MealBox MVP. It is not a confirmed implementation specification where a section says **Proposed**, **Unresolved**, or **Conditional**.

The contract follows:

- `00_PRODUCT_OVERVIEW.md`
- `01_REQUIREMENTS.md`
- `02_ARCHITECTURE.md`
- `03_DATABASE_SCHEMA.md`

It does not add or replace confirmed business rules.

The MVP API covers one-time orders paid by COD only. Online payment endpoints, request/response examples, and processing rules in this document are deferred beyond MVP and are retained only as future-scope reference. Subscription and wallet endpoints are also deferred.

## 1. API Design Overview

MealBox uses one REST API backed by the Spring Boot modular monolith and PostgreSQL. The API is resource-oriented and exposes public DTOs; database entities must not be returned directly.

The proposed top-level resources are:

- Customers and customer addresses
- Product catalogue
- Carts
- One-time orders
- Administrative catalogue, order, COD-setting, and policy operations
- Deferred beyond MVP: online payment attempts and provider operations
- Deferred beyond MVP: subscriptions, subscription occurrences, and wallet accounts/ledger

The only MVP payment method is COD. Online payments and associated APIs are not part of MVP.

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
- The server is authoritative for prices, totals, payment status, order status transitions, and availability.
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
  - Online `.../initiate` and `.../reconcile` examples are deferred beyond MVP.
  - `.../cancel` for a supported cancellation action
  - `.../reschedule` for a supported rescheduling action

Stable status and reason values use uppercase snake case where exposed in the API. Codes use uppercase snake case. One-time order statuses are `PLACED`, `CONFIRMED`, `PREPARING`, `READY_FOR_DISPATCH`, `OUT_FOR_DELIVERY`, `DELIVERED`, `REJECTED`, and `CANCELLED`. Subscription occurrence statuses remain deferred to P10/P11. Provider-specific pending statuses and fields remain deferred to P0-T06.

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
GET /api/v1/admin/orders?status=PLACED&page=1&size=20&sort=createdAt,desc
```

### Date, time, and timezone handling

- API timestamps use ISO-8601 strings in UTC, such as `2026-12-28T10:30:00Z`.
- JSON timestamps use `createdAt`, `updatedAt`, `processedAt`, and `scheduledFor` as appropriate.
- Recurrence configuration is deferred beyond MVP.
- The API must not accept a client-supplied processed or generated timestamp as authoritative.

The database stores instants in `TIMESTAMPTZ` and schedule timezone separately.

### Money representation

- API money values use decimal strings, never JSON numbers, for example `"499.00"`.
- Every monetary response includes `currency`, proposed as `INR`.
- A currency or monetary field must not be accepted from a customer as an authoritative checkout value.
- The database uses `NUMERIC(12,2)`. Currency confirmation remains unresolved.

## 3. Authentication and Authorization

**Confirmed:**

- Customers create an account to manage orders.
- Customer authentication uses a verified phone number and OTP; guest checkout is not allowed.
- The MVP uses one separate admin identity with role `ADMIN`; there is no public admin signup or role hierarchy.
- Protected APIs must enforce authentication and authorization on every request.
- Customer APIs must only access resources owned by the authenticated customer.

**Proposed mechanism:**

Spring Security should use one approved authentication mechanism for customer and admin sessions. Tokens or session cookies must use HTTPS and secure browser handling. Password credentials, if managed by MealBox, must use standard password hashing.

**Unresolved:**

- OTP provider and OTP delivery/throttling/expiry
- Session cookies versus JWTs
- Admin provisioning and MFA
- Customer account deletion

These unresolved items affect implementation mechanism, not the approved DEC-026 authentication or guest-checkout requirements. No endpoint below is confirmed merely because it is listed as a proposed REST shape.

### Customer access

- `/api/v1/me/**`
- `/api/v1/cart/**`
- `/api/v1/orders/**`
- `/api/v1/payments/**` — deferred beyond MVP

require a customer identity.

Customers may view and manage only their own profile, addresses, cart, and one-time COD orders. Payment-attempt access is deferred beyond MVP; subscription and wallet access is also deferred.

### Admin access

All `/api/v1/admin/**` endpoints require an authenticated identity assigned the approved `ADMIN` role. Fine-grained permissions are not part of the MVP.

### Proposed authorization rules

| Operation | Access |
|---|---|
| Customer profile and addresses | Customer owner |
| Cart | Customer owner |
| One-time order | Customer owner |
| Online payment initiation/reconciliation | Future scope only; not an MVP API |
| Catalogue read | Public or customer |
| Catalogue write | Approved admin |
| Order status update | Approved admin |
| Online payment reconciliation and view | Future scope only; not an MVP API |
| Policy terms update | Approved admin |

## 4. Common Response Structure

### Success

Create or update operations return `data` with the created or updated resource. Collection operations return `data` and `pagination`.

Acceptable status codes:

- `200 OK`: read or synchronous update
- `201 Created`: resource created successfully
- `202 Accepted`: accepted for asynchronous verification or processing
- `204 No Content`: successful delete or cancellation with no response body

`POST /orders/checkout` returns a created COD order for MVP. Pending online-payment responses are deferred beyond MVP.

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

`202 Accepted` is not an error status. It may describe a successfully accepted operation whose asynchronous processing remains pending. Online-payment pending states and related GET/reconciliation behavior are future scope only.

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
| `PAYMENT_NOT_CONFIRMED` | `422` | Future online-payment operation attempted before provider confirmation; not an MVP checkout error |
| `PAYMENT_FAILED` | `422` | Future online-payment provider failure; not an MVP checkout error |
| `PAYMENT_PROVIDER_UNAVAILABLE` | `503` | Future online-payment provider cannot be reached |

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
    "phone": "9876543210",
    "createdAt": "2026-12-28T10:30:00Z"
  }
}
```

Customer identity uses canonical unique phone and OTP verification approved by DEC-026. Email is excluded from the P2-T01 migration. OTP provider and detailed verification/recovery implementation are unresolved.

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
  "deliveryInstructions": "Call before arrival"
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

The order line, address, quantity, and totals come from the server-side cart. The client must not submit arbitrary product prices, totals, or payment status. The only MVP payment method is COD; checkout has no online-payment or wallet fields.

**Future-scope example only; not an MVP API contract:**

```json
{
  "addressId": "6a2b5cd7-a1e3-4f80-9c0a-44efb8a1d222",
  "paymentMethod": "ONLINE"
}
```

Future verified-online response example:

```json
{
  "data": {
    "order": {
      "id": "d7058cc9-a123-4a33-9ff7-f7de06fe2001",
      "orderType": "ONE_TIME",
      "status": "PLACED",
      "paymentMethod": "ONLINE",
      "totalAmount": {
        "amount": "499.00",
        "currency": "INR"
      }
    }
  }
}
```

Online provider initiation, pending state, callback/redirect details, retries, and expiry are deferred beyond MVP under DEC-017. This online-order contract is retained for future reference only.

COD checkout creates an order without online payment verification or payment-attempt records.

### List orders

`GET /api/v1/orders`

- Authentication: customer
- Filters: `status`, `from`, `to`
- `200`: paginated order summaries

### Get order

`GET /api/v1/orders/{orderId}`

- Authentication: customer owner
- `200`: COD order details, payment method, status timeline, and immutable item/address snapshots
- `404`: order not owned or not found

Customer cancellation of a one-time order is not permitted. Admin cancellation is a separate capability and is allowed only before `DELIVERED`. Online-paid order refund handling is deferred beyond MVP; uncollected COD requires no refund. Wallet-funded and wallet-related refund APIs are also deferred and are not available in MVP.

## 10. Subscription APIs — Deferred beyond MVP

The endpoints and examples in this section are future-scope reference only and are not part of the MVP API.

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

## 11. Subscription Occurrence APIs — Deferred beyond MVP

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

## 12. Wallet APIs — Deferred beyond MVP

No wallet balance, history, top-up, checkout, deduction, refund, or mutation endpoint is part of the MVP API.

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

The top-up amount and amount limits are proposed. Currency is INR (DEC-014); approved top-up limits remain unresolved.

The backend creates a local payment record for `WALLET_TOP_UP`, initiates the provider flow, and credits the ledger only after trusted provider confirmation.

### Top-up status

`GET /api/v1/wallet/top-ups/{paymentId}`

- Authentication: customer owner
- `200`: top-up attempt status
- `404`: payment not owned or not found

Customers must not expose a wallet-credit or ledger-mutation endpoint.

## 13. Online Payment APIs — Deferred beyond MVP

Every endpoint and behavior in this section is future-scope reference only. Do not implement online payment APIs, payment-attempt persistence, provider integrations, callbacks, reconciliation, or online refund workflows for the MVP.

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

MVP COD is represented through the order's `paymentMethod: COD`. Full cash is collected on delivery. Do not create a COD payment-attempt or collection-payment record for MVP.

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

The approved one-time lifecycle is `PLACED → CONFIRMED → PREPARING → READY_FOR_DISPATCH → OUT_FOR_DELIVERY → DELIVERED`. `REJECTED` is allowed only before `CONFIRMED`; admin cancellation is allowed only before `DELIVERED`. Intermediate statuses may be skipped only through valid transition validation. `DELIVERED`, `REJECTED`, and `CANCELLED` are terminal. Each change is recorded privately as immutable admin status history with previous status, new status, timestamp, admin identity, and optional reason.

An admin update must not:

- Confirm an online payment from a client-supplied success flag
- Create or modify an online-paid order without trusted server-side verification
- Cancel a one-time order after `DELIVERED`
- Reopen or modify a terminal order
- Use admin order modification, which is excluded from the MVP

### Subscriptions — Deferred beyond MVP

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/admin/subscriptions` | View subscriptions |
| `GET` | `/api/v1/admin/subscriptions/{subscriptionId}` | View subscription and occurrences |
| `PATCH` | `/api/v1/admin/subscriptions/{subscriptionId}/status` | Approved administrative status update |

Administrative rescheduling/cancellation rules remain unresolved. Admin APIs must not expose a raw wallet-debit operation.

### COD settings

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/admin/cod-settings` | View whether COD is enabled |
| `PATCH` | `/api/v1/admin/cod-settings` | Enable or disable COD for new orders |

Changing the COD setting does not affect existing orders. Exact API shape remains proposed.

Online payment administration and reconciliation APIs are deferred beyond MVP.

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
- Future online payment operations are deferred and are not MVP endpoints.

The following operations are excluded from customer-provided idempotency keys:

- Future online payment reconciliation, which uses trusted provider callback/event identity or an approved internal reconciliation process; not an MVP operation

Subscription and wallet operations listed in the deferred sections remain future-scope references, not MVP idempotency requirements.

The key should be a client-generated unique UUID or another approved opaque string. The server must:

- Store the normalized operation key
- For an identical key and identical payload, return the original operation result, including the original status code and resource where applicable
- Return `409 IDEMPOTENCY_CONFLICT` if the same key is reused with a different payload
- Prevent an operation from being applied twice

Key retention and expiration are unresolved.

### Database idempotency

MVP database idempotency includes:

- `orders.checkout_idempotency_key`

Payment-attempt and provider-reference uniqueness are future-scope only; no such tables or constraints are planned for MVP.

### Future online-payment concurrency

Callback deduplication and payment reconciliation are deferred beyond MVP and are not implementation requirements for checkout or order concurrency.

## 16. API-to-Database Mapping

| API resource | Proposed database tables |
|---|---|
| Customer profile | `customers` |
| Addresses | `customer_addresses` |
| Catalogue category/product/variant | `product_categories`, `products`, `product_variants` |
| Cart | `carts`, `cart_items` |
| Order and order items | `orders`, `order_items` |
| Administrative actions | `admin_users`, `audit_events` if approved |

Online-payment API/database mappings are deferred beyond MVP.

### Mapping rules

- One-time orders use snapshot fields; catalogue IDs are references, not the sole source of historical display data.
- COD is the sole MVP payment method; full cash is collected on delivery without a separate payment record.
- Status fields should use stable API codes but remain proposed until approved in the database and lifecycle decisions.

## 17. Unresolved API Decisions

The following decisions must be approved before endpoint implementation. They are not confirmed by this contract.

1. OTP provider, throttling/expiry, and session/token implementation.
2. Admin provisioning and MFA; DEC-026 establishes the one `ADMIN` role but not the provisioning mechanism.
3. **Deferred beyond MVP:** online payment/provider statuses, redirect flow, callback/signature mechanism, retry/expiry behavior, pending-payment expiry, and online refund workflow. Retry behavior is unresolved, including whether a retry creates a new attempt or reuses the existing attempt.
4. Failed-delivery, COD collection implementation, and any COD refund handling. Source-preserving online rejection/cancellation refund rules are future-scope only under DEC-037.
6. Actual GST rates and treatment, invoice policy, and service-area/delivery-fee application. The payable formula and initial ₹0 delivery fee are approved; discounts and coupons are excluded.
7. Subscription cadence/pricing and wallet payment behavior are deferred beyond MVP and are not blockers for the MVP API.
8. Product-specific applicability of serving sizes and preparation options.
9. Inventory source and unavailable/substitution behavior.
10. Address validation, service-area/postal-code rules, delivery windows, and delivery fee behavior.
11. Notification channel/provider and retry/deduplication behavior.
12. Cart persistence, expiry, post-checkout clearing, and multiple-device behavior.
13. Idempotency key retention and error replay duration.
14. Pagination limits, sorting fields, and exact filtering fields.
15. The exact meaning of `FULLY_PREPARED` where it must not be confused with cooked or ready-to-eat food.
16. Policy types, versioning, retention, and publication behavior.
17. Whether audit tables are included in an MVP migration. Provider callback/event tables are online-payment future scope and are not MVP migrations.
18. ETag/version strategy and concurrency header format.
