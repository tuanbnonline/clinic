package vn.vietlife.pharmaservice.business.inventorycheck.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.AdjustRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.SearchInventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckDetailProjection
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckProjection
import vn.vietlife.pharmaservice.business.inventorycheck.dto.response.InventoryCheckResponse
import vn.vietlife.pharmaservice.business.inventorycheck.entity.InventoryCheck
import java.util.*

interface InventoryCheckService {
    fun search(search: SearchInventoryCheckRequest, pageable: Pageable): Page<InventoryCheckProjection>

    fun startInventoryCheck(id: UUID): Any?
    fun completeInventoryCheck(id: UUID): Any?

    fun create(request: InventoryCheckRequest, file: MultipartFile? = null): Any?

    fun update(
        id: UUID,
        request: InventoryCheckRequest,
        file: MultipartFile? = null,
        deleteFile: Boolean = false,
    ): Any?

    fun deleteById(id: UUID): InventoryCheck?

    fun getById(id: UUID): InventoryCheck
    fun getByIdDetail(id: UUID): InventoryCheckResponse
    fun detailIncrease(id: UUID): Any?
    fun detailDecrease(id: UUID): Any?
    fun adjustIncrease(id: UUID, request: AdjustRequest): Any?
    fun adjustDecrease(id: UUID, request: AdjustRequest): Any?
    fun searchDetailByInventoryCheckId(id: UUID): List<InventoryCheckDetailProjection>


}