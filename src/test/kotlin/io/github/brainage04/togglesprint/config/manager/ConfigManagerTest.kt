package io.github.brainage04.togglesprint.config.manager

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.github.brainage04.togglesprint.config.ToggleSprintConfig
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ConfigManagerTest {
    @Test
    fun `a config saved by 1_0_0 only loses its empty list of old waypoints`() {
        val saved = resource("config-1.0.0.json").trim()

        assertEquals(saved.replaceFirst(",\n      \"entries\": []", ""), ConfigManager.gson.toJson(read(saved)))
    }

    @Test
    fun `an empty config object loads as the defaults`() {
        assertEquals(ConfigManager.gson.toJson(ToggleSprintConfig()), ConfigManager.gson.toJson(read("{}")))
    }

    @Test
    fun `a broken config is an error instead of a silent reset`() {
        for (broken in listOf("", "null", "[]", "{\"guiElements\": {", "{\"guiElements\": 3, \"lastVersion\": 5}")) {
            assertFails(broken) { read(broken) }
        }
    }

    @Test
    fun `a config with damaged text is an error`() {
        assertFails { read("{\"globalGuiSettings\": {\"textColour\": \"\u00ff\"}}".toByteArray(Charsets.ISO_8859_1)) }
    }

    @Test
    fun `a config saved by a newer version is refused`() {
        assertFails { read("{\"lastVersion\": 6}") }
    }

    @Test
    fun `a config saved by 1_2_3 keeps its settings`() {
        val config = load(resource("config-1.2.3.json"))
        val guiElements = config.getAsJsonObject("guiElements")
        val position = guiElements.getAsJsonObject("positionTracker")
        val network = guiElements.getAsJsonObject("networkTracker")
        val dateTime = guiElements.getAsJsonObject("realTimeTracker")
        val inventory = config.getAsJsonObject("inventoryTrackers")

        assertFalse(config.getAsJsonObject("toggleMovementKeys").getAsJsonObject("toggleSprint").get("defaultState").asBoolean)
        assertEquals("0:255:85:255:255", config.getAsJsonObject("globalGuiSettings").get("textColour").asString)
        assertEquals(3, config.getAsJsonObject("globalGuiSettings").get("paddingInPixels").asInt)
        assertEquals(25.0, position.getAsJsonObject("coreSettings").get("x").asDouble)
        assertEquals(4, position.get("positionDecimalPlaces").asInt)
        assertFalse(position.get("cCounter").asBoolean)
        assertFalse(position.get("showRotation").asBoolean)
        assertEquals(40.0, network.getAsJsonObject("coreSettings").get("y").asDouble)
        assertTrue(network.get("showPing").asBoolean)
        assertFalse(network.get("showTps").asBoolean)
        assertTrue(dateTime.get("showTime").asBoolean)
        assertFalse(dateTime.get("twelveHourFormat").asBoolean)
        assertFalse(dateTime.get("showDate").asBoolean)
        assertEquals("[4,0]", inventory.getAsJsonObject("equipmentTracker").getAsJsonArray("itemTypes").toString())
        assertFalse(inventory.getAsJsonObject("projectileTracker").get("showArrows").asBoolean)
        assertTrue(inventory.getAsJsonObject("projectileTracker").get("showSnowballs").asBoolean)
        assertFalse(inventory.getAsJsonObject("foodTracker").get("showSlotCounts").asBoolean)
    }

    @Test
    fun `version one parity controls become an amount and a CPS format`() {
        val parity = load("""{"brainageHudParity": {"fullbright": true, "keystrokes": {"showCps": true}}, "lastVersion": 1}""")
            .getAsJsonObject("brainageHudParity")

        assertEquals(1.0f, parity.get("fullbright").asFloat)
        assertEquals(3, parity.getAsJsonObject("keystrokes").get("clicksPerSecondFormat").asInt)
    }

    @Test
    fun `version two chunk coordinate toggle becomes the chunk position`() {
        val config = load("""{"guiElements": {"positionTracker": {"showChunkCoordinates": false}}, "lastVersion": 2}""")

        assertFalse(config.getAsJsonObject("guiElements").getAsJsonObject("positionTracker").get("showChunkPosition").asBoolean)
    }

    @Test
    fun `version four elements merge into the Network and Position HUDs with renamed options`() {
        val migrated = load(VERSION_FOUR_CONFIG)
        val guiElements = migrated.getAsJsonObject("guiElements")
        val position = guiElements.getAsJsonObject("positionTracker")
        val network = guiElements.getAsJsonObject("networkTracker")
        val dateTime = guiElements.getAsJsonObject("realTimeTracker")
        val parity = migrated.getAsJsonObject("brainageHudParity")
        val projectile = migrated.getAsJsonObject("inventoryTrackers").getAsJsonObject("projectileTracker")

        assertEquals(CURRENT_VERSION, migrated.get("lastVersion").asInt)

        // the rotation element's settings join the position HUD; the direction carries the rotation
        assertEquals(6, position.get("positionDecimalPlaces").asInt)
        assertTrue(position.get("showDirection").asBoolean)
        assertTrue(position.get("showRotation").asBoolean)
        assertEquals(3, position.get("rotationDecimalPlaces").asInt)
        assertTrue(position.get("rotationOnlyWithFarmingTool").asBoolean)
        assertFalse(position.get("cCounter").asBoolean)
        assertEquals(12.0, position.getAsJsonObject("coreSettings").get("x").asDouble)

        // the network HUD takes the ping element's position and shows TPS since that element was on
        val networkCore = network.getAsJsonObject("coreSettings")
        assertEquals(40.0, networkCore.get("y").asDouble)
        assertEquals(2, networkCore.get("anchorCorner").asInt)
        assertTrue(networkCore.get("isEnabled").asBoolean)
        assertFalse(network.get("showPing").asBoolean)
        assertTrue(network.get("showTps").asBoolean)
        assertFalse(network.get("colourValues").asBoolean)
        assertEquals(7, network.get("tpsIntervalsTracked").asInt)

        // "24-hour" in the old dropdown
        assertTrue(dateTime.get("showTime").asBoolean)
        assertFalse(dateTime.get("twelveHourFormat").asBoolean)
        assertFalse(dateTime.get("showDate").asBoolean)

        assertTrue(parity.getAsJsonObject("performance").get("showGpuFrameTime").asBoolean)
        assertFalse(parity.getAsJsonObject("performance").get("showGpuUsage").asBoolean)
        assertEquals("minecraft:smite, minecraft:knockback", parity.getAsJsonObject("enchantInfo").get("blacklistedEnchantmentIds").asString)

        assertTrue(projectile.get("showArrows").asBoolean)
        assertFalse(projectile.get("showSnowballs").asBoolean)
        assertFalse(projectile.get("showEggs").asBoolean)
        assertTrue(projectile.get("showEnderPearls").asBoolean)
        assertTrue(projectile.get("showSlotCounts").asBoolean)

        for (removed in listOf("rotationTracker", "pingTracker", "tpsTracker")) assertNull(guiElements.get(removed))
        assertNull(position.get("decimals"))
        assertNull(dateTime.get("timeFormat"))
        assertNull(projectile.get("itemTypes"))

        // options the old config lacks keep their defaults
        assertTrue(position.get("showPosition").asBoolean)
        assertEquals(10, network.get("updatePingTickInterval").asInt)
        assertTrue(guiElements.getAsJsonObject("motionTracker").get("showAxes").asBoolean)
    }

    @Test
    fun `version four with ping and TPS both hidden keeps the Network HUD hidden with both lines`() {
        val config = JsonParser().parse(VERSION_FOUR_CONFIG).asJsonObject
        val guiElements = config.getAsJsonObject("guiElements")
        guiElements.getAsJsonObject("tpsTracker").getAsJsonObject("coreSettings").addProperty("isEnabled", false)

        val network = load(config.toString()).getAsJsonObject("guiElements").getAsJsonObject("networkTracker")

        assertFalse(network.getAsJsonObject("coreSettings").get("isEnabled").asBoolean)
        assertTrue(network.get("showPing").asBoolean)
        assertTrue(network.get("showTps").asBoolean)
    }

    private fun load(saved: String): JsonObject = ConfigManager.gson.toJsonTree(read(saved)).asJsonObject

    private fun read(saved: String) = read(saved.toByteArray())

    private fun read(saved: ByteArray): ToggleSprintConfig {
        val file = File.createTempFile("config", ".json")
        try {
            file.writeBytes(saved)
            return ConfigManager.read(file)
        } finally {
            file.delete()
        }
    }

    private fun resource(name: String) = javaClass.getResource("/$name")!!.readText()

    private companion object {
        const val CURRENT_VERSION = 5

        /** A version 4 config as saved by 1.2.3, with some options changed from their defaults. */
        const val VERSION_FOUR_CONFIG = """
        {
          "toggleMovementKeys": {
            "toggleSprint": { "isEnabled": true, "defaultState": true },
            "toggleSneak": { "isEnabled": true, "defaultState": false }
          },
          "globalGuiSettings": {
            "textColour": "0:255:255:255:255", "textShadows": true, "backdropOpacity": 0,
            "paddingInPixels": 2, "maxElementWidth": 0, "screenMargin": 5
          },
          "guiElements": {
            "toggleSprintElement": { "coreSettings": { "isEnabled": true, "x": 5.0, "y": 3.0, "anchorCorner": 2 }, "showInternalValues": false },
            "positionTracker": {
              "coreSettings": { "isEnabled": true, "x": 12.0, "y": 10.0, "anchorCorner": 0 },
              "decimals": 8, "showFacing": false, "showChunkCounter": false, "showEntityCounter": true,
              "showChunkPosition": true, "showLightLevels": true, "showBiome": true
            },
            "rotationTracker": {
              "coreSettings": { "isEnabled": true, "x": 10.0, "y": 120.0, "anchorCorner": 0 },
              "decimals": 3, "compactFormat": true, "showTrueYaw": true, "dependOnFarmingTool": true
            },
            "motionTracker": { "coreSettings": { "isEnabled": false, "x": 80.0, "y": 10.0, "anchorCorner": 0 }, "decimals": 2, "showTrueMotion": true },
            "realTimeTracker": {
              "coreSettings": { "isEnabled": true, "x": 10.0, "y": 10.0, "anchorCorner": 1 },
              "timeFormat": 1, "includeDate": false, "includeTimezone": true
            },
            "pingTracker": { "coreSettings": { "isEnabled": false, "x": 10.0, "y": 40.0, "anchorCorner": 2 }, "showColor": false },
            "tpsTracker": { "coreSettings": { "isEnabled": true, "x": 10.0, "y": 100.0, "anchorCorner": 0 }, "showColor": true, "intervalsTracked": 7 },
            "entityTracker": {
              "coreSettings": { "isEnabled": false, "x": 130.0, "y": 10.0, "anchorCorner": 1 },
              "showCreatures": true, "showWaterCreatures": true, "showAmbients": false, "showMonsters": true, "showOthers": true
            }
          },
          "inventoryTrackers": {
            "equipmentTracker": {
              "coreSettings": { "isEnabled": true, "x": 10.0, "y": 10.0, "anchorCorner": 3 },
              "prefixFormat": 1, "displayDurabilityBar": true, "durabilityFormat": 0, "decimals": 1, "itemTypes": [0, 1, 2, 3, 4]
            },
            "projectileTracker": {
              "coreSettings": { "isEnabled": true, "x": 10.0, "y": 50.0, "anchorCorner": 1 },
              "prefixFormat": 1, "includeArrays": true, "itemTypes": [3, 0]
            },
            "foodTracker": {
              "coreSettings": { "isEnabled": true, "x": 10.0, "y": 80.0, "anchorCorner": 3 },
              "prefixFormat": 1, "includeArrays": true, "itemTypes": [0, 1, 2]
            }
          },
          "brainageHudParity": {
            "fishing": { "coreSettings": { "isEnabled": false, "x": 0.0, "y": 60.0, "anchorCorner": 8 } },
            "performance": {
              "coreSettings": { "isEnabled": true, "x": 5.0, "y": 99.0, "anchorCorner": 0 },
              "showFps": true, "showRamUsage": false, "showCpuUsage": false, "showGpuUsage": true
            },
            "reach": { "coreSettings": { "isEnabled": true, "x": 0.0, "y": 30.0, "anchorCorner": 8 }, "decimalPlaces": 2 },
            "fullbright": 0.0,
            "waypoints": { "showInWorld": true, "showWorldCentre": true, "labelScalePercent": 100, "entries": [] },
            "enchantInfo": { "highlightMaxLevelEnchants": true, "blacklistedEnchantmentIds": ["minecraft:smite", "minecraft:knockback"] }
          },
          "lastVersion": 4
        }
        """
    }
}
