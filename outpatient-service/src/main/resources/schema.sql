DO 'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''register_order_status'') THEN
    CREATE TYPE hms.register_order_status AS ENUM (
        ''CANCELED'',
        ''CREATED'',
        ''EXECUTED'',
        ''PENDING'');
    END IF;
END' LANGUAGE plpgsql;

DO 'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''cls_service_result_header_status'') THEN
    CREATE TYPE hms.cls_service_result_header_status AS ENUM (
        ''CANCEL'',
        ''COMPLETE'',
        ''CONFIRMED'',
        ''DRAFT'',
        ''PROCESSING'',
        ''RECEIVED'',
        ''TAKE_IN'',
        ''TAKE_OUT'');
    END IF;
END' LANGUAGE plpgsql;

DO 'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''service_result_test_status'') THEN
    CREATE TYPE hms.service_result_test_status AS ENUM (
        ''CANCEL'',
        ''CONFIRM'',
        ''DRAFT'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''exam_prescription_type'') THEN
    CREATE TYPE hms.exam_prescription_type AS ENUM (''MEDICINE'',''CONSUMABLE'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''exam_prescription_status'') THEN
    CREATE TYPE hms.exam_prescription_status AS ENUM (''PENDING'',''RELEASED'', ''NOT_PURCHASED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''exam_nursing_status'') THEN
    CREATE TYPE hms.exam_nursing_status AS ENUM (''NOT_CARED'',''IN_PROGRESS'', ''COMPLETED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''register_type_policy'') THEN
    CREATE TYPE hms.register_type_policy AS ENUM (''PROMOTION_PROGRAM'',''PRICE_POLICY'', ''VOUCHER'', ''MEMBERSHIP_CARD'', ''SERVICE_COMBO'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''register_service_status'') THEN
    CREATE TYPE hms.register_service_status AS ENUM (''CREATED'',''PENDING_PAYMENT'', ''PENDING_EXECUTION'', ''CANCELED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''patient_resource'') THEN
    CREATE TYPE hms.patient_resource AS ENUM (''CLINIC_SYSTEM'',''PHARMACY_SYSTEM'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''register_status'') THEN
    CREATE TYPE hms.register_status AS ENUM (''NEW'',
        ''IN_EXAMINATION'',
        ''WAITING_FOR_LAB'',
        ''WAITING_FOR_CONCLUSION'',
        ''IN_LAB_PROCESS'',
        ''COMPLETED'',
        ''FINISHED'',
        ''CANCELED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''register_order_type'') THEN
    CREATE TYPE hms.register_order_type AS ENUM (''BY_REGISTER'',
        ''BY_PATIENT'');
    END IF;
END' LANGUAGE plpgsql;



