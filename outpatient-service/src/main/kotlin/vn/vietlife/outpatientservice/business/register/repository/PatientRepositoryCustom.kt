package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.dto.response.CustomerResponseDTO

interface PatientRepositoryCustom {

    fun searchCustomerCustom(
        searchModel: PatientSearchRequestDTO,
        pageable: Pageable
    ): Page<CustomerResponseDTO>

    fun buildExportSql(
        searchModel: PatientSearchRequestDTO,
        params: MutableList<Any>
    ): String
}