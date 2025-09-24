package vn.vietlife.outpatientservice.business.lis.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


enum class SpecimenTestStatus(val value: String) {
    DRAFT("Tạm"), CONFIRM("Đã xác nhận"), CANCEL("Hủy")
}

@Entity
//@Immutable
@Table(name = "specimen_test")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class SpecimenTest(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var sid: String? = null,

//    mỗi barcode liên kết với 1 item trong barcode list  specimen
    var barcode: String? = null,

    var serviceId: UUID? = null,

    var servicesCode: String? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    @Enumerated(EnumType.STRING)
    var status: SpecimenTestStatus? = null,
    var typeData: String? = null,
    var unit: String? = null,
    var resultValue: String? = null,
    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false

) : BaseEntity()