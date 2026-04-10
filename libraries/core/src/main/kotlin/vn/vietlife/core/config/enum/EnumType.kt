package vn.vietlife.core.config.enum

import org.hibernate.engine.spi.SharedSessionContractImplementor
import vn.vietlife.core.constant.*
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
import vn.vietlife.core.constant.pharma.*
import vn.vietlife.core.constant.user.Platform
import vn.vietlife.core.constant.user.UserLocale
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Types

class UserStatusEnumType : PostgreSQLEnumType<UserStatus>(UserStatus::class)

class UserTypeEnumType : PostgreSQLEnumType<UserType>(UserType::class)

class UserLocaleEnumType : PostgreSQLEnumType<UserLocale>(UserLocale::class) {
    override fun nullSafeGet(
        rs: ResultSet,
        position: Int,
        session: SharedSessionContractImplementor,
        owner: Any?,
    ): UserLocale? {
        val dbValue = rs.getString(position)
        return if (rs.wasNull() || dbValue == null) null else UserLocale.fromValue(dbValue)
    }

    override fun nullSafeSet(
        st: PreparedStatement,
        value: UserLocale?,
        index: Int,
        session: SharedSessionContractImplementor,
    ) {
        if (value == null) {
            st.setNull(index, Types.OTHER)
        } else {
            st.setObject(index, value.value, Types.OTHER)
        }
    }
}

class PlatformEnumType : PostgreSQLEnumType<Platform>(Platform::class)

class DepartmentStorageEnumType : PostgreSQLEnumType<DepartmentStorageType>(DepartmentStorageType::class)

class WarehousePharmaEnumType : PostgreSQLEnumType<WarehouseType>(WarehouseType::class)
class ExamPrescriptionStatusEnumType : PostgreSQLEnumType<ExamPrescriptionStatus>(ExamPrescriptionStatus::class)
class ExamPrescriptionTypeEnumType : PostgreSQLEnumType<ExamPrescriptionType>(ExamPrescriptionType::class)
class ExamNursingStatusEnumType : PostgreSQLEnumType<ExamNursingStatus>(ExamNursingStatus::class)

class ForecastTypeEnumType : PostgreSQLEnumType<ForecastType>(ForecastType::class)
class StockForecastingTotalTypeEnumType :
    PostgreSQLEnumType<StockForecastingTotalType>(StockForecastingTotalType::class)

class StockForecastingTotalStatusEnumType :
    PostgreSQLEnumType<StockForecastingTotalStatus>(StockForecastingTotalStatus::class)

class PharmaTransactionLogTypeEnumType : PostgreSQLEnumType<PharmaTransactionLogType>(PharmaTransactionLogType::class)

class StockDocumentStatusEnumType : PostgreSQLEnumType<StockDocumentStatus>(StockDocumentStatus::class)

class StorageExportStatusEnumType : PostgreSQLEnumType<StorageExportStatus>(StorageExportStatus::class)

class RegisterTypePolicyEnumType : PostgreSQLEnumType<RegisterTypePolicy>(RegisterTypePolicy::class)

class RegisterServiceStatusEnumType : PostgreSQLEnumType<RegisterServiceStatus>(RegisterServiceStatus::class)

class PatientResourceEnumType : PostgreSQLEnumType<PatientResource>(PatientResource::class)

class SurgeryReportStatusEnumType : PostgreSQLEnumType<SurgeryReportStatus>(SurgeryReportStatus::class)

class ExamConclusionTreatmentPlanType :
    PostgreSQLEnumType<ExamConclusionTreatmentPlan>(ExamConclusionTreatmentPlan::class)

//Outpatient
class RegisterStatusEnumType : PostgreSQLEnumType<RegisterStatus>(RegisterStatus::class)

class RegisterOrderTypeEnumType : PostgreSQLEnumType<RegisterOrderType>(RegisterOrderType::class)

class ExaminationDocTypeEnumType : PostgreSQLEnumType<ExaminationDocType>(ExaminationDocType::class)

class ExamIcdTypeEnumType : PostgreSQLEnumType<ExamIcdType>(ExamIcdType::class)

class ProtocolConfigTypeEnumType : PostgreSQLEnumType<ProtocolConfigType>(ProtocolConfigType::class)

