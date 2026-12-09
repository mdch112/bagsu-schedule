package ru.bagsurb.schedule

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import java.net.UnknownHostException
import java.net.SocketTimeoutException
import java.net.ConnectException
import javax.net.ssl.SSLException

internal object UpdateStatus {
    fun message(context: Context, error: Throwable, downloading:Boolean): String {
        Log.w("BagsuUpdate", "APK update failed", error)
        val causes = generateSequence(error) { it.cause?.takeUnless { cause -> cause === it } }.take(12).toList()
        val text = causes.joinToString(" ") { it.message.orEmpty() }
        val online = runCatching {
            val manager=context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network=manager.activeNetwork ?: return@runCatching false
            manager.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)==true
        }.getOrNull()
        return when {
            text.contains("Signature mismatch",true) || text.contains("Missing signature",true) ->
                "Подпись обновления не совпадает. Установка поверх текущей версии невозможна."
            text.contains("Wrong APK",true) -> "Файл обновления не подходит для этой версии приложения."
            online==false -> "Нет интернета. Проверьте подключение."
            causes.any { it is UnknownHostException || it is ConnectException } || text.contains("Unable to resolve host",true) ->
                "Не удалось подключиться к GitHub. Попробуйте позже."
            causes.any { it is SocketTimeoutException } -> "GitHub не отвечает. Попробуйте ещё раз."
            causes.any { it is SSLException } -> "Не удалось установить защищённое соединение с GitHub."
            text.contains("No published APK",true) -> "Новая сборка пока недоступна."
            text.contains("HTTP 403") || text.contains("HTTP 429") -> "GitHub временно ограничил запросы. Попробуйте позже."
            text.contains("HTTP 404") -> "Сборка не найдена на GitHub."
            text.contains("Cannot save") || text.contains("Cannot create") || text.contains("Cannot write") || text.contains("No space left") ->
                "Не удалось сохранить файл. Проверьте свободное место."
            else -> if(downloading) "Не удалось скачать обновление. Попробуйте ещё раз." else "Не удалось проверить обновления. Попробуйте позже."
        }
    }
}
