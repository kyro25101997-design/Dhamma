package com.dhamma.player.data

enum class LibrarySection(val label: String) {
    DHAMMA("တရားတော်"),
    DHAMMA_AUDIO("တရားအသံဖိုင်"),
    DHAMMA_VIDEO("တရားဗီဒီယို"),
    MUSIC("သီချင်း"),
    PODCAST("Podcast"),
    AUDIOBOOK("Audiobook"),
    STORY("ပုံပြင်"),
    NOVEL("ဝတ္ထု"),
    HORROR("သရဲနှင့် ဂမ္ဘီရ"),
    EBOOK("E-Book"),
    MEDIA_HUB("မီဒီယာပေါင်းစုံ")
}

enum class MediaType(val label: String) {
    AUDIO("အသံဖိုင်"),
    VIDEO("ဗီဒီယို"),
    PDF("စာအုပ် PDF")
}

data class LibraryItem(
    val title: String,
    val mediaUrl: String,
    val section: LibrarySection,
    val mediaType: MediaType,
    val source: String,
    val creator: String = "",
    val description: String = "",
    val mimeType: String = "",
    val license: String = ""
) {
    val id: String get() = mediaUrl
}
