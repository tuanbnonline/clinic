package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.*


@Repository
interface ServiceRepository : ICategoryRepository<Service> {

    @Query(
        """
        select c from Service c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<Service>
}

@Repository
interface ServicePriceRepository : ICategoryRepository<ServicePrice> {

    @Query(
        """
        select c from ServicePrice c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServicePrice>
}

@Repository
interface ServicePriceDetailRepository : ICategoryRepository<ServicePriceDetail> {

    @Query(
        """
        select c from ServicePriceDetail c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceDetail>
}

@Repository
interface ServicePriceHistoryRepository : ICategoryRepository<ServicePriceHistory> {

    @Query(
        """
        select c from ServicePriceHistory c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceHistory>
}

@Repository
interface ServiceTestdetailRepository : ICategoryRepository<ServiceTestdetail> {

    @Query(
        """
        select c from ServiceTestdetail c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServiceTestdetail>
}

@Repository
interface EmployeeRepository : ICategoryRepository<Employee> {

    @Query(
        """
        select c from Employee c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.fullName) like concat('%',lower(:#{#searchModel.fullName}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<Employee>
}

@Repository
interface EmployeeSpecialtyRepository : ICategoryRepository<EmployeeSpecialty> {

    @Query(
        """
        select c from EmployeeSpecialty c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<EmployeeSpecialty>
}

@Repository
interface EmployeePartnerSaleRepository : ICategoryRepository<EmployeePartnerSale> {

    @Query(
        """
        select c from EmployeePartnerSale c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<EmployeePartnerSale>
}

@Repository
interface EmployeePartnerOrgRepository : ICategoryRepository<EmployeePartnerOrg> {

    @Query(
        """
        select c from EmployeePartnerOrg c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<EmployeePartnerOrg>
}

@Repository
interface SpecsPartnerRepository : ICategoryRepository<SpecsPartner> {

    @Query(
        """
        select c from SpecsPartner c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<SpecsPartner>
}

@Repository
interface UserRepository : ICategoryRepository<User> {

    @Query(
        """
        select c from User c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<User>
}

@Repository
interface RoleRepository : ICategoryRepository<Role> {

    @Query(
        """
        select c from Role c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<Role>
}

@Repository
interface UserRoleRepository : ICategoryRepository<UserRole> {

    @Query(
        """
        select c from UserRole c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<UserRole>
}

@Repository
interface UserSiteRepository : ICategoryRepository<UserSite> {

    @Query(
        """
        select c from UserSite c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<UserSite>
}

@Repository
interface UserDeptRepository : ICategoryRepository<UserDept> {

    @Query(
        """
        select c from UserDept c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<UserDept>
}


@Repository
interface ServiceDeptRepository : ICategoryRepository<ServiceDept> {

    @Query(
        """
        select c from ServiceDept c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServiceDept>
}

@Repository
interface GroupCategoryRepository : ICategoryRepository<GroupCategory> {

    @Query(
        """
        select c from GroupCategory c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<GroupCategory>

    fun existsByCode(code: String): Boolean

}


@Repository
interface FacilityRepository : ICategoryRepository<Facility> {

    @Query(
        """
        select c from Facility c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<Facility>
}

@Repository
interface SiteRepository : ICategoryRepository<Site> {

    @Query(
        """
        select c from Site c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<Site>
}

@Repository
interface StorageRepository : ICategoryRepository<Storage> {

    @Query(
        """
        select c from Storage c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<Storage>
}
