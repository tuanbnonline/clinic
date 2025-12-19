package vn.vietlife.customerservice.business.servicecustomercombo.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.CustomerPaymentStatusEnumType
import vn.vietlife.core.constant.customer.CustomerPaymentStatus
import vn.vietlife.sercurity.resource.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "SERVICE_COMBO_CUSTOMER", name = "Khách hàng mua gói")
@Entity
@Table(schema = "hms", name = "service_combo_customer")
@EntityListeners(HasSiteIdEntityListener::class)
class ServiceComboCustomer(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    override var siteId: UUID? = null,
    var comboId: UUID? = null,
    var customerId: UUID? = null,
    var contractNumber: String? = null,
    var contractTime: LocalDateTime? = null,
    var activeTime: LocalDateTime? = null,
    var expireTime: LocalDateTime? = null,
    var priceBase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var employeeId: UUID? = null,
    @Type(CustomerPaymentStatusEnumType::class)
    @Column(columnDefinition = "hms.customer_payment_status")
    var paymentStatus: CustomerPaymentStatus? = CustomerPaymentStatus.UNPAID,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity(), HasSiteIdEntity