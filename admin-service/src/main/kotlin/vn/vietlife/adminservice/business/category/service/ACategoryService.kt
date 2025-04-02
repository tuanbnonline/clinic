package vn.vietlife.adminservice.business.category.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.adminservice.business.category.exception.CategoryNotFoundException
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository

@Service
abstract class ACategoryService<T : ICategory>(
    private val repository: ICategoryRepository<T>,
) {
    abstract val categoryType: CategoryType

    fun findAll(): List<T> = repository.findAll()

    fun findById(id: Long, validate: (Long) -> Boolean = { true }): T {
        if (!validate(id)) throw CategoryValidateException("notValidate", "Not validate")
        return repository.findById(id).orElseThrow { CategoryNotFoundException("notFound", " Category Not found") }
    }

    fun create(entity: T, validate: (T) -> Boolean = { true }): T {
        if (!validate(entity)) throw CategoryValidateException("notValidate", "Not validate")
        return repository.save(entity)
    }

    fun create(
        category: CategoryType,
        entityDTO: Map<String, Any>,
        validate: (T) -> Boolean = { true }
    ): ICategory {
        val objectMapper = ObjectMapper()
        val entity: T = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java) as T
        if (!validate(entity)) throw CategoryValidateException("notValidate", "Not validate")
        return create(entity)
    }

    fun update(id: Long, entity: T, validate: (Long, T) -> Boolean = { _, _ -> true }): T {
        if (!validate(id, entity)) throw CategoryValidateException("notValidate", "Not validate")
        return repository.save(entity.apply { this.id = id })
    }

    fun update(
        category: CategoryType,
        id: Long,
        entityDTO: Map<String, Any>,
        validate: (Long, T) -> Boolean = { _, _ -> true }
    ): ICategory {
        val objectMapper = ObjectMapper()
        val entity = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java) as T
        if (!validate(id, entity)) throw CategoryValidateException("notValidate", "Not validate")
        return update(id, entity)
    }

    fun deleteById(id: Long) = repository.deleteById(id)
}
