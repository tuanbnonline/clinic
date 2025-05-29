package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.LocalDate

@Entity
@Table(name = "sys_pharma_price")
class PharmaPrice(
    var siteId: Long? = null,
    var date: LocalDate? = null,
    var docNum: String? = null,
    var priceType: Long? = null,
    var state: Long? = null,
    var attachmentId: Long? = null,
    var version: Long? = null,
) : ACategory(), ICategoryCanDelete {
    enum class State {
        PENDING,
        APPROVED,
    }
}