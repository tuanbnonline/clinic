package vn.vietlife.lisservice.business.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.LisTypeConnectEnumType
import vn.vietlife.core.config.enum.ScopeEnumType
import vn.vietlife.core.constant.lis.LisTypeConnect
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(name = "lis_lab_config", schema = "system")
class LabAnalyzerConfig(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID?,
    var labAnalyzerId: UUID?,
    var labAnalyzerLisCode: String?,
    var method: String?,
    @Type(LisTypeConnectEnumType::class)
    @Column(columnDefinition = "lis.type_connect")
    var typeConnect: LisTypeConnect?,
    var ip: String?,
    var port: String?,
    var dataBit: Int?,
    var stopBit: String?,
    var bitRate: Int?,
    var parity: String?,
    var isDtr: Boolean? = false,
    var isRts: Boolean? = false,
) : SoftDeletableEntity()

