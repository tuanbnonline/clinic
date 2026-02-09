package vn.vietlife.adminservice.business.category.dto

import vn.vietlife.core.constant.admin.AdministrativeDivisionType

data class AdministrativeDivisionSearchModel(
    var keyword: String? = null,
    var types: List<AdministrativeDivisionType> = listOf(
        AdministrativeDivisionType.PROVINCE,
        AdministrativeDivisionType.DISTRICT,
        AdministrativeDivisionType.WARD
    ),
) {
    val typeNames: Array<String>
        get() = types.map { it.name }.toTypedArray()


}
