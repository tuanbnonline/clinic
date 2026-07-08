-- P1 migration: chuyen quyen so huu resource ABAC tu 4 service cu ve platform-service
-- (sys_resource khoa theo (code, schema_name, owner_service); owner = spring.application.name).
-- Idempotent: chi cap nhat khi chua ton tai ban ghi platform-service tuong ung.
UPDATE system.sys_resource sr
SET owner_service = 'platform-service'
WHERE sr.owner_service IN ('auth-service', 'abac-service', 'file-service', 'log-service')
  AND NOT EXISTS (
      SELECT 1 FROM system.sys_resource r2
      WHERE r2.code = sr.code
        AND r2.schema_name = sr.schema_name
        AND r2.owner_service = 'platform-service'
  );

-- auth-service: enum types (schema system)
DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''user_type'') THEN
    CREATE TYPE system.user_type AS ENUM (''SYSTEM_ADMIN'',''SITE_ADMIN'',''USER'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''user_status'') THEN
        CREATE TYPE system.user_status AS ENUM (''PENDING'',''ACTIVE'',''INACTIVE'',''SUSPEND'',''LOCKED'',''DELETED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''user_locale'') THEN
        CREATE TYPE system.user_locale AS ENUM (''vi_VN'',''en_US'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''platform'') THEN
    CREATE TYPE system.platform AS ENUM (''WEB'', ''ANDROID'', ''IOS'');
    END IF;
END' LANGUAGE plpgsql;

-- file-service: enum types (schema hms)
DO 'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''file_object_type'') THEN
    CREATE TYPE hms.file_object_type AS ENUM (
        ''CANCELED'',
        ''CREATED'',
        ''EXECUTED'',
        ''PENDING'');
    END IF;
END' LANGUAGE plpgsql;

DO 'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''file_storage_type'') THEN
    CREATE TYPE hms.file_storage_type AS ENUM (
        ''LOCAL'',
        ''CLOUD'',
        ''DATABASE'');
    END IF;
END' LANGUAGE plpgsql;
