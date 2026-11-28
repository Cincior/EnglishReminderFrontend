package pl.cincior.englishreminder.feature.words.domain.model

data class UserCategory(
    val id: String,
    val name: String,
    val isDefault: Boolean = false
) {
    val displayName: String
        get() = when (name.trim().uppercase().replace(' ', '_').replace('-', '_')) {
            "LEARN_NOW" -> "Ucz się teraz"
            "LEARN_LATER" -> "Ucz się później"
            "LEARNED" -> "Nauczone"
            "NOT_LEARNED" -> "Nienauczone"
            "NATURE" -> "Przyroda"
            "TRAVEL" -> "Podróże"
            "WORK" -> "Praca"
            "TECHNICAL" -> "Techniczne"
            "FAVORITES" -> "Ulubione"
            "FOOD" -> "Jedzenie"
            "PEOPLE" -> "Ludzie"
            "CULTURE" -> "Kultura"
            "HOME" -> "Dom"
            else -> name
        }
}
