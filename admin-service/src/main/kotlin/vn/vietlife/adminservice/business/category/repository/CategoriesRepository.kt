package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServicePrice

@Repository
interface MedicineRepository : ICategoryRepository<ServicePrice>

@Repository
interface ServiceRepository : ICategoryRepository<Service>
