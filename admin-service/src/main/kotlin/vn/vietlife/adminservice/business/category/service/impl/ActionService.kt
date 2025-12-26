package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.Action
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.ActionNotFoundException
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.ActionRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class ActionService(
    override val repository: ActionRepository, objectMapper: ObjectMapper
) : ACategoryService<Action>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.ACTION

    override fun validateCreate(entity: Action): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun getAllActions() = repository.findAllByIsDeleted(false)

    @Transactional
    fun syncActions(actions: List<Action>) {
        val savedActions = repository.findAll().associateBy { it.code }
        val actionsToSave = mutableListOf<Action>()

        val actionCodes = actions.mapNotNull { it.code }.toSet()

        actions.forEach { action ->
            val savedAction = savedActions[action.code]

            if (savedAction == null) {
                actionsToSave.add(
                    Action(
                        code = action.code!!,
                        name = action.name,
                        isActive = true,
                        isDeleted = false
                    )
                )
            } else {
                var hasUpdated = false

                if (savedAction.name != action.name) {
                    savedAction.name = action.name
                    hasUpdated = true
                }
                if (savedAction.isActive != true) {
                    savedAction.isActive = true
                    hasUpdated = true
                }
                if (savedAction.isDeleted == true) {
                    savedAction.isDeleted = false
                    hasUpdated = true
                }

                if (hasUpdated) {
                    actionsToSave.add(savedAction)
                }
            }
        }

        savedActions.values
            .filter { it.code !in actionCodes && it.isActive == true }
            .forEach { action ->
                action.isActive = false
                actionsToSave.add(action)
            }

        if (actionsToSave.isNotEmpty()) {
            repository.saveAll(actionsToSave)
        }
    }

    fun getById(actionId: UUID): Action = repository.findById(actionId)
        .orElseThrow { ActionNotFoundException("actionNotFound", "Action $actionId not found") }
}
