package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_storage")
class Storage(
    var siteId: Long? = null,
    var storageType: Long? = null,
    var storageGroup: Long? = null,
    var isBuy: Boolean? = null,
    var areaId: Long? = null,
    var departmentId: Long? = null,
    var scope: Scope? = null,
) : ACategory(), ICategoryCanDelete {

}