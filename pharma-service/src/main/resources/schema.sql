CREATE
    EXTENSION IF NOT EXISTS unaccent;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''forecast_type'') THEN
    CREATE TYPE forecast_type AS ENUM (''REQUEST'', ''SUMMARY'');
    END IF;
END' LANGUAGE plpgsql;

