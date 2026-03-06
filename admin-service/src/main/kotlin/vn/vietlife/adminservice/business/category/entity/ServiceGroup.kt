package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "SERVICE_GROUP", name = "Nhóm dịch vụ")
@Entity
@Table(schema = "system", name = "sys_service_group")
class ServiceGroup(
    var typeId: UUID? = null,
    var parentId: UUID? = null,
    var sampleTypeId: UUID? = null,
    val speciality: UUID? = null,
    val resultPrintGroup: String? = null,
    val accountingReportGroup: UUID? = null,
    val clinicalReportGroup: UUID? = null,
) : ACategory(), ICategoryCanDelete