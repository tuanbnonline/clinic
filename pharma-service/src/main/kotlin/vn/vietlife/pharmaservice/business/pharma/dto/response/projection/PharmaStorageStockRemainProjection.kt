package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface PharmaStorageStockRemainProjection {
    var pharmaId: UUID?
    var pharmaCode: String?
    var pharmaName: String?
    var pharmaClass: UUID?
    var pharmaClassName: String?
    var remainQuantity: Double?
    var unitUseId: UUID?
    var routeId: UUID?
    var activePharmaIngredient: String?
    var strength: String?
    var packaging: String?
}