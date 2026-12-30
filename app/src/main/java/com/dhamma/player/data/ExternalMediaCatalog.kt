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
        // User-prioritized Myanmar audiobook YouTube channels
        ExternalMediaSource("Ivan Myanmar — အသံစာအုပ်", "YouTube • Audiobook", "ဘာသာပြန်နှင့် ဂန္ထဝင်ဝတ္ထု စ/ဆုံး။", "https://www.youtube.com/channel/UCPDmsYETiUoX-hd6t9gHhmg"),
        ExternalMediaSource("BURMESE AUDIOBOOK ALBUM", "YouTube • Audiobook", "ရသစုံ အသံထွက်စာအုပ်များ။", "https://www.youtube.com/c/BURMESEAUDIOBOOKALBUM"),
        ExternalMediaSource("Mushi — Myanmar Audio Books", "YouTube • Audiobook", "အချစ်နှင့် ဘဝအောင်မြင်ရေး စာအုပ်များ။", "https://www.youtube.com/@MushiChannel"),
        ExternalMediaSource("Kuu Myanmar Audiobook", "YouTube • Audiobook", "မြန်မာဝတ္ထုရှည်နှင့် ဝတ္ထုတိုများ။", "https://www.youtube.com/channel/UCoETdMdlYyVLSj7ihPp-ITA"),
        ExternalMediaSource("Myanmar Audiobook — World Classics", "YouTube • Audiobook", "ကမ္ဘာကျော်ဝတ္ထုတို ဘာသာပြန်များ။", "https://www.youtube.com/channel/UCYRJM7Js5nV4RHcKpNRAniA"),
        ExternalMediaSource("စာဖတ်ပြမယ် — Myanmar Audiobook", "YouTube • Audiobook", "မြန်မာအသံစာအုပ် စုစည်းမှု။", "https://www.youtube.com/@-myanmaraudiobook1802"),
        ExternalMediaSource("audio books myanmar", "YouTube • Audiobook", "အချစ်နှင့် ရသဝတ္ထု အသံစာအုပ်များ။", "https://www.youtube.com/@audiobooksmyanmar-l2g"),
        ExternalMediaSource("MM AudioBook Channel", "YouTube • Audiobook", "မြန်မာအသံစာအုပ်များ။", "https://www.youtube.com/channel/UCJsN6-SgowgoR3tCvMSpERA"),
        ExternalMediaSource("Sharing by STZ", "YouTube • Book Summary", "တက်ကျမ်း၊ စီးပွားရေးနှင့် စာအုပ်အနှစ်ချုပ်များ။", "https://www.youtube.com/channel/UC4C1ZUNMoCdu-OF-HKBjrzw"),
        ExternalMediaSource("PP Audiobook", "YouTube • Horror", "ဂမ္ဘီရနှင့် ဖြစ်ရပ်ဆန်းကြယ် ဇာတ်လမ်းများ။", "https://www.youtube.com/@PP_Audiobook"),
        ExternalMediaSource("Podcast by Pyae Sone", "YouTube • Audiobook & Podcast", "သုတ၊ ရသ၊ ဟာသနှင့် ဘာသာပြန် ရှားပါးစာအုပ် စ/ဆုံး။", "https://www.youtube.com/@podcastbypyaesone"),
        ExternalMediaSource("Yarza Min Gaung — ရာဇမင်းခေါင်", "YouTube • Playlist", "ဂမ္ဘီရ၊ လျှို့ဝှက်ဆန်းကြယ်နှင့် ဝတ္ထုရှည် စ/ဆုံး Playlist။", "https://www.youtube.com/playlist?list=PLZ8LAZbIQFWc6CBV1oF023wtqkP5k5LA4"),
        ExternalMediaSource("MYANMAR AUDIO BOOK — Alfred Joseph", "YouTube • Audiobook", "မြန်မာဝတ္ထု အသံစာအုပ်များ။", "https://www.youtube.com/@alfredjoseph9389"),
        ExternalMediaSource("MM AudioBook Channel 12", "YouTube • Audiobook", "မြန်မာအသံထွက်စာအုပ် စုစည်းမှု။", "https://www.youtube.com/@MM-AudioBookChannel12"),

        // User-prioritized Myanmar podcast channels and playlists
        ExternalMediaSource("Burma Podcast Network", "YouTube • Podcast", "လူမှုရေး၊ ဗဟုသုတနှင့် စကားဝိုင်းပေါင်းစုံ။", "https://www.youtube.com/@burmapodcastnetwork"),
        ExternalMediaSource("Olive Myanmar Podcast", "YouTube • Podcast", "စိတ်ခွန်အားနှင့် နေထိုင်မှုဘဝဆိုင်ရာ။", "https://www.youtube.com/channel/UC6RsEP_Cat1e2woXhR_yWKw"),
        ExternalMediaSource("Insight Myanmar Podcast", "YouTube • Playlist", "မြန်မာ့အရေး၊ ယဉ်ကျေးမှုနှင့် ဓမ္မအမြင် အင်တာဗျူးများ။", "https://www.youtube.com/playlist?list=PLuOS_2GTdPAH3wdEcBlb1QEd-nnz-z9qn"),
        ExternalMediaSource("Podcasts By TK — Burmese Podcasts", "YouTube • Playlist", "ကိုယ်ရည်ကိုယ်သွေး မြှင့်တင်ရေးနှင့် အတွေးအမြင်။", "https://www.youtube.com/playlist?list=PLUGK0AIKrLN7-FjYi6b7Qrt1gI5fY2IF6"),
        ExternalMediaSource("Mizzima Daily News Podcast", "YouTube • Playlist", "နေ့စဉ် သတင်းနှင့် ရေဒီယိုအစီအစဉ်။", "https://www.youtube.com/playlist?list=PL1FfogmNIjcQ1NRSMN_FW7WSKz-ssPTpM"),
        ExternalMediaSource("Build Myanmar — Media", "YouTube • Podcast", "လူငယ်၊ စီးပွားရေးနှင့် နည်းပညာ ဆွေးနွေးခန်းများ။", "https://www.youtube.com/@BuildMyanmarMedia"),


        // Book summaries and self-improvement
        ExternalMediaSource("Myanmar Book Summaries", "YouTube • Book Summary", "မြန်မာဘာသာ စာအုပ်အနှစ်ချုပ်နှင့် တက်ကျမ်းများ။", "https://www.youtube.com/channel/UC1cifX_HTWaBQcbDIUdYeig"),
        ExternalMediaSource("Myanmar Book Summary", "YouTube • Book Summary", "စာအုပ်အနှစ်ချုပ်နှင့် ကိုယ်ရည်ကိုယ်သွေး တိုးတက်ရေး။", "https://www.youtube.com/@MyanmarBookSummary"),
        ExternalMediaSource("Burma Podcast", "YouTube • Podcast", "မြန်မာ Podcast နှင့် စကားဝိုင်းများ။", "https://www.youtube.com/@BurmaPodcast"),
        ExternalMediaSource("Myanmar Ghost Ent | Audiobook", "YouTube • Horror", "သရဲ၊ ဂမ္ဘီရနှင့် သည်းထိတ်ရင်ဖို အသံဇာတ်လမ်းများ။", "https://www.youtube.com/channel/UC5D4Ti7GBs_sOHIsDwW7QMQ"),
        ExternalMediaSource("Horror Story Myanmar", "YouTube • Horror", "မြန်မာ Horror Story နှင့် ဂမ္ဘီရဇာတ်လမ်းများ။", "https://www.youtube.com/channel/UCZva9H7eQYyTNq4yD0S3nIw"),
        ExternalMediaSource("History of Myanmar", "YouTube • History", "မြန်မာ့သမိုင်းနှင့် ရာဇဝင်အကြောင်းအရာများ။", "https://www.youtube.com/channel/UCHIITNJSxi1S0WJmClRG3Hw"),
        ExternalMediaSource("Myanmar history", "YouTube • History", "မြန်မာ့သမိုင်း၊ ယဉ်ကျေးမှုနှင့် အမွေအနှစ်များ။", "https://www.youtube.com/channel/UCkcaRAxq7KNQaD2ilBPBUlw"),
        ExternalMediaSource("History Myanmar", "YouTube • History", "မြန်မာ့သမိုင်းဆိုင်ရာ တင်ဆက်မှုများ။", "https://www.youtube.com/channel/UC4Jw5K6dsHqQ1EcsQxKYa1w"),
        ExternalMediaSource("Myanmar Dhamma", "YouTube • Dhamma", "မြန်မာတရားတော်နှင့် ဓမ္မပညာများ။", "https://www.youtube.com/@myanmardhammatalk"),
        ExternalMediaSource("Myanmar Dhamma Talk", "YouTube • Dhamma", "တရားတော်များနှင့် ဓမ္မဆွေးနွေးချက်များ။", "https://www.youtube.com/channel/UCCnYQ9R7QU928Asn1zDay0Q"),
        ExternalMediaSource("Dhamma Talk Myanmar", "YouTube • Dhamma", "မြန်မာဘာသာ တရားတော်အသံများ။", "https://www.youtube.com/channel/UCBrsFu_hyvoI5nV9DNdnfXw"),
        ExternalMediaSource("All For One Dhamma Channel", "YouTube • Dhamma Playlist", "ဓမ္မအသံစာအုပ် Playlist များ။", "https://www.youtube.com/playlist?list=PL8dw7BsuspSBJmIO3lROj3CIOK0y_YLG8"),

        // Existing podcast / audiobook sources retained after the prioritized YouTube list
        ExternalMediaSource("K Sharing Audiobook", "Podcast • 294 episodes", "မြန်မာအသံစာအုပ်များ။ Spotify/Apple Podcasts မှ နားဆင်ရန်။", "https://open.spotify.com/show/7KiySJJXiT8kdqDL2pl9RQ"),
        ExternalMediaSource("K Sharing Audiobook — Telegram", "Telegram Channel", "Audiobook channel နှင့် တင်ထားသော အကြောင်းအရာများ။", "https://t.me/ksharingaudiobookofficial"),
        ExternalMediaSource("စာဖတ်ပြမယ် — Win Ei", "Audiobook Podcast", "Win Ei ဖတ်ပြသော မြန်မာအသံစာအုပ်များ။", "https://podcasts.apple.com/mm/podcast/%E1%80%85-%E1%80%96%E1%80%90-%E1%80%95-%E1%80%99%E1%80%9A-myanmar-audiobook/id1574862502"),
        ExternalMediaSource("စာဖတ်ပြမယ် — YouTube", "YouTube Channel", "Win Ei ၏ Audiobook channel။", "https://youtube.com/channel/UCpKwVXFL1Ixu2gl9Icvt8A"),
        ExternalMediaSource("LinYoungChe — Myanmar Audiobooks", "YouTube Channel", "မြန်မာဝတ္ထု၊ ပုံပြင်နှင့် ဂန္ထဝင်စာပေ အသံစာအုပ်များ။", "https://www.youtube.com/@LinYoungChe")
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


        // User-provided Myanmar music channels and playlists
        ExternalMediaSource("Legacy Music Official", "Myanmar Music • Official Channel", "မြန်မာသံစဉ်၊ စတီရီယိုနှင့် တရားဝင်သီချင်းများ။", "https://www.youtube.com/c/LegacyMusicofficialchannel"),
        ExternalMediaSource("Myanmar Music Official", "Myanmar Music • YouTube", "မြန်မာသီချင်းနှင့် Music Video များ။", "https://www.youtube.com/@MyanmarMusicOfficial"),
        ExternalMediaSource("Myanmar Music Channel", "Myanmar Music • YouTube", "မြန်မာသီချင်းများ။", "https://www.youtube.com/channel/UCKpjCmKyCFKCFhJrphur2tw"),
        ExternalMediaSource("Myanmar Music Channel (Retro & Hits)", "Myanmar Music • Retro", "တေးဟောင်း၊ Retro နှင့် Hit သီချင်းများ။", "https://www.youtube.com/channel/UCE7IfeLymNTCeZaD45CeW9Q"),
        ExternalMediaSource("Myanmar Top Songs — Legacy Music", "Myanmar Music • Playlist", "Legacy Music ၏ မြန်မာ Top Songs Playlist။", "https://www.youtube.com/playlist?list=PL_H6XQyIBBCedhAgmPrOjXDxnMbcAFWyE"),
        ExternalMediaSource("Myanmar TOP 100 Songs Burmese Music", "Myanmar Music • Playlist", "မြန်မာသီချင်း Top 100 Playlist။", "https://www.youtube.com/playlist?list=PLMmVJHHEJ4298EDaXXqLNjDrahWtmbrQV"),
        ExternalMediaSource("Myanmar Songs မြန်မာ သီချင်းများ", "Myanmar Music • Playlist", "မြန်မာသီချင်းစုံ Playlist။", "https://www.youtube.com/playlist?list=PLoL8MLxBfNUHpvtNYwBzw-JzEi-UERczq"),

        // User-provided Myanmar movie recap channels and playlists
        ExternalMediaSource("TV Myanmar Recap Channel", "Movie Recap • YouTube", "နိုင်ငံတကာရုပ်ရှင်ဇာတ်လမ်းများကို မြန်မာဘာသာဖြင့် အကျဉ်းချုပ်တင်ဆက်မှု။", "https://www.youtube.com/@TVMyanmarRecap"),
        ExternalMediaSource("Recap Myanmar", "Movie Recap • YouTube", "ရုပ်ရှင်ဇာတ်လမ်းအကျဉ်းချုပ်များ။", "https://www.youtube.com/@RecapMyanmar-1"),
        ExternalMediaSource("Movies Recap Myanmar", "Movie Recap • Playlist", "မြန်မာဘာသာ ရုပ်ရှင် Recap Playlist။", "https://www.youtube.com/playlist?list=PLsZiSmLJihOUY5UJQ5WWcAM1ozVa3urHY"),
        ExternalMediaSource("Movie Recap Myanmar — Nightwatch", "Movie Recap • Playlist", "Nightwatch Movie Recap Playlist။", "https://www.youtube.com/playlist?list=PLVhLxfiEpAUHjH8LhhUPfuRj80m4dSYml"),

        // User-provided Myanmar technology, business, food and health channels
        ExternalMediaSource("MyTech Myanmar", "Tech • YouTube", "ဖုန်း၊ နည်းပညာနှင့် ကားသတင်းများ။", "https://www.youtube.com/@MyTechMyanmar"),
        ExternalMediaSource("TTECH MYANMAR", "Tech • YouTube", "နည်းပညာနှင့် စမတ်ဖုန်း အသုံးပြုနည်းများ။", "https://www.youtube.com/@ttechmyanmarofficial"),
        ExternalMediaSource("Pro Tech Myanmar", "Tech • YouTube", "နည်းပညာနှင့် ဆော့ဖ်ဝဲလ်လမ်းညွှန်များ။", "https://www.youtube.com/channel/UCxKKznppjVttKu9TfNYTRlw"),
        ExternalMediaSource("MTC — Myanmar Technical Channel", "Tech • YouTube", "နည်းပညာနှင့် Technical သင်ခန်းစာများ။", "https://www.youtube.com/@MyanmarTechnicalChannel"),
        ExternalMediaSource("Myanmar Tech Academy", "Tech • IT Learning", "Cloud နှင့် IT သင်ခန်းစာများ။", "https://www.youtube.com/@myanmartechacademy"),
        ExternalMediaSource("MyFood Myanmar", "Lifestyle • Food", "အစားအသောက်နှင့် ချက်ပြုတ်နည်းများ။", "https://www.youtube.com/@MyFoodMyanmar"),
        ExternalMediaSource("MyHealth Myanmar", "Lifestyle • Health Education", "ကျန်းမာရေးဆိုင်ရာ ပညာပေးဗဟုသုတများ။", "https://www.youtube.com/@MyHealthMyanmar"),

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
