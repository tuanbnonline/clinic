package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.core.constant.ExamNursingStatus
import java.time.LocalDate
import java.time.LocalDateTime

data class ExamNursingResponse(
    var id: Long? = null,
    var registerId: String? = null,
    var examId: String? = null,
    var doctorId: Long? = null,
    var level: Long? = null,
    var note: String? = null,
    var status: ExamNursingStatus? = null,
    var detail: List<ExamNursingDetailResponse> = ArrayList()
) {
}

data class ExamNursingDetailResponse(
    var date: LocalDateTime? = null,
    var nursingId: Long? = null,
    var note: String? = null,
    var result: String? = null,
    var prescription: List<ExamNursingPrescriptionResponse> = ArrayList()
) {

}

data class ExamNursingPrescriptionResponse(
    var pharmaType: Long? = null,
    var pharmaId: Long? = null,
    var pharmaName: String? = null,
    var pharmaCode: String? = null,
    var storageId: String? = null,
    var unitId: Long? = null,
    var hasFee: Boolean? = false,
    var quantity: Int? = 0,
    var batchNumber: Long? = null,
    var batchName: String? = null,
    var expireDate: LocalDate? = null,
    var priceType: Long? = null,
    var price: Double? = null,
    var total: Double? = null
) {

}

interface ExamNursingPrescriptionProjection {
    fun getPharmaType(): Long?
    fun getPharmaId(): Long?
    fun getPharmaName(): String?
    fun getPharmaCode(): String?
    fun getStorageId(): String?
    fun getUnitId(): Long?
    fun getHasFee(): Boolean?
    fun getQuantity(): Int?
    fun getBatchNumber(): Long?
    fun getExpireDate(): LocalDate?
    fun getPriceType(): Long?
    fun getPrice(): Double?
    fun getTotal(): Double?
}