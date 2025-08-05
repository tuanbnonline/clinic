CREATE
EXTENSION IF NOT EXISTS unaccent;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''department_storage_type'') THEN
    CREATE TYPE department_storage_type AS ENUM (''MEDICATION'', ''CONSUMABLE'');
    END IF;
END' LANGUAGE plpgsql;


DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''warehouse_type'') THEN
    CREATE TYPE warehouse_type AS ENUM (''CENTRAL_WAREHOUSE'',''PHARMACY_WAREHOUSE'',''EMERGENCY_CABINET'',''SATELLITE_WAREHOUSE'');
    END IF;
END' LANGUAGE plpgsql;
