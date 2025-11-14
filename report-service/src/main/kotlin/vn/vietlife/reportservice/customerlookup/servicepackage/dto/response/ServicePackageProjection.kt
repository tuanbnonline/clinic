package vn.vietlife.reportservice.customerlookup.servicepackage.dto.response

import java.time.LocalDate

interface ServicePackageProjection {
    fun getServiceComboName(): String?
    fun getPriceSell(): String?
    fun getEmployeeName(): String?
    fun getContractTime(): LocalDate?
    fun getActiveTime(): LocalDate?
    fun getExpireTime(): LocalDate?
    fun getStatus(): String?
}