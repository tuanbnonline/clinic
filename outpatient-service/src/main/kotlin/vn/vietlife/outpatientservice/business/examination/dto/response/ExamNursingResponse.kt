package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.core.constant.ExamNursingStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class ExamNursingResponse(
    var id: Long? = null,
    var registerId: String? = null,
    var examId: String? = null,
    var doctorId: UUID? = null,
    var level: UUID? = null,
    var note: String? = null,
    var status: ExamNursingStatus? = null,
    var detail: List<ExamNursingDetailResponse> = ArrayList()
) {
}

data class ExamNursingDetailResponse(
    var date: LocalDateTime? = null,
    var nursingId: UUID? = null,
    var note: String? = null,
    var result: String? = null,
    var prescription: List<ExamNursingPrescriptionResponse> = ArrayList()
) {

}

data class ExamNursingPrescriptionResponse(
    var pharmaType: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaName: String? = null,
    var pharmaCode: String? = null,
    var storageId: String? = null,
    var unitId: UUID? = null,
    var hasFee: Boolean? = false,
    var quantity: Int? = 0,
    var batchNumber: Long? = null,
    var batchName: String? = null,
    var expireDate: LocalDate? = null,
    var priceType: UUID? = null,
    var price: Double? = null,
    var total: Double? = null
) {

}

interface ExamNursingPrescriptionProjection {
    fun getPharmaType(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getStorageId(): String?
    fun getUnitId(): UUID?
    fun getHasFee(): Boolean?
    fun getQuantity(): Int?
    fun getBatchNumber(): Long?
    fun getExpireDate(): LocalDate?
    fun getPriceType(): UUID?
    fun getPrice(): Double?
    fun getTotal(): Double?
}