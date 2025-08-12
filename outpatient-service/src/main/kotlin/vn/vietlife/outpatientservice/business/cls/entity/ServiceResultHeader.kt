package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PostgreSQLEnumType
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime


@Entity
@Table(name = "cls_service_result_header")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ServiceResultHeader(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var code: String? = null,

    var serviceGroupId: Long? = null,

    var registerOrderId: Long? = null,

    var registerOrderNumber: String? = null,

    @Column(length = 2000)
    var conclusion: String? = null,

    var practiceMethod: Long? = null,

    @Column(length = 5000)
    var description: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "cls_service_result_header_status")
    @Type(ClsServiceResultHeaderStatusEnumType::class)
    var status: ClsServiceResultHeaderStatus? = null,

    var note: String? = null,

    var deptOrder: Long? = null,

    var reportedBy: Long? = null,

    var reportedAt: LocalDateTime? = null,

    var signedBy: Long? = null,

    var signedAt: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false
) : BaseEntity() {

}

class ClsServiceResultHeaderStatusEnumType :
    PostgreSQLEnumType<ClsServiceResultHeaderStatus>(ClsServiceResultHeaderStatus::class)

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