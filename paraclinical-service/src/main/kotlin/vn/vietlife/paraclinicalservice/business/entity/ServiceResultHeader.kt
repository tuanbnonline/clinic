package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ServiceResultHeaderStatusEnumType
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.utils.audit.SoftDeletableEntity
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

    var sendOutTo: UUID? = null,
    var sentOutAt: LocalDateTime? = null,

    @Column(length = 5000)
    var noteSentOut: String? = null,

    var instructions: String? = null,

    var reportedBy: UUID? = null,

    var reportedAt: LocalDateTime? = null,

    var signedBy: UUID? = null,

    var signedAt: LocalDateTime? = null,
) : SoftDeletableEntity()