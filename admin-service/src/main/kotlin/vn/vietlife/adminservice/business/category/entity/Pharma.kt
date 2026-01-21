package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import jakarta.validation.constraints.NotNull
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ScopeEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@ResourceDef(code = "PHARMA", name = "Danh mục dược")
@Entity
@Table(schema = "system", name = "sys_pharma")
@ErrorCode("PHA")
class Pharma(
    var codeAccount: String? = null,
    var codeMoh: String? = null,
    var codeGlobal: String? = null,
    var codeVnIns: String? = null,
    @field:NotNull
    var pharmaType: UUID? = null,
    var pharmaClass: UUID? = null,
    @field:NotNull
    var pharmaGroup: UUID? = null,
    var pharmaCategory: UUID? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var manufacturer: UUID? = null,
    var country: UUID? = null,
    var nameAp: String? = null,
    var shortName: String? = null,
    var activePharmaIngredient: String? = null,
    var strength: String? = null,
    @field:NotNull
    var packaging: String? = null,
    @field:NotNull
    var routeId: UUID? = null,
    var ingredients: String? = null,
    @field:NotNull
    var unitStorageId: UUID? = null,
    var unitUseId: UUID? = null,
    var dosageFormsId: UUID? = null,
    var pharmaPreparation: UUID? = null,
    var useManual: String? = null,
    var prescription: Boolean? = null,
    var vnNumDoc: String? = null,
    var vnIndexDoc: String? = null,
    var vnNameDoc: String? = null,
    @Type(ScopeEnumType::class)
    @Column(columnDefinition = "hms.scope")
    var scope: Scope? = null,
    var integrationNational: Boolean? = null,
    var expireNotify: Int? = null,
    var notice: String? = null,
    @field:NotNull
    override var name: String? = null,
) : ACategory(), ICategory

//enum class Scope {
//    OUTPATIENT,         // Ngoại trú
//    INPATIENT,          // Nội trú
//    BOTH_IN_AND_OUT     // Cả nội trú và ngoại trú
//}