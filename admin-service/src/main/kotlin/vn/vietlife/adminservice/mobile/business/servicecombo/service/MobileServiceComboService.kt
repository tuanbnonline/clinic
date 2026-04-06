package vn.vietlife.adminservice.mobile.business.servicecombo.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.mobile.business.servicecombo.dto.response.SearchServiceComboResponse
import vn.vietlife.adminservice.mobile.business.servicecombo.repository.MobileServiceComboRepository

@Service
@Transactional
class MobileServiceComboService(
    private val mobileServiceComboRepository: MobileServiceComboRepository,
)  {

    fun search(pageable: Pageable): Page<SearchServiceComboResponse> {
        return mobileServiceComboRepository.search(pageable)
            .map { SearchServiceComboResponse.from(it) }
    }

}