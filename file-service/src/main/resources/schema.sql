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

