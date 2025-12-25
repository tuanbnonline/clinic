//package vn.vietlife.paraclinicalservice.lab.entity.microbiology
//
//import jakarta.persistence.*
//import org.hibernate.annotations.SQLRestriction
//import vn.vietlife.utils.audit.SoftDeletableEntity
//import java.util.*
//
//
//@Entity
//@Table(schema = "hms", name = "antibiogram_service_test_result_detail")
//@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
////XNVS Soi Tuoi/ Nhuom
//class AntibiogramServiceTestResultDetail(
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    var id: UUID? = null,
//
//    var antibiogramId: UUID? = null,
//
//    var antibioticId: UUID? = null,
//
//    var result: String? = null,
//
//    var zoneDiameter: Long? = null,
//
//    var MIC_Value: String? = null,
//
//    var IsManuallyEdited: Boolean? = true,
//) : SoftDeletableEntity()