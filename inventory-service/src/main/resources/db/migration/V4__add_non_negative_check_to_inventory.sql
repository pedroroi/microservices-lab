ALTER TABLE t_inventory
    ADD CONSTRAINT ck_inventory_quantity_non_negative CHECK (quantity >= 0);