package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "cls_materials_used")
class ClsMaterialsUsed(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var patientId: UUID? = null,
//    var registerId: UUID? = null,
    var registerServiceId: UUID? = null,
    var resultHeaderId: UUID? = null,
//    var servicesId: UUID? = null,
    var stockDocument: UUID? = null,
    var storageOrderId: UUID? = null,
    var storageOutId: UUID? = null,
    var priceType: UUID? = null,
    var userOrder: UUID? = null,
) : BaseEntity()