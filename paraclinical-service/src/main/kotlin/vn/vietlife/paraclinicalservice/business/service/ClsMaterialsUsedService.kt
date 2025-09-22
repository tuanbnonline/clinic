package vn.vietlife.paraclinicalservice.business.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.dto.request.ClsMaterialUsedRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ClsMaterialsUsedDetailResponse
import java.util.*

@Service
@Transactional
class ClsMaterialsUsedService {
    fun createMaterialUsed(request: ClsMaterialUsedRequest) {
        TODO("Not yet implemented")
    }

    fun getByIdDetail(clsMaterialId: UUID): ClsMaterialsUsedDetailResponse {
        return ClsMaterialsUsedDetailResponse()
    }
}