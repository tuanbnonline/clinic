package vn.vietlife.adminservice.business.category.repository

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Example
import org.springframework.data.domain.ExampleMatcher
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.query.FluentQuery
import vn.vietlife.adminservice.business.category.entity.ICategory
import kotlin.reflect.KClass

fun <T : ICategory, R> JpaRepository<T, *>.findAllActive(
    clazz: KClass<out ICategory>, objectMapper: ObjectMapper,
    dtoClass: Class<R>
): List<R> {
    val typedClass = clazz.java as Class<T>
    val probe = typedClass.getDeclaredConstructor().newInstance()

    typedClass.getMethod("setActive", java.lang.Boolean.TYPE).invoke(probe, true)
    typedClass.getMethod("setDeleted", java.lang.Boolean.TYPE).invoke(probe, false)

    val example = Example.of(
        probe,
        ExampleMatcher.matchingAll()
            .withIgnoreNullValues()
            .withIgnorePaths(
                "orderNum",
            )
    )

    return this.findBy(example) { q: FluentQuery.FetchableFluentQuery<T> ->
        q.sortBy(Sort.by(Sort.Direction.ASC, "orderNum")).all()
    }.map { objectMapper.convertValue(it, dtoClass) }
}