class ExaminationStatusEnumType : PostgreSQLEnumType<ExaminationStatus>(ExaminationStatus::class)

class CultivationStatusEnumType : PostgreSQLEnumType<CultivationStatus>(CultivationStatus::class)

class SpecimenTestStatusEnumType : PostgreSQLEnumType<SpecimenTestStatus>(SpecimenTestStatus::class)

class SpecimenStatusEnumType : PostgreSQLEnumType<SpecimenStatus>(SpecimenStatus::class)

class ServiceResultTestStatusEnumType : PostgreSQLEnumType<ServiceResultTestStatus>(ServiceResultTestStatus::class)

class RegisterOrderStatusEnumType : PostgreSQLEnumType<RegisterOrderStatus>(RegisterOrderStatus::class)

class TreatmentPlanEnumType : PostgreSQLEnumType<TreatmentPlan>(TreatmentPlan::class)

class RegisterOrderPaymentStatusEnumType :
    PostgreSQLEnumType<RegisterOrderPaymentStatus>(RegisterOrderPaymentStatus::class)

//Pharma
class StockForecastStatusEnumType : PostgreSQLEnumType<StockForecastStatus>(StockForecastStatus::class)

class StockDocumentDetailStatusEnumType :
    PostgreSQLEnumType<StockDocumentDetailStatus>(StockDocumentDetailStatus::class)

class PharmaTemplateTypeEnumType : PostgreSQLEnumType<PharmaTemplateType>(PharmaTemplateType::class)

class StockDocumentTypeEnumType : PostgreSQLEnumType<StockDocumentType>(StockDocumentType::class)
class InventoryCheckStatusEnumType : PostgreSQLEnumType<InventoryCheckStatus>(InventoryCheckStatus::class)

//Common
class ScopeEnumType : PostgreSQLEnumType<Scope>(Scope::class)

//File
class ObjectTypeEnumType : PostgreSQLEnumType<ObjectType>(ObjectType::class)

class StorageTypeEnumType : PostgreSQLEnumType<StorageType>(StorageType::class)
//Admin

class AdministrativeDivisionTypeEnumType :
    PostgreSQLEnumType<AdministrativeDivisionType>(AdministrativeDivisionType::class)

class QuestionTypeEnumType : PostgreSQLEnumType<QuestionType>(QuestionType::class)

class StorageRoleEnumType : PostgreSQLEnumType<StorageRole>(StorageRole::class)

class PeriodTypeEnumType : PostgreSQLEnumType<PeriodType>(PeriodType::class)

class MapTypeFeeCancelReturnEnumType : PostgreSQLEnumType<MapTypeFeeCancelReturn>(MapTypeFeeCancelReturn::class)

class EmployeePartnerSaleStatusEnumType :
    PostgreSQLEnumType<EmployeePartnerSaleStatus>(EmployeePartnerSaleStatus::class)

class MedicineInteractionTypeEnumType : PostgreSQLEnumType<MedicineInteractionType>(MedicineInteractionType::class)

class MedicineInteractionIndexEnumType : PostgreSQLEnumType<MedicineInteractionIndex>(MedicineInteractionIndex::class)
class ServicePriceDetailModifiedStatusEnumType :
    PostgreSQLEnumType<ServicePriceDetailModifiedStatus>(ServicePriceDetailModifiedStatus::class)

//Customer
class AppointmentStatusEnumType : PostgreSQLEnumType<AppointmentStatus>(AppointmentStatus::class)

class MembershipCardStatusEnumType : PostgreSQLEnumType<MembershipCardStatus>(MembershipCardStatus::class)

class MembershipSerialStatusEnumType : PostgreSQLEnumType<MembershipSerialStatus>(MembershipSerialStatus::class)

class VoucherStatusEnumType : PostgreSQLEnumType<VoucherStatus>(VoucherStatus::class)

class VoucherSerialStatusEnumType : PostgreSQLEnumType<VoucherSerialStatus>(VoucherSerialStatus::class)
class VoucherDiscountTypeEnumType : PostgreSQLEnumType<VoucherDiscountType>(VoucherDiscountType::class)

