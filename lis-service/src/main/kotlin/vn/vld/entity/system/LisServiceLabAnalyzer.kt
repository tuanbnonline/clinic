package vn.vld.entity.system

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "lis_service_lab_analyzer", schema = "system")
class LisServiceLabAnalyzer(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var serviceId: UUID? = null,

    var servicesCode: String? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    var labAnalyzerId: UUID? = null,

    var labAnalyzerCode: String? = null,

    var labTestCode: String? = null,

    var isActive: Boolean = true,

    var isDeleted: Boolean = false
) : BaseEntity()
