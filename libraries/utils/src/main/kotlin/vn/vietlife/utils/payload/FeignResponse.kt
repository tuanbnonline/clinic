package vn.vietlife.utils.payload

import org.springframework.http.HttpStatus

data class FeignResponse<T>(
    val status: Int = HttpStatus.OK.value(),
    val code: String? = null,
    val message: String? = null,
    val data: T? = null,
)


data class FeignResponsePage<T>(
    val status: Int = HttpStatus.OK.value(),
    val code: String? = null,
    val message: String? = null,
    val data: Data<T>,
) {
    data class Data<T>(
        val content: List<T> = emptyList(),
        val page: Page
    )

    data class Page(
        val size: Int? = null,
        val number: Int? = null,
        val totalElements: Long? = null,
        val totalPages: Int? = null,
    )
}
