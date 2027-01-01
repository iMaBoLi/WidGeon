package com.imaboli.widgeon.market

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Something with a price. Rial prices are shown in toman, world prices in dollars. */
enum class Asset(val key: String, val title: String, val inToman: Boolean = true) {
    USD("price_dollar_rl", "US dollar"),
    EUR("price_eur", "Euro"),
    GBP("price_gbp", "Pound"),
    AED("price_aed", "Dirham"),
    TRY("price_try", "Lira"),
    CNY("price_cny", "Yuan"),
    CAD("price_cad", "Canada dollar"),
    AUD("price_aud", "Aus. dollar"),
    CHF("price_chf", "Franc"),
    SAR("price_sar", "Saudi riyal"),
    IQD("price_iqd", "Iraqi dinar"),
    RUB("price_rub", "Ruble"),
    AFN("price_afn", "Afghani"),
    AMD("price_amd", "Dram"),
    GOLD18("geram18", "Gold 18k gram"),
    GOLD24("geram24", "Gold 24k gram"),
    MESGHAL("mesghal", "Gold mesghal"),
    EMAMI("sekee", "Emami coin"),
    BAHAR("sekeb", "Bahar coin"),
    HALF("nim", "Half coin"),
    QUARTER("rob", "Quarter coin"),
    GRAM_COIN("gerami", "Gram coin"),
    OUNCE("ons", "Gold ounce $", false),
    BITCOIN("crypto-bitcoin", "Bitcoin $", false),
    ETHEREUM("crypto-ethereum", "Ethereum $", false),
    TETHER("crypto-tether-irr", "Tether"),
}

/** [change] is today's move in percent, negative when the price fell. */
data class Quote(val value: Double, val change: Double)

/** Market prices from the public feed of tgju.org, kept on the phone between updates. */
object Prices {
    private val feeds = listOf("https://call.tgju.org/ajax.json", "https://call1.tgju.org/ajax.json")
    private const val FRESH_MILLIS = 15 * 60_000L
    private const val RETRY_MILLIS = 60_000L

    /** Changes after every download, so previews know to redraw. */
    var stamp by mutableLongStateOf(0L)
        private set

    private var attempted = 0L

    private fun prefs(context: Context) = context.getSharedPreferences("prices", Context.MODE_PRIVATE)

    /** When the shown prices were downloaded, or zero when there are none. */
    fun updated(context: Context): Long = prefs(context).getLong("updated", 0L)

    fun cached(context: Context): Map<Asset, Quote> {
        val prefs = prefs(context)
        return Asset.values().mapNotNull { asset ->
            val parts = prefs.getString(asset.name, null)?.split('|') ?: return@mapNotNull null
            val value = parts.getOrNull(0)?.toDoubleOrNull() ?: return@mapNotNull null
            asset to Quote(value, parts.getOrNull(1)?.toDoubleOrNull() ?: 0.0)
        }.toMap()
    }

    /**
     * Downloads new prices when the saved ones are old, or always when [force] is set.
     * Blocks, so call it off the main thread. Returns true when new prices arrived.
     */
    @Synchronized
    fun refresh(context: Context, force: Boolean = false): Boolean {
        val now = System.currentTimeMillis()
        if (!force && (now - updated(context) < FRESH_MILLIS || now - attempted < RETRY_MILLIS)) return false
        attempted = now
        val current = feeds.firstNotNullOfOrNull { download(it) } ?: return false
        val editor = prefs(context).edit()
        var found = 0
        Asset.values().forEach { asset ->
            val item = current.optJSONObject(asset.key) ?: return@forEach
            val raw = item.optString("p").replace(",", "").toDoubleOrNull() ?: return@forEach
            val percent = item.optDouble("dp", 0.0)
            val change = if (item.optString("dt") == "low") -percent else percent
            editor.putString(asset.name, "${if (asset.inToman) raw / 10 else raw}|$change")
            found++
        }
        if (found == 0) return false
        editor.putLong("updated", now).apply()
        stamp = now
        return true
    }

    private fun download(address: String): JSONObject? = runCatching {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 4_000
        connection.readTimeout = 4_000
        try {
            JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getJSONObject("current")
        } finally {
            connection.disconnect()
        }
    }.getOrNull()
}
