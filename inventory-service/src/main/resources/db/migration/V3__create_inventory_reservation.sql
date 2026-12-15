CREATE TABLE t_inventory_reservation
(
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    order_number        VARCHAR(255) NOT NULL,
    sku_code            VARCHAR(255) NOT NULL,
    quantity            INT          NOT NULL,
    status              VARCHAR(20)  NOT NULL,
    created_at          DATETIME(6)  NOT NULL,
    updated_at          DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_reservation_order_number UNIQUE (order_number),
    INDEX idx_reservation_status_created (status, created_at)
);