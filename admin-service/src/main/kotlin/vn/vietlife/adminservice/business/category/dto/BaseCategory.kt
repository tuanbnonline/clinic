package vn.vietlife.adminservice.business.category.dto

import vn.vietlife.adminservice.business.category.entity.*
import java.util.*

open class BaseCategory(
    open var id: UUID? = null,
    open var code: String? = null,
    open var name: String? = null,
    open var orderNum: Int? = null,
    var parentId: UUID? = null,

    var siteId: UUID? = null,
    var isDefault: Boolean = false,
    //Category
    var groupId: UUID? = null,

    //Service
    var serviceGroupId: UUID? = null,
    var isOutService: Boolean? = null,

    //Service group
    var typeId: UUID? = null,
    var speciality: UUID? = null,

    //Menu
    var icon: String? = null,
    var path: String? = null,
    var treePath: String? = null,
    var component: String? = null,
    var menuGroupId: UUID? = null,

    var phone: String? = null,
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
    ) {
        when (category) {
            is Category -> {
                parentId = category.parentId
                isDefault = category.isDefault
                groupId = category.groupId
            }

            is Department -> {
                parentId = category.parentId
                siteId = category.siteId
                path = category.path
            }

            is Employee -> {
                name = category.fullName
                phone = category.phone
            }
        }
    }


}