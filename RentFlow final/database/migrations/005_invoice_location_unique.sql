-- Garantit une seule facture par location, même si la table a été créée par une livraison précédente.
USE rentflow;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='factures' AND index_name='uq_factures_location')=0,
 'ALTER TABLE factures ADD UNIQUE INDEX uq_factures_location (location_id)', 'SELECT 1');
PREPARE rf_stmt FROM @ddl; EXECUTE rf_stmt; DEALLOCATE PREPARE rf_stmt;
