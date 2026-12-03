package com.example.app19_jc_adm_emp_etl_ml_bi.model.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

// Achica la foto antes de subirla: de ~4 MB (cámara) a ~200 KB.
// Menos datos móviles, subida rápida y la API acepta máximo 5 MB.
class ImagenCompresor(private val context: Context) {

    fun comprimir(uri: Uri, ladoMaximo: Int = 1080, calidad: Int = 80): ByteArray {
        val resolver = context.contentResolver

        // 1) Leer solo el tamaño (sin cargar la foto completa en memoria)
        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }

        // 2) Cargarla ya reducida (inSampleSize divide el tamaño entre 2, 4, 8...)
        var muestra = 1
        while (max(medidas.outWidth, medidas.outHeight) / (muestra * 2) >= ladoMaximo) muestra *= 2
        val original = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = muestra })
        } ?: error("No se pudo leer la imagen")

        // 3) La cámara guarda la foto "acostada" y anota el giro en el EXIF: lo aplicamos
        val grados = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        // 4) Escalar al lado máximo, girar y comprimir a JPEG
        val escala = min(1f, ladoMaximo.toFloat() / max(original.width, original.height))
        val matriz = Matrix().apply { postScale(escala, escala); postRotate(grados) }
        val final = Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true)

        return ByteArrayOutputStream().use { salida ->
            final.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
            salida.toByteArray()
        }
    }
}

