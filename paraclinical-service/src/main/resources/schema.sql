DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''surgery_report_status'') THEN
    CREATE TYPE surgery_report_status AS ENUM (''DRAFT'', ''FINAL'',''SIGNED'');
    END IF;
END' LANGUAGE plpgsql;