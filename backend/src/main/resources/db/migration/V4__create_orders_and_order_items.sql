CREATE TABLE orders (
    id UUID NOT NULL,
    customer_id UUID NOT NULL,
    checkout_idempotency_key TEXT,
    order_type TEXT NOT NULL,
    subscription_occurrence_id UUID,
    customer_address_id UUID,
    delivery_recipient_name TEXT NOT NULL,
    delivery_phone TEXT NOT NULL,
    delivery_address_line1 TEXT NOT NULL,
    delivery_address_line2 TEXT,
    delivery_locality TEXT,
    delivery_city TEXT NOT NULL,
    delivery_state TEXT NOT NULL,
    delivery_postal_code TEXT NOT NULL,
    delivery_instructions TEXT,
    subtotal NUMERIC(12,2) NOT NULL,
    tax_breakdown JSONB NOT NULL,
    tax_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    delivery_fee NUMERIC(12,2) NOT NULL,
    total_amount NUMERIC(12,2) NOT NULL,
    wallet_contribution NUMERIC(12,2) NOT NULL DEFAULT 0,
    remaining_amount_due NUMERIC(12,2) NOT NULL,
    online_amount_paid NUMERIC(12,2) NOT NULL DEFAULT 0,
    cod_amount_due NUMERIC(12,2) NOT NULL DEFAULT 0,
    refund_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    refund_breakdown JSONB NOT NULL DEFAULT '[]'::jsonb,
    currency CHAR(3) NOT NULL,
    payment_method TEXT NOT NULL,
    status TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_orders PRIMARY KEY (id),
    CONSTRAINT uq_orders_checkout_idempotency_key UNIQUE (checkout_idempotency_key),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
        REFERENCES customers (id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_orders_customer_address FOREIGN KEY (customer_address_id)
        REFERENCES customer_addresses (id)
        ON DELETE SET NULL,
    CONSTRAINT ck_orders_order_type
        CHECK (order_type IN ('one_time', 'subscription')),
    CONSTRAINT ck_orders_subscription_occurrence
        CHECK (
            (order_type = 'one_time' AND subscription_occurrence_id IS NULL)
            OR (order_type = 'subscription' AND subscription_occurrence_id IS NOT NULL)
        ),
    CONSTRAINT ck_orders_subtotal CHECK (subtotal >= 0),
    CONSTRAINT ck_orders_tax_amount CHECK (tax_amount >= 0),
    CONSTRAINT ck_orders_delivery_fee CHECK (delivery_fee >= 0),
    CONSTRAINT ck_orders_total_amount CHECK (total_amount >= 0),
    CONSTRAINT ck_orders_wallet_contribution CHECK (wallet_contribution >= 0),
    CONSTRAINT ck_orders_remaining_amount_due CHECK (remaining_amount_due >= 0),
    CONSTRAINT ck_orders_online_amount_paid CHECK (online_amount_paid >= 0),
    CONSTRAINT ck_orders_cod_amount_due CHECK (cod_amount_due >= 0),
    CONSTRAINT ck_orders_refund_amount CHECK (refund_amount >= 0),
    CONSTRAINT ck_orders_currency CHECK (currency = 'INR'),
    CONSTRAINT ck_orders_payment_method
        CHECK (payment_method IN ('online', 'cod', 'wallet', 'split')),
    CONSTRAINT ck_orders_status
        CHECK (status IN (
            'PLACED',
            'CONFIRMED',
            'PREPARING',
            'READY_FOR_DISPATCH',
            'OUT_FOR_DELIVERY',
            'DELIVERED',
            'REJECTED',
            'CANCELLED'
        )),
    CONSTRAINT ck_orders_total_amount_calculation
        CHECK (subtotal + delivery_fee = total_amount)
);

CREATE TABLE order_items (
    id UUID NOT NULL,
    order_id UUID NOT NULL,
    product_id UUID,
    product_variant_id UUID,
    product_name_snapshot TEXT NOT NULL,
    product_category_snapshot TEXT NOT NULL,
    variant_label_snapshot TEXT NOT NULL,
    included_items_snapshot TEXT,
    servings_snapshot SMALLINT,
    preparation_option_snapshot TEXT,
    preparation_details_snapshot TEXT,
    quantity INTEGER NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL,
    line_total NUMERIC(12,2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_order_items PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
        REFERENCES orders (id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_order_items_product FOREIGN KEY (product_id)
        REFERENCES products (id)
        ON DELETE SET NULL,
    CONSTRAINT fk_order_items_product_variant FOREIGN KEY (product_variant_id)
        REFERENCES product_variants (id)
        ON DELETE SET NULL,
    CONSTRAINT ck_order_items_servings
        CHECK (servings_snapshot IS NULL OR servings_snapshot IN (1, 2, 4)),
    CONSTRAINT ck_order_items_preparation_option
        CHECK (
            preparation_option_snapshot IS NULL
            OR preparation_option_snapshot IN ('FULLY_PREPARED', 'READY_TO_COOK')
        ),
    CONSTRAINT ck_order_items_quantity CHECK (quantity > 0),
    CONSTRAINT ck_order_items_unit_price CHECK (unit_price >= 0),
    CONSTRAINT ck_order_items_line_total CHECK (line_total >= 0)
);
