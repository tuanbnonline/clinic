package vn.vietlife.paraclinicalservice.lab.material_use.dto.response

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import java.time.LocalDateTime
import java.util.*

interface TestResultMaterialUsedProjection {
    fun getRegisterCode(): String?
    fun getPatientName(): String?
    fun getRegisterOrderCode(): String?
    fun getServiceHeaderStatus(): ClsServiceResultHeaderStatus?
    fun getServiceResultHeaderCode(): String?
    fun getServiceResultHeaderId(): UUID?
    fun getServiceResultHeaderSignAt(): LocalDateTime?
    fun getServiceResultHeaderSignBy(): UUID?
    fun getServiceResultHeaderSignByName(): String?
    fun getStockDocumentCode(): String?
}