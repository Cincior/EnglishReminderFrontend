package pl.cincior.englishreminder.core.domain.model.error

sealed interface WordError: RootError {
    enum class Data : WordError {
        NO_WORDS_FOUND,
        WORD_NOT_FOUND,
        DUPLICATED_WORD,
        FAILED_TO_ADD_WORD,
        INVALID_IDENTIFIER,
        INVALID_WORD_DATA,
        CANNOT_CALCULATE_PREDICTION,
        PREDICTION_SERVICE_ERROR,
        CATEGORY_NOT_FOUND,
        INVALID_CATEGORY,
        DUPLICATE_CATEGORY,
        WRONG_TIME_FORMAT,
        WRONG_TIME,
        FAILED_TO_SCHEDULE_NOTIFICATION,
        UNKNOWN_ERROR,
        LOCAL_STORAGE_ERROR
    }

    enum class Network : WordError {
        NETWORK_ERROR,
        NO_CONNECTION,
        SERVER_ERROR,
        UNKNOWN
    }

    data class GraphQLMessage(val message: String) : WordError
}