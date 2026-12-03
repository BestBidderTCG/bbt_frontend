package com.gps_g6.bestbiddertcg.feature.card.data.local

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.provider.OpenableColumns
import androidx.exifinterface.media.ExifInterface
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardImageUpload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class CardImageReader(
    private val contentResolver: ContentResolver
) {
    suspend fun read(uri: Uri): CardImageUpload = withContext(Dispatchers.IO) {
        val mimeType = contentResolver.getType(uri)
            ?: throw IllegalArgumentException(
                "No se ha podido identificar el formato de la imagen."
            )

        require(mimeType.startsWith("image/")) {
            "El archivo seleccionado no es una imagen."
        }

        val originalName = contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        } ?: "carta.jpg"

        // 1) Leer solo las dimensiones (sin cargar la imagen en memoria).
        //    Con inJustDecodeBounds, decodeStream devuelve null a propósito.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException(
                "No se ha podido leer la imagen seleccionada."
            )
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }

        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "La imagen seleccionada no es válida."
        }

        // 2) Decodificar ya reducida para evitar OutOfMemory con fotos grandes
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight)
        }
        val decodeStream = contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException(
                "No se ha podido leer la imagen seleccionada."
            )
        var bitmap = decodeStream.use {
            BitmapFactory.decodeStream(it, null, decodeOptions)
        } ?: throw IllegalArgumentException(
            "No se ha podido decodificar la imagen seleccionada."
        )

        // 3) Rotación EXIF (las fotos de cámara suelen venir "giradas")
        val rotation = try {
            contentResolver.openInputStream(uri)?.use {
                when (
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (e: Exception) {
            0f // si no se puede leer el EXIF, seguimos sin rotar
        }

        // 4) Ajuste fino del lado mayor + rotación
        val scale = MAX_SIDE.toFloat() / maxOf(bitmap.width, bitmap.height)
        if (scale < 1f || rotation != 0f) {
            val matrix = Matrix().apply {
                if (scale < 1f) postScale(scale, scale)
                if (rotation != 0f) postRotate(rotation)
            }
            val transformed = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )
            if (transformed !== bitmap) bitmap.recycle()
            bitmap = transformed
        }

        // 5) Comprimir a JPEG
        val bytes = ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            out.toByteArray()
        }
        bitmap.recycle()

        require(bytes.isNotEmpty()) {
            "La imagen seleccionada está vacía."
        }

        CardImageUpload(
            bytes = bytes,
            fileName = originalName.substringBeforeLast('.', originalName) + ".jpg",
            mimeType = "image/jpeg"
        )
    }

    private fun calculateInSampleSize(width: Int, height: Int): Int {
        var sample = 1
        while (maxOf(width, height) / (sample * 2) >= MAX_SIDE) sample *= 2
        return sample
    }

    private companion object {
        const val MAX_SIDE = 2560
        const val JPEG_QUALITY = 90
    }
}