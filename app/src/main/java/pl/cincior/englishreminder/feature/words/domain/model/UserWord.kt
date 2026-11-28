package pl.cincior.englishreminder.feature.words.domain.model

data class UserWord(
    val id: String,
    val word: String,
    val translation: String,
    val insertDateTime: String,
    val category: UserCategory = UserCategory(id = "", name = "NOT_LEARNED"),
    val memorizeChance: Float,
    val correctAnswersCount: Int = 0,
    val incorrectAnswersCount: Int = 0,
    val averageTimeToAnswer: Double = 0.0,
    val scheduledNotificationsCount: Int = 0
)
