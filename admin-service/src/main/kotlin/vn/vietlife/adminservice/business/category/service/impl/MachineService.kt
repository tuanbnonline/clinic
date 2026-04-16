package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.MachineSearchModel
import vn.vietlife.adminservice.business.category.dto.response.LabMachineDTO
import vn.vietlife.adminservice.business.category.dto.response.MachineRes
import vn.vietlife.adminservice.business.category.dto.response.ModalityInfor
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Machine
import vn.vietlife.adminservice.business.category.exception.MedicineDuplicateException
import vn.vietlife.adminservice.business.category.repository.MachineRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class MachineService(
    override val repository: MachineRepository,
    objectMapper: ObjectMapper,
    private val requestUtils: RequestUtils
) :
    ACategoryService<Machine>(
        repository,
        objectMapper
    ) {

    override val categoryType: CategoryType
        get() = CategoryType.LAB_MACHINE


    fun search(searchModel: MachineSearchModel, pageable: Pageable): Page<Machine> {
        return repository.search(searchModel, pageable)
    }

    fun getAllById(ids: Collection<UUID>): List<Machine> {
        return repository.findAllById(ids)
    }

    fun getAllByServiceId(serviceId: UUID, serviceGroupId: UUID): List<MachineRes> {
        val siteId = requestUtils.getSiteId()
        return repository.findAllByServiceIdAndServiceGroupId(serviceId, serviceGroupId, siteId)
    }

    fun getAllByServiceGroupId(serviceGroupId: UUID): List<MachineRes> {
        val siteId = requestUtils.getSiteId()!!
        return repository.findAllByServiceGroupIdAndSiteId(serviceGroupId, siteId)
    }

    fun getListMachineToPacs(): List<ModalityInfor> {
        return repository.getListMachineToPacs()
    }

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<LabMachineDTO> {
        val siteId = requestUtils.getSiteId()
        return repository.searchCommonCustom(siteId, searchModel.normalize(), pageable)
    }

    fun SearchModel.normalize(): SearchModel = apply {
        name = name.nullIfBlank()
        code = code.nullIfBlank()
    }

    fun String?.nullIfBlank(): String? {
        return if (this.isNullOrBlank()) null else this
    }

    override fun create(entity: Machine): Machine {

        val codeExists = entity.code?.let { repository.existsByCode(it) }
        if (codeExists == true) {
            throw MedicineDuplicateException(
                code = "DUPLICATE_CODE",
                message = "Mã máy đã tồn tại: ${entity.code}",
                data = mapOf("code" to entity.code)
            )
        }

        val nameExists = entity.name?.let { repository.existsByName(it) }
        if (nameExists == true) {
            throw MedicineDuplicateException(
                code = "DUPLICATE_NAME",
                message = "Tên máy đã tồn tại: ${entity.name}",
                data = mapOf("name" to entity.name)
            )
        }
        return repository.save(entity)
    }

    override fun update(id: UUID, entity: Machine): Machine {
        val savedMachine = findById(id)
        val codeExists = entity.code?.let { repository.existsByCode(it, id) }
        if (codeExists == true) {
            throw MedicineDuplicateException(
                code = "DUPLICATE_CODE",
                message = "Mã máy đã tồn tại: ${entity.code}",
                data = mapOf("code" to entity.code)
            )
        }

        val nameExists = entity.name?.let { repository.existsByName(it, id) }
        if (nameExists == true) {
            throw MedicineDuplicateException(
                code = "DUPLICATE_NAME",
                message = "Tên máy đã tồn tại: ${entity.name}",
                data = mapOf("name" to entity.name)
            )
        }

        savedMachine.code = entity.code
        savedMachine.name = entity.name
        savedMachine.codeLis = entity.codeLis
        savedMachine.siteId = entity.siteId
        savedMachine.isActive = entity.isActive
        savedMachine.isLease = entity.isLease
        savedMachine.codeAccount = entity.codeAccount
        savedMachine.manufacture = entity.manufacture

        return super.update(id, savedMachine)
    }

    fun getTestingMachines() = repository.findTestingMachines(FixedCategoryCode.TESTING_MACHINE_TYPE_CODE.code)
}
