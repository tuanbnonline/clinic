package vn.vietlife.customerservice.ultil

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable

object GenericMapper {

    /**
     * Map list of source objects to list of target objects with index support.
     *
     * @param sources Source list
     * @param mapper  Mapping function (source, index) -> target
     */
    fun <S, T> mapList(
        sources: List<S>,
        mapper: (source: S, index: Int) -> T
    ): List<T> {
        return sources.mapIndexed { index, item ->
            mapper(item, index + 1)
        }
    }

    /**
     * Map list of source objects to list of target objects (no index).
     *
     * @param sources Source list
     * @param mapper  Mapping function source -> target
     */
    fun <S, T> mapList(
        sources: List<S>,
        mapper: (source: S) -> T
    ): List<T> {
        return sources.map { mapper(it) }
    }

    /**
     * Map list to Page<T> with pageable support.
     *
     * @param sources  Source list
     * @param pageable Pageable info
     * @param mapper  Mapping function source -> target
     */
    fun <S, T> mapPage(
        sources: List<S>,
        pageable: Pageable,
        mapper: (source: S) -> T
    ): Page<T> {

        val mappedList = sources.map { mapper(it) }

        val effectivePageable = if (pageable.isUnpaged) {
            PageRequest.of(0, mappedList.size.coerceAtLeast(1))
        } else {
            pageable
        }

        val start = effectivePageable.offset.toInt()
        val end = (start + effectivePageable.pageSize).coerceAtMost(mappedList.size)

        val content =
            if (start < end) mappedList.subList(start, end)
            else emptyList()

        return PageImpl(content, effectivePageable, mappedList.size.toLong())
    }
}
