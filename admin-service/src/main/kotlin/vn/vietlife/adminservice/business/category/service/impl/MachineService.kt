package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.MachineSearchModel
import vn.vietlife.adminservice.business.category.dto.response.MachineRes
import vn.vietlife.adminservice.business.category.dto.response.ModalityInfor
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Machine
import vn.vietlife.adminservice.business.category.repository.MachineRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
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

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable) =
        repository.searchCommon(searchModel.normalize(), pageable)

    fun SearchModel.normalize(): SearchModel = apply {
        name = name.nullIfBlank()
        code = code.nullIfBlank()
    }

    fun String?.nullIfBlank(): String? {
        return if (this.isNullOrBlank()) null else this
    }

}
