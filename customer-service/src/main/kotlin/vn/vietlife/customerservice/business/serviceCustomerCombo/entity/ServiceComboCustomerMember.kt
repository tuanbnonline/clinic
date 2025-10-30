package vn.vietlife.customerservice.business.serviceCustomerCombo.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.UUID

@Entity
@Table(name = "service_combo_customer_member")
class ServiceComboCustomerMember(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var serviceComboCustomerId : UUID? = null, //service_combo_customer.id
    var comboId: UUID? = null, //service_combo_customer.combo_id
    var customerId: UUID? = null, //patient.id
    var isMainCustomer: Boolean? = false,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()