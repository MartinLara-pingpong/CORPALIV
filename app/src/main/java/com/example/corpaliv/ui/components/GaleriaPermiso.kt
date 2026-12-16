package com.example.corpaliv.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Recurso nativo 2: Galería / Almacenamiento multimedia del dispositivo.
 * Verifica permisos de lectura de imágenes según versión de Android, abre el selector
 * del sistema y decodifica la imagen seleccionada de forma segura.
 */
@Composable
fun rememberAbrirGaleria(
    onImagen: (Bitmap?) -> Unit,
    onPermisoDenegado: () -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current

    val galeriaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) {
            onImagen(null)
            return@rememberLauncherForActivityResult
        }
        val bitmap = decodificarBitmapSeguro(context, uri)
        if (bitmap != null) {
            onImagen(bitmap)
        } else {
            onError("No se pudo procesar la imagen seleccionada.")
        }
    }

    val permiso = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            galeriaLauncher.launch("image/*")
        } else {
            onPermisoDenegado()
        }
    }

    return {
        val concedido = ContextCompat.checkSelfPermission(
            context,
            permiso
        ) == PackageManager.PERMISSION_GRANTED

        if (concedido) {
            galeriaLauncher.launch("image/*")
        } else {
            permisoLauncher.launch(permiso)
        }
    }
}

private fun decodificarBitmapSeguro(context: Context, uri: Uri): Bitmap? {
    return try {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }

        val maxDim = 1024
        var sampleSize = 1
        while (boundsOptions.outWidth / sampleSize > maxDim ||
            boundsOptions.outHeight / sampleSize > maxDim
        ) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        }
    } catch (_: Exception) {
        null
    }
}

