package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*


@Entity
@Table(schema = "hms", name = "cultivation_service_test_result_detail")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Soi Tuoi/ Nhuom
class CultivationServiceTestResultDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var cultivationId: UUID? = null,
    var organismId: UUID? = null,
    var quantity: Long? = null,
    var identificationMethod: UUID? = null,
    var note: String? = null,
) : SoftDeletableEntity()