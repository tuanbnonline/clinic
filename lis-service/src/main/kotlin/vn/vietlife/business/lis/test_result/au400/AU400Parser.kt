package vn.vietlife.business.lis.test_result.au400

import vn.vietlife.business.lis.test_result.au400.text.AU400Text
import kotlin.experimental.xor

const val STX = "\u0002"
const val ETX = "\u0003"
const val ACK = "\u0006"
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