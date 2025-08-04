package vn.vld.business.system.lab_analyzer_config

data class LabAnalyzerConfigResult(
    var id: Long? = null,
    var labAnalyzerId: Long? = null,
    var labAnalyzerLisCode: String? = null,
    var method: String? = null,
    var typeConnect: String? = null,
    var port: String? = null,
    var dataBit: Int? = null,
    var stopBit: String? = null,
    var bitRate: Int? = null,
    var parity: String? = null,
    var isDtr: Boolean? = false,
    var isRts: Boolean? = false,
)


class CreationLabAnalyzerConfigParam(

)


class UpdateLabAnalyzerConfigParam(
    val port: String?,
    val dataBit: Int?,
    val parity: String?,
    val bitRate: Int?,
    val stopBit: String?,
    val isDtr: Boolean?,
    val isRts: Boolean?,
)