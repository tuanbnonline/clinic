package vn.vietlife

import org.jxls.common.NeedsPublicContext

abstract class ANeedsPublicContext(
) : NeedsPublicContext {
    //Used in Excel template
    open val functionName: String? = null
}