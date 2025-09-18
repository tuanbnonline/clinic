package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*


@Entity
@Table(name = "paracli_result_template")
class ParacliResultTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var serviceId: UUID? = null,
    var owner: UUID? = null,
    var isPublic: Boolean? = false,
    @Column(length = 10000)
    var description: String? = null,
    @Column(length = 2000)
    var conclusion: String? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}