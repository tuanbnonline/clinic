package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.paraclinicalservice.business.dto.request.ClsMaterialUsedRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ClsMaterialsUsedDetailResponse
import vn.vietlife.paraclinicalservice.business.repository.ClsMaterialsUsedRepository
import vn.vietlife.utils.feign.PharmaClient
import java.util.*

@Service
@Transactional
class ClsMaterialsUsedService(
    private val clsMaterialsUsedDetailService: ClsMaterialUsedDetailService,
    private val clsMaterialsUsedRepository: ClsMaterialsUsedRepository,
    private val pharmaClient: PharmaClient,
) {
    fun createMaterialUsed(request: ClsMaterialUsedRequest) {
        //Save general
        val materialsUsed = clsMaterialsUsedRepository.save(
            request.toClsMaterialsUsed()
        )
        //Tao stockDocument
        //Save detail
        val items = clsMaterialsUsedDetailService.saveAllClsMaterialUsedDetail(
            request.items.map { it.toMaterialsUsedDetail(materialsUsed.id!!) }
        )
        //
        //Tru ton kho

    }

    fun getByIdDetail(clsMaterialId: UUID): ClsMaterialsUsedDetailResponse {
        return ClsMaterialsUsedDetailResponse()
    }

}