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

    val isLearned: Boolean
        get() = name.trim().uppercase().replace(' ', '_').replace('-', '_') == "LEARNED" || displayName == "Nauczone"

    val groupName: String
        get() = if (isDefault) {
            when (name.trim().uppercase().replace(' ', '_').replace('-', '_')) {
                "LEARN_NOW", "LEARN_LATER", "LEARNED", "NOT_LEARNED" -> "Status"
                else -> "Tematyka"
            }
        } else {
            "Twoje kategorie"
        }
}
