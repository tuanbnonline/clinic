package vn.vietlife.adminservice.business.category.repository

import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.*

@Repository
interface ServiceGroupRepository : ICategoryRepository<ServiceGroup>

@Repository
interface ServiceRepository : ICategoryRepository<Service>

@Repository
interface ServicePriceRepository : ICategoryRepository<ServicePrice>

@Repository
interface ServicePriceDetailRepository : ICategoryRepository<ServicePriceDetail>

@Repository
interface ServicePriceHistoryRepository : ICategoryRepository<ServicePriceHistory>

@Repository
interface ServiceTestdetailRepository : ICategoryRepository<ServiceTestdetail>

@Repository
interface EmployeeRepository : ICategoryRepository<Employee>

@Repository
interface EmployeeSpecialtyRepository : ICategoryRepository<EmployeeSpecialty>

@Repository
interface EmployeePartnerSaleRepository : ICategoryRepository<EmployeePartnerSale>

@Repository
interface EmployeePartnerOrgRepository : ICategoryRepository<EmployeePartnerOrg>

@Repository
interface SpecsPartnerRepository : ICategoryRepository<SpecsPartner>

@Repository
interface UserRepository : ICategoryRepository<User>

@Repository
interface RoleRepository : ICategoryRepository<Role>

@Repository
interface UserRoleRepository : ICategoryRepository<UserRole>

@Repository
interface UserSiteRepository : ICategoryRepository<UserSite>

@Repository
interface UserDeptRepository : ICategoryRepository<UserDept>

@Repository
interface DepartmentRepository : ICategoryRepository<Department>

@Repository
interface ServiceDeptRepository : ICategoryRepository<ServiceDept>

@Repository
interface GroupCategoryRepository : ICategoryRepository<GroupCategory>

@Repository
interface CategoryRepository : ICategoryRepository<Category>

@Repository
interface FacilityRepository : ICategoryRepository<Facility>

@Repository
interface SiteRepository : ICategoryRepository<Site>
