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
            WidgetKind(MoonSmallWidget::class.java, Topic.MOON, WidgetSize.SMALL),
            WidgetKind(MoonWideWidget::class.java, Topic.MOON, WidgetSize.WIDE),
            WidgetKind(MoonLargeWidget::class.java, Topic.MOON, WidgetSize.LARGE),
            WidgetKind(WorldSmallWidget::class.java, Topic.WORLD, WidgetSize.SMALL),
            WidgetKind(WorldWideWidget::class.java, Topic.WORLD, WidgetSize.WIDE),
            WidgetKind(WorldLargeWidget::class.java, Topic.WORLD, WidgetSize.LARGE),
            WidgetKind(ProgressSmallWidget::class.java, Topic.PROGRESS, WidgetSize.SMALL),
            WidgetKind(ProgressWideWidget::class.java, Topic.PROGRESS, WidgetSize.WIDE),
            WidgetKind(ProgressLargeWidget::class.java, Topic.PROGRESS, WidgetSize.LARGE),
            WidgetKind(DeviceSmallWidget::class.java, Topic.DEVICE, WidgetSize.SMALL),
            WidgetKind(DeviceWideWidget::class.java, Topic.DEVICE, WidgetSize.WIDE),
            WidgetKind(GreetingSmallWidget::class.java, Topic.GREETING, WidgetSize.SMALL),
            WidgetKind(GreetingWideWidget::class.java, Topic.GREETING, WidgetSize.WIDE),
            WidgetKind(GreetingStripWidget::class.java, Topic.GREETING, WidgetSize.STRIP),
            WidgetKind(NoteSmallWidget::class.java, Topic.NOTE, WidgetSize.SMALL),
            WidgetKind(NoteWideWidget::class.java, Topic.NOTE, WidgetSize.WIDE),
            WidgetKind(NoteLargeWidget::class.java, Topic.NOTE, WidgetSize.LARGE),
            WidgetKind(CounterSmallWidget::class.java, Topic.COUNTER, WidgetSize.SMALL),
            WidgetKind(CounterWideWidget::class.java, Topic.COUNTER, WidgetSize.WIDE),
            WidgetKind(PriceSmallWidget::class.java, Topic.PRICE, WidgetSize.SMALL),
            WidgetKind(PriceWideWidget::class.java, Topic.PRICE, WidgetSize.WIDE),
            WidgetKind(PriceLargeWidget::class.java, Topic.PRICE, WidgetSize.LARGE),
            WidgetKind(PriceStripWidget::class.java, Topic.PRICE, WidgetSize.STRIP),
            WidgetKind(UsageSmallWidget::class.java, Topic.USAGE, WidgetSize.SMALL),
            WidgetKind(UsageWideWidget::class.java, Topic.USAGE, WidgetSize.WIDE),
            WidgetKind(UsageLargeWidget::class.java, Topic.USAGE, WidgetSize.LARGE),
        )

        fun of(className: String): WidgetKind? = all.firstOrNull { it.provider.name == className }

        fun of(topic: Topic): List<WidgetKind> = all.filter { it.topic == topic }
    }
}
