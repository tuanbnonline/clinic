package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.mapper.EmployeeSaleLineMapper
import vn.vietlife.adminservice.business.category.dto.request.DoctorCooperateSearchRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchCollaboratingDoctorRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchListEmployeeSaleLineRequest
import vn.vietlife.adminservice.business.category.dto.response.*
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.exception.EmployeeNotFoundException
import vn.vietlife.adminservice.business.category.repository.EmployeeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.config.Action
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.sercurity.abac.AllowedIdsHelper
import vn.vietlife.service.JdbcExcelExportService
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.abac.AbacDataScopeHelper
import vn.vietlife.utils.mapper.AnnotationExportMapper
import java.util.*

@Service
class EmployeeService(
    override val repository: EmployeeRepository,
    private val requestUtils: RequestUtils,
    objectMapper: ObjectMapper,
    private val userService: UserService,
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService
) : ACategoryService<Employee>(repository, objectMapper) {
    @Autowired(required = false)
    private var abacDataScopeHelper: AbacDataScopeHelper? = null

    @Autowired(required = false)
    private var allowedIdsHelper: AllowedIdsHelper? = null

    override val categoryType: CategoryType
        get() = CategoryType.EMPLOYEE

    fun search(search: SearchEmployeeRequestDTO, pageable: Pageable): Page<EmployeeProjection> {
        return repository.search(search, pageable)
    }

    fun findByEmployeeId(employeeId: UUID) = repository.findByEmployeeId(employeeId) ?: throw EmployeeNotFoundException(
        "employeeNotFound",
        "Không tìm thấy nhân viên"
    )

    fun getCollaboratingDoctors(code: String, name: String, pageable: Pageable): Page<CollaboratingDoctorProjection> {
        val scopeGroups = abacDataScopeHelper?.getDataScope("EMPLOYEE_PARTNER_SALE", Action.VIEW)
        val allowIds = allowedIdsHelper?.getAllowedIds("EMPLOYEE_PARTNER_SALE", scopeGroups)

        return repository.findCollaboratingDoctors(
            code,
            name,
            allowIds != null,
            allowIds ?: listOf(),
            pageable
        )
    }

    fun getCollaboratingDoctorsById(id: UUID) =
        repository.findCollaboratingDoctorDetailById(id) ?: throw EmployeeNotFoundException(
            "doctorColabNotFound",
            "Không tìm thấy bác sĩ hợp tác"
        )
    fun getEmployeeCollaboratingDoctor(search: SearchEmployeeRequestDTO, pageable: Pageable) =
        repository.getEmployeeCollaboratingDoctor(search, pageable)

    fun getDoctors() =
        repository.findDoctors(FixedCategoryCode.EMPLOYEE_DOCTOR_TITLE_CODE.code)

    fun getListUserToPacs() =
        repository.getListUserToPacs()

    fun getBySiteIdLogin(siteId: UUID): List<EmployeeProjection> {
        return repository.getBySiteIdLogin(siteId)
    }

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SearchEmployeeProjection> {
        val siteIdLogin = requestUtils.getSiteId()
        //val isAdmin = userService.isCurrentUserAdmin()
        return repository.searchCommonCustom(siteIdLogin, searchModel, pageable)
    }

    fun exportJdbcStreaming(
        searchModel: SearchCollaboratingDoctorRequest,
        response: HttpServletResponse
    ) {

        val scopeGroups = abacDataScopeHelper?.getDataScope("EMPLOYEE_PARTNER_SALE", Action.VIEW)
        val allowIds = allowedIdsHelper?.getAllowedIds("EMPLOYEE_PARTNER_SALE", scopeGroups)

        val (sql, params) = repository.buildExportSql(
            search = searchModel,
            allowIds != null,
            allowIds ?: listOf(),
        )

        jdbcStreamingService.checkHasData(sql, params)

        val mapper = AnnotationExportMapper(ExportCollaboratingDoctorDTO::class.java)

        jdbcExcelExportService.export(
            response = response,
            templatePath = "/export-template/collaborating-doctor-template.xlsx",
            sheetName = "Sheet1",
            fileName = "collaborating-doctor-template.xlsx",
            sql = sql,
            params = params,
            mapper = mapper::map
        )
    }

    fun getListEmployeeBySaleLine(searchModel: SearchListEmployeeSaleLineRequest, pageable: Pageable): Page<SearchListEmployeeSaleLineResponse> {
        return EmployeeSaleLineMapper.toDtoSaleLinePage(repository.getListEmployeeBySaleLine(searchModel, pageable), pageable)
    }

    fun getCollaboratingDoctorsSaleLine(search: DoctorCooperateSearchRequest, pageable: Pageable): Page<CollaboratingDoctorSaleLineProjection> {
        return repository.getCollaboratingDoctorsSaleLine(
            search,
            pageable
        )
    }

}
