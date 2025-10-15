package vn.vietlife.importer.jxls.reader.sample

import vn.vietlife.importer.jxls.reader.HeaderNameCoordinates

class ImportDomesticAgreementConstants {
    companion object {
        val AGREEMENT_EXTENT_HEADER = mutableMapOf(
            "extentType" to HeaderNameCoordinates.of("Extent type", 1),
            "phaseId" to HeaderNameCoordinates.of("Phase", 2),
            "renewalTimes" to HeaderNameCoordinates.of("Renewal times", 3),
            "startDate" to HeaderNameCoordinates.of("Start date", 4),
            "endDate" to HeaderNameCoordinates.of("End date", 5),
            "description" to HeaderNameCoordinates.of(
                "Description", 6,
            )
        )
        val AGREEMENT_EXTENT_IMPORT = mutableMapOf(
            "headerRow" to 5,
            "offset" to 0,
            "mapHeader" to AGREEMENT_EXTENT_HEADER
        )
    }

}