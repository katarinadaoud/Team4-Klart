package no.uio.ifi.in2000.team4.ui.data

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlin.math.pow

// https://github.com/android/nowinandroid/blob/main/core/common/src/main/kotlin/com/google/samples/apps/nowinandroid/core/common/result/Result.kt
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Throwable) : Result<Nothing>
    data object Loading : Result<Nothing>
}

// https://github.com/TanStack/query/blob/main/packages/query-core/src/retryer.ts#L48
fun retryDelay(failureCount: Int): Long {
    return (1000.0 * 2.0.pow(failureCount.toDouble())).coerceAtMost(30000.0).toLong()
}

suspend fun <T> withRetry(retry: Int = 3, function: suspend () -> T): Result<T> {
    var exception: Exception? = null

    repeat(retry) { failureCount ->
        try {
            return Result.Success(function())
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            exception = e
        }

        if (failureCount < (retry - 1)) delay(retryDelay(failureCount))
    }

    return Result.Error(exception!!)
}