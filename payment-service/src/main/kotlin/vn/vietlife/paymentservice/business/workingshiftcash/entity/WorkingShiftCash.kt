package vn.vietlife.paymentservice.business.workingshiftcash.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.WorkingShiftCashStatusEnumType
import vn.vietlife.core.constant.payment.WorkingShiftCashStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "WORKING_SHIFT_CASH", name = "Lưu thông tin thao tác chốt tiền mặt thu ngân đầu ca và cuối ca")
@Entity
@Table(schema = "hms", name = "working_shift_cash")
@ErrorCode("WSC")
class WorkingShiftCash(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var workingShiftId: UUID? = null, //id ca làm việc lấy từ danh mục dùng chung groupcode = WORKING_SHIFT
    var openedAt: LocalDateTime? = null, //Thời gian mở ca
    var closedAt: LocalDateTime? = null, //Thời gian đóng ca
    var closedBy: UUID? = null, //Người đóng ca
    var openedBy: UUID? = null, //Người mở ca
    var handedOverBy: UUID? = null, //Người bàn giao
    var openingCash: BigDecimal? = null, //Tiền quỹ đầu ca
    var expectedCash: BigDecimal? = null, //Tiền sổ sách cuối ca
    var actualCash: BigDecimal? = null, //Tiền thực tế cuối ca
    var officialCash: BigDecimal? = null, //Tiền chốt
    var withdrawnCash: BigDecimal? = null, //Tiền rút ra
    var remainingCash: BigDecimal? = null, //Tiền còn lại chốt ca
    var difference: BigDecimal? = null, //Tiền chênh lệch
    var openingNote: String? = null, //Ghi chú đầu ca
    var closingNote: String? = null, //Ghi chú cuối ca
    @Column(columnDefinition = "hms.working_shift_cash_status")
    @Type(WorkingShiftCashStatusEnumType::class)
    var status: WorkingShiftCashStatus? = null, //Fix enum: Đang mở/ Đã đóng
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
): BaseEntity()