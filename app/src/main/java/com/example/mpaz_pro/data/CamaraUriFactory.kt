package com.example.mpaz_pro.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max

object CamaraUriFactory {
    fun crearUri(context: Context): Uri {
        val cameraDir = File(context.cacheDir, "camera")
        if (!cameraDir.exists() && !cameraDir.mkdirs()) {
            throw IllegalStateException(
                "No se pudo crear el directorio de la cámara"
            )
        }
        val photoFile = File.createTempFile(
            "perfil_",
            ".jpg",
            cameraDir
        )
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    fun comprimirImagenDesdeUri(context: Context, uri: Uri, maxLadoPx: Int = 512): ByteArray? {
        return try {
            val original = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val ladoMayor = max(original.width, original.height)
            val escalado = if (ladoMayor > maxLadoPx) {
                val factor = maxLadoPx.toFloat() / ladoMayor.toFloat()
                val nuevoAncho = (original.width * factor).toInt().coerceAtLeast(1)
                val nuevoAlto = (original.height * factor).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(original, nuevoAncho, nuevoAlto, true)
            } else {
                original
            }

            ByteArrayOutputStream().use { salida ->
                escalado.compress(Bitmap.CompressFormat.JPEG, 82, salida)
                salida.toByteArray()
            }
        } catch (_: Exception) {
            null
        }
    }
}
