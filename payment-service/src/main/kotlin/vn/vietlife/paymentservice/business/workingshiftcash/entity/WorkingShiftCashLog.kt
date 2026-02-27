package vn.vietlife.paymentservice.business.workingshiftcash.entity

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "WORKING_SHIFT_CASH_LOG", name = "Lưu thông tin log thao tác chốt tiền mặt thu ngân đầu ca và cuối ca")
@Entity
@Table(schema = "hms", name = "working_shift_cash_log")
@ErrorCode("WSCL")
class WorkingShiftCashLog(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var workingShiftCashId: UUID? = null, //Id ca chốt thu ngân -  working_shift_cash.id
    var actionBy: UUID? = null, //Người thao tác
    var actionAt: LocalDateTime? = null, //Thời gian thao tác
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var oldData: String? = null, //Dữ liệu trước thay đổi
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var newData: String? = null, //Dữ liệu sau thay đổi
    var ipAddress: String? = null, //Địa chỉ IP
    var deviceInfo: String? = null, //Thông tin thiết bị
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
): BaseEntity()