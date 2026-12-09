ALTER TABLE products
    ADD CONSTRAINT uq_products_partner_sku UNIQUE (partner_id, sku);

ALTER TABLE products
    ADD CONSTRAINT chk_products_price_positive CHECK (price > 0);

ALTER TABLE products
    ADD CONSTRAINT chk_products_special_price CHECK (special_price IS NULL OR (special_price > 0 AND special_price < price));

ALTER TABLE products
    ADD CONSTRAINT chk_products_special_dates CHECK (special_price IS NULL OR (special_from IS NOT NULL AND special_to IS NOT NULL AND special_from < special_to));

CREATE INDEX idx_product_categories_product_id ON product_categories (product_id);
