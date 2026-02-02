//package vn.vietlife.pharmaservice.business.pharma.service
//
//import io.mockk.every
//import io.mockk.mockk
//import org.junit.jupiter.api.Assertions.assertEquals
//import org.junit.jupiter.api.Assertions.assertTrue
//import org.junit.jupiter.api.Test
//import org.junit.jupiter.api.assertThrows
//import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockBooking
//import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
//import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockBookingException
//import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockQuantityNotEnoughException
//import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockBookingRepository
//import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository
//import java.time.LocalDate
//import java.util.*
//
//class StorageStockBookingServiceTest {
//    val storageStockQuantityRepository: StorageStockQuantityRepository = mockk()
//    val storageStockBookingRepository: StorageStockBookingRepository = mockk()
//    val service: StorageStockBookingService = StorageStockBookingService(
//        storageStockQuantityRepository = storageStockQuantityRepository,
//        storageStockQuantityService = mockk(),
//        stockBookingDetailService = mockk(),
//        storageStockBookingDetailService = mockk(),
//        storageStockBookingRepository = storageStockBookingRepository
//    )
//
//    private fun mockBatch(batchNo: String, expire: String, quantity: Double?): StorageStockQuantity {
//        val b = StorageStockQuantity()
//        b.batchNumber = batchNo
//        b.expireDate = LocalDate.parse(expire)
//        b.quantity = quantity
//        return b
//    }
//
//    @Test
//    fun `TC1 - Không có lô trong kho`() {
//        every {
//            storageStockQuantityRepository.findAllByPharmaIdAndStorageId(
//                any(), any(), any()
//            )
//        } returns mutableListOf()
//
//        assertThrows<StorageStockBookingException> {
//            service.distributeBatchByPharmaIdAndStorageId(UUID.randomUUID(), UUID.randomUUID(), 10.0)
//        }
//    }
//
//    @Test
//    fun `TC2 - Có đủ hàng, không có booking`() {
//        val batches = mutableListOf(
//            mockBatch("B1", expire = "2025-12-01", quantity = 5.0),
//            mockBatch("B2", expire = "2026-01-01", quantity = 10.0),
//        )
//
//        every {
//            storageStockQuantityRepository.findAllByPharmaIdAndStorageId(any(), any(), any())
//        } returns batches
//
//        every { service.getBookedQuantityForBatch(any(), any(), any()) } returns 0.0
//
//        val result =
//            service.distributeBatchByPharmaIdAndStorageId(UUID.randomUUID(), UUID.randomUUID(), 12.0)
//
//        assertEquals(2, result.size)
//        assertEquals("B1", result[0].batchNumber)
//        assertEquals(5.0, result[0].quantity)
//        assertEquals("B2", result[1].batchNumber)
//        assertEquals(7.0, result[1].quantity)
//    }
//
//    @Test
//    fun `TC3 - Không đủ hàng trong kho`() {
//        val pharmaId = UUID.randomUUID()
//        val storageId = UUID.randomUUID()
//
//        val batches = mutableListOf(
//            mockBatch("B1", "2025-12-01", 3.0),
//            mockBatch("B2", "2026-01-01", 5.0)
//        )
//
//        every {
//            storageStockQuantityRepository.findAllByPharmaIdAndStorageId(any(), any(), any())
//        } returns batches
//
//        every {
//            storageStockBookingRepository.getBookingByPharmaIdAndStorageIdAndBatchNumber(storageId, pharmaId)
//        } returns null
//
//        assertThrows<StorageStockQuantityNotEnoughException> {
//            service.distributeBatchByPharmaIdAndStorageId(pharmaId, storageId, 20.0)
//        }
//    }
//
//    @Test
//    fun `TC4 - Có booking chiếm tồn một phần`() {
//        val pharmaId = UUID.randomUUID()
//        val storageId = UUID.randomUUID()
//
//        val batches = mutableListOf(
//            mockBatch("B1", "2025-12-01", 10.0),
//            mockBatch("B2", "2026-01-01", 10.0)
//        )
//
//        every {
//            storageStockQuantityRepository.findAllByPharmaIdAndStorageId(any(), any(), any())
//        } returns batches
//
//        every {
//            storageStockBookingRepository.getBookingByPharmaIdAndStorageIdAndBatchNumber(storageId, pharmaId)
//        } returns mockBooking(8.0)
//
//        val result = service.distributeBatchByPharmaIdAndStorageId(pharmaId, storageId, 10.0)
//
//        // Lô 1 bị chiếm 8, còn lại 2 -> lấy 2
//        // Lô 2 đủ 8 -> lấy 8
//        assertEquals(2, result.size)
//        assertEquals("B1", result[0].batchNumber)
//        assertEquals(2.0, result[0].quantity)
//        assertEquals("B2", result[1].batchNumber)
//        assertEquals(8.0, result[1].quantity)
//    }
//
//    @Test
//    fun `TC5 - Booking chiếm hết lô đầu, còn lô sau`() {
//        val pharmaId = UUID.randomUUID()
//        val storageId = UUID.randomUUID()
//
//        val batches = mutableListOf(
//            mockBatch("B1", "2025-12-01", 5.0),
//            mockBatch("B2", "2026-01-01", 10.0)
//        )
//
//        every {
//            storageStockQuantityRepository.findAllByPharmaIdAndStorageId(any(), any(), any())
//        } returns batches
//
//        every {
//            storageStockBookingRepository.getBookingByPharmaIdAndStorageIdAndBatchNumber(storageId, pharmaId)
//        } returns mockBooking(5.0)
//
//        val result = service.distributeBatchByPharmaIdAndStorageId(pharmaId, storageId, 8.0)
//
//        assertEquals(1, result.size)
//        assertEquals("B2", result[0].batchNumber)
//        assertEquals(8.0, result[0].quantity)
//    }
//
//    @Test
//    fun `TC6 - Một lô có quantity null hoặc 0 bị bỏ qua`() {
//        val pharmaId = UUID.randomUUID()
//        val storageId = UUID.randomUUID()
//
//        val batches = mutableListOf(
//            mockBatch("B1", "2025-12-01", null),
//            mockBatch("B2", "2026-01-01", 0.0),
//            mockBatch("B3", "2026-06-01", 10.0)
//        )
//
//        every {
//            storageStockQuantityRepository.findAllByPharmaIdAndStorageId(any(), any(), any())
//        } returns batches
//
//        every {
//            storageStockBookingRepository.getBookingByPharmaIdAndStorageIdAndBatchNumber(storageId, pharmaId)
//        } returns null
//
//        val result = service.distributeBatchByPharmaIdAndStorageId(pharmaId, storageId, 5.0)
//
//        assertEquals(1, result.size)
//        assertEquals("B3", result[0].batchNumber)
//        assertEquals(5.0, result[0].quantity)
//    }
//
//    @Test
//    fun `TC7 - Có nhiều lô, booking lớn hơn tổng tồn`() {
//        val pharmaId = UUID.randomUUID()
//        val storageId = UUID.randomUUID()
//
//        val batches = mutableListOf(
//            mockBatch("B1", "2025-12-01", 5.0),
//            mockBatch("B2", "2026-01-01", 5.0)
//        )
//
//        every {
//            storageStockQuantityRepository.findAllByPharmaIdAndStorageId(any(), any(), any())
//        } returns batches
//
//        every {
//            storageStockBookingRepository.getBookingByPharmaIdAndStorageIdAndBatchNumber(storageId, pharmaId)
//        } returns mockBooking(20.0)
//
//        assertThrows<StorageStockQuantityNotEnoughException> {
//            service.distributeBatchByPharmaIdAndStorageId(pharmaId, storageId, 5.0)
//        }
//    }
//
//    @Test
//    fun `TC8 - Số lượng yêu cầu = 0, không làm gì`() {
//        val result = service.distributeBatchByPharmaIdAndStorageId(UUID.randomUUID(), UUID.randomUUID(), 0.0)
//        assertTrue(result.isEmpty())
//    }
//
//    private fun mockBooking(value: Double): StorageStockBooking? {
//        return StorageStockBooking(
//            bookingValue = value,
//        )
//    }
//}