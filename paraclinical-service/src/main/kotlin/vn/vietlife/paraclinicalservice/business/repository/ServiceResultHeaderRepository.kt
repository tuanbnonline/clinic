package vn.vietlife.paraclinicalservice.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import java.util.*

@Repository
interface ServiceResultHeaderRepository : JpaRepository<ServiceResultHeader, UUID> {
    fun findByIdAndIsDeletedAndIsActive(
        id: UUID,
        isDeleted: Boolean = false,
        isActive: Boolean = true,
    ): ServiceResultHeader?

    fun findByRegisterServiceIdAndIsDeletedAndIsActive(
        id: UUID,
        isDeleted: Boolean = false,
        isActive: Boolean = true,
    ): ServiceResultHeader?

    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): Optional<ServiceResultHeader>
    fun findFirstByRegisterOrderId(registerOrderId: UUID): Optional<ServiceResultHeader>
    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader>
}