package vn.vietlife.paraclinicalservice.lab.microbiology

import vn.vietlife.core.constant.paraclinical.DoiTuongXNViSinhVat
import vn.vietlife.core.constant.paraclinical.KQKhangSinhDo
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse
import java.util.*

class MicrobiologyServiceTestResultRequest(
    var microscopyStain: MicroscopyStain? = null,
    var microBiochemical: MicroBiochemical? = null,
    var microObservations: List<MicroObservation>? = listOf(),
    var antibiograms: List<Antibiogram>? = listOf(),
) : ResultHeaderRequest()

//Soi tuoi
class MicroscopyStain {
    var id: UUID? = null
    var serviceId: UUID? = null
    var directMicroscopy: String? = null
    var gramStain: String? = null
    var otherRequirements: String? = null
    var microTestMethods: List<MicroTestMethod>? = listOf()
}

class MicroTestMethod {
    var id: UUID? = null

    //    //@Comment("Id kết quả soi nhuộm ")
    var microStainId: UUID? = null

    //    //@Comment("Lấy từ enum Đối tượng xét nghiệm vi sinh: VK ái khí, VK kỵ khí, Nấm ")
    var objectName: String? = null

    //    //@Comment("Nuôi cấy ")
    var cultivation: Boolean? = false

    //    //@Comment("Định danh thông thường ")
    var normalIdentify: Boolean? = false

    //    //@Comment("Định danh Phoenix ")
    var phoenixIdentify: Boolean? = false

    //@Comment("Kháng sinh đồ thông thường ")
    var normalAntibiogram: Boolean? = false

    //@Comment("Kháng sinh đồ phoenix ")
    var phoenixAntibiogram: Boolean? = false

    //@Comment("Kháng sinh đồ mic ")
    var micAntibiogram: Boolean? = false
}

//    MicroBiochemical  //Vi SInh Vat
class MicroBiochemical {
    var id: UUID? = null
    var serviceId: UUID? = null

    //@Comment("Tính chất 1")
    var col1: String? = null

    //@Comment("Tính chất 2")
    var col2: String? = null

    //@Comment("Tính chất 3")
    var col3: String? = null

    //@Comment("Tính chất 4")
    var col4: String? = null

    //@Comment("Tính chất 5")
    var col5: String? = null

    //@Comment("Tính chất 6")
    var col6: String? = null

    //@Comment("Tính chất 7")
    var col7: String? = null

    //@Comment("Tính chất 8")
    var col8: String? = null

    //@Comment("Tính chất 9")
    var col9: String? = null

    //@Comment("Tính chất 10")
    var col10: String? = null

    //@Comment("Tính chất 11")
    var col11: String? = null

    var details: List<MicroBiochemicalDetail>? = null
}

class MicroBiochemicalDetail {
    var id: UUID? = null

    var microBiochemicalId: UUID? = null

    var objectName: String? = null

    // @Comment("Đặc điểm ")
    var description: String? = null

    // @Comment("Có tính chất 1 hay không ")
    var checkbox1: Boolean? = false

    // @Comment("Có tính chất 2 hay không ")
    var checkbox2: Boolean? = false

    // @Comment("Có tính chất 3 hay không ")
    var checkbox3: Boolean? = false

    // @Comment("Có tính chất 4 hay không ")
    var checkbox4: Boolean? = false

    // @Comment("Có tính chất 5 hay không ")
    var checkbox5: Boolean? = false

    // @Comment("Có tính chất 6 hay không ")
    var checkbox6: Boolean? = false

    // @Comment("Có tính chất 7 hay không ")
    var checkbox7: Boolean? = false

    // @Comment("Có tính chất 8 hay không ")
    var checkbox8: Boolean? = false

    // @Comment("Có tính chất 9 hay không ")
    var checkbox9: Boolean? = false

    // @Comment("Có tính chất 10 hay không ")
    var checkbox10: Boolean? = false

    // @Comment("Có tính chất 11 hay không ")
    var checkbox11: Boolean? = false
}

class MicroObservation{
    var id: UUID? = null
    //@Comment("Vi sinh vật quan sát")
    var objectName: String? = null

    //@Comment("Rất ít")
    var veryLittle: Boolean? = false

    //@Comment("Ít")
    var little : Boolean? = false

    //@Comment("Vừa")
    var normal  : Boolean? = false

    //@Comment("Nhiều")
    var much : Boolean? = false

    //@Comment("Rất nhiều")
    var veryMuch: Boolean? = false

    //@Comment("Mật độ, số vk/ ml ")
    var vkMl : String? = null
}

//    Antibiogram //Khang sinh do
class Antibiogram(
    var id: UUID? = null,
    var serviceId: UUID? = null,
    //@Comment("Tên kháng sinh")
    var antibioticName: String? = null,

    //@Comment("Kết quả vị trí thứ 1, chọn từ enum: S/I/R")
    var order1: KQKhangSinhDo? = null,

    //@Comment("Kết quả vị trí thứ 2, chọn từ enum: S/I/R")
    var order2: KQKhangSinhDo? = null,

    //@Comment("Kết quả vị trí thứ 3, chọn từ enum: S/I/R")
    var order3: KQKhangSinhDo? = null,

    //@Comment("Kết quả vị trí thứ 4, chọn từ enum: S/I/R")
    var order4: KQKhangSinhDo? = null,
)

class AntibiogramDetail(
    var id: UUID? = null,

    var antibiogramId: UUID? = null,

    var antibioticId: UUID? = null,

    var result: String? = null,

    var zoneDiameter: Long? = null,

    var MIC_Value: String? = null,

    var IsManuallyEdited: Boolean? = null,
)

class MicrobiologyServiceTestResultResponse(
    var microscopyStain: MicroscopyStain? = null,
    var microBiochemical: MicroBiochemical? = null,
    var microObservations: List<MicroObservation>? = listOf(),
    var antibiograms: List<Antibiogram>? = listOf(),
) : ResultHeaderResponse()