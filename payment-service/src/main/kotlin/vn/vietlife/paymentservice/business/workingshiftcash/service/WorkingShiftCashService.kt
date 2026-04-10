package vn.vietlife.paymentservice.business.workingshiftcash.service

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.constant.payment.WorkingShiftCashStatus
import vn.vietlife.paymentservice.business.workingshiftcash.constant.CategoryConstants
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.CloseWorkingShiftCashRequest
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.OpenWorkingShiftCashRequest
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.SearchWorkingShiftCashRequest
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.DetailCloseWorkingShiftCashResponseDTO
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.DetailWorkingShiftCashResponseDTO
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.ExportWorkingShiftCashResponseDTO
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.SearchWorkingShiftCashResponseDTO
import vn.vietlife.paymentservice.business.workingshiftcash.repository.WorkingShiftCashRepository
import vn.vietlife.paymentservice.business.workingshiftcash.ultil.WorkingShiftCashMapper
import vn.vietlife.utils.datetime.DateTimeUtils
import vn.vietlife.paymentservice.business.workingshiftcash.entity.WorkingShiftCash
import vn.vietlife.paymentservice.business.workingshiftcash.entity.WorkingShiftCashLog
import vn.vietlife.paymentservice.business.workingshiftcash.exception.WorkingShiftCashIsClosedException
import vn.vietlife.paymentservice.business.workingshiftcash.exception.WorkingShiftCashNotFoundException
import vn.vietlife.paymentservice.business.workingshiftcash.repository.WorkingShiftCashLogRepository
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.dto.response.CategoryFeignResponseDTO
import vn.vietlife.utils.mapper.JsonUtil
import vn.vietlife.utils.payload.FeignResponse
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import java.math.BigDecimal
import java.sql.ResultSet
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class WorkingShiftCashService(
    private val workingShiftCashRepository: WorkingShiftCashRepository,
    private val workingShiftCashLogRepository: WorkingShiftCashLogRepository,
    private val jdbcStreamingService: JdbcStreamingService,
    val requestUtils: RequestUtils,
    private val adminClient: AdminClient,
) {

    fun getWorkingShiftCategory(groupCode: String = CategoryConstants.GroupCode.WORKING_SHIFT,
    ): FeignResponse<List<CategoryFeignResponseDTO>> {

        return adminClient.getListByGroupCode(groupCode)
    }

    fun detail(
        id: UUID,
    ): DetailWorkingShiftCashResponseDTO {

        val workingShiftCashExisted = workingShiftCashRepository.findDetailByWorkingShiftCashId(id)
            ?: throw WorkingShiftCashNotFoundException(id)

        return WorkingShiftCashMapper.mapToDTODetail(workingShiftCashExisted)
    }

    fun detailClose(
        id: UUID,
    ): DetailCloseWorkingShiftCashResponseDTO {

        val workingShiftCashExisted = workingShiftCashRepository.findDetailByWorkingShiftCashId(id)
            ?: throw WorkingShiftCashNotFoundException(id)

        return WorkingShiftCashMapper.mapToDetailCloseWorkingShiftCashResponseDTO(workingShiftCashExisted)
    }

    fun search(
        searchModel: SearchWorkingShiftCashRequest,
        pageable: Pageable,
    ): Page<SearchWorkingShiftCashResponseDTO> {

        val (staffCloseShiftFrom, staffCloseShiftTo) =
            DateTimeUtils.toDateTimeRange(
                searchModel.staffCloseShiftFrom,
                searchModel.staffCloseShiftTo
            )
        val pageResult =
            workingShiftCashRepository.search(requestUtils.getSiteId(), staffCloseShiftFrom, staffCloseShiftTo, searchModel, pageable)

        return WorkingShiftCashMapper.mapToPageDTO(
            pageResult,
            pageable
        )
    }

    @Transactional
    fun openWorkingShiftCash(openWorkingShiftCashRequest: OpenWorkingShiftCashRequest) {

        validateOpenRequest(openWorkingShiftCashRequest)

        val workingShiftCash = WorkingShiftCash(
            workingShiftId = openWorkingShiftCashRequest.workingShiftId,
            openingCash = openWorkingShiftCashRequest.openingCash,
            handedOverBy = openWorkingShiftCashRequest.handedOverBy,
            openedBy = openWorkingShiftCashRequest.openedBy,
            openingNote = openWorkingShiftCashRequest.openingNote,
            status = WorkingShiftCashStatus.OPEN,
            openedAt = LocalDateTime.now(),
            isActive = true,
            isDeleted = false,
            siteId = requestUtils.getSiteId(),
        )
        val saved = workingShiftCashRepository.save(workingShiftCash)

        val id = requireNotNull(saved.id) { "Ca làm việc mới mở không có id" }

        saveOpenWorkingShiftCashLog(id, openWorkingShiftCashRequest, saved)
    }

    private fun validateOpenRequest(req: OpenWorkingShiftCashRequest) {

        requireNotNull(req.workingShiftId) {
            "Ca làm việc không được để trống"
        }

        val openingCash = requireNotNull(req.openingCash) {
            "Tiền quỹ đầu ca không được để trống"
        }

        require(openingCash >= BigDecimal.ZERO) {
            "Số tiền đầu ca phải lớn hơn hoặc bằng 0"
        }

        requireNotNull(req.openedBy) {
            "Người nhận không được để trống"
        }
    }

    fun saveOpenWorkingShiftCashLog(id: UUID,
                                    openWorkingShiftCashRequest: OpenWorkingShiftCashRequest,
                                    saved: WorkingShiftCash) {

        val workingShiftCashLog = WorkingShiftCashLog(
            workingShiftCashId = id,
            actionBy = requestUtils.getUserId(),
            actionAt = LocalDateTime.now(),
            newData = JsonUtil.toJson(saved),
            oldData = null,
            ipAddress = requestUtils.ipAddress,
            deviceInfo = requestUtils.userAgent,
            isActive = true,
            isDeleted = false
        )
        workingShiftCashLogRepository.save(workingShiftCashLog)
    }

    @Transactional
    fun closeWorkingShiftCash(id: UUID, closeWorkingShiftCashRequest: CloseWorkingShiftCashRequest) {

        val workingShiftCashExisted = workingShiftCashRepository.findByWorkingShiftCashId(id)

        validateCloseRequest(id, workingShiftCashExisted, closeWorkingShiftCashRequest)

        val oldData = workingShiftCashExisted?.let { JsonUtil.toJson(it) }

        val expectedCashCal = workingShiftCashRepository.getExpectedCash(id)

        val actualCashCal = closeWorkingShiftCashRequest.actualCash ?: BigDecimal.ZERO

        workingShiftCashExisted?.apply {
            status = WorkingShiftCashStatus.CLOSED
            closedAt = LocalDateTime.now()
            closedBy = requestUtils.getUserId()
            actualCash = closeWorkingShiftCashRequest.actualCash
            officialCash = closeWorkingShiftCashRequest.officialCash
            withdrawnCash = closeWorkingShiftCashRequest.withdrawnCash
            remainingCash = closeWorkingShiftCashRequest.remainingCash
            closingNote = closeWorkingShiftCashRequest.closingNote
            expectedCash = expectedCashCal
            difference = expectedCashCal - actualCashCal
        }

        workingShiftCashExisted?.let { workingShiftCashRepository.save(it) }

        if (workingShiftCashExisted != null) {
            saveCloseWorkingShiftCashLog(id, closeWorkingShiftCashRequest, workingShiftCashExisted, oldData)
        }
    }

    fun saveCloseWorkingShiftCashLog(id: UUID,
                                     closeWorkingShiftCashRequest: CloseWorkingShiftCashRequest,
                                     workingShiftCashExisted: WorkingShiftCash,
                                     oldData: String?
    ) {

        val workingShiftCashLog = WorkingShiftCashLog(
            workingShiftCashId = id,
            actionBy = requestUtils.getUserId(),
            actionAt = LocalDateTime.now(),
            newData = JsonUtil.toJson(workingShiftCashExisted),
            oldData = oldData,
            ipAddress = requestUtils.ipAddress,
            deviceInfo = requestUtils.userAgent,
            isActive = true,
            isDeleted = false
        )
        workingShiftCashLogRepository.save(workingShiftCashLog)
    }

    private fun validateCloseRequest(id: UUID, workingShiftCash: WorkingShiftCash?, req: CloseWorkingShiftCashRequest) {

        if (workingShiftCash == null) {
            throw WorkingShiftCashNotFoundException(id)
        }

        if(workingShiftCash.status == WorkingShiftCashStatus.CLOSED) {
            throw WorkingShiftCashIsClosedException(id)
        }

        val actualCash = req.actualCash
        val officialCash = req.officialCash
//        val remainingCash = req.remainingCash
        val withdrawnCash = req.withdrawnCash

        if (actualCash != null) {
            require(actualCash >= BigDecimal.ZERO) {
                "Tiền thực tế cuối ca phải lớn hơn hoặc bằng 0"
            }
        }

        if (officialCash != null) {
            require(officialCash >= BigDecimal.ZERO) {
                "Tiền chốt phải lớn hơn hoặc bằng 0"
            }
        }

//        if (remainingCash != null) {
//            require(remainingCash >= BigDecimal.ZERO) {
//                "Tiền còn lại chốt ca phải lớn hơn hoặc bằng 0"
//            }
//        }

        if (withdrawnCash != null) {
            require(withdrawnCash >= BigDecimal.ZERO) {
                "Tiền rút ra phải lớn hơn hoặc bằng 0"
            }
        }
    }

    fun exportJdbcStreaming(
        response: HttpServletResponse,
        searchModel: SearchWorkingShiftCashRequest
    ) {

        val (staffCloseShiftFrom, staffCloseShiftTo) =
            DateTimeUtils.toDateTimeRange(
                searchModel.staffCloseShiftFrom,
                searchModel.staffCloseShiftTo
            )

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            workingShiftCashRepository.search(
                requestUtils.getSiteId(),
                staffCloseShiftFrom,
                staffCloseShiftTo,
                searchModel,
                PageRequest.of(page, size)
            )
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "working-shift-cash-template.xlsx"
        )

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/working-shift-cash-template.xlsx")

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportWorkingShiftCashResponseDTO>()

            val sql = workingShiftCashRepository.buildExportSqlWorkingShiftCash(
                requestUtils.getSiteId(),
                searchModel,
                staffCloseShiftFrom,
                staffCloseShiftTo,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportWorkingShiftCashResponseDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportWorkingShiftCashResponseDTO(index: Int, rs: ResultSet): ExportWorkingShiftCashResponseDTO {

        return ExportWorkingShiftCashResponseDTO(

            index = index,

            id = rs.getObject("id", UUID::class.java),

            status = rs.getString("status")
                ?.let { value ->
                    WorkingShiftCashStatus.entries
                        .find { it.name == value }
                        ?.displayText
                },

            shiftCode = rs.getString("shiftCode"),

            openedAt = rs.getTimestamp("openedAt")
                ?.toLocalDateTime(),

            openedAtString = DateFormatUtil.formatDateTimeString(
                rs.getTimestamp("openedAt")
            ),

            openedBy = rs.getString("openedBy"),

            closedAt = rs.getTimestamp("closedAt")
                ?.toLocalDateTime(),

            closedAtString = DateFormatUtil.formatDateTimeString(
                rs.getTimestamp("closedAt")
            ),

            closedBy = rs.getString("closedBy"),

            openingCash = rs.getBigDecimal("openingCash"),

            openingCashString = NumberFormatUtil.formatNumber(rs.getBigDecimal("openingCash")),

            expectedCash = rs.getBigDecimal("expectedCash"),

            expectedCashString = NumberFormatUtil.formatNumber(rs.getBigDecimal("expectedCash")),

            withdrawnCash = rs.getBigDecimal("withdrawnCash"),

            withdrawnCashString = NumberFormatUtil.formatNumber(rs.getBigDecimal("withdrawnCash")),

            remainingCash = rs.getBigDecimal("remainingCash"),

            remainingCashString = NumberFormatUtil.formatNumber(rs.getBigDecimal("remainingCash")),
        )
    }
}