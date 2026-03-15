package no.uio.ifi.in2000.team4.data.query

// https://github.com/android/nowinandroid/blob/main/core/common/src/main/kotlin/com/google/samples/apps/nowinandroid/core/common/result/Result.kt
sealed interface QueryState<out T> {
    data class Success<T>(val data: T) : QueryState<T>
    data class Error(val exception: Throwable) : QueryState<Nothing>
    data object Loading : QueryState<Nothing>
}