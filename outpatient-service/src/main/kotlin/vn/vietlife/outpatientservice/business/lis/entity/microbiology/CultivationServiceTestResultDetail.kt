package vn.vietlife.outpatientservice.business.lis.entity.microbiology

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*


@Entity
@Table(name = "cls_cultivation_service_test_result_detail")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Soi Tuoi/ Nhuom
class CultivationServiceTestResultDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var cultivationId: UUID? = null,
    var organismId: UUID? = null,
    var quantity: Long? = null,
    var identificationMethod: Long? = null,
    var note: String? = null,
) : SoftDeletableEntity()