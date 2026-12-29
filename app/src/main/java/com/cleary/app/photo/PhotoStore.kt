package com.cleary.app.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Photos live as ordinary files in the app's private storage; the database only stores the file
 * name. Every function here does disk work, so call them off the main thread.
 */
object PhotoStore {

    private const val IMPORT_MAX_PX = 1600

    private fun dir(context: Context): File =
        File(context.filesDir, "photos").also { if (!it.exists()) it.mkdirs() }

    fun file(context: Context, name: String): File = File(dir(context), name)

    /** The file name the system shows for [uri] (e.g. "kucing.jpg"), or null. */
    fun displayName(context: Context, uri: Uri): String? = try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: uri.lastPathSegment?.substringAfterLast('/')
    } catch (e: Exception) {
        null
    }

    /**
     * Copies the picked image into app storage, scaled down to at most 1600 px and rotated upright.
     * Returns the stored file name, or null if the image couldn't be read.
     */
    fun import(context: Context, uri: Uri): String? = try {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            null
        } else {
            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, IMPORT_MAX_PX)
            }
            var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            if (bitmap == null) {
                null
            } else {
                val degrees = resolver.openInputStream(uri)?.use { stream ->
                    when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
                if (degrees != 0f) {
                    val matrix = Matrix().apply { postRotate(degrees) }
                    bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                }

                val png = bitmap.hasAlpha()
                val name = UUID.randomUUID().toString() + if (png) ".png" else ".jpg"
                FileOutputStream(file(context, name)).use { out ->
                    if (png) bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    else bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                name
            }
        }
    } catch (e: Exception) {
        null
    }

    /** Reads a stored photo, scaled down so neither side is much larger than [maxPx]. */
    fun load(context: Context, name: String, maxPx: Int): ImageBitmap? = try {
        val path = file(context, name).absolutePath
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0) {
            null
        } else {
            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxPx)
            }
            BitmapFactory.decodeFile(path, options)?.asImageBitmap()
        }
    } catch (e: Exception) {
        null
    }

    fun delete(context: Context, name: String?) {
        if (name == null) return
        try {
            file(context, name).delete()
        } catch (e: Exception) {
            // Nothing useful to do: the photo is simply left behind.
        }
    }

    private fun sampleSize(width: Int, height: Int, maxPx: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= maxPx || height / (sample * 2) >= maxPx) sample *= 2
        return sample
    }
}
