package com.imaboli.widgeon.widget

import com.imaboli.widgeon.render.Topic

enum class WidgetSize(val widthDp: Int, val heightDp: Int, val label: String) {
    SMALL(110, 110, "2×2"),
    WIDE(250, 110, "4×2"),
    LARGE(250, 250, "4×4"),
    STRIP(320, 80, "4×1"),
}

class WidgetKind(val provider: Class<out WidgetProvider>, val topic: Topic, val size: WidgetSize) {
    companion object {
        val all: List<WidgetKind> = listOf(
            WidgetKind(ClockSmallWidget::class.java, Topic.CLOCK, WidgetSize.SMALL),
            WidgetKind(ClockWideWidget::class.java, Topic.CLOCK, WidgetSize.WIDE),
            WidgetKind(ClockLargeWidget::class.java, Topic.CLOCK, WidgetSize.LARGE),
            WidgetKind(ClockStripWidget::class.java, Topic.CLOCK, WidgetSize.STRIP),
            WidgetKind(CalendarSmallWidget::class.java, Topic.CALENDAR, WidgetSize.SMALL),
            WidgetKind(CalendarWideWidget::class.java, Topic.CALENDAR, WidgetSize.WIDE),
            WidgetKind(CalendarLargeWidget::class.java, Topic.CALENDAR, WidgetSize.LARGE),
            WidgetKind(TextSmallWidget::class.java, Topic.TEXT, WidgetSize.SMALL),
            WidgetKind(TextWideWidget::class.java, Topic.TEXT, WidgetSize.WIDE),
            WidgetKind(TextLargeWidget::class.java, Topic.TEXT, WidgetSize.LARGE),
            WidgetKind(TextStripWidget::class.java, Topic.TEXT, WidgetSize.STRIP),
            WidgetKind(ShapeSmallWidget::class.java, Topic.SHAPE, WidgetSize.SMALL),
            WidgetKind(ShapeWideWidget::class.java, Topic.SHAPE, WidgetSize.WIDE),
            WidgetKind(ShapeLargeWidget::class.java, Topic.SHAPE, WidgetSize.LARGE),
            WidgetKind(BatterySmallWidget::class.java, Topic.BATTERY, WidgetSize.SMALL),
            WidgetKind(BatteryWideWidget::class.java, Topic.BATTERY, WidgetSize.WIDE),
            WidgetKind(CountdownSmallWidget::class.java, Topic.COUNTDOWN, WidgetSize.SMALL),
            WidgetKind(CountdownWideWidget::class.java, Topic.COUNTDOWN, WidgetSize.WIDE),
        )

        fun of(className: String): WidgetKind? = all.firstOrNull { it.provider.name == className }

        fun of(topic: Topic): List<WidgetKind> = all.filter { it.topic == topic }
    }
}
