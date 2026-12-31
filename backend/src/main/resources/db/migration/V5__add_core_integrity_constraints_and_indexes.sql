ALTER TABLE product_variants
    ADD CONSTRAINT uq_product_variants_product_label UNIQUE (product_id, variant_label);

CREATE INDEX idx_customer_addresses_customer
    ON customer_addresses (customer_id);

CREATE INDEX idx_products_category_available
    ON products (category_id, is_available);

CREATE INDEX idx_product_variants_product_available
    ON product_variants (product_id, is_available);

CREATE INDEX idx_orders_customer_created
    ON orders (customer_id, created_at DESC);

CREATE INDEX idx_orders_status_created
    ON orders (status, created_at);
