package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface PharmaTemplateDetailProjection {
    var id: UUID?
    var pharmaId: UUID?
    var pharmaName: String?
    var pharmaClass: UUID?
    var pharmaClassName: String?
    var total: Int?
    var routeId: UUID?
    var unitId: UUID?
    var guide: String?
    var morningFrequency: UUID?
    var morningQuantityPerTime: Int?
    var noonFrequency: UUID?
    var noonQuantityPerTime: Int?
    var eveningFrequency: UUID?
    var eveningQuantityPerTime: Int?
    var duration: Int?
    var note: String?
}