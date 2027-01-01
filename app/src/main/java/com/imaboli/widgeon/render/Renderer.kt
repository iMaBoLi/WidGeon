package com.imaboli.widgeon.render

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.BatteryManager
import com.imaboli.widgeon.core.PersianCalendar
import com.imaboli.widgeon.fonts.Typefaces
import com.imaboli.widgeon.market.Prices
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
        val palette = paletteOf(style)
        val path = backgroundPath(style.shape, w.toFloat(), h.toFloat())

        if (style.shape != BackShape.NONE) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            paint.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), palette.start, palette.end, Shader.TileMode.CLAMP)
            paint.alpha = (style.opacity * 255).toInt()
            canvas.drawPath(path, paint)
            canvas.save()
            canvas.clipPath(path)
            drawPhoto(context, canvas, style, palette, w, h)
            drawPattern(canvas, style, palette, w.toFloat(), h.toFloat())
            canvas.restore()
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
        canvas.scale(style.contentScale, style.contentScale, sceneW / 2f, sceneH / 2f)
        val design = Designs.get(style.designId)
        val live = if (design.topic == Topic.USAGE) data.copy(usage = Usage.today(context)) else data
        val scene = Scene(canvas, sceneW, sceneH, style, palette, Typefaces.get(context, style.fontId), live)
        design.draw(scene)
        canvas.restore()
        if (style.border) {
            // Half of the stroke falls outside the shape and is clipped away.
            canvas.save()
            canvas.clipPath(path)
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG)
            stroke.style = Paint.Style.STROKE
            stroke.strokeWidth = min(w, h) * 0.05f
            stroke.color = palette.accent
            canvas.drawPath(path, stroke)
            canvas.restore()
        }
        return bitmap
    }

    private fun paletteOf(style: WidgetStyle): Palette {
        var palette = Palettes.get(style.paletteId)
        if (style.inkColor != 0) {
            palette = palette.copy(ink = style.inkColor, soft = (style.inkColor and 0x00FFFFFF) or (0xC8 shl 24))
        }
        if (style.accentColor != 0) palette = palette.copy(accent = style.accentColor)
        return palette
    }

    /** The user's photo, cropped to fill, with a veil of the palette colour so text stays readable. */
    private fun drawPhoto(context: Context, canvas: Canvas, style: WidgetStyle, palette: Palette, w: Int, h: Int) {
        val photo = Photos.load(context, style.photo, maxOf(w, h)) ?: return
        val scale = maxOf(w.toFloat() / photo.width, h.toFloat() / photo.height)
        val left = (w - photo.width * scale) / 2f
        val top = (h - photo.height * scale) / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        paint.alpha = (style.opacity * 255).toInt()
        canvas.drawBitmap(photo, null, RectF(left, top, left + photo.width * scale, top + photo.height * scale), paint)
        val veil = Paint()
        veil.color = (palette.start and 0x00FFFFFF) or ((style.photoDim * style.opacity * 255).toInt() shl 24)
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), veil)
    }

    private fun drawPattern(canvas: Canvas, style: WidgetStyle, palette: Palette, w: Float, h: Float) {
        if (style.pattern == BackPattern.NONE) return
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = (palette.ink and 0x00FFFFFF) or (0x1E shl 24)
        val u = min(w, h)
        val step = u * 0.11f
        paint.strokeWidth = u * 0.012f
        when (style.pattern) {
            BackPattern.DOTS -> {
                var y = step / 2
                while (y < h) {
                    var x = step / 2
                    while (x < w) {
                        canvas.drawCircle(x, y, u * 0.014f, paint)
                        x += step
                    }
                    y += step
                }
            }
            BackPattern.STRIPES -> {
                paint.strokeWidth = step * 0.3f
                var x = -h
                while (x < w) {
                    canvas.drawLine(x, h, x + h, 0f, paint)
                    x += step
                }
            }
            BackPattern.GRID -> {
                var x = step
                while (x < w) {
                    canvas.drawLine(x, 0f, x, h, paint)
                    x += step
                }
                var y = step
                while (y < h) {
                    canvas.drawLine(0f, y, w, y, paint)
                    y += step
                }
            }
            BackPattern.GLOW -> {
                val accent = palette.accent and 0x00FFFFFF
                paint.shader = RadialGradient(w * 0.85f, 0f, u * 0.95f, accent or (0x66 shl 24), accent, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
            }
            BackPattern.NONE -> Unit
        }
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
        return SceneData(
            PersianCalendar.today(),
            percent,
            plugged != 0,
            DeviceInfo.read(context),
            prices = Prices.cached(context),
            pricesUpdated = Prices.updated(context),
        )
    }
}
