package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(name = "sys_site")
class Site(
    var siteTypeId: String? = null,
    @Column(unique = true)
    override var code: String? = null,
    var areaId: String? = null,
    var fullName: String? = null,
    var documentName: String? = null,
    var fullAdd: String? = null,
    var email: String? = null,
    var faxNumber: String? = null,
    var phoneNumber: String? = null,
) : ACategory(), ICategory {

}