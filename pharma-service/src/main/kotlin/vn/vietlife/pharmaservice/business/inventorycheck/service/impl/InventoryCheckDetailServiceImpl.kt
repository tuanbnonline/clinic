package vn.vietlife.pharmaservice.business.inventorycheck.service.impl

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckDetailRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckMemberRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckDetailProjection
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheckDetail
import vn.vietlife.pharmaservice.business.inventorycheck.repository.InventoryCheckDetailRepository
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckDetailService
import java.util.*

@Service
class InventoryCheckDetailServiceImpl(
    private val inventoryCheckDetailRepository: InventoryCheckDetailRepository,
    private val modelMapper: ModelMapper,
) : InventoryCheckDetailService {
    override fun createDetail(
        inventoryCheckId: UUID,
        storageId: UUID,
        request: InventoryCheckDetailRequest,
    ): Any? {
        val entity = modelMapper.map(request, InventoryCheckDetail::class.java)
        entity.inventoryCheckId = inventoryCheckId
        entity.storageId = storageId
        return inventoryCheckDetailRepository.save(entity)
    }

    override fun getNegativeDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetail> {
        return inventoryCheckDetailRepository.getNegativeDetailByInventoryCheckId(inventoryCheckId)

    }

    override fun getPositiveDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetail> {
        return inventoryCheckDetailRepository.getPositiveDetailByInventoryCheckId(inventoryCheckId)
    }

    override fun getDetailByInventoryCheckId(inventoryCheckId: UUID): MutableList<InventoryCheckDetailProjection> {
        return inventoryCheckDetailRepository.findDetailByInventoryCheckId(inventoryCheckId)
    }

    override fun updateDetail(
        inventoryCheckId: UUID,
        storageId: UUID,
        id: UUID,
        request: InventoryCheckDetailRequest,
    ): Any? {
        val existing = inventoryCheckDetailRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Member not found with id $id") }

        if (existing.inventoryCheckId != inventoryCheckId) {
            throw IllegalArgumentException("Member does not belong to this inventory check")
        }
        existing.apply {
            pharmaId = request.pharmaId
            batchNumber = request.batchNumber
            unitId = request.unitId
            bookQuantity = request.bookQuantity
            actualQuantity = request.actualQuantity
            differenceQuantity = request.differenceQuantity
            this.storageId = request.storageId
        }

        return inventoryCheckDetailRepository.save(existing)
    }

    override fun createDetails(
        inventoryCheckId: UUID,
        storageId: UUID,
        requests: MutableList<InventoryCheckDetailRequest>,
    ): Any? {
        if (requests.isEmpty()) return mutableListOf<InventoryCheckMemberRequest>()

        val newEntities = requests.map { req ->
            modelMapper.map(req, InventoryCheckDetail::class.java).apply {
                this.storageId = storageId
                this.inventoryCheckId = inventoryCheckId
                isProcessed = actualQuantity == bookQuantity
            }
        }

        return inventoryCheckDetailRepository.saveAll(newEntities)
    }

    override fun updateDetails(
        inventoryCheckId: UUID,
        storageId: UUID,
        requests: MutableList<InventoryCheckDetailRequest>,
    ): Any? {
        deleteByInventoryCheckId(inventoryCheckId)
        return createDetails(inventoryCheckId, storageId, requests)
    }

    override fun deleteMissingMembers(
        inventoryCheckId: UUID,
        storageId: UUID,
        sentIds: MutableList<UUID>,
    ): Any? {
        TODO("Not yet implemented")
    }

    override fun deleteByInventoryCheckId(inventoryCheckId: UUID): Any? {
        return inventoryCheckDetailRepository.findAllByInventoryCheckId(inventoryCheckId).map {
            it.isDeleted = true
            it
        }.run {
            inventoryCheckDetailRepository.saveAll(this)
        }
    }
}