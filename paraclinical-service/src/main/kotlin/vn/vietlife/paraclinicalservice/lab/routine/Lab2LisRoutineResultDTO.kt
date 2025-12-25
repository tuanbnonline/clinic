package vn.vietlife.paraclinicalservice.lab.routine

import java.util.*

class Lab2LisRoutineResult(
    val barcode: String,
    val testResults: List<LisRoutineTestResult>? = listOf()
)

class LisRoutineTestResult(
    val serviceId: UUID? = null,
    val parameterId: UUID? = null,
    val typeData: String? = null,
    val resultValue: String? = null,
    val unit: String? = null,
    val referenceRange: String? = null,
    val abnormalFlag: String? = null
)