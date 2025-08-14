package vn.vld.business

import org.jooq.DSLContext
import org.jooq.TableLike
import org.jooq.impl.DSL
import org.springframework.beans.factory.InitializingBean
import org.springframework.stereotype.Service
import vn.vld.jooq.hms.tables.references.*
import vn.vld.jooq.system.tables.references.*

@Service
class CustomerService(val dslContext: DSLContext) : InitializingBean {
    var patientFullJoin: TableLike<*>? = null
    override fun afterPropertiesSet() {
        val patient = PATIENT.`as`("hms_patient")
        val gender = SYS_CATEGORY.`as`("system_sys_category_gender") //GIOI TINH
        val national = SYS_CATEGORY.`as`("system_sys_category_national")//QUOC TICH
        val ethnic = SYS_CATEGORY.`as`("system_sys_category_ethnic")//DAN TOC
        val religion = SYS_CATEGORY.`as`("system_sys_category_religion") //TON GIAO
        val career = SYS_CATEGORY.`as`("system_sys_category_career") //NGHE NGHIEP
        val bloodGroup = SYS_CATEGORY.`as`("system_sys_category_blood_group") //NHOM MAU
        val rh = SYS_CATEGORY.`as`("system_sys_category_rh") //yếu tố Rh

        patientFullJoin = patient.leftJoin(gender).on(
            gender.ID.eq(patient.GENDER)
                .and(gender.IS_DELETED.eq(false))
                .and(gender.IS_ACTIVE.eq(true))
        )
            .leftJoin(national).on(
                national.ID.eq(patient.NATIONAL_ID)
                    .and(national.IS_DELETED.eq(false))
                    .and(national.IS_ACTIVE.eq(true))
            )
            .leftJoin(ethnic).on(
                ethnic.ID.eq(patient.ETHNIC_ID)
                    .and(ethnic.IS_DELETED.eq(false))
                    .and(ethnic.IS_ACTIVE.eq(true))
            )
            .leftJoin(religion).on(
                religion.ID.eq(patient.RELIGION_ID)
                    .and(religion.IS_DELETED.eq(false))
                    .and(religion.IS_ACTIVE.eq(true))
            )
            .leftJoin(career).on(
                career.ID.eq(patient.CAREER_ID)
                    .and(career.IS_DELETED.eq(false))
                    .and(career.IS_ACTIVE.eq(true))
            )
            .leftJoin(bloodGroup).on(
                bloodGroup.ID.eq(patient.BLOOD_GROUP)
                    .and(bloodGroup.IS_DELETED.eq(false))
                    .and(bloodGroup.IS_ACTIVE.eq(true))
            )
            .leftJoin(rh).on(
                rh.ID.eq(patient.RH_ID)
                    .and(rh.IS_DELETED.eq(false))
                    .and(rh.IS_ACTIVE.eq(true))
            )

    }

    fun findAll(fields: List<DynamicField>) {
        val selectColumns = fields.map {
            val list = it.code?.split(".")
            val tableAlias = list?.get(0)
            val column = list?.get(1)
            DSL.field(DSL.name(tableAlias, column)).`as`(it.code)
        }
        val a = dslContext.select(selectColumns).from(patientFullJoin).fetch()
    }

//    fun findAllFields(dq: DynamicQuery) {
//        val base = dq.baseTable?.let {
//            DSL.table(DSL.name(it.schema, it.table)).`as`(it.alias)
//        }
//        val selectFields = dq.selectColumns.map {
//            DSL.field(DSL.name(it.tableAlias, it.column))
//        }
//        var query: SelectJoinStep<Record?> = dslContext.select(selectFields)
//            .from(base)
//
//        dq.joinTables.forEach { jt ->
//            val joinTable = DSL.table(DSL.name(jt.schema, jt.table)).`as`(jt.alias)
//
//            // Convert JoinType
//            val step = when (jt.joinType!!) {
//                JoinType.LEFT -> query.leftJoin(joinTable)
//                JoinType.RIGHT -> query.rightJoin(joinTable)
//                JoinType.INNER -> query.join(joinTable)
//            }
//
//            // Build ON conditions
//            val onConditions = jt.onConditions
//                .map { cond ->
//                    val leftField = DSL.field(DSL.name(cond.left?.tableAlias, cond.left?.column))
//                    var rightField: Any? = null
//                    val right = cond.right
//                    rightField = if (right is FieldRefQuery) {
//                        DSL.field(DSL.name(right.tableAlias, right.column))
//                    } else
//                        right
//
//
//                    when (cond.operator) {
//                        "=" -> leftField.eq(rightField)
//                        "!=" -> leftField.ne(rightField)
//                        ">" -> leftField.gt(rightField)
//                        "<" -> leftField.lt(rightField)
//                        ">=" -> leftField.ge(rightField)
//                        "<=" -> leftField.le(rightField)
//                        else -> throw IllegalArgumentException("Unsupported operator: ${cond.operator}")
//                    }
//                }
//                .reduce { acc, c -> acc.and(c) }
//
//            // Apply join with conditions
//            query = step.on(onConditions)
//        }
//        query.select
//        val a = query.fetch()
//    }


}
