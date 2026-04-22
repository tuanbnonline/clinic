package vn.vietlife.paraclinicalservice.lab.material_use.dto.response

import java.util.*

interface TestResultMaterialUsedItemsProjection {
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getQuantityBase(): Double?
    fun getQuantity(): Double?
    fun getCount(): Int?
    fun getTotalQuantityBase(): Double?
    fun getTotalQuantity(): Double?
}