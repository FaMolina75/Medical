package com.example.medical.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object ImageUtils {

    /**
     * Comprime una imagen desde una URI a un máximo de 500KB
     * Retorna la nueva URI del archivo comprimido
     */
    fun compressImage(context: Context, imageUri: Uri): Uri? {
        return try {
            val inputStream = context.contentResolver.openInputStream(imageUri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            
            var quality = 100
            val byteArrayOutputStream = ByteArrayOutputStream()
            originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream)
            
            // Reducir calidad hasta que pese menos de 500KB (512000 bytes)
            while (byteArrayOutputStream.toByteArray().size > 512000 && quality > 10) {
                byteArrayOutputStream.reset()
                quality -= 10
                originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream)
            }

            val compressedFile = File(context.cacheDir, "compressed_image_${System.currentTimeMillis()}.jpg")
            val fileOutputStream = FileOutputStream(compressedFile)
            fileOutputStream.write(byteArrayOutputStream.toByteArray())
            fileOutputStream.flush()
            fileOutputStream.close()

            Uri.fromFile(compressedFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
