package io.github.brainage04.togglesprint.command

import io.github.brainage04.togglesprint.ToggleSprintMain
import io.github.brainage04.togglesprint.util.ChatFeedback

/** `/togglesprint` and `/fullbright`. */
object CommandManager {
    fun register() {
        ClientCommand("togglesprint", execute = ::openScreen).register()
        ClientCommand("fullbright", execute = ::setFullbright).register()
    }

    private fun openScreen(args: Array<String>) {
        when {
            args.isEmpty() -> ToggleSprintMain.configManager.openConfigGui()
            args.size == 1 && args[0].equals("gui", ignoreCase = true) -> ToggleSprintMain.configManager.openElementEditor()
            else -> ChatFeedback.error("Usage: /togglesprint [gui]")
        }
    }

    private fun setFullbright(args: Array<String>) {
        val amount = args.singleOrNull()?.toFloatOrNull()
        if (amount == null || amount.isNaN() || amount.isInfinite() || amount < -1.0f || amount > 1.0f) {
            ChatFeedback.error("Usage: /fullbright <amount from -1 to 1>")
            return
        }

        ToggleSprintMain.config.brainageHudParity.fullbright = amount
        ToggleSprintMain.configManager.save()
        ChatFeedback.success("Fullbright set to $amount.")
    }
}
