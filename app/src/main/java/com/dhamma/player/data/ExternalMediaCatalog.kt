package com.dhamma.player.data

data class ExternalMediaSource(
    val name: String,
    val category: String,
    val description: String,
    val url: String
)

/**
 * Myanmar-only discovery directory.
 * Links open official Myanmar services or searches restricted to Burmese content.
 * External links are not represented as direct MP3/MP4 downloads.
 */
object ExternalMediaCatalog {
    val audiobookItems = listOf(
        ExternalMediaSource("K Sharing Audiobook", "Podcast • 294 episodes", "မြန်မာအသံစာအုပ်များ။ Spotify/Apple Podcasts မှ နားဆင်ရန်။", "https://open.spotify.com/show/7KiySJJXiT8kdqDL2pl9RQ"),
        ExternalMediaSource("K Sharing Audiobook — Telegram", "Telegram Channel", "Audiobook channel နှင့် တင်ထားသော အကြောင်းအရာများ။", "https://t.me/ksharingaudiobookofficial"),
        ExternalMediaSource("စာဖတ်ပြမယ် — Win Ei", "Audiobook Podcast", "Win Ei ဖတ်ပြသော မြန်မာအသံစာအုပ်များ။", "https://podcasts.apple.com/mm/podcast/%E1%80%85-%E1%80%96%E1%80%90-%E1%80%95-%E1%80%99%E1%80%9A-myanmar-audiobook/id1574862502"),
        ExternalMediaSource("စာဖတ်ပြမယ် — YouTube", "YouTube Channel", "Win Ei ၏ Audiobook channel။", "https://youtube.com/channel/UCpKwVXFL1Ixu2gl9Icvt8A"),
        ExternalMediaSource("LinYoungChe — Myanmar Audiobooks", "YouTube Channel", "မြန်မာဝတ္ထု၊ ပုံပြင်နှင့် ဂန္ထဝင်စာပေ အသံစာအုပ်များ။", "https://www.youtube.com/@LinYoungChe"),
        ExternalMediaSource("Mushi — Myanmar Audio Books", "YouTube Channel", "မြန်မာအသံစာအုပ် channel။ မူပိုင်ခွင့်အခြေအနေကို စာအုပ်တစ်အုပ်ချင်းစီ စစ်ဆေးရန်။", "https://www.youtube.com/@MushiChannel")
    )

