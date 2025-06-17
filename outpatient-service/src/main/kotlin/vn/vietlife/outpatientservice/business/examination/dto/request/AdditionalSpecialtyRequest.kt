package vn.vietlife.outpatientservice.business.examination.dto.request

class AdditionalSpecialtyRequest(
    val serviceId: Long?,
    val serviceTypeId: Long?,
    val serviceGroupId: Long?,
    val serviceGroupCode: String?,
    val departmentId: Long?,
    val doctorId: Long?,
    val isPrimary: Boolean?,
    val finishCurrentExamination: Boolean?,
    val note: String?,
) {

}