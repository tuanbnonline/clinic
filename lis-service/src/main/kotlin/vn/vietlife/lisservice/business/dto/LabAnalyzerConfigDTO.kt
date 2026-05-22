package vn.vietlife.lisservice.business.dto

import vn.vietlife.core.constant.lis.LisTypeConnect
import java.util.*

data class LabAnalyzerConfigResult(
    var id: UUID? = null,
    var labAnalyzerId: UUID? = null,
    var labAnalyzerLisCode: String? = null,
    var method: String? = null,
    var typeConnect: LisTypeConnect? = null,
    var port: String? = null,
    var dataBit: Int? = null,
    var stopBit: String? = null,
    var bitRate: Int? = null,
    var parity: String? = null,
    var isDtr: Boolean? = false,
    var isRts: Boolean? = false,
)

class CreationLabAnalyzerConfigParam(
    var labAnalyzerId: UUID? = null,
    var labAnalyzerLisCode: String? = null,
)

class UpdateLabAnalyzerConfigParam(
    val typeConnect: LisTypeConnect,
    val ip:String?,
    val port: String?,
    val dataBit: Int?,
    val parity: String?,
    val bitRate: Int?,
    val stopBit: String?,
    val isDtr: Boolean?,
    val isRts: Boolean?,
)