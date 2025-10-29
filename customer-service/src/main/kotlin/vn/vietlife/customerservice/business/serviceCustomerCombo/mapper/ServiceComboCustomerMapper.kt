package vn.vietlife.customerservice.business.serviceCustomerCombo.mapper

import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.ServiceComboCustomerMemberRequestDTO
import vn.vietlife.customerservice.business.servicecustomercombo.entity.ServiceComboCustomer
import java.util.UUID

/**
 * Extension function Entity -> DTO
 */
fun ServiceComboCustomer.toMemberRequestDTO(): ServiceComboCustomerMemberRequestDTO {
    return ServiceComboCustomerMemberRequestDTO(
        id = this.id,
        serviceComboCustomerId = this.id,
        comboId = this.comboId,
        customerId = this.customerId
    )
}

/**
 * Extension function DTO -> Entity
 */
fun ServiceComboCustomerMemberRequestDTO.toEntity(): ServiceComboCustomer {
    return ServiceComboCustomer(
        id = this.serviceComboCustomerId ?: this.id ?: UUID.randomUUID(),
        comboId = this.comboId,
        customerId = this.customerId,
        isActive = true,
        isDeleted = false
    )
}
