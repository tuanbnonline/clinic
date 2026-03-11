package vn.vietlife.adminservice.business.category.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.BusinessPartnerRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchBusinessPartnerRequest
import vn.vietlife.adminservice.business.category.dto.response.BusinessPartnerResponse
import vn.vietlife.adminservice.business.category.entity.BusinessPartner
import vn.vietlife.adminservice.business.category.exception.BusinessPartnerNotFoundException
import vn.vietlife.adminservice.business.category.repository.BusinessPartnerRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.util.*

@Service
@Transactional
class BusinessPartnerService(
    private val businessPartnerRepository: BusinessPartnerRepository,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
) {
    fun getAll(search: SearchBusinessPartnerRequest, pageable: Pageable): Page<BusinessPartnerResponse> {
        return businessPartnerRepository.search(search, pageable)
    }

    fun getByIdDetail(id: UUID): BusinessPartnerResponse {
        return businessPartnerRepository.getByIdDetail(id)
    }

    fun create(request: BusinessPartnerRequest): BusinessPartner {
        return businessPartnerRepository.save(
            modelMapper.map(request, BusinessPartner::class.java).apply {
                code = generateCode()
            }

        )
    }

    private fun generateCode(): String {
        val code = "PNR"
        val seq = jpaUtils.getCurrentSeqByTableName("sys_partner")

        return (code + seq.toString().padStart(5, '0')).also {
            jpaUtils.increaseSeqByTableName("sys_partner")
        }

    }

    fun update(id: UUID, request: BusinessPartnerRequest): BusinessPartner {
        return getById(id).apply {
            groupPartner = request.groupPartner
            addressId = request.addressId
            addressText = request.addressText
            fullAddress = request.fullAddress
            phoneNumber = request.phoneNumber
            employeeId = request.employeeId
            isCustomer = request.isCustomer
            isSupplier = request.isSupplier
            name = request.name
            isActive = request.isActive

            businessPartnerRepository.save(this)
        }
    }

    fun delete(id: UUID) {
        getById(id).apply {
            isDeleted = true
            businessPartnerRepository.save(this)
        }
    }

    private fun getById(id: UUID): BusinessPartner {
        return businessPartnerRepository.findByIdAndIsDeleted(id) ?: throw BusinessPartnerNotFoundException(
            "notFound",
            "Đối tác không tồn tại"
        )
    }
}