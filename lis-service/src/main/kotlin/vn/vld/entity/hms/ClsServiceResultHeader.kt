package vn.vld.entity.hms

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


@Entity
//@Immutable
@Table(name = "cls_service_result_header", schema = "hms")
class ClsServiceResultHeader(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    val serviceGroupId: UUID? = null,

    val orderId: UUID? = null,

    val registerOrderNumber: String? = null,

    @Column(length = 2000)
    val conclusion: String? = null,

    val practiceMethod: Long? = null,

    @Column(length = 5000)
    val description: String? = null,

    @Enumerated(EnumType.STRING)
    val status: ClsServiceResultHeaderStatus? = null,

    val note: String? = null,

    val deptOrder: Long? = null,

    val reportedBy: Long? = null,

    val reportedTime: LocalDateTime? = null,

    val signedBy: Long? = null,

    val signedTime: LocalDateTime? = null
) : BaseEntity()

enum class ClsServiceResultHeaderStatus {
    /** Khi người dùng Click vào nhận mẫu (dùng cho các xét nghiệm) */
    RECEIVED,

    /** Khi người dùng click vào Thực hiện */
    PROCESSING,

    /** Khi người dùng Click vào gửi mẫu (Với xét nghiệm đơn vị ngoài) */
    TAKE_OUT,

    /** Khi người dùng xác nhận: nhận mẫu đơn vị ngoài về */
    TAKE_IN,

    /** Khi người dùng lưu tạm */
    DRAFT,

    /** Khi người dùng Lưu kết quả hoặc xác nhận */
    CONFIRMED,

    /** Khi người dùng trả kết quả */
    COMPLETE,

    /** Khi người dùng Click hủy thực hiện */
    CANCEL
}