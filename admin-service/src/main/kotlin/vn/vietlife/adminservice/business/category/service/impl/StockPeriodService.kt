package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.SearchStockPeriodRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.StockPeriodRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.StockPeriodProjection
import vn.vietlife.adminservice.business.category.entity.StockPeriod
import vn.vietlife.adminservice.business.category.exception.StockPeriodException
import vn.vietlife.adminservice.business.category.exception.StockPeriodNotFoundException
import vn.vietlife.adminservice.business.category.repository.StockPeriodRepository
import vn.vietlife.core.constant.admin.PeriodType
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class StockPeriodService(
    private val stockPeriodRepository: StockPeriodRepository,
) {
    fun getStockPeriod(): List<StockPeriod> {
        val now = LocalDate.now()
        val currentYear = now.year
        val currentQuarter = (now.monthValue - 1) / 3 + 1
        val currentMonth = now.monthValue

        return stockPeriodRepository.findStockPeriod(currentYear, currentQuarter, currentMonth)
    }

    fun search(
        searchModel: SearchStockPeriodRequestDTO,
        pageable: Pageable,
    ): Page<StockPeriodProjection> {
        return stockPeriodRepository.search(searchModel, pageable)
    }

    fun create(stockPeriodRequestDTO: StockPeriodRequestDTO) {
        val stockPeriodRequestDTOResult = prepareStockPeriod(stockPeriodRequestDTO);
        checkDuplicateValue(stockPeriodRequestDTOResult.value?:"");
        val stockPeriod = StockPeriod(
            value = stockPeriodRequestDTOResult.value ?: "",
            name = stockPeriodRequestDTOResult.name ?: "",
            type = stockPeriodRequestDTOResult.type!!,
            year = stockPeriodRequestDTOResult.year!!.toLong(),
            month = stockPeriodRequestDTOResult.month?.toLong(),
            quarter = stockPeriodRequestDTOResult.quarter?.toLong(),
            startDate = stockPeriodRequestDTOResult.startDate,
            endDate = stockPeriodRequestDTOResult.endDate
        )
        stockPeriodRepository.save(stockPeriod)
    }

fun update(stockPeriodRequestDTO: StockPeriodRequestDTO, id: UUID) {
        val stockPeriod = findById(id);
        val stockPeriodRequestDTOResult = prepareStockPeriod(stockPeriodRequestDTO)
        checkDuplicateValue(stockPeriodRequestDTOResult.value?:"", id);
        if(stockPeriodRequestDTOResult.type.name != PeriodType.O.name) {
            stockPeriod.value = stockPeriodRequestDTOResult.value ?: ""
        }
        stockPeriod.name = stockPeriodRequestDTOResult.name ?: ""
        stockPeriod.type = stockPeriodRequestDTOResult.type!!
        stockPeriod.year = stockPeriodRequestDTOResult.year!!.toLong()
        stockPeriod.month = stockPeriodRequestDTOResult.month?.toLong()
        stockPeriod.quarter = stockPeriodRequestDTOResult.quarter?.toLong()
        stockPeriod.startDate = stockPeriodRequestDTOResult.startDate
        stockPeriod.endDate = stockPeriodRequestDTOResult.endDate
        stockPeriodRepository.save(stockPeriod)
    }


fun prepareStockPeriod(stockPeriodRequestDTO: StockPeriodRequestDTO): StockPeriodRequestDTO {
        val year = stockPeriodRequestDTO.year
            ?: throw StockPeriodException("invalidField", "Yêu cầu chọn năm", null)
        val type = stockPeriodRequestDTO.type
            ?: throw StockPeriodException("invalidField", "Yêu cầu chọn loại", null)
        val startDate = stockPeriodRequestDTO.startDate
            ?: throw StockPeriodException("invalidField", "Yêu cầu chọn ngày bắt đầu", null)
        val endDate = stockPeriodRequestDTO.endDate
            ?: throw StockPeriodException("invalidField", "Yêu cầu chọn ngày kết thúc", null)

        if (endDate.isBefore(startDate)) {
            throw StockPeriodException("invalidField", "Thời gian kết thúc phải lớn hơn thời gian bắt đầu", null)
        }
            when (type) {
            PeriodType.Y -> {
                if (startDate.year != endDate.year || startDate.year != year || endDate.year != year) {
                    throw StockPeriodException(
                        "invalidDate",
                        "Thời gian kết thúc, bắt đầu, năm phải cùng trong năm",
                        null
                    )
                }
                val quarter = stockPeriodRequestDTO.quarter ?: 0
                val month = stockPeriodRequestDTO.month ?: 0
                if (quarter != 0 || month != 0) {
                    throw StockPeriodException(
                        "invalidField",
                        "Quý và tháng không được chọn",
                        null
                    )
                }
                stockPeriodRequestDTO.value = "N$year"
            }

            PeriodType.Q -> {
                val quarter = stockPeriodRequestDTO.quarter
                    ?: throw StockPeriodException("invalidField", "Yêu cầu chọn quý", null)
                val month = stockPeriodRequestDTO.month ?: 0
                if (month != 0) {
                    throw StockPeriodException(
                        "invalidField",
                        "Tháng không được chọn",
                        null
                    )
                }

                val expectedStart = when (quarter) {
                    1 -> LocalDate.of(year, 1, 1)
                    2 -> LocalDate.of(year, 4, 1)
                    3 -> LocalDate.of(year, 7, 1)
                    4 -> LocalDate.of(year, 10, 1)
                    else -> throw StockPeriodException("invalidQuarter", "Quý không hợp lệ", null)
                }
                val expectedEnd = when (quarter) {
                    1 -> LocalDate.of(year, 3, 31)
                    2 -> LocalDate.of(year, 6, 30)
                    3 -> LocalDate.of(year, 9, 30)
                    4 -> LocalDate.of(year, 12, 31)
                    else -> throw StockPeriodException("invalidQuarter", "Quý không hợp lệ", null)
                }
                if (startDate.isBefore(expectedStart) || endDate.isAfter(expectedEnd)
                    || startDate.year != endDate.year || startDate.year != year || endDate.year != year) {
                    throw StockPeriodException(
                        "invalidDate",
                        "Thời gian bắt đầu và kết thúc phải nằm trong quý",
                        null
                    )
                }

                stockPeriodRequestDTO.value = "${year}Q${quarter}"
            }

            PeriodType.M -> {
                val month = stockPeriodRequestDTO.month
                    ?: throw StockPeriodException("invalidField", "Tháng chưa được chọn", null)
                val quarter = stockPeriodRequestDTO.quarter?: 0
                val expectedStartMonth = LocalDate.of(year, month, 1)
                val expectedEndMonth = expectedStartMonth.withDayOfMonth(expectedStartMonth.lengthOfMonth())
                if (startDate.isBefore(expectedStartMonth) || endDate.isAfter(expectedEndMonth)
                    || startDate.year != endDate.year || startDate.year != year || endDate.year != year) {
                    throw StockPeriodException(
                        "invalidDate",
                        "Thời gian bắt đầu và kết thúc phải nằm trong tháng",
                        null
                    )
                }
                if (quarter != 0) {
                    val expectedStartQuarter = when (quarter) {
                        1 -> LocalDate.of(year, 1, 1)
                        2 -> LocalDate.of(year, 4, 1)
                        3 -> LocalDate.of(year, 7, 1)
                        4 -> LocalDate.of(year, 10, 1)
                        else -> throw StockPeriodException("invalidQuarter", "Quý không hợp lệ", null)
                    }
                    val expectedEndQuarter = when (quarter) {
                        1 -> LocalDate.of(year, 3, 31)
                        2 -> LocalDate.of(year, 6, 30)
                        3 -> LocalDate.of(year, 9, 30)
                        4 -> LocalDate.of(year, 12, 31)
                        else -> throw StockPeriodException("invalidQuarter", "Quý không hợp lệ", null)
                    }

                    if (startDate.isBefore(expectedStartQuarter) || endDate.isAfter(expectedEndQuarter)
                        || startDate.year != endDate.year || startDate.year != year || endDate.year != year) {
                        throw StockPeriodException(
                            "invalidDate",
                            "Tháng phải nằm trong quý",
                            null
                        )
                    }
                }
                stockPeriodRequestDTO.value = "${year}T${month}"
            }

            PeriodType.O -> {
                val quarter = stockPeriodRequestDTO.quarter ?: 0
                val month = stockPeriodRequestDTO.month ?: 0
                if (quarter != 0 || month != 0) {
                    throw StockPeriodException(
                        "invalidField",
                        "Quý và tháng không được chọn",
                        null
                    )
                }
                val lastNumber = stockPeriodRepository.findLastNumberOfOtherValue(year) ?: 0
                stockPeriodRequestDTO.value = "${year}K${lastNumber + 1}"
            }
        }
        return stockPeriodRequestDTO;
    }



    fun delete(id: UUID) {
        stockPeriodRepository.findById(id).ifPresent { stockPeriod ->
            stockPeriod.isDeleted = true
            stockPeriodRepository.save(stockPeriod)
        }
    }

    fun findById(id: UUID): StockPeriod {
        return stockPeriodRepository.findById(id).orElseThrow {
            throw StockPeriodNotFoundException("notFound", "Kỳ kho không tồn tại", null)
        }
    }

    fun checkDuplicateValue(value: String) {
        if (stockPeriodRepository.existsByValue(value)) {
            throw StockPeriodException("error", "Mã kỳ kho đã tồn tại", null);
        }
    }

    fun checkDuplicateValue(value: String, id: UUID?) {
        if (stockPeriodRepository.existsByValueAndNotId(value, id)) {
            throw StockPeriodException("error", "Mã kỳ kho đã tồn tại", null);
        }
    }

    fun findLastNumberOfOtherValue(year: Int): Int {
        val lastNumber = stockPeriodRepository.findLastNumberOfOtherValue(year)
        return lastNumber ?: 0
    }

    fun list(): List<StockPeriodProjection> {
        return stockPeriodRepository.list()
    }

}