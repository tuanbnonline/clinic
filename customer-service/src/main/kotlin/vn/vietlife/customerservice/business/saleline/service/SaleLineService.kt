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
import vn.vietlife.customerservice.business.saleline.dto.request.SearchSaleLineRequest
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
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.mapper.AnnotationExportMapper
import java.time.LocalDateTime
import java.util.*

@Service
@Transactional
class SaleLineService(
    private val repository: MembershipCardRepository,
    private val modelMapper: ModelMapper,
    private val jdbcExcelExportService: JdbcExcelExportService,
    private val jdbcStreamingService: JdbcStreamingService,
    private val saleLineRepository: SaleLineRepository,
    private val saleLineLevelRepository: SaleLineLevelRepository,
    private val requestUtils: RequestUtils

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
            throw SaleLineNotValidException("notValid", "Nhân viên đã tồn tại trong loại tuyến kinh doanh và cấp tuyến khác")
        }
    }

    fun search(request: SearchSaleLineRequest, pageable: Pageable): Page<ListSaleLineResponse> {
        val projectionPage= saleLineRepository.search(request, pageable)
        return SaleLineMapper.toDtoSaleLinePage(projectionPage)
    }

    fun viewEmployee(managerId: UUID?, type: UUID?, search: SearchViewEmployeeRequest, pageable: Pageable): Page<ListEmployeeResponse> {
        val projectionPage =  saleLineRepository.getListEmployeeWithPaging(managerId, type, search, pageable)
        return SaleLineMapper.toDtoEmployeePage(projectionPage, pageable)
    }

    fun update(id: UUID, request: UpdateSaleLineRequest) {
        val saleLineUpdate = getById(id)

        val isNotChanged =
            saleLineUpdate.level == request.level &&
            saleLineUpdate.employeeId == request.employeeId &&
            saleLineUpdate.isActive == request.isActive

        if (isNotChanged) {
            return
        }

        validateDuplicateCreate(
            saleLineUpdate.type,
            saleLineUpdate.level,
            request.employeeId,
            id)

        validateCheckLevelCreate(
            saleLineUpdate.type,
            saleLineUpdate.level,
            request.employeeId,
            id)

        val oldSaleLines = saleLineRepository.getAllEmployee(saleLineUpdate.type, saleLineUpdate.employeeId)
            .toMutableList()

        val newLevel = getLevelById(request.level)
        val oldLevel = getLevelById(saleLineUpdate.level)

        updateLevel(saleLineUpdate.employeeId, newLevel, oldLevel, oldSaleLines)

        updateManagerId(request.employeeId, saleLineUpdate.employeeId, oldSaleLines)

        updateIsActive(saleLineUpdate.employeeId, request.isActive, saleLineUpdate.isActive, oldSaleLines)

        saleLineUpdate.apply {
            employeeId = request.employeeId
            isActive = request.isActive
        }
        saleLineRepository.save(saleLineUpdate)
    }

    fun deleteById(id: UUID) {
        val saleLine = getById(id)

        val saleLines = saleLineRepository
            .getAllEmployee(saleLine.type, saleLine.employeeId)
            .plus(saleLine)

        val toDeleteIds = saleLines
            .map { it.id }

        if (toDeleteIds.isNotEmpty()) {
            val updateBy = requestUtils.getUserId()
            saleLineRepository.softDelete(toDeleteIds, updateBy)
        }
    }

    private fun checkIsMaxLevel(id: UUID?): Boolean {
        val level = getLevelById(id)
        return level <= 1
    }

    fun getLevelById(id: UUID?): Int {
        if(id == null) {
            throw SaleLineNotValidException("notFound", "Không tìm thấy cấp tuyến kinh doanh")
        }
        val saleLineLevel = saleLineLevelRepository.getLevelById(id)
            ?: throw SaleLineNotValidException("notFound", "Không tìm thấy cấp tuyến kinh doanh")
        return saleLineLevel
    }

    fun updateLevel(
        employeeIdCurrent: UUID?,
        newLevel: Int?,
        oldLevel: Int?,
        employees: List<SaleLine?>
    ) {

        if (
            employeeIdCurrent == null ||
            newLevel == null ||
            oldLevel == null
        ) {
            return
        }

        val delta = newLevel - oldLevel

        if (delta == 0) {
            return
        }

        val validEmployees = employees.filterNotNull()

        val childrenMap = validEmployees
            .filter { it.managerId != null }
            .groupBy { it.managerId!! }

        val employeeMap = validEmployees
            .associateBy { it.employeeId }

        val root = employeeMap[employeeIdCurrent] ?: return

        val visited = mutableSetOf<UUID>()

        fun dfs(saleLine: SaleLine) {

            val employeeId = saleLine.employeeId ?: return

            // prevent infinite loop
            if (!visited.add(employeeId)) {
                return
            }

            val currentLevel = getLevelById(saleLine.level)

            val newLevelValue = currentLevel + delta

            val newLevelId = getLevelByLevel(newLevelValue)

            // update level
            saleLine.level = newLevelId

            // recursive children
            childrenMap[employeeId]
                ?.forEach(::dfs)
        }

        dfs(root)
    }

    fun updateManagerId(
        newEmployeeId: UUID?,
        oldEmployeeId: UUID?,
        employees: List<SaleLine?>
    ) {

        if (
            oldEmployeeId == null ||
            newEmployeeId == null ||
            oldEmployeeId == newEmployeeId
        ) {
            return
        }

        val validEmployees = employees.filterNotNull()

        val root = validEmployees
            .firstOrNull { it.employeeId == oldEmployeeId }
            ?: return

        val visited = mutableSetOf<UUID>()

        root.employeeId = newEmployeeId

        fun dfs(parent: SaleLine) {

            val parentEmployeeId = parent.employeeId ?: return

            // prevent loop
            if (!visited.add(parentEmployeeId)) {
                return
            }

            val children = validEmployees.filter {
                it.managerId == oldEmployeeId ||
                        it.managerId == parentEmployeeId
            }

            children.forEach { child ->

                child.managerId = parentEmployeeId

                dfs(child)
            }
        }

        dfs(root)
    }

    fun updateIsActive(
        employeeIdCurrent: UUID?,
        isActiveNew: Boolean?,
        isActiveOld: Boolean?,
        employees: List<SaleLine?>
    ) {

        if (
            employeeIdCurrent == null ||
            isActiveNew == null ||
            isActiveOld == null
        ) {
            return
        }

        if (isActiveNew == isActiveOld) {
            return
        }

        val validEmployees = employees.filterNotNull()

        val root = validEmployees
            .firstOrNull { it.employeeId == employeeIdCurrent }
            ?: return

        val visited = mutableSetOf<UUID>()

        fun dfs(parent: SaleLine) {

            val parentEmployeeId = parent.employeeId ?: return

            if (!visited.add(parentEmployeeId)) {
                return
            }

            parent.isActive = isActiveNew

            val children = validEmployees.filter {
                it.managerId == parentEmployeeId
            }

            children.forEach(::dfs)
        }

        dfs(root)
    }

    fun getLevelByLevel(level: Int?): UUID? {
        if(level == null) {
            return level
        }
        return saleLineLevelRepository.getLevelByLevel(level)
    }

    fun getById(id: UUID?): SaleLine {
        if(id == null) {
            throw SaleLineNotValidException("notFound", "Không tìm thấy tuyến kinh doanh")
        }
        val saleLine = saleLineRepository.findByIdAndIsDeleted(id)
            ?: throw SaleLineNotValidException("notFound", "Không tìm thấy tuyến kinh doanh")
        return saleLine
    }

    fun addEmployee(
        id: UUID?,
        newEmployeeIds: Set<UUID>
    ) {

        val updateBy = requestUtils.getUserId()

        val currentSaleLine = getById(id)

        val currentEmployeeId =
            currentSaleLine.employeeId ?: return

        val currentType =
            currentSaleLine.type ?: return

        val currentLevelId =
            currentSaleLine.level ?: return

        val currentLevel =
            getLevelById(currentLevelId)

        val childLevelId =
            getLevelByCurrentLevelId(currentLevelId)

        /*
         * =========================================================
         * ANCESTORS
         * =========================================================
         */

        val ancestorEmployeeIds =
            if (currentLevel > 1) {

                saleLineRepository
                    .getAllManager(
                        currentType,
                        currentEmployeeId
                    )
                    .mapNotNull { it.employeeId }
                    .toSet()

            } else {
                emptySet()
            }

        /*
         * =========================================================
         * CURRENT CHILDREN
         * recursive all current node
         * =========================================================
         */

        val currentTree =
            saleLineRepository.getAllEmployee(
                currentType,
                currentEmployeeId
            )

        /*
         * =========================================================
         * DIRECT CHILDREN
         * =========================================================
         */

        val currentChildren =
            currentTree.filter {

                it.managerId == currentEmployeeId
            }

        /*
         * =========================================================
         * EXISTED EMPLOYEES
         * =========================================================
         */

        val existedSaleLines =
            saleLineRepository.findByTypeAndEmployeeIds(
                currentType,
                newEmployeeIds
            )

        val existedMap =
            existedSaleLines.associateBy { it.employeeId }

        /*
         * =========================================================
         * REMOVE CHILDREN
         * =========================================================
         */

        val removeChildren =
            currentChildren.filter {

                val employeeId = it.employeeId

                employeeId != null &&
                        employeeId != currentEmployeeId &&
                        employeeId !in newEmployeeIds
            }

        removeChildren.forEach { saleLine ->

            val employeeId =
                saleLine.employeeId ?: return@forEach

            /*
             * subtree recursive
             */

            val subTree =
                saleLineRepository.getAllEmployee(
                    currentType,
                    employeeId
                )

            val ids =
                subTree
                    .mapNotNull { it.id }

            if (ids.isNotEmpty()) {

                saleLineRepository.softDelete(
                    ids,
                    updateBy
                )
            }
        }

        /*
         * =========================================================
         * UPSERT
         * =========================================================
         */

        val now = LocalDateTime.now()

        val toInsert = mutableListOf<SaleLine>()

        val toUpdate = mutableListOf<SaleLine>()

        newEmployeeIds.forEach { employeeId ->

            /*
             * =====================================================
             * SELF
             * =====================================================
             */

            if (employeeId == currentEmployeeId) {
                return@forEach
            }

            /*
             * =====================================================
             * ANCESTOR
             * =====================================================
             */

            if (employeeId in ancestorEmployeeIds) {
                return@forEach
            }

            val existedSaleLine =
                existedMap[employeeId]

            /*
             * =====================================================
             * INSERT
             * =====================================================
             */

            if (existedSaleLine == null) {

                toInsert.add(
                    SaleLine(
                        type = currentType,
                        level = childLevelId,
                        employeeId = employeeId,
                        managerId = currentEmployeeId
                    )
                )

                return@forEach
            }

            /*
             * =====================================================
             * DUPLICATE ACTIVE
             * =====================================================
             */

            if (
                existedSaleLine.managerId ==
                currentEmployeeId
            ) {
                return@forEach
            }

            /*
             * =====================================================
             * SIBLING
             * =====================================================
             */

            if (
                existedSaleLine.managerId != null &&
                existedSaleLine.managerId ==
                currentSaleLine.managerId
            ) {
                return@forEach
            }

            /*
             * =====================================================
             * LEVEL
             * =====================================================
             */

            val employeeLevel =
                getLevelById(existedSaleLine.level)

            if (
                employeeLevel != currentLevel + 1
            ) {
                return@forEach
            }

            /*
             * =====================================================
             * CYCLE
             * =====================================================
             */

            val subTreeEmployeeIds =
                saleLineRepository
                    .getAllEmployee(
                        currentType,
                        employeeId
                    )
                    .mapNotNull { it.employeeId }
                    .toSet()

            if (
                currentEmployeeId in subTreeEmployeeIds
            ) {
                return@forEach
            }

            /*
             * =====================================================
             * UPDATE MANAGER
             * =====================================================
             */

            existedSaleLine.managerId =
                currentEmployeeId

            existedSaleLine.lastUpdatedAt =
                now

            existedSaleLine.lastUpdatedBy =
                updateBy

            toUpdate.add(existedSaleLine)
        }

        /*
         * =========================================================
         * SAVE
         * =========================================================
         */

        if (toUpdate.isNotEmpty()) {
            saleLineRepository.saveAll(toUpdate)
        }

        if (toInsert.isNotEmpty()) {
            saleLineRepository.saveAll(toInsert)
        }
    }


    private fun getLevelByCurrentLevelId(level: UUID?): UUID? {
        if(level == null) {
            throw SaleLineNotValidException("notFound", "Không tìm thấy cấp tuyến kinh doanh")
        }
        val saleLineLevel = saleLineLevelRepository.findByIdAndIsActiveAndIsDeleted(level)
            ?: throw SaleLineNotValidException("notFound", "Không tìm thấy cấp tuyến kinh doanh")
        return saleLineLevelRepository.getLevelByCurrentLevelId(saleLineLevel.level)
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