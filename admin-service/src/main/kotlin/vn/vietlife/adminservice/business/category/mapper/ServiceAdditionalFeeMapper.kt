package vn.vietlife.adminservice.business.category.mapper

import vn.vietlife.adminservice.business.category.dto.request.ServiceAdditionalFeeRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.AdditionalFee
import vn.vietlife.adminservice.business.category.entity.ServiceAdditionalFee
import java.util.UUID

fun AdditionalFee.toEntity(serviceId: UUID? = null): ServiceAdditionalFee =
    ServiceAdditionalFee(
        id = UUID.randomUUID(),
        serviceId = serviceId,
        step = this.step,
        additionalFee = this.additionalFee,
        isActive = true,
        isDeleted = false
    )

fun ServiceAdditionalFeeRequestDTO.toEntities(): List<ServiceAdditionalFee> =
    this.additionalFeeList.map { it.toEntity(this.serviceId) }

fun List<ServiceAdditionalFeeRequestDTO>.toEntities(): List<ServiceAdditionalFee> =
    this.flatMap { it.toEntities() }

