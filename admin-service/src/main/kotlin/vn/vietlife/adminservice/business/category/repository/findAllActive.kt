package vn.vietlife.adminservice.business.category.repository

import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.Predicate
import jakarta.persistence.criteria.Root
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.adminservice.business.category.entity.Site
import java.util.*
import kotlin.reflect.KClass
import kotlin.reflect.full.memberProperties

fun <T : ICategory, R> JpaSpecificationExecutor<T>.findAllActive(
    clazz: KClass<out ICategory>,
    siteIdLogin: UUID?,
    objectMapper: ((T) -> R),
): List<R> {
    val spec = Specification<T> { root, _, cb ->

        //check filter site
        if (siteIdLogin != null && clazz == Site::class) {
            cb.and(
                *(buildCategoryPredicates(clazz, root, cb) +
                    cb.equal(root.get<UUID>("id"), siteIdLogin)
                ).toTypedArray()
            )
        } else {
            cb.and(*buildCategoryPredicates(clazz, root, cb).toTypedArray())
        }
    }

    val fieldNames = clazz.memberProperties.map { it.name }
    val sort = if ("orderNum" in fieldNames) {
        Sort.by(Sort.Order.asc("orderNum"), Sort.Order.asc("name"))
    } else {
        Sort.by(Sort.Order.asc("name"))
    }

    return this.findAll(spec, sort).map(objectMapper)
}

fun <T : ICategory, R> JpaSpecificationExecutor<T>.findAllActiveIdIn(
    clazz: KClass<out ICategory>,
    ids: Collection<UUID>,
    objectMapper: (T) -> R
): List<R> {
    if (ids.isEmpty()) return emptyList()

    val spec = Specification<T> { root, _, cb ->
        val predicates = buildCategoryPredicates(clazz, root, cb).toMutableList()

        val inIds = cb.`in`(root.get<UUID>("id"))
        ids.forEach { id -> inIds.value(id) }
        predicates += inIds

        cb.and(*predicates.toTypedArray())
    }

    val fieldNames = clazz.memberProperties.map { it.name }
    val sort = if ("orderNum" in fieldNames) {
        Sort.by(Sort.Order.asc("orderNum"), Sort.Order.asc("name"))
    } else {
        Sort.by(Sort.Order.asc("name"))
    }

    return this.findAll(spec, sort).map(objectMapper)
}


fun <T : ICategory, R> JpaSpecificationExecutor<T>.findByCode(
    clazz: KClass<out ICategory>,
    code: String,
    objectMapper: (T) -> R
): R? {
    val spec = buildCategoryCodeSpec<T>(clazz, code)
    return this.findOne(spec).map(objectMapper).orElse(null)
}

fun <T : ICategory> JpaSpecificationExecutor<T>.existsByCode(
    clazz: KClass<out ICategory>,
    code: String
): Boolean {
    val spec = buildCategoryCodeSpec<T>(clazz, code)
    return this.exists(spec)
}

fun <T : ICategory> buildCategoryCodeSpec(
    clazz: KClass<out ICategory>,
    code: String,
): Specification<T> {
    return Specification<T> { root, _, cb ->
        val predicates = mutableListOf<Predicate>()
        predicates += cb.equal(root.get<String>("code"), code)
        predicates += buildCategoryPredicates(clazz, root, cb)
        cb.and(*predicates.toTypedArray())
    }
}

fun <T : ICategory> buildCategoryPredicates(
    clazz: KClass<out ICategory>,
    root: Root<T>,
    cb: CriteriaBuilder
): List<Predicate> {
    val predicates = mutableListOf<Predicate>()

    clazz.memberProperties.find { it.name == "isActive" }?.let {
        predicates += cb.isTrue(root.get<Boolean>("isActive"))
    }
    clazz.memberProperties.find { it.name == "isDeleted" }?.let {
        predicates += cb.isFalse(root.get<Boolean>("isDeleted"))
    }

    return predicates
}