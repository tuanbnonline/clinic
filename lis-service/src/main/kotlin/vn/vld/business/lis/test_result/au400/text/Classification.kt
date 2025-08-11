package vn.vld.business.lis.test_result.au400.text

import vn.vld.business.lis.test_result.au400.STX
import kotlin.text.lastIndexOf
import kotlin.text.substring

enum class Classification(val value: String) {
    RB("RB"),
    R_("R "),
    RH("RH"),
    RE("RE"),

    S_("S "),
    SH("SH"),
    SE("SE"),

    DB("DB"),
    D_("D "),
    DH("DH"),
    DR("DR"),
    DA("DA"),

    d_("d "),
    dH("dH"),
    DQ("DQ"),
    DE("DE");

    companion object {
        fun parse(rawText: String): Classification {
            val lastSTXIndex = rawText.lastIndexOf(STX)
            val classification = rawText.substring(lastSTXIndex + 1..lastSTXIndex + 2)
            return requireNotNull(entries.find { it.value == classification }) {
                "classification: $classification invalid"
            }
        }
    }
}