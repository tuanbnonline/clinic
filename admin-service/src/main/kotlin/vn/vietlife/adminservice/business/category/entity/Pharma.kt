package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_pharma")
class Pharma(
    var codeAccount: String? = null,
    var codeMoh: String? = null,
    var codeGlobal: String? = null,
    var codeVnIns: String? = null,
    var pharmaType: String? = null,
    var pharmaClass: String? = null,
    var pharmaGroup: String? = null,
    var pharmaCategory: String? = null,
    var medType: Long? = null,
    var medGroup: Long? = null,
    var registerNumber: String? = null,
    var importNumber: String? = null,
    var manufacturer: Long? = null,
    var country: Long? = null,
    var nameAp: String? = null,
    var shortName: String? = null,
    var activePharmaIngredient: String? = null,
    var strength: String? = null,
    var packaging: String? = null,
    var routeId: Long? = null,
    var ingredients: String? = null,
    var unitStorageId: Long? = null,
    var unitUseId: Long? = null,
    var dosageFormsId: Long? = null,
    var pharmaPreparation: Long? = null,
    var useManual: String? = null,
    var prescription: Boolean? = null,
    var vnNumDoc: String? = null,
    var vnIndexDoc: String? = null,
    var vnNameDoc: String? = null,
    var scope: Scope? = null,
    var integrationNational: Boolean? = null,
    var expireNotify: Int? = null,
    var notice: String? = null,
) : ACategory(), ICategory {

}

enum class Scope {
    OUTPATIENT,         // Ngoại trú
    INPATIENT,          // Nội trú
    BOTH_IN_AND_OUT     // Cả nội trú và ngoại trú
}