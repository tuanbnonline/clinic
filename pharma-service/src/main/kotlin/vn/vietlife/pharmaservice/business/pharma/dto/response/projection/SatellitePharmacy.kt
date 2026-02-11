package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import vn.vietlife.core.constant.pharma.StorageExportStatus
import java.time.LocalDate
import java.util.UUID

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
    val patientDob: Int?
    val patientAddress:String?
    val patientPhoneNumber:String?
    val doctorName:String?
    fun getIsReceived(): Boolean?
    val storageExportStatus: StorageExportStatus?
    val paymentStatus: StorageExportStatus?
    val original:String?
    val prescriptionDate: LocalDate?
}

interface DispenseSatellitePharmacy : SatellitePharmacy {

}

interface DeclinedSatellitePharmacy : SatellitePharmacy {

}