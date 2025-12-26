package vn.vietlife.utils.abac

import jakarta.persistence.EntityManager
import jakarta.persistence.EntityNotFoundException
import org.springframework.stereotype.Component
import kotlin.reflect.KClass

@Component
class JpaEntityLoader(
    private val entityManager: EntityManager
) {

    fun <T : Any> load(
        entityClass: KClass<T>,
        id: Any
    ): T {
        return entityManager.find(entityClass.java, id)
            ?: throw EntityNotFoundException(
                "${entityClass.simpleName} not found with id=$id"
            )
    }
}
