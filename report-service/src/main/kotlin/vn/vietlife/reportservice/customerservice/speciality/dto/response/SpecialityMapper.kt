package vn.vietlife.reportservice.customerservice.speciality.dto.response

fun SpecialityProjection.toSpecialityListDTO(): SpecialityListDTO {
    return SpecialityListDTO(
        examId = this.getExamId()?.toString(),
        dayCreatedAt = this.getDayCreatedAt(),
        monthCreatedAt = this.getMonthCreatedAt(),
        yearCreatedAt = this.getYearCreatedAt(),
        siteName = this.getSiteName(),
        feeNumber = this.getFeeNumber(),
        patientFullName = this.getPatientFullName(),
        patientDateOfBirth = this.getPatientDateOfBirth(),
        genderCategoryName = this.getGenderCategoryName(),
        patientPhoneNumber = this.getPatientPhoneNumber(),
        patientFullAddress = this.getPatientFullAddress(),
        serviceName = this.getServiceName(),
        specialityServiceName = this.getSpecialityServiceName(),
        serviceComboName = this.getServiceComboName(),
        departmentName = this.getDepartmentName(),
        doctorEmployeeName = this.getDoctorEmployeeName(),
        nurseEmployeeName = this.getNurseEmployeeName(),
        resourceVisitName = this.getResourceVisitName(),
        definitiveDiagnosis = this.getDefinitiveDiagnosis(),
        icdGroupName = this.getIcdGroupName(),
        nano = this.getNano(),
        careCount = this.getCareCount(),
        detailCount = this.getDetailCount(),
        nurseLevelName = this.getNurseLevelName(),
        dayAppointmentDate = this.getDayAppointmentDate(),
        monthAppointmentDate = this.getMonthAppointmentDate(),
        yearAppointmentDate = this.getYearAppointmentDate(),
        detailList = emptyList()
    )
}
