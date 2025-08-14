package vn.vietlife.outpatientservice.business.examination.dto.request

import java.util.*

class AdditionalSpecialtyRequest(
    val serviceId: UUID?,
    val serviceTypeId: UUID?,
    val serviceGroupId: UUID?,
    val serviceGroupCode: String?,
    val departmentId: UUID?,
    val doctorId: UUID?,
    val isPrimary: Boolean?,
    val finishCurrentExamination: Boolean?,
    val note: String?,
) {

}