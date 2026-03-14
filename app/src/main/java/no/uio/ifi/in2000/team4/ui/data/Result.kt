package no.uio.ifi.in2000.team4.ui.data

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

// https://github.com/android/nowinandroid/blob/main/core/common/src/main/kotlin/com/google/samples/apps/nowinandroid/core/common/result/Result.kt
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Throwable) : Result<Nothing>
    data object Loading : Result<Nothing>
}

suspend fun <T> withRetry(function: suspend () -> T): Result<T> {
    var exception: Exception? = null

    repeat(3) {
        try {
            return Result.Success(function())
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            exception = e
        }

        delay(500L)
    }

    return Result.Error(exception!!)
}