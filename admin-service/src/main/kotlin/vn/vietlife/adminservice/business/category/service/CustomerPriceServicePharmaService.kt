package vn.vietlife.adminservice.business.category.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.CustomerPriceServicePharma
import vn.vietlife.adminservice.business.category.dto.ServicePharmaPrice
import vn.vietlife.adminservice.business.category.dto.request.SearchCustomerTypePriceRequest
import vn.vietlife.adminservice.business.category.entity.CustomerPricePharma
import vn.vietlife.adminservice.business.category.entity.CustomerPriceService
import vn.vietlife.adminservice.business.category.repository.CustomerPricePharmaRepository
import vn.vietlife.adminservice.business.category.repository.CustomerPriceServiceRepository
import java.util.*

@Service
class CustomerPriceServicePharmaService(
    private val customerPriceServiceRepository: CustomerPriceServiceRepository,
    private val customerPricePharmaRepository: CustomerPricePharmaRepository,
) {
    fun getCustomerPrices(): List<CustomerPriceServicePharma> {
        val customerPriceServices = customerPriceServiceRepository.findAll()
        val customerPricePharma = customerPricePharmaRepository.findAll()

        val groupedCustomerPriceServices = customerPriceServices.groupBy { it.customerType }
        val groupedCustomerPricePharma = customerPricePharma.groupBy { it.customerType }

        val customerTypeSet =
            (groupedCustomerPriceServices.keys + groupedCustomerPricePharma.keys).filterNotNull().toSet()

        return customerTypeSet.map { customerTypeId ->
            val services = groupedCustomerPriceServices[customerTypeId].orEmpty()
            val pharma = groupedCustomerPricePharma[customerTypeId].orEmpty()

            val servicePrices = ServicePharmaPrice(
                priceTypeDefault = services.find { it.isDefault == true }?.priceType,
                priceTypes = services.mapNotNull { it.priceType }
            )

            val pharmaPrices = ServicePharmaPrice(
                priceTypeDefault = pharma.find { it.isDefault == true }?.priceType,
                priceTypes = pharma.mapNotNull { it.priceType }
            )

            CustomerPriceServicePharma(
                customerType = customerTypeId,
                servicePrices = if (services.isNotEmpty()) servicePrices else null,
                pharmaPrices = if (pharma.isNotEmpty()) pharmaPrices else null
            )
        }
    }

    fun saveCustomerPrices(customerType: UUID, customerPrices: List<CustomerPriceServicePharma>) {
        val serviceList = mutableListOf<CustomerPriceService>()
        val pharmaList = mutableListOf<CustomerPricePharma>()

        customerPrices.forEach { item ->
            val customerTypeId = item.customerType

            item.servicePrices?.let { sp ->
                sp.priceTypes.forEach { priceType ->
                    serviceList.add(
                        CustomerPriceService(
                            customerType = customerTypeId,
                            priceType = priceType,
                            isDefault = (priceType == sp.priceTypeDefault)
                        )
                    )
                }
            }

            item.pharmaPrices?.let { pp ->
                pp.priceTypes.forEach { priceType ->
                    pharmaList.add(
                        CustomerPricePharma(
                            customerType = customerTypeId,
                            priceType = priceType,
                            isDefault = (priceType == pp.priceTypeDefault)
                        )
                    )
                }
            }
        }

        val customerPriceServices = customerPriceServiceRepository.findByCustomerType(customerType)
        customerPriceServiceRepository.deleteAll(customerPriceServices)
        customerPriceServiceRepository.saveAll(serviceList)

        val customerPricePharma = customerPricePharmaRepository.findByCustomerType(customerType)
        customerPricePharmaRepository.deleteAll(customerPricePharma)
        customerPricePharmaRepository.saveAll(pharmaList)
    }

    fun searchAll(search: SearchCustomerTypePriceRequest): List<Any> {
        return when (search.objectType) {
            SearchCustomerTypePriceRequest.ObjectType.SERVICE -> {
                customerPriceServiceRepository.findByCustomerTypeMoreInfo(search.customerType)
            }

            SearchCustomerTypePriceRequest.ObjectType.PHARMA -> {
                customerPricePharmaRepository.findByCustomerTypeMoreInfo(search.customerType)
            }
        }
    }
}