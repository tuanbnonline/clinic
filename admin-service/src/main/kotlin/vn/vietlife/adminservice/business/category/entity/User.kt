package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.audit.BaseEntity

@Entity
@Table(name = "sys_service_group")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long?, var name: String?
) :
    BaseEntity() {
}