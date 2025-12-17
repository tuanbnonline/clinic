package vn.vietlife.lisservice.business.system.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "lis_service_lab_analyzer", schema = "system")
class LisServiceLabAnalyzer(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var serviceId: UUID? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    var labAnalyzerId: UUID? = null,

    var labAnalyzerCode: String? = null,

    var labTestCode: String? = null,
) : SoftDeletableEntity()
