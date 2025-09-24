package vn.vietlife.outpatientservice.business.cls.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PostgreSQLEnumType
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


@Entity
@Table(name = "service_result_header")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ServiceResultHeader(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var code: String? = null,

    var serviceGroupId: UUID? = null,

    var registerServiceId: UUID? = null,

    var registerOrderId: UUID? = null,

    var registerOrderNumber: String? = null,

    @Column(length = 2000)
    var conclusion: String? = null,

    var practiceMethod: UUID? = null,

    @Column(length = 5000)
    var description: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "hms.cls_service_result_header_status")
    @Type(ClsServiceResultHeaderStatusEnumType::class)
    var status: ClsServiceResultHeaderStatus? = null,

    @Column(length = 5000)
    var note: String? = null,

    var deptService: UUID? = null,
    var deptSentOut: UUID? = null,
    var sentOutBy: UUID? = null,
    var sentOutAt: LocalDateTime? = null,

    @Column(length = 5000)
    var noteSentOut: String? = null,

    var reportedBy: UUID? = null,

    var reportedAt: LocalDateTime? = null,

    var signedBy: UUID? = null,

    var signedAt: LocalDateTime? = null,


    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false
) : BaseEntity() {

}

class ClsServiceResultHeaderStatusEnumType :
    PostgreSQLEnumType<ClsServiceResultHeaderStatus>(ClsServiceResultHeaderStatus::class)

enum class ClsServiceResultHeaderStatus(val value: String) {
    /** Khi người dùng Click vào nhận mẫu (dùng cho các xét nghiệm) */
    RECEIVED("Đã nhận mẫu"),

    /** Khi người dùng click vào Thực hiện */
    PROCESSING("Đang thực hiện"),

    /** Khi người dùng Click vào gửi mẫu (Với xét nghiệm đơn vị ngoài) */
    TAKE_OUT("Đã gửi mẫu đi"),

    /** Khi người dùng xác nhận: nhận mẫu đơn vị ngoài về */
    TAKE_IN("Đã nhận mẫu về"),

    /** Khi người dùng lưu tạm */
    DRAFT("Kết quả tạm"),

    /** Khi người dùng Lưu kết quả hoặc xác nhận */
    CONFIRMED("Kết quả đã xác nhận"),

    /** Khi người dùng trả kết quả */
    COMPLETE("Đã trả kết quả"),

    /** Khi người dùng Click hủy thực hiện */
    CANCEL("Hủy thực hiện");
}