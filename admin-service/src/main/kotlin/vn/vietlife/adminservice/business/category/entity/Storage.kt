package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.WarehousePharmaEnumType
import vn.vietlife.core.constant.WarehouseType

@Entity
@Table(name = "sys_storage")
class Storage(
    var siteId: Long? = null,
    @Type(WarehousePharmaEnumType::class)
    @Column(columnDefinition = "warehouse_type")
    var storageType: WarehouseType? = null,
    var storageGroup: Long? = null,
    var isBuy: Boolean? = null,
    var areaId: Long? = null,
    var departmentId: Long? = null,
    var scope: Scope? = null,
    var parentId: Long? = null,
) : ACategory(), ICategoryCanDelete {

}