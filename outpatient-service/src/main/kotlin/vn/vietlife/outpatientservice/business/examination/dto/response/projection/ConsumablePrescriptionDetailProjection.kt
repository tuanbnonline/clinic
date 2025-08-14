package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.util.*

interface ConsumablePrescriptionDetailProjection {
    fun getId(): UUID?
    fun getPrescriptionId(): UUID?
    fun getItemId(): UUID?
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