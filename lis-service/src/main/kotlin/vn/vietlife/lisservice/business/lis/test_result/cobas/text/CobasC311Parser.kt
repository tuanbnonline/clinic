package vn.vietlife.lisservice.business.lis.test_result.cobas.text

interface CobasC311Parser {
    fun parse(rawText: String): CobasC311Text
}
