package vn.vietlife.business.lis.service_lab_analyzer.dto

import java.util.*

data class UpdateServiceLabAnalyzerParam(
    var id: UUID,

    var serviceId: UUID? = null,

    var servicesLisCode: String? = null,

    var parameterId: UUID? = null,

    var parameterCode: String? = null,

    var labAnalyzerId: UUID? = null,

    var labAnalyzerLisCode: String? = null,

    var labTestCode: String? = null
)
