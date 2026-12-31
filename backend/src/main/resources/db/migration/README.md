# Database migrations

This is Flyway's standard migration location. Versioned migrations use the `V<number>__description.sql` naming convention.

`V1__create_customers_and_addresses.sql` creates the approved customer and customer-address tables.

`V2__create_catalogue_tables.sql` creates the product categories, products, and product variants. It seeds only the two approved category rows; no products, variants, or prices are seeded.

`V3__create_cart_tables.sql` creates one cart per customer and its unique, positive-quantity product-variant lines.

`V4__create_orders_and_order_items.sql` creates order headers and catalogue-independent order-item snapshots, including payment, total, refund, and delivery-address snapshots for the one-time-order design. `subscription_occurrence_id` is nullable and reserved for possible future subscription functionality; no subscription occurrence foreign key is planned for MVP migrations.

`V5__add_core_integrity_constraints_and_indexes.sql` adds the product-specific variant-label uniqueness constraint and the documented customer-address, catalogue-browsing, and order-history indexes. The cart-line unique index already supports lookups by `cart_id`, so no duplicate cart index is added. V5 does not add deferred subscription, wallet, online-payment, provider-event, or order-status-history schema.
