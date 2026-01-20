package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.constraints.NotNull
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate
import java.util.*

data class ServicePriceRequestDTO(
    var docNum: String? = null,
    @field:NotNull
    var date: LocalDate,
    @field:NotNull
    var siteId: UUID,
    @field:NotNull
    var priceType: UUID,
    var description: String? = null,
    var attachment: MultipartFile? = null,
    @field:NotNull
    var state: UUID,
)