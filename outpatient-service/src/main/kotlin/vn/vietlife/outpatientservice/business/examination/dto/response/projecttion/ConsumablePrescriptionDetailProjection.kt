package vn.vietlife.outpatientservice.business.examination.dto.response.projecttion

interface ConsumablePrescriptionDetailProjection {
    fun getId(): Long?
    fun getPrescriptionId(): Long?
    fun getItemId(): Long?
    fun getItemCode(): String?
    fun getItemName(): String?
    fun getUnitUse(): Long?
    fun getUnitUseName(): String?
    fun getTotalQty(): Long?
    fun getGuideUseText(): String?
    fun getNote(): String?
    fun getBatchNumber(): String?
    fun getExpireDate(): String?
    fun getPrice(): Double?
    fun getTotalAmount(): Double?
    fun getIsFree(): Boolean?
}