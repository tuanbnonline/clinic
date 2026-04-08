package vn.vietlife.adminservice.business.category.entity

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ScopeEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@JsonIgnoreProperties(
    value = [
        "createdAt",
        "createdBy",
        "lastUpdatedAt",
        "lastUpdatedBy"
    ]
)
@ResourceDef(code = "SERVICE", name = "Danh mục dịch vụ")
@Entity
@Table(schema = "system", name = "sys_service")
class Service(
    var codeAccounting: String? = null,
    var codeMoh: String? = null,
    var codeVnIns: String? = null,
    var codeVnInsPrice: String? = null,
    var shortName: String? = null,
    var vnInsName: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
    var isLis: Boolean? = false,
    var isOutService: Boolean? = false,
    var speciality: UUID? = null,
    var unit: UUID? = null,
    var onTheSpot: Boolean? = null,
    var testParameter: Boolean? = false,
    var typeProcedureSurgery: UUID? = null,
    var timeProcess: Int? = null,
    @Type(ScopeEnumType::class)
    @Column(columnDefinition = "hms.scope")
    var scope: Scope? = null,
    var separatePrint: Boolean? = true,
    var isPacs: Boolean? = false,
    var maxQuantity: Int? = 1,


    var serviceClassId: UUID? = null,
    var resultPrintGroup: String? = null,
    var accountingReportGroup: UUID? = null,
    var clinicalReportGroup: UUID? = null,

    var returnResult: Boolean? = true,

    var notResult: Boolean? = true,

    ) : ACategory(), ICategoryCanDelete
