ALTER TABLE order_items
    ALTER COLUMN product_id DROP NOT NULL;

ALTER TABLE order_items
    ADD COLUMN custom_design_id BIGINT;

ALTER TABLE order_items
    ADD CONSTRAINT fk_order_items_custom_design
        FOREIGN KEY (custom_design_id)
        REFERENCES custom_designs (id);

ALTER TABLE order_items
    ADD CONSTRAINT uk_order_items_custom_design
        UNIQUE (custom_design_id);