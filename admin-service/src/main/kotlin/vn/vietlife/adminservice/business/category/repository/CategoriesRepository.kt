package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.*

@Repository
interface ServicePriceRepository : ICategoryRepository<ServicePrice>

@Repository
interface ServiceRepository : ICategoryRepository<Service>

@Repository
interface ServiceGroupRepository : ICategoryRepository<ServiceGroup>

@Repository
interface CategoryRepository : ICategoryRepository<Category>

@Repository
interface GroupCategoryRepository : ICategoryRepository<GroupCategory>
