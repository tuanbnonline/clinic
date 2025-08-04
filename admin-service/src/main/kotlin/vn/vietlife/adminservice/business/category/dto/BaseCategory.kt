package vn.vietlife.adminservice.business.category.dto

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Employee

class BaseCategory(
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val orderNum: Int? = null,
    val parentId: Long? = null,

    val siteId: Long? = null,

    //Category
    val groupId: Long? = null,

    //Service
    val serviceGroupId: Long? = null,

    //Menu
    val icon: String? = null,
    val path: String? = null,
    val treePath: String? = null,
    val component: String? = null,
    val menuGroupId: Long? = null,
) {
    constructor(category: Category) : this(
        id = category.id,
        code = category.code,
        name = category.name,
        orderNum = category.orderNum,
        parentId = category.parentId,

        groupId = category.groupId,
    )

    constructor(employee: Employee) : this(
        id = employee.id,
        code = employee.code,
        name = employee.fullName,
        orderNum = employee.orderNum,
    )
}