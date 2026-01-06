package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.EmployeePartnerSaleStatusEnumType
import vn.vietlife.core.constant.admin.EmployeePartnerSaleStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "EMPLOYEE_PARTNER_SALE", name = "Đối tác bán hàng nhân viên")
@Entity
@Table(schema = "system", name = "sys_employee_partner_sale")
class EmployeePartnerSale(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var partnerId: UUID? = null,
    var employeeId: UUID? = null,
    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null,
    var facilityId: UUID? = null,
    @Type(EmployeePartnerSaleStatusEnumType::class)
    @Column(columnDefinition = "system.employee_partner_sale_status")
    var status: EmployeePartnerSaleStatus? = null,
    val description: String? = null,
    override var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) : BaseEntity(), ICategoryCanDelete {

}


