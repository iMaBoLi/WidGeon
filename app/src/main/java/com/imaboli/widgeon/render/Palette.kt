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
        p("nova", "Nova", 0xFF100E24, 0xFF241E52, 0xFFF5F3FF, 0xFF8EF2D0, 0xFFBDB5F0),
        p("drake", "Drake", 0xFF0B2027, 0xFF12323C, 0xFFF5F8F9, 0xFFF4C55C, 0xFFA9CBDD),
        p("chestnut", "Chestnut", 0xFF6A2517, 0xFF82301F, 0xFFFFF6E8, 0xFFFFD36B, 0xFFFFD0C0),
        p("breast", "Dawn pink", 0xFFE59A8C, 0xFFF2BDB2, 0xFF2A0F0B, 0xFF5E1F10, 0xFF4A2018),
        p("blaze", "Gold", 0xFFF4C55C, 0xFFF7D98F, 0xFF22180A, 0xFF7A2A18, 0xFF4A3A12),
        p("bill", "Mist blue", 0xFFA9CBDD, 0xFFD3E6EF, 0xFF0B2027, 0xFF12455A, 0xFF2F4B57),
        p("flank", "White", 0xFFF5F8F9, 0xFFFFFFFF, 0xFF13252C, 0xFF9A3B26, 0xFF52666E),
        p("oled", "Black", 0xFF000000, 0xFF000000, 0xFFFFFFFF, 0xFF4FD1B0, 0xFF9AA8AE),
        p("speculum", "Feather green", 0xFF0A4035, 0xFF12604C, 0xFFFFFFFF, 0xFFFFD97A, 0xFFE0F5EE),
        p("dusk", "Dusk", 0xFF2A1245, 0xFF8E2F52, 0xFFFFFFFF, 0xFFFFD98C, 0xFFF6DCEA),
        p("ocean", "Ocean", 0xFF032B44, 0xFF085873, 0xFFFFFFFF, 0xFF8AF5E8, 0xFFD4EFF6),
        p("neon", "Neon", 0xFF0A0618, 0xFF1A0B33, 0xFF6FFFF3, 0xFFFF4FD8, 0xFFB9A7FF),
        p("sakura", "Blossom", 0xFFFFE3EC, 0xFFFFC6D9, 0xFF4A1830, 0xFF9C1749, 0xFF6E3049),
        p("forest", "Forest", 0xFF102A1C, 0xFF2D5A3D, 0xFFF1F7EC, 0xFFD6E86B, 0xFFBBD3BF),
        p("desert", "Desert", 0xFFE0A066, 0xFFF2CC9C, 0xFF2B1506, 0xFF591C0A, 0xFF3D2009),
        p("turquoise", "Turquoise", 0xFF064E55, 0xFF0A6A72, 0xFFFFFFFF, 0xFFFFE08A, 0xFFE0FAFA),
        p("lapis", "Lapis", 0xFF152A73, 0xFF2445A8, 0xFFFFFFFF, 0xFFFFC94D, 0xFFCBD5FF),
        p("pomegranate", "Pomegranate", 0xFF560A1C, 0xFF9C0F34, 0xFFFFF0F2, 0xFFFFD0D8, 0xFFF9DADF),
        p("mint", "Mint", 0xFFD4F5E4, 0xFFEFFCF5, 0xFF0C3B27, 0xFF0B6B44, 0xFF39604D),
        p("lavender", "Lavender", 0xFFDCD2FF, 0xFFF0ECFF, 0xFF231552, 0xFF5B3FD1, 0xFF4B3F75),
        p("graphite", "Graphite", 0xFF23272B, 0xFF3A4046, 0xFFF2F4F5, 0xFFFF8A4C, 0xFFB9C1C7),
        p("peach", "Peach", 0xFFFFB88C, 0xFFFFE0C7, 0xFF3D1A08, 0xFF872B07, 0xFF5E3018),
        p("aurora", "Aurora", 0xFF04122B, 0xFF135246, 0xFFF0FFF9, 0xFF9CFF8A, 0xFFCDEAE5),
    )

    private val byId = all.associateBy { it.id }

    fun get(id: String): Palette = byId[id] ?: all.first()
}
