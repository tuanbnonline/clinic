package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import java.util.*

@Entity
@Table(schema = "hms", name = "paracli_result_template_detail")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ParacliResultTemplateDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var paracliResultTemplateId: UUID? = null, // reference to ParacliResultTemplate
    var serviceId: UUID? = null, // reference to Sys_Service
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)