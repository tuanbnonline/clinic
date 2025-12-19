package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ScopeEnumType
import vn.vietlife.core.config.enum.WarehousePharmaEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.WarehouseType
import vn.vietlife.sercurity.resource.ResourceDef
import java.util.*

@ResourceDef(code = "STORAGE", name = "Danh mục kho")
@Entity
@Table(schema = "system", name = "sys_storage")
class Storage(
    var siteId: UUID? = null,
    @Type(WarehousePharmaEnumType::class)
    @Column(columnDefinition = "system.warehouse_type")
    var storageType: WarehouseType? = null,
    var storageGroup: UUID? = null,
    var isBuy: Boolean? = null,
    var areaId: UUID? = null,
    var departmentId: UUID? = null,
    @Type(ScopeEnumType::class)
    @Column(columnDefinition = "hms.scope")
    var scope: Scope? = null,
    var parentId: UUID? = null,
) : ACategory(), ICategoryCanDelete