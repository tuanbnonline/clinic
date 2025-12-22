package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*


@Entity
@Table(schema = "hms", name = "paracli_result_template")
class ParacliResultTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var owner: UUID? = null,
    var isPublic: Boolean? = true, // default shared as requirement specifies default = 1 (true)
    @Column(columnDefinition = "TEXT")
    var description: String? = null,
    @Column(columnDefinition = "TEXT")
    var conclusion: String? = null,
    var note: String? = null,
) : SoftDeletableEntity()
