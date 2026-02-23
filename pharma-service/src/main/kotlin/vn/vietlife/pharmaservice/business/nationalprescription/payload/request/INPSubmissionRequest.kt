package vn.vietlife.pharmaservice.business.nationalprescription.payload.request

import java.math.BigInteger

interface INPSubmissionRequest {
    val patientName: String
    val patientBirthDate: String?
    val patientMedicalIdentificationCode: String?
    val patientCitizenIdentificationCode: String?
    val patientWeight: Double?
    val patientGender: String?
    val patientHealthInsuranceCode: String?
    val patientGuardian: String?
    val patientAddress: String?
    val patientPhoneNumber: String?

    val note: String?
    val treatmentPlan: String?
    val instructions: String?
    val followUpDays: Int?
    val prescriptionDate: String?
}


interface INPDiagnosis {
    val icdCode: String?
    val icdName: String?
    val conclusion: String?
}

interface INPMedicationPeriod {
    val period: Int?
    val fromDate: String
    val toDate: String
    val dosesNumber: Int?
}

interface INPPrescriptionDetail {
    val medicineCode: String?
    val brandName: String?
    val medicineName: String?
    val unit: String?
    val quantity: BigInteger?
    val usage: String?
}
