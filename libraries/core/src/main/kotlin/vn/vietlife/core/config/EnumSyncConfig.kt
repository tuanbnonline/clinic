package vn.vietlife.core.config

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import jakarta.transaction.Transactional
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.admin.*
import vn.vietlife.core.constant.customer.*
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.file.StorageType
import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeConnect
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.core.constant.outpatient.*
import vn.vietlife.core.constant.paraclinical.*
import vn.vietlife.core.constant.payment.*
import vn.vietlife.core.constant.pharma.InventoryCheckStatus
import vn.vietlife.core.constant.pharma.StockDocumentStatus

@Deprecated(
    "Dùng EnumSyncInitializer cùng với @PostgresEnum"
)
@Component
class EnumSyncConfig(
    @PersistenceContext
    private val entityManager: EntityManager,
) {
    private final val logger: Logger = LoggerFactory.getLogger(EnumSyncConfig::class.java)


    private final val mapEnumToSync = mapOf(
        "hms.file_object_type" to ObjectType::class.java,
        "hms.file_storage_type" to StorageType::class.java,
        "system.administrative_division_type" to AdministrativeDivisionType::class.java,
        "system.question_type" to QuestionType::class.java,
        "system.storage_role" to StorageRole::class.java,
        "system.map_type_fee_cancel_return" to MapTypeFeeCancelReturn::class.java,
        "hms.appointment_status" to AppointmentStatus::class.java,
        "hms.membership_card_status" to MembershipCardStatus::class.java,
        "hms.membership_serial_status" to MembershipSerialStatus::class.java,
        "hms.voucher_status" to VoucherStatus::class.java,
        "hms.voucher_serial_status" to VoucherSerialStatus::class.java,
        "hms.customer_payment_status" to CustomerPaymentStatus::class.java,
        "hms.examination_doc_type" to ExaminationDocType::class.java,
        "hms.exam_icd_type" to ExamIcdType::class.java,
        "hms.protocol_config_type" to ProtocolConfigType::class.java,
        "hms.examination_status" to ExaminationStatus::class.java,
        "hms.scope" to Scope::class.java,
        "hms.fee_type" to FeeType::class.java,
        "hms.fee_cash_other_type" to FeeCashOtherType::class.java,
        "hms.fee_type_expense" to FeeTypeExpense::class.java,
        "hms.cultivation_status" to CultivationStatus::class.java,
        "hms.specimen_test_status" to SpecimenTestStatus::class.java,
        "hms.specimen_status" to SpecimenStatus::class.java,
        "hms.fee_status" to FeeStatus::class.java,
        "lis.type_data" to LisTypeData::class.java,
        "lis.abnormal_flag" to LisAbnormalFlag::class.java,
        "lis.type_connect" to LisTypeConnect::class.java,
        "system.employee_partner_sale_status" to EmployeePartnerSaleStatus::class.java,
        "system.medicine_interaction_type" to MedicineInteractionType::class.java,
        "system.medicine_interaction_index" to MedicineInteractionIndex::class.java,
        "system.period_type" to PeriodType::class.java,
        "hms.register_service_status" to RegisterServiceStatus::class.java,
        "hms.cls_service_result_header_status" to ClsServiceResultHeaderStatus::class.java,
        "hms.result_source" to ResultSource::class.java,
        "hms.doi_tuong_xn_soi_truc_tiep" to DoiTuongXNSoiTrucTiep::class.java,
        "hms.doi_tuong_xn_vi_sinh_vat" to DoiTuongXNViSinhVat::class.java,
        "hms.kq_khang_sinh_do" to KQKhangSinhDo::class.java,
        "hms.invoice_header_status" to InvoiceHeaderStatus::class.java,
        "hms.treatment_plan" to TreatmentPlan::class.java,
        "hms.register_order_status" to RegisterOrderStatus::class.java,
        "hms.register_order_payment_status" to RegisterOrderPaymentStatus::class.java,
        "hms.discount_reason_code" to DiscountReasonCode::class.java,
        "hms.einvoice_status" to EInvoiceStatus::class.java,
        "hms.voucher_discount_type" to VoucherDiscountType::class.java,
        "system.storage_period_beginning_status" to StoragePeriodBeginningStatus::class.java,
        "hms.inventory_check_status" to InventoryCheckStatus::class.java,
        "hms.exam_prescription_status" to ExamPrescriptionStatus::class.java,
        "hms.register_service_source" to RegisterServiceSource::class.java,
        "hms.stock_document_status" to StockDocumentStatus::class.java,
        "system.resource_policy_effect" to ResourcePolicyEffect::class.java,
        "system.resource_policy_operand_source" to ResourcePolicyOperandSource::class.java,
        "system.resource_policy_operand_type" to ResourcePolicyOperandType::class.java,
        "system.resource_policy_operator" to ResourcePolicyOperator::class.java,
        "hms.payment_transaction_type" to PaymentTransactionType::class.java,
        "hms.payment_transaction_status" to PaymentTransactionStatus::class.java,
        "hms.working_shift_cash_status" to WorkingShiftCashStatus::class.java,
        "hms.payment_transaction_method_type" to PaymentTransactionMethodType::class.java,
        "hms.payment_transaction_method_status" to PaymentTransactionMethodStatus::class.java,
        "system.service_price_detail_modified_status" to ServicePriceDetailModifiedStatus::class.java,
        "hms.register_type_policy" to RegisterTypePolicy::class.java,
        "hms.medical_document_type" to MedicalDocumentType::class.java,
        "hms.medical_document_status" to MedicalDocumentStatus::class.java,
    )


    @EventListener(ApplicationReadyEvent::class)
    @Transactional
    fun onAppReady() {
        syncEnums()
    }


    fun syncEnums() {
        mapEnumToSync.forEach {
            syncEnum(it.key, it.value)
        }
    }

    private fun syncEnum(typeName: String, enumClass: Class<out Enum<*>>) {
        val enumValues = enumClass.enumConstants.map { it.name }

        // 🔍 Kiểm tra xem ENUM TYPE đã tồn tại trong PostgreSQL chưa
        val exists = checkEnumTypeExists(typeName)

        if (!exists) {
            // 🆕 Nếu chưa có => tạo mới ENUM TYPE với tất cả giá trị Kotlin enum
            val createSql = buildString {
                append("CREATE TYPE $typeName AS ENUM (")
                append(enumValues.joinToString(",") { "'$it'" })
                append(")")
            }
            entityManager.createNativeQuery(createSql).executeUpdate()
            logger.info("Created new enum type '$typeName' with values: $enumValues")
            return
        }

        // ✅ Nếu ENUM TYPE đã tồn tại, kiểm tra và thêm các giá trị mới
        val dbValues = entityManager.createNativeQuery(
            "SELECT unnest(enum_range(NULL::$typeName))::text"
        ).resultList.filterIsInstance<String>()

        val newValues = enumValues.filterNot { dbValues.contains(it) }

        for (value in newValues) {
            try {
                entityManager.createNativeQuery(
                    """ALTER TYPE $typeName ADD VALUE IF NOT EXISTS '$value'"""
                ).executeUpdate()
                logger.info("Added new value '$value' to enum type '$typeName'")
            } catch (ex: Exception) {
                logger.info("Skip adding '$value': ${ex.message}")
            }
        }
    }

    private fun checkEnumTypeExists(typeName: String): Boolean {
        val type = typeName.substringAfter('.')
        val schema = typeName.substringBefore('.')
        val sql = """
            SELECT EXISTS (
                SELECT 1
                FROM pg_type t
                JOIN pg_namespace n ON n.oid = t.typnamespace
                WHERE t.typname = :typeName
                  AND n.nspname = :schema
                  AND t.typtype = 'e'
            )
        """.trimIndent()

        val result = entityManager.createNativeQuery(sql)
            .setParameter("typeName", type)
            .setParameter("schema", schema)
            .singleResult

        return when (result) {
            is Boolean -> result
            is String -> result == "t"
            else -> result.toString() == "t"
        }
    }
}
