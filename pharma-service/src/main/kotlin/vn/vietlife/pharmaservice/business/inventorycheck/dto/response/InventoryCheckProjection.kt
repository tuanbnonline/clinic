package vn.vietlife.pharmaservice.business.inventorycheck.dto.response

import vn.vietlife.core.constant.pharma.InventoryCheckStatus
import java.time.LocalDate
import java.util.*

interface InventoryCheckProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getStorageId(): UUID?
    fun getStorageName(): String?
    fun getPlannedDate(): LocalDate?
    fun getActualDate(): LocalDate?
    fun getPurpose(): String?
    fun getConclusion(): String?
    fun getIsProcessed(): Boolean?
    fun getStatus(): InventoryCheckStatus?
    fun getIsDeleted(): Boolean?
    fun getAdjustType(): String?
}