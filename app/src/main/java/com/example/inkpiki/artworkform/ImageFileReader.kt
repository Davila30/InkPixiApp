package com.example.inkpiki.artworkform

import com.example.inkpiki.R
import com.example.inkpiki.core.localization.LocalizedException
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.example.inkpiki.artDetails.data.ImageUpload
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

// Lee la imagen elegida (de la galería o de la cámara) y la deja lista para subirla.
// El backend solo admite JPEG, PNG y WebP de hasta 5 MB:
//  - si la imagen ya cumple, se sube tal cual;
//  - si es de otro formato (por ejemplo HEIC) o pesa más de 5 MB, se reduce y se guarda como JPEG;
//  - si ni así cabe en 5 MB, o no es una imagen, se avisa con un mensaje claro.
@Singleton
class ImageFileReader @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // Se ejecuta en Dispatchers.IO para no bloquear el hilo principal
    suspend fun prepare(uri: Uri): Result<ImageUpload> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val original = resolver.openInputStream(uri)?.use { it.readBytes() }
            if (original == null || original.isEmpty()) {
                return@withContext Result.failure(LocalizedException(R.string.error_image_read))
            }

            val mimeType = resolver.getType(uri)
            if (mimeType != null && mimeType in ALLOWED_TYPES && original.size <= MAX_BYTES) {
                return@withContext Result.success(
                    ImageUpload(original, mimeType, "obra." + extensionFor(mimeType))
                )
            }

            // Formato no admitido o demasiado grande: se recodifica como JPEG
            val jpeg = recompressAsJpeg(original)
                ?: return@withContext Result.failure(LocalizedException(R.string.error_image_invalid))
            if (jpeg.size > MAX_BYTES) {
                return@withContext Result.failure(LocalizedException(R.string.error_image_size))
            }
            Result.success(ImageUpload(jpeg, "image/jpeg", "obra.jpg"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(LocalizedException(R.string.error_image_read))
        } catch (e: OutOfMemoryError) {
            Result.failure(LocalizedException(R.string.error_image_memory))
        }
    }

    private fun extensionFor(mimeType: String): String {
        return when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
    }

    // Decodifica la imagen reduciéndola, la gira según su EXIF y la guarda como JPEG
    private fun recompressAsJpeg(data: ByteArray): ByteArray? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        // inSampleSize reduce la imagen al decodificarla (potencias de 2) para no gastar memoria
        var sampleSize = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_SIDE_PX * 2) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        var bitmap = BitmapFactory.decodeByteArray(data, 0, data.size, options) ?: return null

        // Ajuste fino hasta que el lado más largo mida como mucho MAX_SIDE_PX
        val longest = maxOf(bitmap.width, bitmap.height)
        if (longest > MAX_SIDE_PX) {
            val ratio = MAX_SIDE_PX.toFloat() / longest
            bitmap = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * ratio).roundToInt(),
                (bitmap.height * ratio).roundToInt(),
                true
            )
        }
        bitmap = rotateByExif(data, bitmap)

        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        return output.toByteArray()
    }

    // Las fotos de la cámara guardan en el EXIF hacia dónde está girada: al recodificar hay que aplicarlo
    private fun rotateByExif(data: ByteArray, bitmap: Bitmap): Bitmap {
        val orientation = try {
            ExifInterface(ByteArrayInputStream(data))
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private companion object {
        val ALLOWED_TYPES = setOf("image/jpeg", "image/png", "image/webp")
        const val MAX_BYTES = 5 * 1024 * 1024
        const val MAX_SIDE_PX = 2560
        const val JPEG_QUALITY = 85
    }
}
