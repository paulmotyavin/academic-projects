package com.example.dobrodel.data.network

import com.example.dobrodel.data.di.NetworkConfig
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.Response
import java.io.File
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class FileUploadService @Inject constructor(
    private val okHttpClient: OkHttpClient // Клиент для выполнения HTTP-запросов
) {
    // Функция для загрузки файла
    suspend fun uploadFile(file: File): String {
        return suspendCoroutine { continuation ->
            // Создание тела запроса с файлом
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM) // Установка типа формы
                .addFormDataPart(
                    "file", // Имя поля
                    file.name, // Имя файла
                    file.asRequestBody("application/octet-stream".toMediaTypeOrNull()) // Тип содержимого
                )
                .build()

            // Создание HTTP-запроса
            val request = Request.Builder()
                .url(NetworkConfig.uploadUrl) // URL для загрузки
                .post(requestBody) // Метод POST
                .build()

            // Выполнение асинхронного вызова
            okHttpClient.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    continuation.resumeWithException(e) // Возвращаем ошибку при сбое
                }

                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) {
                        continuation.resume(response.body.string()) // Возвращаем ответ при успешной загрузке
                    } else {
                        continuation.resumeWithException(IOException("Upload failed")) // Исключение при неуспешной загрузке
                    }
                }
            })
        }
    }
}
