package vn.vietlife.utils.validator.commons.multipartfile

enum class AllowedMimeType(val type: String) {
    PNG("image/png"),
    JPEG("image/jpeg"),
    JPG("image/jpg"),
    GIF("image/gif"),
    BMP("image/bmp"),
    WEBP("image/webp"),
    TIFF("image/tiff"),

    // Document
    PDF("application/pdf"),
    DOC("application/msword"),
    DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    XLS("application/vnd.ms-excel"),
    XLSX("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    PPT("application/vnd.ms-powerpoint"),
    PPTX("application/vnd.openxmlformats-officedocument.presentationml.presentation"),
    TXT("text/plain"),
    CSV("text/csv"),

    // Audio
    MP3("audio/mpeg"),
    WAV("audio/wav"),
    OGG("audio/ogg"),
    AAC("audio/aac"),

    // Video
    MP4("video/mp4"),
    AVI("video/x-msvideo"),
    MOV("video/quicktime"),
    WMV("video/x-ms-wmv"),
    MKV("video/x-matroska"),

    // Compressed
    ZIP("application/zip"),
    GZIP("application/gzip"),
    TAR("application/x-tar")
}