package vn.vietlife.reportservice.form.payload.projection.examination

interface RegisterProjection {
    val pid: String
    val registerCode: String
    val patientFullName: String
    val patientGender: String
    val patientAge: String
    val patientAddress: String
    val diagnosis: String
}

interface RegisterPrescriptionDetailProjection {
    val prescriptionCode: String
    val doctorName: String
    val note: String
    val pharmaName: String
    val unitName: String
    val quantity: String
    val guide: String
}