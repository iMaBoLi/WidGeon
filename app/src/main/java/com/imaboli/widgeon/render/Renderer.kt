package com.imaboli.widgeon.render

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.BatteryManager
import com.imaboli.widgeon.core.PersianCalendar
import com.imaboli.widgeon.fonts.Typefaces
import kotlin.math.min
import kotlin.math.sqrt

/** Turns a style into a bitmap. Widgets and in-app previews share this, so they always match. */
object Renderer {
    private const val MAX_PIXELS = 700_000f

    fun render(context: Context, style: WidgetStyle, width: Int, height: Int, data: SceneData = readData(context)): Bitmap {
        val shrink = min(1f, sqrt(MAX_PIXELS / (width.toFloat() * height)))
        val w = (width * shrink).toInt().coerceAtLeast(1)
        val h = (height * shrink).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val palette = Palettes.get(style.paletteId)
        val path = backgroundPath(style.shape, w.toFloat(), h.toFloat())

        if (style.shape != BackShape.NONE) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            paint.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), palette.start, palette.end, Shader.TileMode.CLAMP)
            paint.alpha = (style.opacity * 255).toInt()
            canvas.drawPath(path, paint)
        }

        // A circle background leaves less room, so the design is drawn in the inscribed area.
        canvas.save()
        canvas.clipPath(path)
        var sceneW = w.toFloat()
        var sceneH = h.toFloat()
        if (style.shape == BackShape.CIRCLE) {
            val side = min(w, h) * 0.82f
            canvas.translate((w - side) / 2f, (h - side) / 2f)
            sceneW = side
            sceneH = side
        }
        val scene = Scene(canvas, sceneW, sceneH, style, palette, Typefaces.get(context, style.fontId), data)
        Designs.get(style.designId).draw(scene)
        canvas.restore()
        return bitmap
    }

    private fun backgroundPath(shape: BackShape, w: Float, h: Float): Path {
        val path = Path()
        val rect = RectF(0f, 0f, w, h)
        val u = min(w, h)
        when (shape) {
            BackShape.ROUNDED -> path.addRoundRect(rect, u * 0.16f, u * 0.16f, Path.Direction.CW)
            BackShape.SQUARE, BackShape.NONE -> path.addRect(rect, Path.Direction.CW)
            BackShape.PILL -> path.addRoundRect(rect, u / 2f, u / 2f, Path.Direction.CW)
            BackShape.CIRCLE -> path.addCircle(w / 2f, h / 2f, u / 2f, Path.Direction.CW)
            BackShape.LEAF -> {
                val big = u * 0.42f
                val small = u * 0.06f
                path.addRoundRect(rect, floatArrayOf(big, big, small, small, big, big, small, small), Path.Direction.CW)
            }
            BackShape.TICKET -> {
                path.addRoundRect(rect, u * 0.08f, u * 0.08f, Path.Direction.CW)
                val notches = Path()
                notches.addCircle(0f, h / 2f, u * 0.09f, Path.Direction.CW)
                notches.addCircle(w, h / 2f, u * 0.09f, Path.Direction.CW)
                path.op(notches, Path.Op.DIFFERENCE)
            }
        }
        return path
    }

    fun readData(context: Context): SceneData {
        val status: Intent? = context.applicationContext
            .registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val plugged = status?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else 100
        return SceneData(PersianCalendar.today(), percent, plugged != 0, DeviceInfo.read(context))
    }
}
