package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient

@FeignClient(name = "customer-service")
interface CustomerClient {


}