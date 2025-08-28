package vn.vietlife.adminservice.business.category.dto

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Employee
import java.util.*

class BaseCategory(
    val id: UUID? = null,
    val code: String? = null,
    val name: String? = null,
    val orderNum: Int? = null,
    val parentId: UUID? = null,

    val siteId: UUID? = null,
    val isDefault: Boolean = false,
    //Category
    val groupId: UUID? = null,

    //Service
    val serviceGroupId: UUID? = null,

    //Menu
    val icon: String? = null,
    val path: String? = null,
    val treePath: String? = null,
    val component: String? = null,
    val menuGroupId: UUID? = null,
) {
    constructor(category: Category) : this(
        id = category.id,
        code = category.code,
        name = category.name,
        orderNum = category.orderNum,
        parentId = category.parentId,
        isDefault = category.isDefault,
        groupId = category.groupId,
    )

    constructor(employee: Employee) : this(
        id = employee.id,
        code = employee.code,
        name = employee.fullName,
        orderNum = employee.orderNum,
    )
}