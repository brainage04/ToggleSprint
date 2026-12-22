package io.github.brainage04.togglesprint.config.manager

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import io.github.brainage04.togglesprint.ToggleSprintMain
import io.github.brainage04.togglesprint.config.ConfigEditorScreen
import io.github.brainage04.togglesprint.config.ToggleSprintConfig
import io.github.brainage04.togglesprint.hud.core.HudElementEditor
import io.github.brainage04.togglesprint.util.replaceFile
import io.github.moulberry.moulconfig.gui.MoulConfigEditor
import io.github.moulberry.moulconfig.processor.ConfigProcessorDriver
import io.github.moulberry.moulconfig.processor.MoulConfigProcessor
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiScreen
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.TickEvent
import java.io.File
import java.nio.file.Files

/** Holds the settings in `config/togglesprint/config.json` and opens the screens that edit them. */
class ConfigManager {
    private val file = File("config/${ToggleSprintMain.MOD_ID}/config.json")

    val config: ToggleSprintConfig = if (file.exists()) read(file) else ToggleSprintConfig()

    private val options = MoulConfigProcessor.withDefaults(config)
    private val editor by lazy { MoulConfigEditor(options) }

    private var nextScreen: GuiScreen? = null
    private var nextAutosave = 0L

    init {
        // Fails on a config without one of its categories, before anything can save over it.
        ConfigProcessorDriver.processConfig(ToggleSprintConfig::class.java, config, options)
    }

    /** Called from the game and from the shutdown hook's thread. */
    @Synchronized
    fun save() {
        nextAutosave = System.currentTimeMillis() + AUTOSAVE_INTERVAL_MILLIS
        replaceFile(file) { gson.toJson(config, it) }
    }

    fun configScreen(parent: GuiScreen? = null): GuiScreen = ConfigEditorScreen(editor, parent)

    fun openConfigGui() {
        nextScreen = configScreen()
    }

    fun openElementEditor() {
        nextScreen = HudElementEditor()
    }

    /** The chat screen closes itself after running a command, so screens wait for the next tick. */
    @SubscribeEvent
    fun openScreenAndAutosave(event: TickEvent.ClientTickEvent) {
        val minecraft = Minecraft.getMinecraft()
        if (minecraft.thePlayer == null) return

        nextScreen?.let(minecraft::displayGuiScreen)
        nextScreen = null
        if (System.currentTimeMillis() >= nextAutosave) save()
    }

    companion object {
        private const val AUTOSAVE_INTERVAL_MILLIS = 60_000L

        val gson = GsonBuilder()
            .excludeFieldsWithoutExposeAnnotation()
            .serializeSpecialFloatingPointValues()
            .setPrettyPrinting()
            .create()

        /** Reads settings saved by this or any earlier version. An unreadable file is an error, so that it is never overwritten. */
        fun read(file: File): ToggleSprintConfig = try {
            val saved = Files.newBufferedReader(file.toPath()).use { JsonParser().parse(it) }.asJsonObject
            upgradeConfig(saved)
            gson.fromJson(saved, ToggleSprintConfig::class.java)
        } catch (exception: Exception) {
            throw IllegalStateException("Could not read the settings in ${file.absolutePath}", exception)
        }
    }
}
