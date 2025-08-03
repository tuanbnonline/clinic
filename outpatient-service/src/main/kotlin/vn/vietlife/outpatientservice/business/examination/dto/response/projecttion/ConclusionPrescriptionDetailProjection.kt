package vn.vietlife.outpatientservice.business.examination.dto.response.projecttion

interface ConclusionPrescriptionDetailProjection {
    fun getId(): Long?
    fun getPrescriptionId(): Long?
    fun getPriceType(): Long?
    fun getPriceTypeName(): String?
    fun getItemId(): Long?
    fun getItemCode(): String?
    fun getItemName(): String?
    fun getDosageFrequencyId(): Long?
    fun getQtyPerDosage(): Int?
    fun getUnitUse(): Long?
    fun getUnitUseName(): String?
    fun getUnitSell(): Long?
    fun getDuringDay(): Int?
    fun getTotalQty(): Int?
    fun getRouteId(): Long?
    fun getGuideUseText(): String?
    fun getNote(): String?
}