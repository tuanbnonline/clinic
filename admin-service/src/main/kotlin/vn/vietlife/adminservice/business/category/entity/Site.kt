package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_site")
class Site(
    var siteTypeId: UUID? = null,
    var areaId: UUID? = null,
    var fullName: String? = null,
    var documentName: String? = null,
    var fullAdd: String? = null,
    var website: String? = null,
    var email: String? = null,
    var faxNumber: String? = null,
    var phoneNumber: String? = null,
) : ACategory(), ICategoryCanDelete