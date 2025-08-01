package vn.vietlife.outpatientservice.business.lis.entity.microbiology

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import vn.vietlife.utils.audit.SoftDeletableEntity


@Entity
@Table(name = "cls_cultivation_service_test_result_detail")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Soi Tuoi/ Nhuom
class CultivationServiceTestResultDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var cultivationId: Long? = null,
    var organismId: Long? = null,
    var quantity: Long? = null,
    var identificationMethod: Long? = null,
    var note: String? = null,
) : SoftDeletableEntity()