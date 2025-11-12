package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ServiceResultHeaderStatusEnumType
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

//
//@Entity
//@Table(name = "service_result_header")
//@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//class ServiceResultHeader(
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    var id: UUID? = null,
//
//    var code: String? = null,
//
//    var serviceGroupId: UUID? = null,
//
//    var registerServiceId: UUID? = null,
//
//    var registerOrderId: UUID? = null,
//
//    var registerOrderNumber: String? = null,
//
//    @Column(length = 2000)
//    var conclusion: String? = null,
//
//    var practiceMethod: UUID? = null,
//
//    @Column(length = 5000)
//    var description: String? = null,
//
//    @Column(columnDefinition = "hms.cls_service_result_header_status")
//    @Type(ClsServiceResultHeaderStatusEnumType::class)
//    var status: ClsServiceResultHeaderStatus? = null,
//
//    var note: String? = null,
//
//    var deptService: UUID? = null,
//
//    var reportedBy: UUID? = null,
//
//    var reportedAt: LocalDateTime? = null,
//
//    var signedBy: UUID? = null,
//
//    var signedAt: LocalDateTime? = null,
//
//    var deptSentOut : UUID? = null,
//
//    var userSentOut : UUID? = null,
//
//    var noteSentOut : String? = null,
//
//    var isActive: Boolean? = true,
//    var isDeleted: Boolean? = false,
//) : BaseEntity()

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
    @Type(ServiceResultHeaderStatusEnumType::class)
    var status: ClsServiceResultHeaderStatus? = null,

    @Column(length = 5000)
    var note: String? = null,

    var deptService: UUID? = null,

    var instructions: String? = null,

    var reportedBy: UUID? = null,

    var reportedAt: LocalDateTime? = null,

    var signedBy: UUID? = null,

    var signedAt: LocalDateTime? = null,

    var sentBy: UUID? = null, //Người gửi
    var sentOutFrom: UUID? = null, //Id nơi (phòng) gửi kết quả ngoài
    var sentOutTo: UUID? = null, //Id  nơi gửi đến kq ngoài
    var sentOutAt: LocalDateTime? = null, //Thời gian gửi ngoài

    var receivedIn: UUID? = null, //Id nơi(phòng) nhận kết quả
    @Column(length = 5000)
    var noteSentOut: String? = null, //Ghi chú gửi kq ngoài

    var isSentOut: Boolean? = false, //Có phải gửi ngoài?
) : SoftDeletableEntity()