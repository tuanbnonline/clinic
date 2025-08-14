package vn.vld.business

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class CustomerController(val customerService: CustomerService) {
    @GetMapping("/")
    fun get() {
//        val d = DynamicQuery().apply {
//            baseTable = TableQuery().apply {
//                schema = "hms"
//                table = "his_patient"
//                alias = "hp"
//            }
//
//            joinTables = listOf(
//                TableQuery().apply {
//                    schema = "system"
//                    table = "sys_category"
//                    alias = "scge"
//                    joinType = JoinType.LEFT
//                    onConditions = listOf(
//                        JoinConditionQuery().apply {
//                            left = FieldRefQuery().apply {
//                                tableAlias = "hp"
//                                column = "gender"
//                            }
//                            operator = "="
//                            right = FieldRefQuery().apply {
//                                tableAlias = "scge"
//                                column = "id"
//                            }
//
//                        },
//                        JoinConditionQuery().apply {
//                            left = FieldRefQuery().apply {
//                                tableAlias = "scge"
//                                column = "is_deleted"
//                            }
//                            operator = "="
//                            right = false
//
//                        }
//                    )
//                }
//            )
//
//            selectColumns = listOf(
//                SelectFieldQuery().apply {
//                    tableAlias = "scge"
//                    column = "name"
//                }
//            )
//        }
//        customerService.findAllFields(d)

        customerService.findAll(
            listOf(
                DynamicField().apply {
                    name = "Gioi tinh"
                    code = "system_sys_category_gender.name"
                },
                DynamicField().apply {
                    name = "Ho Then"
                    code = "hms_patient.full_name"
                }
            ))
    }
}