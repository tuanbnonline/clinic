-- P3: entity Banking duoc bo sung schema='system' tuong minh -> dong bo schema_name
-- cua resource cu (truoc day rong) de registry khong tao ban ghi trung attribute
UPDATE system.sys_resource SET schema_name = 'system'
WHERE code = 'BANKING' AND schema_name = ''
  AND NOT EXISTS (SELECT 1 FROM system.sys_resource r2
                  WHERE r2.code = 'BANKING' AND r2.schema_name = 'system');

-- P3: don ban ghi his-core trung (sinh ra boi boot loi truoc khi migration chay xong):
-- ban ghi his-core chua co attribute nao la ban "rong" do registry tu tao -> xoa de don duong
DELETE FROM system.sys_resource r
WHERE r.owner_service = 'his-core'
  AND EXISTS (SELECT 1 FROM system.sys_resource o
              WHERE o.code = r.code AND o.schema_name = r.schema_name
                AND o.owner_service IN ('outpatient-service','payment-service',
                                        'pharma-service','paraclinical-service','customer-service','admin-service'))
  AND NOT EXISTS (SELECT 1 FROM system.sys_resource_attribute a WHERE a.resource_id = r.id);

-- P2 migration: chuyen quyen so huu resource ABAC tu outpatient/payment ve his-core
-- (cung pattern voi P1 platform-service; xem docs/consolidation/P1-report.md).
UPDATE system.sys_resource sr
SET owner_service = 'his-core'
WHERE sr.owner_service IN ('outpatient-service', 'payment-service',
                           'pharma-service', 'paraclinical-service', 'customer-service',
                           'admin-service') -- P3
  AND NOT EXISTS (
      SELECT 1 FROM system.sys_resource r2
      WHERE r2.code = sr.code
        AND r2.schema_name = sr.schema_name
        AND r2.owner_service = 'his-core'
  );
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




-- P3: schema.sql tu pharma-service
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

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''stock_forecast_status'') THEN
    CREATE TYPE hms.stock_forecast_status AS ENUM (''DRAFT'', ''WAITING_APPROVE'', ''APPROVED'', ''REJECTED'', ''DISTRIBUTED'');
    END IF;
END' LANGUAGE plpgsql;


DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''scope'') THEN
    CREATE TYPE hms.scope AS ENUM (''OUTPATIENT'', ''INPATIENT'', ''BOTH_IN_AND_OUT'');
    END IF;
END' LANGUAGE plpgsql;


DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''stock_document_detail_status'') THEN
    CREATE TYPE hms.stock_document_detail_status AS ENUM (''WAITING_EXPORT'', ''EXPORTED'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''pharma_template_type'') THEN
    CREATE TYPE hms.pharma_template_type AS ENUM (''OUTPATIENT_PRESCRIPTION'',
        ''INPATIENT_PRESCRIPTION'',
        ''MEDICINE_REQUEST'',
        ''SAMPLE_TRANSFER'',
        ''SAMPLE_PLAN'',
        ''SAMPLE_USAGE'');
    END IF;
END' LANGUAGE plpgsql;

DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''stock_document_type'') THEN
    CREATE TYPE hms.stock_document_type AS ENUM (''N'',
        ''X'',
        ''D'',
        ''PL'');
    END IF;
END' LANGUAGE plpgsql;


-- P3: schema.sql tu paraclinical-service
DO
'BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = ''surgery_report_status'') THEN
    CREATE TYPE surgery_report_status AS ENUM (''DRAFT'', ''FINAL'',''SIGNED'');
    END IF;
END' LANGUAGE plpgsql;
-- P3: schema.sql tu admin-service (gom bang shedlock)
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
-- P1 (ke hoach hop nhat): bang khoa phan tan ShedLock cho cac @Scheduled job
CREATE TABLE IF NOT EXISTS system.shedlock (
    name       VARCHAR(64)  NOT NULL PRIMARY KEY,
    lock_until TIMESTAMP    NOT NULL,
    locked_at  TIMESTAMP    NOT NULL,
    locked_by  VARCHAR(255) NOT NULL
);