class CustomerPaymentStatusEnumType : PostgreSQLEnumType<CustomerPaymentStatus>(CustomerPaymentStatus::class)

//Paraclinical
class ServiceResultHeaderStatusEnumType :
    PostgreSQLEnumType<ClsServiceResultHeaderStatus>(ClsServiceResultHeaderStatus::class)

class ResultSourceEnumType :
    PostgreSQLEnumType<ResultSource>(ResultSource::class)

//LAB
class DoiTuongXNSoiTrucTiepEnumType : PostgreSQLEnumType<DoiTuongXNSoiTrucTiep>(DoiTuongXNSoiTrucTiep::class)
class DoiTuongXNViSinhVatEnumType : PostgreSQLEnumType<DoiTuongXNViSinhVat>(DoiTuongXNViSinhVat::class)
class KQKhangSinhDoEnumType : PostgreSQLEnumType<KQKhangSinhDo>(KQKhangSinhDo::class)


//Payment
class FeeTypeEnumType : PostgreSQLEnumType<FeeType>(FeeType::class)

class FeeCashOtherTypeEnumType : PostgreSQLEnumType<FeeCashOtherType>(FeeCashOtherType::class)

class FeeStatusEnumType : PostgreSQLEnumType<FeeStatus>(FeeStatus::class)

class FeeTypeExpenseEnumType : PostgreSQLEnumType<FeeTypeExpense>(FeeTypeExpense::class)

class InvoiceHeaderStatusEnumType : PostgreSQLEnumType<InvoiceHeaderStatus>(InvoiceHeaderStatus::class)
class DiscountReasonCodeEnum : PostgreSQLEnumType<DiscountReasonCode>(DiscountReasonCode::class)
class EInvoiceStatusEnum : PostgreSQLEnumType<EInvoiceStatus>(EInvoiceStatus::class)
class PaymentTransactionTypeEnumType : PostgreSQLEnumType<PaymentTransactionType>(PaymentTransactionType::class)
class PaymentTransactionStatusEnumType : PostgreSQLEnumType<PaymentTransactionStatus>(PaymentTransactionStatus::class)
class WorkingShiftCashStatusEnumType : PostgreSQLEnumType<WorkingShiftCashStatus>(WorkingShiftCashStatus::class)
class PaymentTransactionMethodStatusEnumType : PostgreSQLEnumType<PaymentTransactionMethodStatus>(
    PaymentTransactionMethodStatus::class
)

class PaymentTransactionMethodTypeEnumType : PostgreSQLEnumType<PaymentTransactionMethodType>(
    PaymentTransactionMethodType::class
)

//Lis
class LisTypeDataEnumType : PostgreSQLEnumType<LisTypeData>(LisTypeData::class)
class LisAbnormalFlagEnumType : PostgreSQLEnumType<LisAbnormalFlag>(LisAbnormalFlag::class)
class LisTypeConnectEnumType : PostgreSQLEnumType<LisTypeConnect>(LisTypeConnect::class)

class StoragePeriodBeginningStatusEnumType :
    PostgreSQLEnumType<StoragePeriodBeginningStatus>(StoragePeriodBeginningStatus::class)


class RegisterServiceSourceEnumType :
    PostgreSQLEnumType<RegisterServiceSource>(RegisterServiceSource::class)

class ResourcePolicyEffectEnumType :
    PostgreSQLEnumType<ResourcePolicyEffect>(ResourcePolicyEffect::class)

class ResourcePolicyOperandSourceEnumType :
    PostgreSQLEnumType<ResourcePolicyOperandSource>(ResourcePolicyOperandSource::class)

class ResourcePolicyOperatorEnumType :
    PostgreSQLEnumType<ResourcePolicyOperator>(ResourcePolicyOperator::class)

class ResourcePolicyOperandTypeEnumType :
    PostgreSQLEnumType<ResourcePolicyOperandType>(ResourcePolicyOperandType::class)

class MedicalDocumentTypeEnumType : PostgreSQLEnumType<MedicalDocumentType>(MedicalDocumentType::class)
class MedicalDocumentStatusEnumType : PostgreSQLEnumType<MedicalDocumentStatus>(MedicalDocumentStatus::class)