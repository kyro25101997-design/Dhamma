package com.dhamma.player.data

enum class DhammaCategory(val label: String) {
    ALL("အားလုံး"),
    SILA("သီလနှင့် ကိုယ်ကျင့်တရား"),
    SAMADHI("သမာဓိနှင့် ဝိပဿနာ"),
    METTA("မေတ္တာတရား"),
    KARMA("ကံနှင့် ကံ၏အကျိုး"),
    MAGGA("မဂ်ဖိုလ်နှင့် နိဗ္ဗာန်"),
    DAILY("နေ့စဉ်ဘဝတရား"),
    ABHIDHAMMA("ပဋိစ္စသမုပ္ပါဒ်နှင့် အဘိဓမ္မာ"),
    OTHER("အထွေထွေတရားတော်")
}

private val categoryKeywords = linkedMapOf(
    DhammaCategory.SILA to listOf("သီလ", "ငါးပါး", "ရှစ်ပါး", "ကိုယ်ကျင့်", "ဒုစရိုက်"),
    DhammaCategory.SAMADHI to listOf("သမာဓိ", "ဝိပဿနာ", "သတိပဋ္ဌာန်", "ဘာဝနာ", "အာနာပါန", "စျာန်", "ဈာန်"),
    DhammaCategory.METTA to listOf("မေတ္တာ", "ကရုဏာ", "မုဒိတာ", "ဥပေက္ခာ", "ဗြဟ္မစိုရ်"),
    DhammaCategory.KARMA to listOf("ကံ", "အကျိုးပေး", "ကုသိုလ်", "အကုသိုလ်", "ဝိပါက်"),
    DhammaCategory.MAGGA to listOf("မဂ်", "ဖိုလ်", "နိဗ္ဗာန်", "သောတာပန်", "သကဒါဂါမ်", "အနာဂါမ်", "ရဟန္တာ"),
    DhammaCategory.DAILY to listOf("နေ့စဉ်", "လူမှု", "မိသားစု", "စိတ်ချမ်းသာ", "ဒေါသ", "လောဘ", "ဘဝ", "သည်းခံ"),
    DhammaCategory.ABHIDHAMMA to listOf("ပဋိစ္စသမုပ္ပါဒ်", "အဘိဓမ္မာ", "ခန္ဓာ", "အာယတန", "ပရမတ်", "နာမ်ရုပ်")
)

fun classifyDhammaTitle(title: String): DhammaCategory {
    val text = title.lowercase()
    val best = categoryKeywords.mapValues { (_, words) ->
        words.count { text.contains(it) }
    }.maxByOrNull { it.value }
    return if (best == null || best.value == 0) DhammaCategory.OTHER else best.key
}
