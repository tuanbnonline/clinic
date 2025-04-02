package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import vn.vietlife.adminservice.audit.BaseEntity

@MappedSuperclass
abstract class ACategory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    override var code: String? = null,
    override var name: String? = null,
    override var description: String? = null,

    ) : BaseEntity(), ICategory {
}