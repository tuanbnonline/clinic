package vn.vietlife.pharmaservice.business.pharma.service

import jakarta.validation.constraints.Min
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import vn.vietlife.pharmaservice.business.pharma.dto.DistributedBatchPharma
import vn.vietlife.pharmaservice.business.pharma.dto.request.CanBookRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.CanBookResponse
import vn.vietlife.pharmaservice.business.pharma.dto.response.PharmaAllocation
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBooking
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.exception.*
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockBookingRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository
import java.util.*
import kotlin.collections.isNotEmpty
import kotlin.math.max

@Service
@Transactional
@Validated
class StorageStockBookingService(
    private val storageStockBookingRepository: StorageStockBookingRepository,
    private val storageStockQuantityRepository: StorageStockQuantityRepository,
    private val storageStockQuantityService: StorageStockQuantityService,
) {
    fun getByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): StorageStockBooking? {
        return storageStockBookingRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId, storageId, batchNumber
        )
    }

    //Dùng để chiếm tồn của 1 dược trong kho, cộng thẳng trực tiếp
    fun booking(
        storageId: UUID,
        pharmaId: UUID,
        batchNumber: String,
        bookingValue: Double,
        throwException: Boolean = true,
    ): StorageStockBooking? {
        if (throwException) {
            validateRemainQuantity(
                storageId = storageId,
                pharmaId = pharmaId,
                batchNumber = batchNumber,
                bookingValue = bookingValue
            )
        }

        val booking = storageStockBookingRepository
            .findFirstByPharmaIdAndStorageIdAndBatchNumber(pharmaId, storageId, batchNumber)

        val entity = booking?.apply {
            this.bookingValue = (this.bookingValue ?: 0.0) + bookingValue
        } ?: StorageStockBooking(
            storageId = storageId,
            pharmaId = pharmaId,
            batchNumber = batchNumber,
            bookingValue = bookingValue
        )
        return storageStockBookingRepository.save(entity)
    }

    fun distributeThenBook(
        storageId: UUID,
        pharmaId: UUID,
        bookingValue: Double,
        throwException: Boolean = true,
    ) {
        val distributed = distributeBatchByPharmaIdAndStorageId(
            pharmaId = pharmaId,
            storageId = storageId,
            quantity = bookingValue,
        )
        distributed.forEach {
            it.quantity?.let { quantity ->
                if (quantity > 0)
                    booking(
                        storageId = storageId,
                        pharmaId = pharmaId,
                        batchNumber = it.batchNumber,
                        bookingValue = quantity,
                        throwException = throwException,
                    )
            }
        }
    }

    private fun validateRemainQuantity(
        storageId: UUID,
        pharmaId: UUID,
        batchNumber: String,
        bookingValue: Double,
    ) {
        val remain =
            storageStockQuantityService
                .getStorageQuantityMinusBookingByPharmaIdAndStorageIdAndBatchNumber(
                    pharmaId, storageId, batchNumber
                )

        if (remain < bookingValue) {
            throw StorageStockBookingDetailNotEnoughException(
                "notEnough",
                "Đặt nhiều thuốc hơn số lượng tồn trong kho"
            )
        }
    }


    fun removeBooking(
        storageId: UUID,
        pharmaId: UUID,
        batchNumber: String,
        @Min(0, message = "Số lượng hủy chiếm tồn phải lớn hơn 0")
        removeValue: Double,
        throwException: Boolean = true,
    ) {

        val booking = storageStockBookingRepository
            .findFirstByPharmaIdAndStorageIdAndBatchNumber(pharmaId, storageId, batchNumber)
            ?: if (throwException) {
                throw StorageStockBookingNotFoundException(
                    "bookingNotFound",
                    "Không tìm thấy tồn ảo để hủy"
                )
            } else {
                return
            }

        val currentValue = booking.bookingValue ?: 0.0

        if (currentValue < removeValue) {
            throw StorageStockBookingException(
                "removeOverLimit",
                "Số lượng hủy tồn ảo vượt quá số lượng đã đặt"
            )
        }

        val remain = currentValue - removeValue

        if (remain == 0.0) {
            storageStockBookingRepository.delete(booking)
        } else {
            booking.bookingValue = remain
            storageStockBookingRepository.save(booking)
        }
    }


    fun getBookingByPharmaIdAndStorageId(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): StorageStockBooking? {
        return storageStockBookingRepository.getBookingByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId = pharmaId, storageId = storageId, batchNumber = batchNumber
        )
    }

    fun bookingPharmaDistributed(distributed: List<DistributedBatchPharma>): List<StorageStockBooking> {
        return distributed.map {
            //Lay so thuoc dang booking voi pharmaId, storageId, batchNumber
            //Neu co thi cong vao so luong, neu khong thi tao moi voi so luong
            val booking = getByPharmaIdAndStorageIdAndBatchNumber(
                it.pharmaId, it.storageId, it.batchNumber
            )?.apply {
                bookingValue = bookingValue?.plus(it.quantity ?: 0.0) ?: 0.0
            } ?: StorageStockBooking(
                storageId = it.storageId,
                pharmaId = it.pharmaId,
                bookingValue = it.quantity,
                batchNumber = it.batchNumber,
            )
            storageStockBookingRepository.save(booking)
        }
    }

    //Hàm này ok
    fun distributeBatchByPharmaIdAndStorageId(
        pharmaId: UUID,
        storageId: UUID,
        quantity: Double,
        //Dùng để phân lô trong trường hợp dược đó đã chiếm tồn rồi, nghĩa là dược đó đã chiếm tồn trong kho nên không phải kiểm tra trong kho có đủ hay không nữa, phân lô luôn
        ignoreBooking: Boolean = false,
        //Book tối đa số lượng có thể
        bookMaxAvailable: Boolean = false
    ): List<DistributedBatchPharma> {
        if (quantity <= 0) {
            return emptyList()
        }
        // Kết quả phân lô
        val result = mutableListOf<DistributedBatchPharma>()

        val batches = storageStockQuantityRepository.findAllByPharmaIdAndStorageId(
            pharmaId, storageId, Sort.by(
                Sort.Order(Sort.Direction.ASC, "expireDate"), Sort.Order(Sort.Direction.ASC, "docDate")
            )
        )
        if (batches.isEmpty()) {
            throw StorageStockBookingException("noBatchSatisfied", "Không tồn tại lô nào của dược được chọn")
        }

        var remainToDistribute = quantity
        for (batch in batches) {
            val totalInBatch = batch.quantity ?: continue
            if (totalInBatch <= 0) continue

            // ===== Bước 1: Lấy số lượng đã bị chiếm trong batch này =====
            val bookedInBatch = if (ignoreBooking) {
                //Bỏ qua booking vì đã chiếm từ trước rồi
                0.0
            } else {
                getBookedQuantityForBatch(
                    storageId,
                    pharmaId,
                    batch.batchNumber!!
                )
            }

            // ===== Bước 2: Tính số lượng thực có thể dùng =====
            val available = totalInBatch - bookedInBatch
            if (available <= 0) continue // Lô này hết tồn khả dụng

            // ===== Bước 3: Tính số lượng sẽ phân cho lô này =====
            val distributeQty = minOf(available, remainToDistribute)

            // ===== Bước 4: Ghi nhận phân lô =====
            result.add(
                DistributedBatchPharma(
                    storageId = storageId,
                    pharmaId = pharmaId,
                    batchNumber = batch.batchNumber!!,
                    pricePurchase = batch.pricePurchase,
                    priceCost = batch.priceCost,
                    priceSell = batch.priceSell,
                    quantity = distributeQty,
                    expireDate = batch.expireDate,
                    docRef = batch.docRef,
                    docDate = batch.docDate
                )
            )

            // ===== Bước 5: Trừ số lượng cần phân còn lại =====
            remainToDistribute -= distributeQty

            // Nếu đã đủ số lượng cần thì dừng luôn
            if (remainToDistribute <= 0) break
        }
        // ===== Bước 6: Kiểm tra đủ hàng không =====
        if (remainToDistribute > 0 && !bookMaxAvailable) {
            throw StorageStockQuantityNotEnoughException("notEnough", "Không đủ số lượng thuốc trong kho")
        }
        return result
    }


    fun minusStockQuantity(
        dto: DistributedBatchPharma,
    ): StorageStockQuantity {
        val stock = storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            dto.pharmaId!!, dto.storageId!!, dto.batchNumber!!
        ) ?: throw StorageStockQuantityNotFoundException(
            "notFound",
            "Not found with pharmaId ${dto.pharmaId} and batchNumber ${dto.batchNumber} and storageId ${dto.storageId}"
        )
        val totalQuantity = storageStockQuantityService.getTotalQuantityByPharmaIdAndStorageId(
            pharmaId = dto.pharmaId, storageId = dto.storageId
        )
        val bookingEntity = getBookingByPharmaIdAndStorageId(
            storageId = dto.storageId,
            pharmaId = dto.pharmaId,
            batchNumber = dto.batchNumber,
        )
        //Số pharma có thể bị trừ, nếu bị trừ lớn hơn số này thì sẽ báo lỗi
        val canMinus = totalQuantity - (bookingEntity?.bookingValue ?: 0.0)
        val checkBooking = canMinus < dto.quantity!!
        if (checkBooking) {
            throw StorageStockQuantityNotEnoughException(
                "notEnough",
                "Not enough quantity pharma of ${stock.pharmaId},${stock.batchNumber},${stock.storageId} ",
                mapOf(
                    "pharmaId" to stock.pharmaId, "batchNumber" to stock.batchNumber, "storageId" to stock.storageId
                )
            )
        }

        val bookingByBatch = storageStockBookingRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            dto.pharmaId, dto.storageId, dto.batchNumber
        )

        if (stock.quantity != null && stock.quantity!! - (bookingByBatch?.bookingValue ?: 0.0) < dto.quantity!!) {
            throw StorageStockQuantityNotEnoughException(
                "notEnough",
                "Not enough quantity pharma of ${stock.pharmaId},${stock.batchNumber},${stock.storageId} ",
                mapOf(
                    "pharmaId" to stock.pharmaId, "batchNumber" to stock.batchNumber, "storageId" to stock.storageId
                )
            )
        }
        return stock.apply {
            this.quantity = this.quantity?.minus(dto.quantity!!)
            storageStockQuantityRepository.save(this)
        }
    }

    fun addPharma(
        stockQuantity: StorageStockQuantity,
    ): StorageStockQuantity {

        return storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId = stockQuantity.pharmaId!!,
            storageId = stockQuantity.storageId!!,
            batchNumber = stockQuantity.batchNumber!!,
        )?.apply {
            this.quantity = this.quantity?.plus(quantity!!)
            storageStockQuantityRepository.save(this)
        } ?: storageStockQuantityRepository.save(
            stockQuantity.apply { id = null })
    }

    fun getBookedQuantityForBatch(storageId: UUID, pharmaId: UUID, batchNumber: String): Double {
        return getByPharmaIdAndStorageIdAndBatchNumber(pharmaId, storageId, batchNumber)?.bookingValue ?: 0.0
    }

    private fun getRemainingQuantity(
        pharmaId: UUID,
        storageId: UUID
    ): Double =
        storageStockQuantityRepository
            .getStorageQuantityMinusBookingByPharmaIdAndStorageId(
                pharmaId = pharmaId,
                storageId = storageId
            )

    private fun calculateLackQuantity(
        required: Double,
        remaining: Double
    ): Double = max(required - remaining, 0.0)


    fun canBook(pharmaId: UUID, storageId: UUID, quantity: Double): Boolean {
        return getRemainingQuantity(pharmaId, storageId) >= quantity
    }

    fun canBookMany(pharmas: List<CanBookRequest>, storageId: UUID): Boolean {
        return pharmas.all { canBook(it.pharmaId, storageId, it.quantity) }
    }

    fun canBookManyDetail(
        pharmas: List<CanBookRequest>,
        storageId: UUID
    ): List<CanBookResponse> {

        val remainMap = storageStockQuantityRepository
            .getRemainByPharmaIdsRaw(
                pharmas.map { it.pharmaId },
                storageId
            ).associate { it.getPharmaId() to it.getRemain() }

        return pharmas.mapNotNull { request ->
            val remaining = remainMap[request.pharmaId] ?: 0.0
            val lack = calculateLackQuantity(request.quantity, remaining)

            if (lack == 0.0) null
            else CanBookResponse(
                pharmaId = request.pharmaId,
                quantity = request.quantity,
                lackQuantity = lack
            )
        }
    }

    fun distributeBatchByManyPharmaIdAndStorageId(
        pharmas: List<CanBookRequest>,
        storageId: UUID,
        //Dùng để phân lô trong trường hợp dược đó đã chiếm tồn rồi, nghĩa là dược đó đã chiếm tồn trong kho nên không phải kiểm tra trong kho có đủ hay không nữa, phân lô luôn
        ignoreBooking: Boolean = false,
        //Book tối đa số lượng có thể
        bookMaxAvailable: Boolean = false
    ): List<PharmaAllocation> {
        val lacks = if (!ignoreBooking) {
            canBookManyDetail(pharmas, storageId)
        } else emptyList()

        if (lacks.isNotEmpty() && !bookMaxAvailable) {
            throw StorageStockBookingException(
                "",
                message = "Không thể chiếm tồn ảo",
                data = lacks
            )
        }


        return pharmas.map { request ->
            PharmaAllocation(
                pharmaId = request.pharmaId,
                allocations = distributeBatchByPharmaIdAndStorageId(
                    pharmaId = request.pharmaId,
                    storageId = storageId,
                    quantity = request.quantity,
                    ignoreBooking = ignoreBooking,
                    bookMaxAvailable = bookMaxAvailable
                )
            )
        }
    }


}