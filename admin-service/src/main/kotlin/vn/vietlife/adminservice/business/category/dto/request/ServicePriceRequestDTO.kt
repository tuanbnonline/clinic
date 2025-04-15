package vn.vietlife.adminservice.business.category.dto.request

import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate

data class ServicePriceRequestDTO(
    var docNum: String? = null,
    var date: LocalDate? = null,
    var siteId: Long? = null,
    var priceType: Long? = null,
    var description: String? = null,
    var attachment: MultipartFile? = null,
    var state: Long? = null,
) {
}