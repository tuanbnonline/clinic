package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_user_dept")
class UserDept(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var userId: Long? = null,
    var siteId: Long? = null,
    var deptId: Long? = null,
) : ICategory