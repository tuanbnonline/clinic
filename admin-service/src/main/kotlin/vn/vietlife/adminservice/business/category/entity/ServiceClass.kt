package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "SERVICE_CLASS", name = "Lớp dịch vụ")
@Entity
@Table(schema = "system", name = "sys_service_class")
class ServiceClass(
    val speciality: UUID? = null,
    val serviceGroup: UUID? = null,
) : ACategory(), ICategoryCanDelete