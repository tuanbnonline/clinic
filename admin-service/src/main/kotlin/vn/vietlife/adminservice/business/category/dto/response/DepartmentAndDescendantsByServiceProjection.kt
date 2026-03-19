package vn.vietlife.adminservice.business.category.dto.response

import java.util.*

interface DepartmentAndDescendantsByServiceProjection {
    val id: UUID?
    val code: String?
    val name: String?
    val orderNum: Int?
    val siteId: UUID?
    val path: String?
    val parentId: UUID?
}