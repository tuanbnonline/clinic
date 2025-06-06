package vn.vietlife.adminservice.business.category.dto.request

import org.jetbrains.annotations.NotNull
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate

data class ServicePriceRequestDTO(
    var docNum: String? = null,
    @field:NotNull
    var date: LocalDate,
    @field:NotNull
    var siteId: Long,
    @field:NotNull
    var priceType: Long,
    var description: String? = null,
    var attachment: MultipartFile? = null,
    @field:NotNull
    var state: Long,
) {
}