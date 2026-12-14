package ru.bagsurb.schedule

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import java.net.UnknownHostException
import java.net.SocketTimeoutException
import java.net.ConnectException
import javax.net.ssl.SSLException

/** Friendly status for UI, exact exception for diagnostics. Never overwrite saved lessons. */
internal object SyncStatus {
    private fun chain(error: Throwable): List<Throwable> {
        val result = mutableListOf<Throwable>()
        var current: Throwable? = error
        while(current != null && result.size < 12 && current !in result) {
            result.add(current)
            current = current.cause
        }
        return result
    }
    private fun online(context: Context): Boolean? = runCatching {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return@runCatching false
        manager.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }.getOrNull()
    fun message(context: Context, error: Throwable): String {
        val causes = chain(error)
        val details = causes.joinToString(" ") { it.message.orEmpty() }
        return when {
            details.contains("Не удалось сохранить расписание") -> "Не удалось сохранить расписание"
            online(context) == false -> "Нет интернета"
            causes.any { it is UnknownHostException } || details.contains("UnknownHostException") || details.contains("Unable to resolve host",true) ->
                "Сайт БАГСУ недоступен"
            causes.any { it is SSLException } || details.contains("SSLHandshakeException") || details.contains("certificate",true) ->
                "Ошибка защищённого соединения"
            causes.any { it is SocketTimeoutException } || details.contains("SocketTimeoutException") ->
                "Сайт БАГСУ не отвечает"
            causes.any { it is ConnectException } || details.contains("ConnectException") ->
                "Не удалось подключиться к БАГСУ"
            details.contains("Таблица ОГБ-21-3") || details.contains("Строк пар:") || details.contains("Not a PDF") ->
                "Не удалось распознать расписание"
            details.contains("Не удалось найти ссылки") -> "Расписание не найдено"
            else -> "Не удалось обновить расписание"
        }
    }
    fun record(context: Context, error: Throwable) {
        Log.w("BagsuSync", "Schedule refresh failed", error)
        val prefs = Data.prefs(context)
        prefs.edit().putString("status", "Ошибка: " + message(context,error))
            .putString("syncDiagnostic", Log.getStackTraceString(error).take(12000)).apply()
    }
    fun display(context: Context): String {
        val status = Data.prefs(context).getString("status", "Нет загруженного расписания").orEmpty()
        if (!status.startsWith("Ошибка обновления:")) return status
        return "Ошибка: " + message(context,java.io.IOException(status))
    }
}
