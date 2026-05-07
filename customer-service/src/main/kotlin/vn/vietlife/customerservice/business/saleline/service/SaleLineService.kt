package vn.vietlife.customerservice.business.saleline.service

import jakarta.servlet.http.HttpServletResponse
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.request.*
import vn.vietlife.customerservice.business.promotion.dto.response.ExportMembershipCardsDTO
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardRepository
import vn.vietlife.customerservice.business.saleline.dto.mapper.SaleLineMapper
import vn.vietlife.customerservice.business.saleline.dto.request.CreateSaleLineRequest
import vn.vietlife.customerservice.business.saleline.dto.request.SearchViewEmployeeRequest
import vn.vietlife.customerservice.business.saleline.dto.request.UpdateSaleLineRequest
import vn.vietlife.customerservice.business.saleline.dto.response.ListEmployeeResponse
import vn.vietlife.customerservice.business.saleline.dto.response.ListSaleLineResponse
import vn.vietlife.customerservice.business.saleline.entity.SaleLine
import vn.vietlife.customerservice.business.saleline.exception.SaleLineNotValidException
import vn.vietlife.customerservice.business.saleline.repository.SaleLineLevelRepository
import vn.vietlife.customerservice.business.saleline.repository.SaleLineRepository
import vn.vietlife.service.JdbcExcelExportService
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.mapper.AnnotationExportMapper
import java.util.*

@Service
@Transactional
class SaleLineService(
    private val repository: MembershipCardRepository,
    private val modelMapper: ModelMapper,
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService,
    private val saleLineRepository: SaleLineRepository,
    private val saleLineLevelRepository: SaleLineLevelRepository

) {

    fun create(request: CreateSaleLineRequest) {

        validateDuplicateCreate(request.type,
            request.level,
            request.employeeId)

        validateCheckLevelCreate(request.type,
            request.level,
            request.employeeId)

        val entity = modelMapper.map(request, SaleLine::class.java)
        saleLineRepository.save(entity)
    }

    fun validateDuplicateCreate(type: UUID?,
                                level: UUID?,
                                employeeId: UUID?,
                                id: UUID? = null) {
        val count = saleLineRepository.countDuplicateByCreateSaleLineRequest(type,
            level,
            employeeId,
            id)
        if(count != 0L) {
            throw SaleLineNotValidException("notValid", "Đã tồn tại tuyến kinh doanh")
        }
    }

    fun validateCheckLevelCreate(type: UUID?,
                                 level: UUID?,
                                 employeeId: UUID?,
                                 id: UUID? = null) {
        val count = saleLineRepository.countCheckLevelByCreateSaleLineRequest(type,
            level,
            employeeId,
            id)
        if(count != 0L) {
            throw SaleLineNotValidException("notValid", "Nhân viên đã tồn tại trong loại tuyến kinh doanh và cấp tuyến")
        }
    }

    fun search(pageable: Pageable): Page<ListSaleLineResponse> {

        val projectionPage =  saleLineRepository.search(pageable)
        return SaleLineMapper.toDtoSaleLinePage(projectionPage)
    }

    fun viewEmployee(managerId: UUID?, search: SearchViewEmployeeRequest, pageable: Pageable): Page<ListEmployeeResponse> {
        val projectionPage =  saleLineRepository.getListEmployeeWithPaging(managerId, search, pageable)
        return SaleLineMapper.toDtoEmployeePage(projectionPage, pageable)
    }

    fun update(id: UUID, request: UpdateSaleLineRequest) {
        val saleLine = getById(id)

        validateDuplicateCreate(
            saleLine.type,
            saleLine.level,
            request.employeeId,
            id)

        validateCheckLevelCreate(
            saleLine.type,
            saleLine.level,
            request.employeeId,
            id)

        saleLine.apply {
            employeeId = request.employeeId
            isActive = request.isActive
        }
        saleLineRepository.save(saleLine)
    }

    fun deleteById(id: UUID) {
        val saleLine = getById(id)

        val saleLines = saleLineRepository
            .findByManagerIdAndIsDeleted(saleLine.employeeId)
            .plus(saleLine)

        saleLines.forEach { it.isDeleted = true }

        saleLineRepository.saveAll(saleLines)
    }

    fun getById(id: UUID?): SaleLine {
        if(id == null) {
            throw SaleLineNotValidException("notFound", "Không tìm thấy tuyến kinh doanh")
        }
        val saleLine = saleLineRepository.findByIdAndIsDeleted(id)
            ?: throw SaleLineNotValidException("notFound", "Không tìm thấy tuyến kinh doanh")
        return saleLine
    }

    @Transactional
    fun addEmployee(id: UUID?, newEmployeeIds: Set<UUID>) {
        val saleLine = getById(id)
        val levelAdd = getLevel(saleLine.level)

        val oldSaleLines = getEmployeeByManagerId(saleLine.employeeId)

        val oldEmployeeIds = oldSaleLines.mapNotNullTo(mutableSetOf()) { it.employeeId }

        val toDeleteIds = oldSaleLines
            .filter { it.employeeId !in newEmployeeIds }
            .map { it.id }

        val toAdd = newEmployeeIds - oldEmployeeIds

        if (toDeleteIds.isNotEmpty()) {
            saleLineRepository.softDelete(toDeleteIds)
        }

        if (toAdd.isNotEmpty()) {
            saleLineRepository.saveAll(
                toAdd.map {
                    SaleLine(
                        type = saleLine.type,
                        level = levelAdd,
                        employeeId = it,
                        managerId = saleLine.employeeId
                    )
                }
            )
        }
    }

    private fun getLevel(level: UUID?): UUID? {
        if(level == null) {
            throw SaleLineNotValidException("notFound", "Không tìm thấy cấp tuyến kinh doanh")
        }
        val saleLineLevel = saleLineLevelRepository.findByIdAndIsActiveAndIsDeleted(level)
            ?: throw SaleLineNotValidException("notFound", "Không tìm thấy cấp tuyến kinh doanh")
        return saleLineLevelRepository.getLevel(saleLineLevel.level)
    }

    private fun getEmployeeByManagerId(managerId: UUID?): List<SaleLine> {
        val saleLineList =  saleLineRepository.findByManagerIdAndIsDeleted(managerId)
        return saleLineList
    }

    fun exportJdbcStreaming(
        searchModel: SearchMembershipCardDTO,
        response: HttpServletResponse
    ) {

        val (sql, params) = repository.buildExportSql(
            search = searchModel,
        )

        jdbcStreamingService.checkHasData(sql, params)

        val mapper = AnnotationExportMapper(ExportMembershipCardsDTO::class.java)

        jdbcExcelExportService.export(
            response = response,
            templatePath = "/template/export/membership-cards-template.xlsx",
            sheetName = "Sheet1",
            fileName = "membership-cards-template.xlsx",
            sql = sql,
            params = params,
            mapper = mapper::map
        )
    }
}