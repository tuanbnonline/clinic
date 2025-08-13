package vn.vld.business.system.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.ForeignKey
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*
import vn.vietlife.utils.audit.SoftDeletableEntity

@Entity
@Table(name = "lis_lab_config", schema = "system")
class LabAnalyzerConfig(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID?,

    @ManyToOne(optional = false)
    @JoinColumn(foreignKey = ForeignKey(name = "fk_sys_lab_config_ref_sys_lab_analyzer"), nullable = false)
    var labAnalyzer: LabAnalyzer?,

    @Column(name = "lab_analyzer_id", insertable = false, updatable = false)
    var labAnalyzerId: UUID?,
    var labAnalyzerLisCode: String?,
    var method: String?,
    var typeConnect: String?,
    var port: String?,
    var dataBit: Int?,
    var stopBit: String?,
    var bitRate: Int?,
    var parity: String?,
    var isDtr: Boolean? = false,
    var isRts: Boolean? = false,
    ) : SoftDeletableEntity()