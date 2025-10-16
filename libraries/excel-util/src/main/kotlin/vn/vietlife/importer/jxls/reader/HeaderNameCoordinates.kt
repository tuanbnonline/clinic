package vn.vietlife.importer.jxls.reader


data class HeaderNameCoordinates(

    var headerName: String? = null,
    var col: Int? = null,
    var row: Int? = null,
) {

    class HeaderNameBuilder {
        private val data = HeaderNameCoordinates()

        fun setHeaderName(headerName: String?): HeaderNameBuilder {
            data.headerName = headerName
            return this
        }

        fun setCol(col: Int?): HeaderNameBuilder {
            data.col = col
            return this
        }

        fun setRow(row: Int?): HeaderNameBuilder {
            data.row = row
            return this
        }

        fun build(): HeaderNameCoordinates {
            return this.data
        }
    }

    companion object {
        fun of(headerName: String?, col: Int?, row: Int?): HeaderNameCoordinates {
            return HeaderNameCoordinates(headerName, col, row)
        }

        fun of(headerName: String?, col: Int?): HeaderNameCoordinates {
            return HeaderNameCoordinates(headerName, col, null)
        }

        fun builder(): HeaderNameBuilder {
            return HeaderNameBuilder()
        }
    }
}
