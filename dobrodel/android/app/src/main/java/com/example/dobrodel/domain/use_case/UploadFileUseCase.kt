package com.example.dobrodel.domain.use_case

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.dobrodel.data.network.FileUploadService
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject

// Класс для загрузки файлов
class UploadFileUseCase @Inject constructor(
    private val fileUploadService: FileUploadService, // Сервис для загрузки файлов
    @ApplicationContext private val context: Context // Контекст приложения
) {
    // Метод для выполнения загрузки файла по Uri
    suspend fun execute(uri: Uri): String {
        val file = getFileFromUri(uri) ?: throw IOException("Не удалось получить файл") // Получение файла из Uri
        return try {
            fileUploadService.uploadFile(file) // Загрузка файла
        } finally {
            file.delete() // Удаление временного файла после загрузки
        }
    }

    // Метод для получения файла из Uri
    private fun getFileFromUri(uri: Uri): File? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null // Открытие входного потока
        val fileName = getFileNameFromUri(context, uri) ?: "uploaded_file" // Получение имени файла
        val fileExtension = getFileExtensionFromUri(uri) ?: "" // Получение расширения файла

        // Создание временного файла и копирование данных
        return File.createTempFile(fileName, ".$fileExtension", context.cacheDir).apply {
            inputStream.use { input ->
                FileOutputStream(this).use { output ->
                    input.copyTo(output) // Копирование данных из входного потока в файл
                }
            }
        }
    }

    // Метод для получения расширения файла из Uri
    private fun getFileExtensionFromUri(uri: Uri): String? {
        val fileName = getFileNameFromUri(context, uri) ?: return null // Получение имени файла
        return fileName.substringAfterLast('.', "") // Извлечение расширения
    }

    // Метод для получения имени файла из Uri
    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val displayNameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME) // Индекс имени файла
                if (displayNameIndex != -1) {
                    cursor.getString(displayNameIndex) // Получение имени файла
                } else {
                    null
                }
            } else {
                null
            }
        }
    }
}