    val items = listOf(
        // Myanmar music services and rights-holder / label sources
        ExternalMediaSource("Flow Myanmar Music", "မြန်မာသီချင်း", "မြန်မာသီချင်း၊ အယ်လ်ဘမ်၊ Music Video၊ Podcast", "https://flow.com.mm/"),
        ExternalMediaSource("Mahar Music", "မြန်မာသီချင်း", "မြန်မာသီချင်း၊ Lyrics၊ Music Video၊ Podcast", "https://play.google.com/store/apps/details?id=app.mahar.music"),
        ExternalMediaSource("Table Music", "မြန်မာသီချင်း", "မြန်မာအယ်လ်ဘမ်များ၊ အနုပညာရှင်များကို တိုက်ရိုက်အားပေးရန်", "https://www.tablemusicmm.com/"),
        ExternalMediaSource("Melo Music", "မြန်မာသီချင်း", "မြန်မာသီချင်း၊ အယ်လ်ဘမ်၊ Playlist", "https://apps.apple.com/mm/app/melo-music/id1478494134"),
        ExternalMediaSource("Mizi Myanmar", "မြန်မာသီချင်း", "မြန်မာနိုင်ငံအတွင်း အသုံးပြုနိုင်သော Music App", "https://play.google.com/store/apps/details?id=tv.live.app95music"),
        ExternalMediaSource("Tay Than Thar", "မြန်မာသီချင်း", "မြန်မာသီချင်း Streaming ဝန်ဆောင်မှု", "https://atom.com.mm/en/personal/music-and-video"),
        ExternalMediaSource("Legacy Music Myanmar", "တေးထုတ်လုပ်ရေး", "မြန်မာအဆိုတော်၊ တေးထုတ်လုပ်ရေးနှင့် တရားဝင်ဖြန့်ချိမှု", "https://legacy.com.mm/"),
        ExternalMediaSource("Vacuum Records Myanmar", "Indie Music", "မြန်မာ Indie တေးဂီတနှင့် အနုပညာရှင်များ", "https://vacuumrecords.com/"),
        ExternalMediaSource("Pu Sue Official Music", "အဆိုတော်", "ပူစူး၏ တရားဝင်သီချင်းနှင့် Music Video", "https://pusue.art/"),
        ExternalMediaSource("Pyone Play", "မြန်မာရုပ်သံ", "မြန်မာဇာတ်လမ်း၊ MRTV-4 နှင့် Channel 7 အစီအစဉ်များ", "https://www.pyoneplay.com/"),
        ExternalMediaSource("Mahar", "မြန်မာရုပ်ရှင်", "မြန်မာရုပ်ရှင်နှင့် ဇာတ်လမ်းများ", "https://www.mahar.app/"),

        // Burmese music discovery on platforms
        ExternalMediaSource("YouTube မြန်မာသီချင်း", "သီချင်းရှာဖွေရန်", "မြန်မာသီချင်းနှင့် တေးသီချင်းအသစ်များ", "https://www.youtube.com/results?search_query=မြန်မာသီချင်း"),
        ExternalMediaSource("YouTube မြန်မာတေးဟောင်း", "သီချင်းဟောင်း", "မြန်မာတေးဟောင်းနှင့် ဂန္ထဝင်သီချင်းများ", "https://www.youtube.com/results?search_query=မြန်မာတေးဟောင်း"),
        ExternalMediaSource("YouTube မြန်မာတေးစီးရီး", "အယ်လ်ဘမ်", "မြန်မာတေးစီးရီးနှင့် Album များ", "https://www.youtube.com/results?search_query=မြန်မာတေးစီးရီး"),
        ExternalMediaSource("YouTube မြန်မာ Music Video", "Music Video", "တရားဝင် မြန်မာ Music Video များ", "https://www.youtube.com/results?search_query=Myanmar+official+music+video"),
        ExternalMediaSource("YouTube မြန်မာ Live Show", "ဖျော်ဖြေပွဲ", "မြန်မာအဆိုတော် Live Show နှင့် ဖျော်ဖြေပွဲ", "https://www.youtube.com/results?search_query=မြန်မာအဆိုတော်+live+show"),
        ExternalMediaSource("TikTok မြန်မာသီချင်း", "Short Music", "မြန်မာသီချင်းနှင့် သီချင်းတိုများ", "https://www.tiktok.com/tag/myanmarmusic"),
        ExternalMediaSource("Facebook မြန်မာသီချင်း", "Social Music", "မြန်မာအဆိုတော်နှင့် တေးဂီတ Page များ", "https://www.facebook.com/search/top?q=မြန်မာသီချင်း"),
        ExternalMediaSource("SoundCloud မြန်မာသီချင်း", "Independent Music", "မြန်မာအနုပညာရှင်များ၏ တေးဂီတ", "https://soundcloud.com/search?q=myanmar%20music"),
        ExternalMediaSource("Spotify မြန်မာသီချင်း", "Music Streaming", "မြန်မာသီချင်းနှင့် Playlist များ", "https://open.spotify.com/search/myanmar%20music"),
        ExternalMediaSource("Apple Music မြန်မာ", "Music Streaming", "မြန်မာသီချင်းနှင့် အနုပညာရှင်များ", "https://music.apple.com/mm/search?term=myanmar%20music"),

        // Myanmar entertainment, stories, recaps and animation
        ExternalMediaSource("YouTube မြန်မာဇာတ်လမ်း", "ဇာတ်လမ်း", "မြန်မာဇာတ်လမ်းနှင့် ဇာတ်လမ်းတွဲများ", "https://www.youtube.com/results?search_query=မြန်မာဇာတ်လမ်း"),
        ExternalMediaSource("YouTube မြန်မာဟာသ", "ဟာသ", "မြန်မာဟာသနှင့် ဖျော်ဖြေရေးအစီအစဉ်များ", "https://www.youtube.com/results?search_query=မြန်မာဟာသ"),
        ExternalMediaSource("YouTube မြန်မာရုပ်ရှင်အကျဉ်း", "Recap", "မြန်မာရုပ်ရှင် အကျဉ်းချုပ်နှင့် သုံးသပ်ချက်", "https://www.youtube.com/results?search_query=မြန်မာရုပ်ရှင်+အကျဉ်းချုပ်"),
        ExternalMediaSource("YouTube မြန်မာဇာတ်လမ်းပြန်လည်သုံးသပ်ချက်", "Review", "မြန်မာဘာသာဖြင့် ရုပ်ရှင်နှင့် ဇာတ်လမ်း Review", "https://www.youtube.com/results?search_query=မြန်မာ+movie+review"),
        ExternalMediaSource("YouTube မြန်မာကာတွန်း", "ကာတွန်း", "မြန်မာကာတွန်းနှင့် ကလေးပုံပြင်", "https://www.youtube.com/results?search_query=မြန်မာကာတွန်း"),
        ExternalMediaSource("YouTube AI မြန်မာကာတွန်း", "AI Animation", "မြန်မာဘာသာ AI ကာတွန်းနှင့် Animation", "https://www.youtube.com/results?search_query=မြန်မာ+AI+ကာတွန်း"),
        ExternalMediaSource("YouTube မြန်မာပုံပြင်", "ပုံပြင်", "မြန်မာပုံပြင်နှင့် အသံဇာတ်လမ်း", "https://www.youtube.com/results?search_query=မြန်မာပုံပြင်"),
        ExternalMediaSource("YouTube မြန်မာအသံစာအုပ်", "Audiobook", "မြန်မာ Audiobook နှင့် စာဖတ်ပြအစီအစဉ်", "https://www.youtube.com/results?search_query=မြန်မာအသံစာအုပ်"),
        ExternalMediaSource("YouTube မြန်မာ Podcast", "Podcast", "မြန်မာ Podcast နှင့် ဆွေးနွေးခန်းများ", "https://www.youtube.com/results?search_query=မြန်မာ+podcast"),
        ExternalMediaSource("YouTube မြန်မာ Documentary", "မှတ်တမ်းရုပ်ရှင်", "မြန်မာဘာသာ Documentary နှင့် သမိုင်း", "https://www.youtube.com/results?search_query=မြန်မာ+documentary"),
        ExternalMediaSource("YouTube မြန်မာသတင်း", "သတင်း", "မြန်မာဘာသာ သတင်းနှင့် ရှင်းလင်းချက်", "https://www.youtube.com/results?search_query=မြန်မာသတင်း"),

        // Myanmar education and knowledge
        ExternalMediaSource("YouTube မြန်မာပညာရေး", "ပညာရေး", "မြန်မာဘာသာ သင်ခန်းစာနှင့် ပညာရေး", "https://www.youtube.com/results?search_query=မြန်မာပညာရေး"),
        ExternalMediaSource("YouTube မြန်မာနည်းပညာ", "နည်းပညာ", "မြန်မာဘာသာ နည်းပညာနှင့် ဖုန်းသင်ခန်းစာ", "https://www.youtube.com/results?search_query=မြန်မာနည်းပညာ"),
        ExternalMediaSource("YouTube မြန်မာသိပ္ပံ", "သိပ္ပံ", "မြန်မာဘာသာ သိပ္ပံနှင့် ဗဟုသုတ", "https://www.youtube.com/results?search_query=မြန်မာသိပ္ပံဗဟုသုတ"),
        ExternalMediaSource("YouTube မြန်မာဘာသာစကား", "ဘာသာစကား", "မြန်မာဘာသာဖြင့် ဘာသာစကားသင်ခန်းစာ", "https://www.youtube.com/results?search_query=မြန်မာဘာသာစကားသင်ခန်းစာ"),

        // Myanmar Dhamma and spiritual content
        ExternalMediaSource("YouTube မြန်မာတရားတော်", "တရားတော်", "မြန်မာဆရာတော်များ၏ တရားတော်", "https://www.youtube.com/results?search_query=မြန်မာတရားတော်"),
        ExternalMediaSource("YouTube မြန်မာတရားထိုင်", "တရားထိုင်", "မြန်မာဘာသာ တရားထိုင်လမ်းညွှန်", "https://www.youtube.com/results?search_query=တရားထိုင်+မြန်မာ"),
        ExternalMediaSource("YouTube ပါဠိနှင့် ဓမ္မ", "ဓမ္မပညာ", "မြန်မာဘာသာ ပါဠိနှင့် ဓမ္မသင်ခန်းစာ", "https://www.youtube.com/results?search_query=ပါဠိ+ဓမ္မ+မြန်မာ")
    )
}
