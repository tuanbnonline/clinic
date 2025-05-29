package vn.vietlife.adminservice.business.category.dto

import vn.vietlife.adminservice.business.category.entity.Category

class BaseCategory(
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val orderNum: Int? = null,
    val parentId: Long? = null,

    //Category
    val groupId: Long? = null,

    //Service
    val serviceGroupId: Long? = null,
) {
    constructor(category: Category) : this(
        id = category.id,
        code = category.code,
        name = category.name,
        orderNum = category.orderNum,
        parentId = category.parentId,

        groupId = category.groupId,
    )
}