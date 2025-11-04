package vn.vietlife.lisservice.business.lis.test_result.au400

import vn.vietlife.lisservice.business.lis.test_result.au400.text.AU400Text
import kotlin.experimental.xor

val _20_SPACE = " ".repeat(20)

fun calculateBCC(data: ByteArray): Byte {
    var bcc: Byte = 0x00
    for (byteValue in data) {
        bcc = bcc.xor(byteValue)
    }
    return bcc
}

interface AU400Parser {
    fun parse(rawText: String): AU400Text
}