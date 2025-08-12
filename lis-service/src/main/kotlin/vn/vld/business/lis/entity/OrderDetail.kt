package vn.vld.business.lis.entity

import vn.vietlife.utils.audit.BaseEntity
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "lis_order_detail")
data class OrderDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "site_id")
    val siteId: Long? = null,

    @Column(name = "reg_num")
    val regNum: String? = null,

    @Column(name = "patient_id")
    val patientId: Long? = null,

    @Column(name = "register_id")
    val registerId: Long? = null,

    @Column(name = "exam_id")
    val examId: Long? = null,

    @Column(name = "lis_order_id")
    val registerOrderId: Long? = null,

    @Column(name = "service_type_id")
    val serviceTypeId: Long? = null,

    @Column(name = "service_group_id")
    val serviceGroupId: Long? = null,

    @Column(name = "service_id")
    val serviceId: Long? = null,

    @Column(name = "quantity", precision = 10, scale = 2)
    val quantity: BigDecimal? = null,

    @Column(name = "dept_order")
    val deptOrder: Int? = null,

    @Column(name = "user_order")
    val userOrder: Int? = null,

    @Column(name = "area_id")
    val areaId: Long? = null,

    @Column(name = "dept_service")
    val deptService: Long? = null,

    @Column(name = "user_service")
    val userService: Long? = null,

    @Column(name = "fee_id")
    val feeId: Long? = null,

    @Column(name = "fee_status")
    val feeStatus: String? = null,

    @Column(name = "status")
    val status: String? = null,

    @Column(name = "is_active")
    val isActive: Boolean = true,

    @Column(name = "is_deleted")
    val isDeleted: Boolean = false
) : BaseEntity()
