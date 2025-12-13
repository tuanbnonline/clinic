package vn.vietlife.adminservice.business.category.dto

import vn.vietlife.adminservice.business.category.entity.*
import java.util.*

open class BaseCategory(
    open val id: UUID? = null,
    open val code: String? = null,
    open val name: String? = null,
    open val orderNum: Int? = null,
    val parentId: UUID? = null,

    val siteId: UUID? = null,
    val isDefault: Boolean = false,
    //Category
    val groupId: UUID? = null,

    //Service
    val serviceGroupId: UUID? = null,
    val isOutService: Boolean? = null,

    //Service group
    val typeId: UUID? = null,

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

    constructor(department: Department) : this(
        id = department.id,
        code = department.code,
        name = department.name,
        orderNum = department.orderNum,
        siteId = department.siteId,
        path = department.path,
        parentId = department.parentId,
    )

    constructor(department: Department, site: Site) : this(
        id = department.id,
        code = department.code,
        name = department.name,
        orderNum = department.orderNum,
        siteId = site.id,
        path = department.path,
        parentId = department.parentId,
    )

    constructor(facility: Facility) : this(
        id = facility.id,
        code = facility.code,
        name = facility.name,
        orderNum = facility.orderNum,
    )

    constructor(category: ACategory) : this(
        id = category.id,
        code = category.code,
        name = category.name,
        orderNum = category.orderNum,
    )
}