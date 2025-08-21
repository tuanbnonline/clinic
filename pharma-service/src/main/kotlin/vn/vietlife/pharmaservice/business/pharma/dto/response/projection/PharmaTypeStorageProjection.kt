package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface PharmaTypeStorageProjection {
    fun getPharmaId(): UUID?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getRemainQuantity(): Long?
}