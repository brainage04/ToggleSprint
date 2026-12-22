package io.github.brainage04.togglesprint.config.manager

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive

/** Saved as `lastVersion`. Raise it when an option is renamed or changes meaning, and extend [upgradeConfig]. */
const val CONFIG_VERSION = 5

private const val MAX_DECIMAL_PLACES = 6
private const val ALL_CLICKS_PER_SECOND = 3
private const val TIME_FORMAT_24_HOUR = 1
private const val TIME_FORMAT_NONE = 2

/** The colours in the order of the old "Primary Colour" dropdown. */
private val PRIMARY_COLOURS = intArrayOf(
    0xAA0000, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x00AA00, 0x55FF55, 0x55FFFF, 0x00AAAA,
    0x0000AA, 0x5555FF, 0xFF55FF, 0xAA00AA, 0xFFFFFF, 0xAAAAAA, 0x555555, 0x000000,
)

/**
 * Changes settings saved by an earlier version to today's names and values, in place. Options that
 * are not in [saved] are left out, so they load as their defaults.
 */
fun upgradeConfig(saved: JsonObject) {
    val version = saved["lastVersion"]?.asInt ?: 0
    check(version <= CONFIG_VERSION) { "A newer version of the mod saved them (version $version, this one reads up to $CONFIG_VERSION)" }
    if (version == CONFIG_VERSION) return

    saved.getAsJsonObject("globalGuiSettings")?.replace("primaryColour", "textColour") { moulConfigColour(PRIMARY_COLOURS.getOrElse(it.asInt) { 0xFFFFFF }) }
    saved.getAsJsonObject("guiElements")?.let(::upgradeGuiElements)
    saved.getAsJsonObject("inventoryTrackers")?.let(::upgradeInventoryTrackers)
    saved.getAsJsonObject("brainageHudParity")?.let(::upgradeBrainageHudParity)
    saved.addProperty("lastVersion", CONFIG_VERSION)
}

private fun upgradeGuiElements(elements: JsonObject) {
    val rotation = elements.takeElement("rotationTracker")
    elements.element("positionTracker").apply {
        rename("showChunkCoordinates", "showChunkPosition")
        rename("showChunkCounter", "cCounter")
        rename("showEntityCounter", "eCounter")
        rename("showLightLevels", "showLight")
        replace("decimals", "positionDecimalPlaces", ::limitDecimalPlaces)
        // The rotation is drawn after the direction, so a visible rotation needs the direction too.
        replace("showFacing", "showDirection") { JsonPrimitive(it.asBoolean || rotation.isShown) }

        if (rotation.hasVisibility) addProperty("showRotation", rotation.isShown)
        rotation["decimals"]?.let { add("rotationDecimalPlaces", limitDecimalPlaces(it)) }
        rotation["showTrueYaw"]?.let { add("showTrueYaw", it) }
        rotation["dependOnFarmingTool"]?.let { add("rotationOnlyWithFarmingTool", it) }
    }

    elements.element("motionTracker").apply {
        replace("decimals", "decimalPlaces", ::limitDecimalPlaces)
        rename("showTrueMotion", "showBlocksPerTick")
    }

    elements.element("realTimeTracker").apply {
        remove("timeFormat")?.asInt?.let {
            addProperty("showTime", it != TIME_FORMAT_NONE)
            addProperty("twelveHourFormat", it != TIME_FORMAT_24_HOUR)
        }
        rename("includeDate", "showDate")
        rename("includeTimezone", "showTimezone")
    }

    elements.element("entityTracker").rename("showAmbients", "showAmbient")

    mergePingAndTps(elements, elements.takeElement("pingTracker"), elements.takeElement("tpsTracker"))
}

/** The Network HUD stands where the ping was. If both were hidden it is hidden, but has both lines once it is turned on. */
private fun mergePingAndTps(elements: JsonObject, ping: JsonObject, tps: JsonObject) {
    val network = elements.element("networkTracker")
    val noneShown = !ping.isShown && !tps.isShown
    if (ping.hasVisibility) network.addProperty("showPing", ping.isShown || noneShown)
    if (tps.hasVisibility) network.addProperty("showTps", tps.isShown || noneShown)
    ping.getAsJsonObject("coreSettings")?.let {
        it.addProperty("isEnabled", !noneShown)
        network.add("coreSettings", it)
    }
    ping["showColor"]?.let { network.add("colourValues", it) }
    tps["intervalsTracked"]?.let { network.add("tpsIntervalsTracked", it) }
}

private fun upgradeInventoryTrackers(trackers: JsonObject) {
    trackers.element("equipmentTracker").apply {
        rename("displayDurabilityBar", "showDurabilityBar")
        replace("decimals", "durabilityDecimalPlaces", ::limitDecimalPlaces)
    }

    trackers.element("projectileTracker").apply {
        rename("includeArrays", "showSlotCounts")
        (remove("itemTypes") as? JsonArray)?.let { shown ->
            val indices = shown.map { it.asInt }
            listOf("showArrows", "showSnowballs", "showEggs", "showEnderPearls").forEachIndexed { index, option ->
                addProperty(option, index in indices)
            }
        }
    }

    trackers.element("foodTracker").rename("includeArrays", "showSlotCounts")
}

private fun upgradeBrainageHudParity(parity: JsonObject) {
    parity.replace("fullbright") { if (it.isBoolean) JsonPrimitive(if (it.asBoolean) 1 else 0) else it }
    parity.element("keystrokes").replace("showCps", "clicksPerSecondFormat") { JsonPrimitive(if (it.asBoolean) ALL_CLICKS_PER_SECOND else 0) }
    // This option used to show the frame time. GPU usage is a new option of its own.
    parity.element("performance").rename("showGpuUsage", "showGpuFrameTime")
    parity.element("reach").replace("decimalPlaces", convert = ::limitDecimalPlaces)
    parity.element("enchantInfo").replace("blacklistedEnchantmentIds") { ids ->
        if (ids is JsonArray) JsonPrimitive(ids.joinToString(", ") { it.asString }) else ids
    }
}

private fun moulConfigColour(rgb: Int) = JsonPrimitive("0:255:${rgb shr 16}:${rgb shr 8 and 0xFF}:${rgb and 0xFF}")

private fun limitDecimalPlaces(places: JsonElement) = JsonPrimitive(places.asInt.coerceIn(0, MAX_DECIMAL_PLACES))

private val JsonElement.isBoolean get() = this is JsonPrimitive && this.isBoolean

private val JsonObject.hasVisibility get() = getAsJsonObject("coreSettings")?.has("isEnabled") == true
private val JsonObject.isShown get() = hasVisibility && getAsJsonObject("coreSettings")["isEnabled"].asBoolean

/** The settings called [name], added when they were never saved. */
private fun JsonObject.element(name: String): JsonObject =
    getAsJsonObject(name) ?: JsonObject().also { add(name, it) }

/** Removes the settings called [name], which are empty when they were never saved. */
private fun JsonObject.takeElement(name: String): JsonObject = remove(name)?.asJsonObject ?: JsonObject()

private fun JsonObject.rename(option: String, newName: String) = replace(option, newName) { it }

private inline fun JsonObject.replace(option: String, newName: String = option, convert: (JsonElement) -> JsonElement) {
    remove(option)?.let { add(newName, convert(it)) }
}
