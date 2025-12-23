package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "pharma_protocol")
class PharmaProtocol(
    @Id
    var id: UUID? = null,
    var pharmaTemplateId: UUID? = null,
    var protocolId: UUID? = null,
    var priority: Int? = null,
) : BaseEntity()