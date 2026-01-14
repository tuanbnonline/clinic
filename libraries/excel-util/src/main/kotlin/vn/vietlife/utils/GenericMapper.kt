package vn.vietlife.utils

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

    fun <S, K, T> mapGroupedList(
        sources: List<S>,
        keySelector: (S) -> K,
        mapper: (groupKey: K, groupItems: List<S>, index: Int) -> T
    ): List<T> {

        return sources
            .groupBy(keySelector)
            .mapEntriesIndexed { index, entry ->
                mapper(entry.key, entry.value, index + 1)
            }
    }

    private inline fun <K, V, R> Map<K, V>.mapEntriesIndexed(
        transform: (index: Int, Map.Entry<K, V>) -> R
    ): List<R> {
        return entries.mapIndexed { index, entry ->
            transform(index, entry)
        }
    }

}
