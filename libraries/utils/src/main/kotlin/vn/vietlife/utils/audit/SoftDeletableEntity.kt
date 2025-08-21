package vn.vietlife.utils.audit

import jakarta.persistence.MappedSuperclass

@MappedSuperclass
abstract class SoftDeletableEntity(
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()
