package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.AdditionalFee
import vn.vietlife.adminservice.business.category.dto.request.ServiceAdditionalFeeRequestDTO
import vn.vietlife.adminservice.business.category.entity.ServiceAdditionalFee
import vn.vietlife.adminservice.business.category.exception.*
import vn.vietlife.adminservice.business.category.repository.ServiceAdditionalFeeRepository
import java.util.UUID
import vn.vietlife.adminservice.business.category.mapper.toEntities
import vn.vietlife.adminservice.business.category.mapper.toEntity
import java.math.BigDecimal

@Service
@Transactional
class ServiceAdditionalFeeService(
    private val serviceAdditionalFeeRepository: ServiceAdditionalFeeRepository,
) {

    fun getServiceAdditionalFee(serviceId: UUID?): List<ServiceAdditionalFee> {
        if(serviceId == null) {
            throw ServiceAdditionalFeeEmptyException(
                message = "serviceId is null"
            )
        }
        return serviceAdditionalFeeRepository.findByServiceIdNative(serviceId)
    }

    fun createServiceAdditionalFee(serviceAdditionalFeeRequestDTO: ServiceAdditionalFeeRequestDTO) {

        validateServiceAdditionalFeeRequestDTOList(serviceAdditionalFeeRequestDTO)
        val existingMapById = getExistingAdditionalFeeMap(serviceAdditionalFeeRequestDTO.serviceId)
        //check if call saving button 2 times
        if(existingMapById.isNotEmpty()) {
            processAndSaveAdditionalFees(existingMapById,
                serviceAdditionalFeeRequestDTO.additionalFeeList,
                serviceAdditionalFeeRequestDTO.serviceId)
        }
        val serviceAdditionalFeeListCreate: List<ServiceAdditionalFee> = serviceAdditionalFeeRequestDTO.toEntities()
        serviceAdditionalFeeRepository.saveAll(serviceAdditionalFeeListCreate)
    }

    fun updateServiceAdditionalFee(request: ServiceAdditionalFeeRequestDTO) {
        // Validate the request as a whole
        validateServiceAdditionalFeeRequestDTOList(request)

        val serviceId = request.serviceId
        val dtoList = request.additionalFeeList

        // Map existing records in DB by ID
        val existingMapById = getExistingAdditionalFeeMap(serviceId)

        processAndSaveAdditionalFees(existingMapById, dtoList, serviceId)
    }

    fun processAndSaveAdditionalFees(
        existingMapById: MutableMap<UUID, ServiceAdditionalFee>,
        dtoList: List<AdditionalFee>,
        serviceId: UUID?
    ) {

        val idsToKeep = mutableSetOf<UUID>() // track all ids to keep (existing + new)

        // Update existing or create new
        dtoList.forEach { dto ->
            val step = dto.step
            val fee = dto.additionalFee

            val entity = dto.id?.let { existingMapById[it] }?.apply {
                this.step = step
                this.additionalFee = fee
                this.isActive = true
                this.isDeleted = false
            } ?: dto.toEntity(serviceId) // create new entity

            existingMapById[entity.id!!] = entity
            idsToKeep.add(entity.id!!)
        }

        // Soft delete entities not in request
        existingMapById.values.forEach {
            if (it.id !in idsToKeep) {
                it.isDeleted = true
            }
        }

        serviceAdditionalFeeRepository.saveAll(existingMapById.values)
    }

    fun getExistingAdditionalFeeMap(serviceId: UUID?): MutableMap<UUID, ServiceAdditionalFee> {

        val existingMapById: MutableMap<UUID, ServiceAdditionalFee> =
            serviceAdditionalFeeRepository.findByServiceIdNative(serviceId)
                .filter { it.id != null }
                .associateBy { it.id!! }
                .toMutableMap()
        return existingMapById
    }

    private fun validateParam(serviceAdditionalFeeRequestDTO: ServiceAdditionalFeeRequestDTO) {
        val serviceId = serviceAdditionalFeeRequestDTO.serviceId
        if (serviceId == null) {
            throw ServiceAdditionalFeeEmptyException(
                message = "serviceId is null"
            )
        }
    }

    private fun validateServiceAdditionalFeeRequestDTOList(
        serviceAdditionalFeeRequestDTO: ServiceAdditionalFeeRequestDTO
    ) {

        validateParam(serviceAdditionalFeeRequestDTO)

        val seenSteps = mutableSetOf<Int>()
        var prevStep: Int? = null
        var zeroFeeCount = 0

        for ((index, dto) in serviceAdditionalFeeRequestDTO.additionalFeeList.withIndex()) {
            prevStep = validateStep(dto.step, prevStep, seenSteps)
            zeroFeeCount = validateAdditionalFee(dto.additionalFee, index, zeroFeeCount)
        }
    }

    private fun validateStep(step: Int?, prevStep: Int?, seenSteps: MutableSet<Int>): Int {
        val s = step ?: throw ServiceAdditionalFeeStepInvalidException(message = "Step must not be null")

        when {
            s == 0
                -> throw ServiceAdditionalFeeStepInvalidException(message = "Step must not be 0")
            prevStep == null && s != 1
                -> throw ServiceAdditionalFeeStepInvalidException(message = "Step must start from 1")
            prevStep != null && s != prevStep + 1
                -> throw ServiceAdditionalFeeStepInvalidException(message = "Steps must increase consecutively without skipping")
            !seenSteps.add(s)
                -> throw ServiceAdditionalFeeStepInvalidException(message = "Steps must not be duplicated")
        }
        return s
    }

    private fun validateAdditionalFee(fee: BigDecimal?, index: Int, zeroFeeCount: Int): Int {
        val f = fee ?: throw ServiceAdditionalFeeInvalidException(message = "Additional fee must not be null")
        var zeroCount = zeroFeeCount

        when {
            f < BigDecimal.ZERO -> throw ServiceAdditionalFeeInvalidException(
                message = "Additional fee at index $index must be greater than 0"
            )
            f == BigDecimal.ZERO -> {
                zeroCount++
                if (zeroCount > 1) {
                    throw ServiceAdditionalFeeInvalidException(
                        message = "Only one additional fee is allowed to be 0"
                    )
                }
            }
        }
        return zeroCount
    }

}