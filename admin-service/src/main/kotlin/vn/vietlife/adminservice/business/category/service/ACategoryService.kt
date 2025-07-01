package vn.vietlife.adminservice.business.category.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.entity.ICategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import vn.vietlife.adminservice.business.category.exception.CategoryNotFoundException
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import vn.vietlife.adminservice.business.category.repository.findAllActive
import vn.vietlife.adminservice.business.category.repository.findByCode

@Service
abstract class ACategoryService<T : ICategory>(
    protected val repository: ICategoryRepository<T>,
    protected val objectMapper: ObjectMapper,

    ) {
    abstract val categoryType: CategoryType
    fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<out Any>? {
        return repository.searchCommon(searchModel, pageable)
    }

    //Validate
    fun validateFindById(id: Long): Boolean = true
    fun validateFindByCode(code: String): Boolean = true
    fun validateCreate(entity: T): Boolean {

        return true
    }

    fun validateUpdate(id: Long, entity: T): Boolean = true
    fun validateDelete(id: Long): Boolean = true

    fun findAll(): List<T> = repository.findAll()

    fun findAllActive(): List<BaseCategory> = repository.findAllActive(
        categoryType.categoryClass,
    ) { entity ->
        if (Employee::class.java.isAssignableFrom(categoryType.categoryClass.java)) {
            BaseCategory(entity as Employee)
        } else {
            objectMapper.convertValue(entity, BaseCategory::class.java)
        }
    }

    fun findById(id: Long): T {
        if (!validateFindById(id)) throw CategoryValidateException("notValidate", "Not validate")
        return repository.findById(id)
            .orElseThrow { CategoryNotFoundException("notFound", "$categoryType not found with $id") }
    }

    fun findByCode(code: String): BaseCategory? {
        if (!validateFindByCode(code)) throw CategoryValidateException("notValidate", "Not validate")
        return repository.findByCode(categoryType.categoryClass, code, { entity ->
            if (Employee::class.java.isAssignableFrom(categoryType.categoryClass.java)) {
                BaseCategory(entity as Employee)
            } else {
                objectMapper.convertValue(entity, BaseCategory::class.java)
            }
        })
    }

    fun create(entity: T): T {
        if (!validateCreate(entity)) throw CategoryValidateException("notValidate", "Not validate")
        return repository.save(entity)
    }

    fun create(
        category: CategoryType,
        entityDTO: Map<String, Any>,
    ): ICategory {
        val entity: T = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java) as T
        return create(entity)
    }

    fun update(id: Long, entity: T): T {
        findById(id)
        if (!validateUpdate(id, entity)) throw CategoryValidateException("notValidate", "Not validate")
        return repository.save(entity.apply { this.id = id })
    }

    fun update(
        category: CategoryType,
        id: Long,
        entityDTO: Map<String, Any>,
    ): ICategory {
        val entity = objectMapper.convertValue(entityDTO, categoryType.categoryClass.java) as T
        return update(id, entity)
    }

    fun deleteById(id: Long): Long {
        if (!validateDelete(id)) throw CategoryValidateException("notValidate", "Not validate")
        findById(id).run {
            if (this is ICategoryCanDelete) {
                isDeleted = true
                repository.save(this)
            } else throw NotImplementedError("can not delete this entity")
        }
        return id
    }

//    fun activeById(id: Long) {
//        findById(id).run {
//            isActive = true
//            repository.save(this)
//        }
//    }
//
//    fun deActiveById(id: Long) {
//        findById(id).run {
//            isActive = false
//            repository.save(this)
//        }
//    }
}
