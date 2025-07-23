package vn.vld.business.lis.service_lab_analyzer.dto

data class UpdateServiceLabAnalyzerParam (
    var id: Long,

    var serviceId: Long? = null,

    var servicesLisCode: String? = null,

    var parameterId: Long? = null,

    var parameterCode: String? = null,

    var labAnalyzerId: Long? = null,

    var labAnalyzerLisCode: String? = null,

    var labTestCode: String? = null
)
