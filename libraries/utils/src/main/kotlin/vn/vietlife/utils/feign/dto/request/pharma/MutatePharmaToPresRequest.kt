package vn.vietlife.utils.feign.dto.request.pharma

import vn.vietlife.utils.feign.dto.response.ExamResponse
import vn.vietlife.utils.feign.dto.response.PatientFeignResponse
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*


data class AddNewPharmaFromPresRequest(
    val exam: ExamResponse = ExamResponse(),
    var presId: UUID,
    var storageId: UUID,

    //Dược đã được phân lô
    val distributedPharma: List<AddNewPharmaToPres>,
    val patient: PatientFeignResponse? = null,
) {

}

data class DeletePharmaFromPresRequest(
    val pharma: DeletePharmaFromPres,
    var presId: UUID,

    ) {

}

data class AddNewPharmaToPres(
    var pharmaId: UUID,
    var storageId: UUID,
    var quantity: Double,
    var requestQuantity: Double,
    var presDetailId: UUID,
    var batchNumber: String,

    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var docRef: UUID? = null,
    var docDate: LocalDate? = null,
    var expireDate: LocalDate? = null,


    //More info
    var unitSell: UUID? = null,
    var unitUse: UUID? = null,
    var guideUseText: String? = null,
    var note: String? = null,

    var morningDosageFrequencyId: UUID? = null,
    var morningQtyPerDosage: Double? = null,
    var noonDosageFrequencyId: UUID? = null,
    var noonQtyPerDosage: Double? = null,
    var eveningDosageFrequencyId: UUID? = null,
    var eveningQtyPerDosage: Double? = null,

    var routeId: UUID? = null,
    var duringDay: Double? = null,
)

data class DeletePharmaFromPres(
    var pharmaId: UUID,
    var storageId: UUID,
    var quantity: Double,
    var batchNumber: String,
    var presDetailId: UUID,
)
