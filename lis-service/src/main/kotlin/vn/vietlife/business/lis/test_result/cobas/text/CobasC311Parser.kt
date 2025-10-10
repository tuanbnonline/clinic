package vn.vietlife.business.lis.test_result.cobas.text

import vn.vietlife.business.lis.test_result.cobas.ETX
import vn.vietlife.business.lis.test_result.cobas.STX

interface CobasC311Parser {
    fun parse(rawText: String): CobasC311Text
}
