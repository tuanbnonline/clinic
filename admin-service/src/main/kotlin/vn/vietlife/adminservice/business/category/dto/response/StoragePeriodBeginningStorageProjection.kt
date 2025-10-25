package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDate
import java.util.UUID

interface StoragePeriodBeginningStorageProjection {
    fun getStorageId(): UUID?
    fun getStoragePeriodId(): UUID?
    fun getValue(): String?
    fun getStartDate(): LocalDate?
    fun getEndDate(): LocalDate?
}