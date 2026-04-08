package vn.vietlife.adminservice.business.category.dto.response

import java.util.*

interface UserProjection {
    var id: UUID?
    var userType: String?
    var employeeId: UUID?
    var userTitle: String?
    var username: String?
    var avatar: String?
    var status: String?
    var locale: String?
    var employeeName: String?
    var siteName: String?
}