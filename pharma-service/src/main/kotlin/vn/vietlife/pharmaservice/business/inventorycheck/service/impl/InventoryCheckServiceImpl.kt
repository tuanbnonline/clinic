package vn.vietlife.pharmaservice.business.inventorycheck.service.impl

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.pharma.InventoryCheckStatus
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.SearchInventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.AdjustDetailProjection
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckGeneralResponse
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckProjection
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckResponse
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheck
import vn.vietlife.pharmaservice.business.inventorycheck.exception.InventoryCheckException
import vn.vietlife.pharmaservice.business.inventorycheck.exception.InventoryCheckNotFoundException
import vn.vietlife.pharmaservice.business.inventorycheck.repository.InventoryCheckRepository
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckDetailService
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckMemberService
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckService
import vn.vietlife.utils.feign.FileClient
import java.util.*

@Service
@Transactional
class InventoryCheckServiceImpl(
    private val inventoryCheckRepository: InventoryCheckRepository,
    private val inventoryCheckMemberService: InventoryCheckMemberService,
    private val inventoryCheckDetailService: InventoryCheckDetailService,
    private val modelMapper: ModelMapper,
    private val fileClient: FileClient,
) : InventoryCheckService {
    override fun search(search: SearchInventoryCheckRequest, pageable: Pageable): Page<InventoryCheckProjection> {
        return inventoryCheckRepository.search(search, pageable)
    }

    override fun startInventoryCheck() {

    }

    override fun create(request: InventoryCheckRequest, file: MultipartFile?): Any? {
        val inventoryCheck = inventoryCheckRepository.save(
            modelMapper.map(request.general, InventoryCheck::class.java)
        )
        inventoryCheckMemberService.createMembers(inventoryCheck.id!!, request.members)
        inventoryCheckDetailService.createDetails(inventoryCheck.id!!, , request.details)
        if (file != null) {
            fileClient.uploadLocalSingleFile(file, inventoryCheck.id!!, ObjectType.INVENTORY_CHECK)
        }
        return inventoryCheck
    }

    override fun update(
        id: UUID,
        request: InventoryCheckRequest,
        file: MultipartFile?,
        deleteFile: Boolean,
    ): Any? {
        val inventoryCheck = inventoryCheckRepository.save(
            modelMapper.map(request.general, InventoryCheck::class.java)
        )
        when (deleteFile) {
            true -> fileClient.deleteByObjectIdAndObjectType(id, ObjectType.INVENTORY_CHECK)
            false -> if (file != null) fileClient.editSingleFile(file, id, ObjectType.INVENTORY_CHECK)
        }

        inventoryCheckMemberService.updateMembers(inventoryCheck.id!!, , request.members)
        inventoryCheckDetailService.updateDetails(inventoryCheck.id!!, , request.details)
        return inventoryCheck
    }

    override fun deleteById(id: UUID): InventoryCheck? {
        val inventoryCheck = inventoryCheckRepository.findById(id)
            .orElseThrow { InventoryCheckNotFoundException("notFound", "Không tìm thấy phiếu kiểm kê ") }.run {
                if (status == InventoryCheckStatus.COMPLETED) throw InventoryCheckException(
                    "canNotDelete",
                    "Phiếu đã hoàn thành, không thể xóa"
                )
                isDeleted = true
                inventoryCheckRepository.save(this)
            }

        inventoryCheckMemberService.deleteByInventoryCheckId(id)
        inventoryCheckDetailService.deleteByInventoryCheckId(id)
        return inventoryCheck
    }

    override fun getById(id: UUID): InventoryCheck {
        return inventoryCheckRepository.findById(id)
            .orElseThrow { InventoryCheckNotFoundException("notFound", "Không tìm thấy phiếu kiểm kê ") }
    }

    override fun getByIdDetail(id: UUID): InventoryCheckResponse {
        return InventoryCheckResponse(
            general = modelMapper.map(getById(id), InventoryCheckGeneralResponse::class.java)
        )
    }

    override fun detailIncrease(id: UUID): List<AdjustDetailProjection>? {
        return inventoryCheckRepository.detailIncrease(id)
    }

    override fun detailDecrease(id: UUID): List<AdjustDetailProjection>?? {
        return inventoryCheckRepository.detailDecrease(id)
    }


}