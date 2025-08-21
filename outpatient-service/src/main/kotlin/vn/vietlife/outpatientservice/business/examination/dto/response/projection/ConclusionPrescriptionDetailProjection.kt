package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.util.*

interface ConclusionPrescriptionDetailProjection {
    fun getId(): UUID?
    fun getPrescriptionId(): UUID?
    fun getPriceType(): Long?
    fun getPriceTypeName(): String?
    fun getItemId(): UUID?
    fun getItemCode(): String?
    fun getItemName(): String?
    fun getDosageFrequencyId(): UUID?
    fun getQtyPerDosage(): Int?
    fun getUnitUse(): Long?
    fun getUnitUseName(): String?
    fun getUnitSell(): Long?
    fun getDuringDay(): Int?
    fun getTotalQty(): Int?
    fun getRouteId(): UUID?
    fun getGuideUseText(): String?
    fun getNote(): String?
}