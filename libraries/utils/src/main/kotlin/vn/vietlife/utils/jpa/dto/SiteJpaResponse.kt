package vn.vietlife.utils.jpa.dto

import java.util.*

data class SiteJpaResponse(
    val id: UUID? = null,
    val name: String? = null,
    val code: String? = null,

    )

data class StorageJpaResponse(
    val id: UUID? = null,
    val name: String? = null,
    val code: String? = null,

    )

data class EmpJpaResponse(
    val id: UUID? = null,
    val name: String? = null,
    val code: String? = null,
    val departmentId: UUID? = null,
)