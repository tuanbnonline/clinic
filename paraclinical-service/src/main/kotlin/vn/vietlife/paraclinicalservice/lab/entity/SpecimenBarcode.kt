package vn.vietlife.paraclinicalservice.lab.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
//@Immutable
@Table(schema = "hms", name = "specimen_barcode")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class SpecimenBarcode(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var sid: String? = null,

    var registerServiceId: UUID? = null,

    var barcode: String? = null,
) : SoftDeletableEntity()