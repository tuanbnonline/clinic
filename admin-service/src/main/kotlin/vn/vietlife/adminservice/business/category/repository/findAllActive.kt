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

fun <T : ICategory, R> JpaRepository<T, *>.findByCode(
    clazz: KClass<out ICategory>,
    code: String,
    objectMapper: (T) -> R
): R? {
    @Suppress("UNCHECKED_CAST")
    val typedClass = clazz.java as Class<T>
    val probe = typedClass.getDeclaredConstructor().newInstance()

    // Set required fields for matching
    typedClass.getMethod("setCode", String::class.java).invoke(probe, code)
    typedClass.getMethod("setActive", java.lang.Boolean.TYPE).invoke(probe, true)
    typedClass.methods.find { it.name == "setDeleted" }?.invoke(probe, false)

    val matcher = ExampleMatcher.matchingAll()
        .withIgnoreNullValues()
        .withIgnorePaths(
            "orderNum",
        )

    val example = Example.of(probe, matcher)

    return this.findOne(example).map { entity -> objectMapper(entity) }.orElse(null)
}