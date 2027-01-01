package com.imaboli.widgeon.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.UUID

/** Background photos, copied into app storage so widgets keep them after a restart. */
object Photos {
    private const val MAX_SIDE = 1080

    private fun folder(context: Context) = File(context.filesDir, "photos").apply { mkdirs() }

    /** Copies a picked image, scaled down. Returns its file name, or null when it cannot be read. */
    fun save(context: Context, uri: Uri): String? = runCatching {
        val open = { context.contentResolver.openInputStream(uri)!! }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open().use { BitmapFactory.decodeStream(it, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample(maxOf(bounds.outWidth, bounds.outHeight), MAX_SIDE)
        }
        val bitmap = open().use { BitmapFactory.decodeStream(it, null, options) }!!
        val name = "${UUID.randomUUID()}.jpg"
        File(folder(context), name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        name
    }.getOrNull()

    fun load(context: Context, name: String, side: Int): Bitmap? {
        if (name.isEmpty()) return null
        val file = File(folder(context), name)
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample(maxOf(bounds.outWidth, bounds.outHeight), side)
        }
        return BitmapFactory.decodeFile(file.path, options)
    }

    private fun sample(actual: Int, wanted: Int): Int {
        var sample = 1
        while (actual / (sample * 2) >= wanted) sample *= 2
        return sample
    }
}
