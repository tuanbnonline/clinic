package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.request.SearchCollaboratingDoctorRequest
import vn.vietlife.core.constant.FixedCategoryCode
import java.util.*

@Repository
interface EmployeeRepositoryCustom {

    fun buildExportSql(
        search: SearchCollaboratingDoctorRequest,
        hasAllowedIds: Boolean,
        allowIds: List<UUID>,
        hrGroupCode: String = FixedCategoryCode.HR_GROUP_COLLABORATING_CODE.code,
        proTitleCode: String = FixedCategoryCode.EMPLOYEE_DOCTOR_TITLE_CODE.code,
    ): Pair<String, List<Any>>

}