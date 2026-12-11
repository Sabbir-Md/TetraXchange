-- Run once against the TetraXchange database before deploying the updated Order Service.
ALTER TABLE orders ADD COLUMN delivery_address VARCHAR(1024) NULL;
