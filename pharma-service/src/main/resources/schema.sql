CREATE
EXTENSION IF NOT EXISTS unaccent;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''forecast_type'') THEN
    CREATE TYPE forecast_type AS ENUM (''REQUEST'', ''SUMMARY'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''stock_forecasting_total_type'') THEN
    CREATE TYPE stock_forecasting_total_type AS ENUM (''FROM_SATELLITE'', ''FROM_CABINET'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''stock_forecasting_total_status'') THEN
    CREATE TYPE stock_forecasting_total_status AS ENUM (''WAITING_APPROVE'', ''APPROVED'', ''REJECTED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''pharma_transaction_log_type'') THEN
    CREATE TYPE pharma_transaction_log_type AS ENUM (''RECEIPT'', ''ISSUE'');
    END IF;
END' LANGUAGE plpgsql;


DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''stock_document_status'') THEN
    CREATE TYPE stock_document_status AS ENUM (''DRAFT'', ''WAITING_EXPORT'', ''EXPORTED'', ''WAITING_RECEIVE'',''RECEIVED'', ''COMPLETED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''storage_export_status'') THEN
    CREATE TYPE storage_export_status AS ENUM (''EXPORTED'', ''WAITING_EXPORT'');
    END IF;
END' LANGUAGE plpgsql;

