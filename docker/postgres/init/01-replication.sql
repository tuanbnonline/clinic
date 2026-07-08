-- P4: chuẩn bị streaming replication cho read-replica của report-service.
-- Tự chạy khi volume postgres MỚI; với volume có sẵn phải exec thủ công:
--   docker exec his-postgres psql -U postgres -d vld_smart_his -f /docker-entrypoint-initdb.d/01-replication.sql
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'replicator') THEN
        CREATE ROLE replicator WITH REPLICATION LOGIN PASSWORD 'Repl@654321';
    END IF;
END
$$;

SELECT pg_create_physical_replication_slot('report_replica')
WHERE NOT EXISTS (
    SELECT FROM pg_replication_slots WHERE slot_name = 'report_replica'
);
