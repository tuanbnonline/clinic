package vn.vld.entity.lis

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "lis_order")
data class LisOrder(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "site_id")
    var siteId: Long? = null,

    @Column(name = "reg_num", length = 255)
    var regNum: String? = null,

    @Column(name = "patient_id")
    var patientId: Long? = null,

    @Column(name = "register_id")
    var registerId: Long? = null,

    @Column(name = "exam_id")
    var examId: Long? = null,

    @Column(name = "register_order_number")
    var registerOrderNumber: String? = null,

    @Column(name = "service_type_id")
    var serviceTypeId: Long? = null,

    @Column(name = "service_group_id")
    var serviceGroupId: Long? = null,

    @Column(name = "dept_order")
    var deptOrder: Long? = null,

    @Column(name = "user_order")
    var userOrder: Long? = null,

    @Column(name = "status_payment")
    var statusPayment: Int? = null,

    @Column(name = "status")
    var status: Int? = null,

    @Column(name = "is_active")
    var isActive: Boolean = true,

    @Column(name = "is_deleted")
    var isDeleted: Boolean = false
) : BaseEntity()