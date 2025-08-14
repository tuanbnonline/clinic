package vn.vietlife.adminservice.business.category.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.AdministrativeDivisionSearchModel
import vn.vietlife.adminservice.business.category.entity.AdministrativeDivision
import vn.vietlife.adminservice.business.category.exception.AdministrativeDivisionNotFoundException
import vn.vietlife.adminservice.business.category.repository.AdministrativeDivisionRepository
import java.util.*

@Service
class AdministrativeDivisionService(
    private val repo: AdministrativeDivisionRepository
) {
    fun search(
        searchModel: AdministrativeDivisionSearchModel,
        pageable: Pageable
    ): Page<AdministrativeDivision> {
        return repo.search(searchModel, pageable)
    }

    fun findById(id: UUID): AdministrativeDivision? {
        return repo.findById(id)
            .orElseThrow { AdministrativeDivisionNotFoundException("notFound", "Administrative division not found") }
    }

}