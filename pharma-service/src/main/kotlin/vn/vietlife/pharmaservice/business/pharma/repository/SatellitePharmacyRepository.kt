package vn.vietlife.pharmaservice.business.pharma.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.core.constant.WarehouseType
import vn.vietlife.pharmaservice.business.pharma.dto.request.satellitepharmacy.SatellitePharmacySearch
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PendingSatellitePharmacy
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.util.*

interface SatellitePharmacyRepository : JpaRepository<StockDocument, UUID> {

    @Query(
        """
        with storageSameProvince as (
            select distinct s.id as id
            --> Site cua minh
            from system.sys_site ss 
            join system.sys_storage curStorage on curStorage.site_id = ss.id 
                and curStorage.id = :#{#search.storageId}
                and curStorage.storage_type = cast(:#{#warehouseType.name} as system.warehouse_type) 
            --> Site trong khu vuc
            join system.sys_site ss2 on ss.province_id = ss2.province_id and ss2.is_active = true and ss2.is_deleted = false
            join system.sys_storage s on s.site_id = ss2.id and s.is_deleted = false and s.is_active = true
            where ss.is_deleted = false and ss.is_active = true
            and ss.id = :#{#search.siteId} and ss2.id <> :#{#search.siteId}
        ),
        --> Lấy ra những đơn thuốc chờ bán của site, của kho 
        siteStorage as (
            select psd.site_id,psd.storage_out_id,ep.code
            from hms.pharma_stock_document psd
                join hms.pharma_document_pres pdp on psd.id = pdp.psd_id and psd.is_active = true and psd.is_deleted = false
                join hms.exam_prescription ep on pdp.prescription_id = ep.id and ep.is_active = true and ep.is_deleted = false
            where psd.is_deleted = false and psd.is_active = true
            group by psd.site_id,psd.storage_out_id,ep.code
        )
        
        select distinct on (ep.code)
            ep.code as presCode,
            null as stockDocumentCode,
            null as stockDocumentId,
            'attach' as original,
            s.full_name as siteName,
            r.code as registerCode,
            p.full_name as patientName,
             gender.name as gender,
             p.date_of_birth as patientDob,
             date_part('year', age(p.date_of_birth))::int AS patientAge,
            p.phone_number as patientPhoneNumber,
            emp.full_name as doctorName,
             ep.prescription_date as prescriptionDate
        from hms.exam_prescription ep
        left join hms.pharma_document_pres pdp on ep.exam_id = pdp.exam_id and pdp.prescription_id = ep.id 
        join hms.pharma_stock_document psd on psd.id = pdp.psd_id and psd.is_active = true and psd.is_deleted = false and psd.site_id <> :#{#search.siteId}
        left join hms.fee_pharma_stock_doc fpsd on fpsd.stock_doc_id = psd.id 
        left join hms.exam e on ep.exam_id = e.id and e.is_active = true and e.is_deleted = false
        left join system.sys_site s on s.id = e.site_id and s.is_deleted = false and s.is_active = true
        left join hms.register r on r.id = e.register_id and r.is_active = true and r.is_deleted = false
        left join hms.patient p on p.id = r.patient_id and p.is_active = true and p.is_deleted = false
        left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
        left join system.sys_employee emp on ep.doctor_id = emp.id and emp.is_active = true and emp.is_deleted = false
        where ep.is_active = true and ep.is_deleted = false
        and exists(
            select 1
            from storageSameProvince ssp
            where ep.storage_id = ssp.id
        )
        and not exists(
                select 1
                from hms.pharma_document_pres pdp2
                    join hms.pharma_stock_document psd2 on psd2.id = pdp2.psd_id
                    join hms.fee_pharma_stock_doc fpsd2 on fpsd2.stock_doc_id = psd2.id
                    join hms.fee_pharma fp2 on fp2.id = fpsd2.fee_id
                where psd2.is_active = true and psd2.is_deleted = false
                  and pdp2.prescription_id = pdp.prescription_id
        )
        and not exists(
            select 1
            from siteStorage
            where siteStorage.storage_out_id = :#{#search.storageId}
            and siteStorage.site_id = :#{#search.siteId}
            and siteStorage.code = ep.code
        )
        and fpsd.id is null
        and (coalesce(:#{#search.presCode},null) is null or lower(ep.code) like concat('%',lower(:#{#search.presCode}),'%'))
        and (coalesce(:#{#search.registerCode},null) is null or lower(r.code) like concat('%',lower(:#{#search.registerCode}),'%')) 
        and (coalesce(:#{#search.patientName},null) is null or lower(p.full_name) like concat('%',lower(:#{#search.patientName}),'%'))
        and (coalesce(:#{#search.fromDate},null) is null or date(ep.prescription_date) >= :#{#search.fromDate})
        and (coalesce(:#{#search.toDate},null) is null or date(ep.prescription_date) <= :#{#search.toDate})
        and (coalesce(:#{#search.phoneNumber},null) is null or unaccent(lower(p.phone_number)) like concat('%',unaccent(lower(:#{#search.phoneNumber})),'%'))
        and (coalesce(:#{#search.address},null) is null or unaccent(lower(p.full_address)) like concat('%',unaccent(lower(:#{#search.address})),'%'))
        order by ep.code
    """, countQuery = """
        with storageSameProvince as (
            select distinct s.id as id
            from system.sys_site ss 
            join system.sys_storage curStorage on curStorage.site_id = ss.id 
                and curStorage.id = :#{#search.storageId}
                and curStorage.storage_type = cast(:#{#warehouseType.name} as system.warehouse_type) 
            join system.sys_site ss2 on ss.province_id = ss2.province_id and ss2.is_active = true and ss2.is_deleted = false
            join system.sys_storage s on s.site_id = ss2.id and s.is_deleted = false and s.is_active = true
            where ss.is_deleted = false and ss.is_active = true
            and ss.id = :#{#search.siteId} and ss2.id <> :#{#search.siteId}
        ),
        siteStorage as (
            select psd.site_id, psd.storage_out_id, ep.code
            from hms.pharma_stock_document psd
                join hms.pharma_document_pres pdp on psd.id = pdp.psd_id and psd.is_active = true and psd.is_deleted = false
                join hms.exam_prescription ep on pdp.prescription_id = ep.id and ep.is_active = true and ep.is_deleted = false
            where psd.is_deleted = false and psd.is_active = true
            group by psd.site_id, psd.storage_out_id, ep.code
        )
        
        select count(*) 
        from (
            select distinct on (ep.code)
                ep.id 
            from hms.exam_prescription ep
            left join hms.pharma_document_pres pdp on ep.exam_id = pdp.exam_id and pdp.prescription_id = ep.id 
            join hms.pharma_stock_document psd on psd.id = pdp.psd_id and psd.is_active = true and psd.is_deleted = false and psd.site_id <> :#{#search.siteId}
            left join hms.fee_pharma_stock_doc fpsd on fpsd.stock_doc_id = psd.id 
            left join hms.exam e on ep.exam_id = e.id and e.is_active = true and e.is_deleted = false
            left join system.sys_site s on s.id = e.site_id and s.is_deleted = false and s.is_active = true
            left join hms.register r on r.id = e.register_id and r.is_active = true and r.is_deleted = false
            left join hms.patient p on p.id = r.patient_id and p.is_active = true and p.is_deleted = false
            left join system.sys_category gender on p.gender = gender.id and gender.is_active = true and gender.is_deleted = false
            left join system.sys_employee emp on ep.doctor_id = emp.id and emp.is_active = true and emp.is_deleted = false
            where ep.is_active = true and ep.is_deleted = false
            and exists(
                select 1
                from storageSameProvince ssp
                where ep.storage_id = ssp.id
            )
            and not exists(
                    select 1
                    from hms.pharma_document_pres pdp2
                        join hms.pharma_stock_document psd2 on psd2.id = pdp2.psd_id
                        join hms.fee_pharma_stock_doc fpsd2 on fpsd2.stock_doc_id = psd2.id
                        join hms.fee_pharma fp2 on fp2.id = fpsd2.fee_id
                    where psd2.is_active = true and psd2.is_deleted = false
                      and pdp2.prescription_id = pdp.prescription_id
            )
            and not exists(
                select 1
                from siteStorage
                where siteStorage.storage_out_id = :#{#search.storageId}
                and siteStorage.site_id = :#{#search.siteId}
                and siteStorage.code = ep.code
            )
            and fpsd.id is null
            and (coalesce(:#{#search.presCode},null) is null or lower(ep.code) like concat('%',lower(:#{#search.presCode}),'%'))
            and (coalesce(:#{#search.registerCode},null) is null or lower(r.code) like concat('%',lower(:#{#search.registerCode}),'%')) 
            and (coalesce(:#{#search.patientName},null) is null or lower(p.full_name) like concat('%',lower(:#{#search.patientName}),'%'))
            and (coalesce(:#{#search.fromDate},null) is null or date(ep.prescription_date) >= :#{#search.fromDate})
            and (coalesce(:#{#search.toDate},null) is null or date(ep.prescription_date) <= :#{#search.toDate})
            and (coalesce(:#{#search.phoneNumber},null) is null or unaccent(lower(p.phone_number)) like concat('%',unaccent(lower(:#{#search.phoneNumber})),'%'))
            and (coalesce(:#{#search.address},null) is null or unaccent(lower(p.full_address)) like concat('%',unaccent(lower(:#{#search.address})),'%'))
        ) as total
        
    """,
        nativeQuery = true
    )
    fun getPendingSatellitePharmacy(
        search: SatellitePharmacySearch,
        pageable: Pageable,
        warehouseType: WarehouseType = WarehouseType.PHARMACY_WAREHOUSE,
    ): Page<PendingSatellitePharmacy>
}