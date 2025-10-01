package vn.vietlife.business.system.service_lab_analyzer

import java.util.UUID

open class ServiceLabAnalyzerRequest {
    var id: UUID? = null

    var serviceId: UUID? = null

    var servicesCode: String? = null

    var parameterId: UUID? = null

    var parameterCode: String? = null

    var labAnalyzerId: UUID? = null

    var labAnalyzerCode: String? = null

    var labTestCode: String? = null
}

class ServiceLabAnalyzerResponse : ServiceLabAnalyzerRequest() {
    var parameterName: String? = null
}
