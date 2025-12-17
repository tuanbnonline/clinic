package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_banking")
class Banking(
    var siteId: UUID? = null,
    var bankId: UUID? = null,
    var bankNumber: String? = null,
    var companyNumber: String? = null,

    ) : ACategory(), ICategoryCanDelete