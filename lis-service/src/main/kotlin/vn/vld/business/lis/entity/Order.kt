package vn.vld.business.lis.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(name = "lis_order")
data class Order(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    @Column(name = "site_id")
    var siteId: UUID? = null,

    @Column(name = "reg_num", length = 255)
    var regNum: String? = null,

    @Column(name = "patient_id")
    var patientId: UUID? = null,

    @Column(name = "register_id")
    var registerId: UUID? = null,

    @Column(name = "exam_id")
    var examId: UUID? = null,

    @Column(name = "register_order_number")
    var registerOrderNumber: String? = null,

    @Column(name = "service_type_id")
    var serviceTypeId: UUID? = null,

    @Column(name = "service_group_id")
    var serviceGroupId: UUID? = null,

    @Column(name = "dept_order")
    var deptOrder: Long? = null,

    @Column(name = "user_order")
    var userOrder: Long? = null,

    @Column(name = "status_payment")
    var statusPayment: Int? = null,

    @Column(name = "status")
    var status: String? = null,


    ) : SoftDeletableEntity()