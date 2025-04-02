package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_service_group")
class ServiceGroup() : ACategory() {
    var typeId: Long? = null
    var orderNum: Long? = null

}