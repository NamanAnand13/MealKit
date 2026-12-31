CREATE TABLE product_categories (
    id UUID NOT NULL,
    name TEXT NOT NULL,
    slug TEXT NOT NULL,
    description TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_product_categories PRIMARY KEY (id),
    CONSTRAINT uq_product_categories_name UNIQUE (name),
    CONSTRAINT uq_product_categories_slug UNIQUE (slug),
    CONSTRAINT ck_product_categories_name CHECK (name IN ('RECIPE_KIT', 'FRESH_CUT_KIT'))
);

INSERT INTO product_categories (id, name, slug)
VALUES
    ('00000000-0000-0000-0000-000000000001', 'RECIPE_KIT', 'recipe-kit'),
    ('00000000-0000-0000-0000-000000000002', 'FRESH_CUT_KIT', 'fresh-cut-kit');

CREATE TABLE products (
    id UUID NOT NULL,
    category_id UUID NOT NULL,
    name TEXT NOT NULL,
    description TEXT NOT NULL,
    included_items TEXT,
    preparation_details TEXT,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id)
        REFERENCES product_categories (id)
        ON DELETE RESTRICT
);

CREATE TABLE product_variants (
    id UUID NOT NULL,
    product_id UUID NOT NULL,
    variant_label TEXT NOT NULL,
    serving_size SMALLINT,
    weight_grams INTEGER,
    preparation_option TEXT,
    preparation_details TEXT,
    unit_price NUMERIC(12,2) NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_product_variants PRIMARY KEY (id),
    CONSTRAINT fk_product_variants_product FOREIGN KEY (product_id)
        REFERENCES products (id)
        ON DELETE RESTRICT,
    CONSTRAINT ck_product_variants_serving_size
        CHECK (serving_size IS NULL OR serving_size IN (1, 2, 4)),
    CONSTRAINT ck_product_variants_weight_grams
        CHECK (weight_grams IS NULL OR weight_grams IN (250, 500, 1000)),
    CONSTRAINT ck_product_variants_preparation_option
        CHECK (preparation_option IS NULL OR preparation_option IN ('FULLY_PREPARED', 'READY_TO_COOK')),
    CONSTRAINT ck_product_variants_unit_price
        CHECK (unit_price >= 0)
);
