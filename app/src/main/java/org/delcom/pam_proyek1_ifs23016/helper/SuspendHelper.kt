package org.delcom.pam_proyek1_ifs23016.helper

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.delcom.pam_proyek1_ifs23016.network.data.ResponseMessage
import retrofit2.HttpException

object SuspendHelper {
    enum class SnackBarType(val title: String) {
        ERROR(title = "error"),
        SUCCESS(title = "success"),
        INFO(title = "info"),
        WARNING(title = "warning")
    }

    suspend fun showSnackBar(snackbarHost: SnackbarHostState, type: SnackBarType,  message: String){
        coroutineScope {
            launch {
                snackbarHost.showSnackbar(
                    message = "${type.title}|$message",
                    actionLabel = "Close",
                    duration = SnackbarDuration.Indefinite
                )
            }

            launch {
                delay(5_000)
                snackbarHost.currentSnackbarData?.dismiss()
            }
        }
    }

    suspend fun <T> safeApiCall(apiCall: suspend () -> ResponseMessage<T?>): ResponseMessage<T?> {
        return try {
            apiCall()
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            try {
                // Gunakan TypeToken agar Gson mengenali struktur generic ResponseMessage
                val type = object : TypeToken<ResponseMessage<Any?>>() {}.type
                val jsonError: ResponseMessage<Any?>? = Gson().fromJson(errorBody, type)
                ResponseMessage(
                    status = jsonError?.status ?: "error",
                    message = jsonError?.message ?: "Server error"
                )
            } catch (ex: Exception) {
                ResponseMessage(status = "error", message = "Terjadi kesalahan pada server")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ResponseMessage(
                status = "error",
                message = "Gagal terhubung ke server: ${e.localizedMessage}"
            )
        }
    }
}
