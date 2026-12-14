package com.example.corpaliv.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream

interface AlmacenamientoFotos {
    fun guardarFotoPerfil(bitmap: Bitmap): Boolean
    fun cargarFotoPerfil(): Bitmap?
    fun eliminarFotoPerfil(): Boolean
    fun guardarFotoSolicitud(bitmap: Bitmap, idSolicitud: String): String?
    fun cargarFotoSolicitud(nombreArchivo: String): Bitmap?
}

class PerfilFotoStorage(
    private val context: Context
) : AlmacenamientoFotos {

    companion object {
        private const val ARCHIVO_FOTO_PERFIL = "foto_perfil.jpg"
    }

    override fun guardarFotoPerfil(bitmap: Bitmap): Boolean {
        return try {
            context.openFileOutput(ARCHIVO_FOTO_PERFIL, Context.MODE_PRIVATE).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
            }
        } catch (e: Exception) {
            false
        }
    }

    override fun cargarFotoPerfil(): Bitmap? {
        return cargarDesdeArchivo(ARCHIVO_FOTO_PERFIL)
    }

    override fun eliminarFotoPerfil(): Boolean {
        return try {
            val archivo = File(context.filesDir, ARCHIVO_FOTO_PERFIL)
            !archivo.exists() || archivo.delete()
        } catch (e: Exception) {
            false
        }
    }

    override fun guardarFotoSolicitud(bitmap: Bitmap, idSolicitud: String): String? {
        val nombreArchivo = "solicitud_$idSolicitud.jpg"
        val archivo = File(context.filesDir, nombreArchivo)
        return try {
            val guardada = FileOutputStream(archivo).use { salida ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, salida)
            }
            if (guardada) {
                nombreArchivo
            } else {
                archivo.delete()
                null
            }
        } catch (e: Exception) {
            archivo.delete()
            null
        }
    }

    override fun cargarFotoSolicitud(nombreArchivo: String): Bitmap? {
        if (nombreArchivo.isBlank()) return null
        return cargarDesdeArchivo(nombreArchivo)
    }

    private fun cargarDesdeArchivo(nombreArchivo: String): Bitmap? {
        return try {
            val archivo = File(context.filesDir, nombreArchivo)
            if (archivo.exists()) BitmapFactory.decodeFile(archivo.absolutePath) else null
        } catch (e: Exception) {
            null
        }
    }
}

