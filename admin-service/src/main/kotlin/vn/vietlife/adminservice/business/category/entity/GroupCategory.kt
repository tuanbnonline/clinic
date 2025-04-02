package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_service_price")
class GroupCategory(
    var parentId: Long? = null,
) : ACategory() {
}