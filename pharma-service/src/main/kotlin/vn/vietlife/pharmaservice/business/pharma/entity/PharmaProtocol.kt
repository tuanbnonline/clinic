package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "pharma_protocol")
class PharmaProtocol(
    @Id
    var id: Long? = null,
    var pharmaTemplateId: Long? = null,
    var protocolId: Long? = null,
    var priority: Int? = null,
) : BaseEntity()