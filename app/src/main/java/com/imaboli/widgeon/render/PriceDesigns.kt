package com.imaboli.widgeon.render

import com.imaboli.widgeon.market.Asset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

private const val FALLING = 0xFFFF6B7A.toInt()

/** What the user picked in the editor, or the design's own list. */
private fun Scene.assets(default: List<Asset>): List<Asset> =
    style.assets.split(',').mapNotNull { name -> Asset.values().firstOrNull { it.name == name } }.ifEmpty { default }

private fun Scene.amount(asset: Asset): String {
    val quote = data.prices[asset] ?: return "--"
    val pattern = if (quote.value < 100) "%,.2f" else "%,.0f"
    return num(String.format(Locale.US, pattern, quote.value))
}

/** The sign says the direction, so it does not depend on the colour. */
private fun Scene.change(asset: Asset): Pair<String, Int> {
    val value = data.prices[asset]?.change ?: return "" to soft
    val sign = if (value > 0) "+" else if (value < 0) "-" else ""
    val color = if (value < 0) FALLING else if (value > 0) accent else soft
    return sign + num(String.format(Locale.US, "%.2f", abs(value))) + "%" to color
}

private val Scene.stampLine: String
    get() = if (data.pricesUpdated == 0L) {
        "Waiting for internet"
    } else {
        "Updated " + num(SimpleDateFormat("HH:mm", Locale.US).format(Date(data.pricesUpdated)))
    }

private fun Scene.rows(list: List<Asset>) {
    val fits = if (h > w * 0.75f && !wide) 6 else 4
    val shown = list.take(fits)
    val step = h * 0.82f / shown.size
    val size = min(u * 0.095f, step * 0.5f)
    shown.forEachIndexed { i, asset ->
        val y = h * 0.06f + step * (i + 0.5f)
        text(asset.title, w * 0.28f, y, size, soft, w * 0.42f, step * 0.6f)
        text(amount(asset), w * 0.73f, y, size * 1.15f, ink, w * 0.42f, step * 0.65f)
        if (i > 0) box(w * 0.07f, y - step / 2, w * 0.93f, y - step / 2 + u * 0.005f, 0f, fill(alpha(ink, 0.14f)))
    }
    text(stampLine, cx, h * 0.945f, u * 0.06f, alpha(soft, 0.8f), maxHeight = h * 0.07f)
}

private fun Scene.single(asset: Asset) {
    text(asset.title, cx, h * 0.18f, u * 0.13f, soft)
    text(amount(asset), cx, h * 0.46f, u * 0.3f, ink, w * 0.9f, h * 0.28f)
    text(if (asset.inToman) "toman" else "US dollars", cx, h * 0.66f, u * 0.09f, soft)
    val (move, color) = change(asset)
    text(move.ifEmpty { stampLine }, cx, h * 0.83f, u * 0.12f, color)
}

private fun price(id: String, title: String, draw: Scene.() -> Unit) = Design("price_$id", title, Topic.PRICE, draw)

private val currencies = listOf(Asset.USD, Asset.EUR, Asset.AED, Asset.TRY, Asset.GBP, Asset.IQD)
private val gold = listOf(Asset.GOLD18, Asset.EMAMI, Asset.HALF, Asset.QUARTER, Asset.MESGHAL, Asset.OUNCE)
private val overview = listOf(Asset.USD, Asset.GOLD18, Asset.EMAMI, Asset.EUR, Asset.TETHER, Asset.BITCOIN)

val priceDesigns: List<Design> = listOf(
    price("overview", "Dollar and gold") { rows(assets(overview)) },
    price("dollar", "Big price") { single(assets(listOf(Asset.USD)).first()) },
    price("goldone", "Gold gram") { single(assets(listOf(Asset.GOLD18)).first()) },
    price("currencies", "Currencies") { rows(assets(currencies)) },
    price("gold", "Gold and coins") { rows(assets(gold)) },
    price("crypto", "Crypto") { rows(assets(listOf(Asset.BITCOIN, Asset.ETHEREUM, Asset.TETHER, Asset.OUNCE))) },
    price("tiles", "Four tiles") {
        val list = assets(overview).take(4)
        list.forEachIndexed { i, asset ->
            val left = w * (0.05f + (i % 2) * 0.46f)
            val top = h * (0.05f + (i / 2) * 0.46f)
            val right = left + w * 0.44f
            val x = (left + right) / 2
            box(left, top, right, top + h * 0.44f, u * 0.08f, fill(alpha(ink, 0.09f)))
            text(asset.title, x, top + h * 0.1f, u * 0.075f, soft, w * 0.38f)
            text(amount(asset), x, top + h * 0.23f, u * 0.13f, ink, w * 0.39f, h * 0.13f)
            val (move, color) = change(asset)
            text(move, x, top + h * 0.35f, u * 0.07f, color, w * 0.38f)
        }
    },
)
