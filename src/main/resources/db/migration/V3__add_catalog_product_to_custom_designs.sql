ALTER TABLE custom_designs
    ADD COLUMN catalog_product_id BIGINT;

ALTER TABLE custom_designs
    ADD CONSTRAINT fk_custom_designs_catalog_product
        FOREIGN KEY (catalog_product_id)
        REFERENCES products (id);

ALTER TABLE custom_designs
    ADD CONSTRAINT uk_custom_designs_catalog_product
        UNIQUE (catalog_product_id);