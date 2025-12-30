package vn.vietlife.utils.abac

import org.springframework.stereotype.Component
import vn.vietlife.utils.RequestUtils

@Component
class SubjectExtractor(
    private val requestUtils: RequestUtils
) {

    fun extract(): Map<String, Any> {
        val subject = mutableMapOf<String, Any>()

        requestUtils.getUserId()?.let { subject["userId"] = it }
        requestUtils.getUsername()?.let { subject["username"] = it }

        requestUtils.getSiteId()?.let { subject["siteId"] = it }
        requestUtils.getSiteCode()?.let { subject["siteCode"] = it }

        requestUtils.getDepartmentId()?.let { subject["departmentId"] = it }
        requestUtils.getEmployeeId()?.let { subject["employeeId"] = it }

        // có thể dùng cho ABAC rule kiểu "subject.menuId == X"
        requestUtils.getMenuId()?.let { subject["menuId"] = it }

        // trace / audit
        requestUtils.getTraceId()?.let { subject["traceId"] = it }

        return subject
    }
}
