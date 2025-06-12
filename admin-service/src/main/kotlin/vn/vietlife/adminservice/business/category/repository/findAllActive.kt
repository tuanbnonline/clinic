package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Example
import org.springframework.data.domain.ExampleMatcher
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.query.FluentQuery
import vn.vietlife.adminservice.business.category.entity.ICategory
import kotlin.reflect.KClass

fun <T : ICategory, R> JpaRepository<T, *>.findAllActive(
    clazz: KClass<out ICategory>,
    dtoClass: Class<R>,
    objectMapper: ((T) -> R)
): List<R> {
    @Suppress("UNCHECKED_CAST")
    val typedClass = clazz.java as Class<T>
    val probe = typedClass.getDeclaredConstructor().newInstance()

    typedClass.getMethod("setActive", java.lang.Boolean.TYPE).invoke(probe, true)
//    typedClass.getDeclaredField("isDeleted").set(probe, true)
    typedClass.methods.find { it.name == "setDeleted" }?.invoke(probe, false)
//    typedClass.getMethod("setDeleted", java.lang.Boolean.TYPE).invoke(probe, false)

    val example = Example.of(
        probe,
        ExampleMatcher.matchingAll()
            .withIgnoreNullValues()
            .withIgnorePaths(
                "orderNum",
            )
    )

    val results = this.findBy(example) { q: FluentQuery.FetchableFluentQuery<T> ->
        q.sortBy(Sort.by(Sort.Direction.ASC, "orderNum")).all()
    }

    return results.map { entity -> objectMapper.invoke(entity) }
}