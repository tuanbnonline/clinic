//package vn.vietlife.paraclinicalservice.lab.cls
//
//import org.springframework.stereotype.Service
//import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
//import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
//import vn.vietlife.paraclinicalservice.lab.cls.entity.ServiceResultHeader
//import vn.vietlife.utils.exception.NotFoundException
//import vn.vietlife.utils.jpa.JpaUtils
//import java.time.LocalDate
//import java.time.format.DateTimeFormatter
//import java.util.*
//
//
//@Service
//class ServiceResultHeaderService(
//    private val jpaUtils: JpaUtils,
//    private val serviceResultHeaderJdbcTemplate: ServiceResultHeaderJdbcTemplate,
//    private val serviceResultHeaderRepository: ServiceResultHeaderRepository
//) {
//    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): ServiceResultHeader {
//        return serviceResultHeaderRepository.findFirstByRegisterOrderNumber(registerOrderNumber).orElseThrow {
//            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
//        }
//    }
//
//    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader> {
//        return serviceResultHeaderRepository.findAllByRegisterOrderId(registerOrderId)
//    }
//
//    fun findFirstByRegisterOrderId(registerOrderId: UUID): ServiceResultHeader {
//        return serviceResultHeaderRepository.findFirstByRegisterOrderId(registerOrderId).orElseThrow {
//            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
//        }
//    }
//
//
//
//    fun save(serviceResultHeader: ServiceResultHeader): ServiceResultHeader {
////        serviceResultHeader.code = getNextCode()
//        return serviceResultHeaderRepository.save(serviceResultHeader)
//    }
//
//    fun saveAll(entities: List<ServiceResultHeader>): List<ServiceResultHeader> {
////        entities.forEach {
////            it.code = getNextCode()
////        }
//        return serviceResultHeaderRepository.saveAll(entities)
//    }
//
//
//    fun findById(resultHeaderId: UUID): ServiceResultHeader {
//        return serviceResultHeaderRepository.findById(resultHeaderId).orElseThrow {
//            NotFoundException(
//                "serviceResultHeader.notFound",
//                "serviceResultHeader.notFound",
//            )
//        }
//    }
//
//    fun findServiceResultHeaderStatus(): Map<String, String> {
//        return ClsServiceResultHeaderStatus.entries.associate { it.name to it.value }
//    }
//
//    fun findPatientDTOByRegisterOrderId(registerOrderId: UUID): ResultHeaderPatientProjection {
//        return serviceResultHeaderRepository.findPatientDTOByRegisterOrderId(registerOrderId).orElseThrow {
//            throw NotFoundException("registerOrder.notFound", "registerOrder.notFound")
//        }
//    }
//
//    fun findRoutineServiceResultHeaderStatus(): Map<String, String> {
//        return listOf(
//            ClsServiceResultHeaderStatus.RECEIVED,
//            ClsServiceResultHeaderStatus.PROCESSING,
//            ClsServiceResultHeaderStatus.CONFIRMED,
//            ClsServiceResultHeaderStatus.COMPLETE,
//            ClsServiceResultHeaderStatus.CANCEL
//        ).associate { it.name to it.value }
//    }
//
//
//    fun findOtherServiceResultHeaderStatus(): Map<String, String> {
//        return listOf(
//            ClsServiceResultHeaderStatus.RECEIVED,
//            ClsServiceResultHeaderStatus.PROCESSING,
//            ClsServiceResultHeaderStatus.CONFIRMED,
//            ClsServiceResultHeaderStatus.COMPLETE,
//            ClsServiceResultHeaderStatus.CANCEL
//        ).associate { it.name to it.value }
//    }
//
//    fun findAllResultHeaderIdByBarcode(barcode: String): List<UUID> {
//        return serviceResultHeaderJdbcTemplate.findAllResultHeaderIdByBarcode(barcode);
//    }
//}
