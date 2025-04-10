package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_site")
class Site(
    var siteTypeId: Long? = null,
    var areaId: Long? = null,
    var fullName: String? = null,
    var documentName: String? = null,
    var fullAdd: String? = null,
    var email: String? = null,
    var faxNumber: String? = null,
    var phoneNumber: String? = null,
) : ACategory(), ICategoryCanDelete {

}