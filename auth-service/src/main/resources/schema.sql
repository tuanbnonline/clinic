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