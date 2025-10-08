package vn.vietlife.business.lis.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.shared.AbnormalFlag
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


enum class SpecimenTestStatus {
    PENDING, ANALYZING, RESULTED, ERROR
}

@Entity
@Table(name = "specimen_test")
class SpecimenTest(
    @Id
    var id: UUID? = null,

    var sid: String? = null,

//    mỗi barcode liên kết với 1 item trong barcode list  specimen
    var barcode: String? = null,

    var serviceId: UUID? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    var status: String? = null,

    var resultValue: String? = null,

    var unit: String? = null,

    var normalRange: String? = null,

    @Enumerated(EnumType.STRING)
    var abnormalFlag: AbnormalFlag? = null,

    var resultTime: LocalDateTime? = null
) : BaseEntity()