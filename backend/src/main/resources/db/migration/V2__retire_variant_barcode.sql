-- Prevent a concurrent write between the safety check and column removal.
LOCK TABLE product_variants IN ACCESS EXCLUSIVE MODE;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM product_variants WHERE barcode IS NOT NULL) THEN
        RAISE EXCEPTION 'Export and clear populated variant barcodes before applying V2. SKU mappings must be preserved.';
    END IF;
END $$;

ALTER TABLE product_variants DROP COLUMN barcode;
