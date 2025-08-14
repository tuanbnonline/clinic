package vn.vld.business.lis.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(name = "lis_order_detail")
data class OrderDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @Column(name = "site_id")
    val siteId: UUID? = null,

    @Column(name = "reg_num")
    val regNum: String? = null,

    @Column(name = "patient_id")
    val patientId: UUID? = null,

    @Column(name = "register_id")
    val registerId: UUID? = null,

    @Column(name = "exam_id")
    val examId: UUID? = null,

    @Column(name = "lis_order_id")
    val registerOrderId: UUID? = null,

    @Column(name = "service_type_id")
    val serviceTypeId: UUID? = null,

    @Column(name = "service_group_id")
    val serviceGroupId: UUID? = null,

    @Column(name = "service_id")
    val serviceId: UUID? = null,

    @Column(name = "quantity", precision = 10, scale = 2)
    val quantity: BigDecimal? = null,

    @Column(name = "dept_order")
    val deptOrder: Int? = null,

    @Column(name = "user_order")
    val userOrder: Int? = null,

    @Column(name = "area_id")
    val areaId: UUID? = null,

    @Column(name = "dept_service")
    val deptService: Long? = null,

    @Column(name = "user_service")
    val userService: Long? = null,

    @Column(name = "fee_id")
    val feeId: UUID? = null,

    @Column(name = "fee_status")
    val feeStatus: String? = null,

    @Column(name = "status")
    val status: String? = null,

    @Column(name = "is_active")
    val isActive: Boolean = true,

    @Column(name = "is_deleted")
    val isDeleted: Boolean = false
) : BaseEntity()
