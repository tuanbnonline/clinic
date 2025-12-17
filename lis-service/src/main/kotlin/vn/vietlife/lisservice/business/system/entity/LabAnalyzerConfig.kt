package vn.vietlife.lisservice.business.system.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "lis_lab_config", schema = "system")
class LabAnalyzerConfig(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID?,
    var labAnalyzerId: UUID?,
    var labAnalyzerLisCode: String?,
    var method: String?,
    var typeConnect: String?,
    var port: String?,
    var dataBit: Int,
    var stopBit: String,
    var bitRate: Int,
    var parity: String,
    var isDtr: Boolean? = false,
    var isRts: Boolean? = false,
) : SoftDeletableEntity()