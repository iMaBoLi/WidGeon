package com.imaboli.widgeon.render

/** Colours are ARGB ints. A background with two different stops is drawn as a gradient. */
data class Palette(
    val id: String,
    val title: String,
    val start: Int,
    val end: Int,
    val ink: Int,
    val accent: Int,
    val soft: Int,
)

private fun p(id: String, title: String, start: Long, end: Long, ink: Long, accent: Long, soft: Long) =
    Palette(id, title, start.toInt(), end.toInt(), ink.toInt(), accent.toInt(), soft.toInt())

object Palettes {
    val all = listOf(
        p("drake", "مرغابی", 0xFF0B2027, 0xFF12323C, 0xFFF5F8F9, 0xFFF4C55C, 0xFFA9CBDD),
        p("chestnut", "بلوطی", 0xFF7E2E1D, 0xFF9A3B26, 0xFFFFF6E8, 0xFFF4C55C, 0xFFF0B7A4),
        p("breast", "صورتی سحر", 0xFFE59A8C, 0xFFF2BDB2, 0xFF33140F, 0xFF7E2E1D, 0xFF5C2B22),
        p("blaze", "طلایی", 0xFFF4C55C, 0xFFF7D98F, 0xFF22180A, 0xFF9A3B26, 0xFF5A4518),
        p("bill", "آبی مه", 0xFFA9CBDD, 0xFFD3E6EF, 0xFF0B2027, 0xFF1D5F7A, 0xFF2F4B57),
        p("flank", "سفید", 0xFFF5F8F9, 0xFFFFFFFF, 0xFF13252C, 0xFF9A3B26, 0xFF52666E),
        p("oled", "مشکی", 0xFF000000, 0xFF000000, 0xFFFFFFFF, 0xFF4FD1B0, 0xFF9AA8AE),
        p("speculum", "سبز پر", 0xFF0F5C4C, 0xFF1F8A70, 0xFFFFFFFF, 0xFFF4C55C, 0xFFCDEBE2),
        p("dusk", "غروب", 0xFF3B1C5A, 0xFFC2476B, 0xFFFFFFFF, 0xFFFFD27A, 0xFFF3D3E6),
        p("ocean", "اقیانوس", 0xFF032B44, 0xFF0A6C8F, 0xFFFFFFFF, 0xFF6FF0E0, 0xFFC2E6F0),
        p("neon", "نئون", 0xFF0A0618, 0xFF1A0B33, 0xFF6FFFF3, 0xFFFF4FD8, 0xFFB9A7FF),
        p("sakura", "شکوفه", 0xFFFFE3EC, 0xFFFFC6D9, 0xFF4A1830, 0xFFC2255C, 0xFF7A3B55),
        p("forest", "جنگل", 0xFF102A1C, 0xFF2D5A3D, 0xFFF1F7EC, 0xFFD6E86B, 0xFFBBD3BF),
        p("desert", "کویر", 0xFFC9733E, 0xFFE8B276, 0xFF2B1506, 0xFF6B2410, 0xFF4D2A12),
        p("turquoise", "فیروزه", 0xFF0E7C86, 0xFF19A7AE, 0xFFFFFFFF, 0xFF08343A, 0xFFE0FAFA),
        p("lapis", "لاجورد", 0xFF152A73, 0xFF2445A8, 0xFFFFFFFF, 0xFFFFC94D, 0xFFCBD5FF),
        p("pomegranate", "انار", 0xFF5E0B1F, 0xFFB3123C, 0xFFFFF0F2, 0xFFFFB3BF, 0xFFF5C2CB),
        p("mint", "نعنا", 0xFFD4F5E4, 0xFFEFFCF5, 0xFF0C3B27, 0xFF128A5B, 0xFF39604D),
        p("lavender", "اسطوخودوس", 0xFFDCD2FF, 0xFFF0ECFF, 0xFF231552, 0xFF5B3FD1, 0xFF4B3F75),
        p("graphite", "گرافیت", 0xFF23272B, 0xFF3A4046, 0xFFF2F4F5, 0xFFFF8A4C, 0xFFB9C1C7),
        p("peach", "هلو", 0xFFFFB88C, 0xFFFFE0C7, 0xFF3D1A08, 0xFFC2410C, 0xFF6B3A1F),
        p("aurora", "شفق", 0xFF04122B, 0xFF1D7A6A, 0xFFF0FFF9, 0xFF9CFF8A, 0xFFB5DDD6),
    )

    private val byId = all.associateBy { it.id }

    fun get(id: String): Palette = byId[id] ?: all.first()
}
