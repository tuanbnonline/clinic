package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(name = "paracli_result_template")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ParacliResultTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var detailId: UUID? = null, // reference to ParacliResultTemplateDetail
    var owner: UUID? = null,
    var isPublic: Boolean? = true, // default shared as requirement specifies default = 1 (true)
    @Column(columnDefinition = "TEXT")
    var description: String? = null,
    @Column(columnDefinition = "TEXT")
    var conclusion: String? = null,
    var note: String? = null,
) : SoftDeletableEntity()
