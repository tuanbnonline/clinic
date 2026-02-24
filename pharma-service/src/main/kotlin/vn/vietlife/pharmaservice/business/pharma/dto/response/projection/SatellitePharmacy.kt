package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import vn.vietlife.core.constant.pharma.StorageExportStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface SatellitePharmacy {
    val presCode: String?
    val stockDocumentCode: String?
    val stockDocumentId: UUID?
}

interface PendingSatellitePharmacy : SatellitePharmacy {
    val siteName: String?
    val registerCode:String?
    val patientName:String?
    val gender:String?
    val patientDob: LocalDate?
    val patientAge: Int?
    val patientAddress:String?
    val patientPhoneNumber:String?
    val doctorName:String?
    fun getIsReceived(): Boolean?
    val storageExportStatus: StorageExportStatus?
    val paymentStatus: StorageExportStatus?
    val original:String?
    val prescriptionDate: LocalDateTime?
}

interface DispenseSatellitePharmacy : SatellitePharmacy {

}

interface DeclinedSatellitePharmacy : SatellitePharmacy {

}