package vn.vietlife.outpatientservice.business.register.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "register_outside_document")
class RegisterOutsideDocumentEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var outsideDocument: UUID? = null,
    var registerId: UUID? = null,
) : BaseEntity()