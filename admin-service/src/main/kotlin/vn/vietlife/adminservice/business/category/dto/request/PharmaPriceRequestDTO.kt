package vn.vietlife.adminservice.business.category.dto.request

import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate
import java.util.*

data class PharmaPriceRequestDTO(
    var docNum: String? = null,
    var date: LocalDate? = null,
    var siteId: UUID? = null,
    var priceType: UUID? = null,
    var description: String? = null,
    var attachment: MultipartFile? = null,
    var state: UUID? = null,
) {
}