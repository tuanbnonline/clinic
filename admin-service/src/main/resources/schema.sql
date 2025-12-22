CREATE EXTENSION IF NOT EXISTS unaccent schema public;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''department_storage_type'') THEN
    CREATE TYPE system.department_storage_type AS ENUM (''MEDICATION'', ''CONSUMABLE'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''warehouse_type'') THEN
    CREATE TYPE system.warehouse_type AS ENUM (''CENTRAL_WAREHOUSE'',''PHARMACY_WAREHOUSE'',''EMERGENCY_CABINET'',''SATELLITE_WAREHOUSE'');
    END IF;
END' LANGUAGE plpgsql;

DO
'
BEGIN
IF NOT EXISTS (SELECT 1
FROM pg_constraint
WHERE conname = ''uq_sys_resource_code_schema_owner'') THEN
    ALTER TABLE system.sys_resource
        ADD CONSTRAINT uq_sys_resource_code_schema_owner
            UNIQUE (code, schema_name, owner_service);
    END IF;
END
';

DO
'
BEGIN
    IF NOT EXISTS (SELECT 1
                   FROM pg_constraint
                   WHERE conname = ''uq_sys_resource_attribute_code'') THEN
        ALTER TABLE system.sys_resource_attribute
            ADD CONSTRAINT uq_sys_resource_attribute_code
                UNIQUE (resource_id, code);
    END IF;
END
';

ALTER TABLE system.sys_resource
    ALTER COLUMN id
        SET DEFAULT gen_random_uuid();

ALTER TABLE system.sys_resource_attribute
    ALTER COLUMN id
        SET DEFAULT gen_random_uuid();