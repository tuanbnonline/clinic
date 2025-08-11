DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''exam_prescription_type'') THEN
    CREATE TYPE exam_prescription_type AS ENUM (''MEDICINE'',''CONSUMABLE'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''exam_prescription_status'') THEN
    CREATE TYPE exam_prescription_status AS ENUM (''PENDING'',''RELEASED'', ''NOT_PURCHASED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''exam_nursing_status'') THEN
    CREATE TYPE exam_nursing_status AS ENUM (''NOT_CARED'',''IN_PROGRESS'', ''COMPLETED'');
    END IF;
END' LANGUAGE plpgsql;



