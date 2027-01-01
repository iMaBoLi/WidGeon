package com.imaboli.widgeon.render

enum class Topic(val title: String) {
    CLOCK("Clock"),
    CALENDAR("Calendar"),
    TEXT("Quotes"),
    SHAPE("Shapes"),
    BATTERY("Battery"),
    COUNTDOWN("Countdown"),
    MOON("Moon"),
    WORLD("World clock"),
    PROGRESS("Progress"),
    DEVICE("Device"),
    GREETING("Greeting"),
    NOTE("Notes"),
    COUNTER("Counters"),
    PRICE("Gold and currency"),
    USAGE("App usage"),
}

class Design(val id: String, val title: String, val topic: Topic, val draw: Scene.() -> Unit)

object Designs {
    val all: List<Design> by lazy {
        clockDesigns + calendarDesigns + textDesigns + shapeDesigns + batteryDesigns + countdownDesigns + extraDesigns +
            moonDesigns + worldDesigns + progressDesigns + deviceDesigns + greetingDesigns +
            utilityDesigns + priceDesigns + usageDesigns
    }

    private val byId by lazy { all.associateBy { it.id } }

    fun get(id: String): Design = byId[id] ?: all.first()

    fun of(topic: Topic): List<Design> = all.filter { it.topic == topic }
}
